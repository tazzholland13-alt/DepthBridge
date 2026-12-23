package dev.depthbridge

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class LauncherScrollService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var lastSent = 0L
    private var pendingY: Int? = null
    private var pendingDelta: Int? = null
    private val heartbeat = object : Runnable {
        override fun run() {
            Diagnostics.beat()
            handler.postDelayed(this, 2000)
        }
    }
    private val flushScroll = Runnable {
        val y = pendingY
        if (y != null) {
            lastSent = SystemClock.uptimeMillis()
            KustomBridge.send(this, "scroll", y.toString())
            pendingDelta?.let { KustomBridge.send(this, "delta", it.toString()) }
            Diagnostics.broadcast()
        }
        pendingY = null
        pendingDelta = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = serviceInfo
        info.packageNames = arrayOf(Diagnostics.LAUNCHER)
        // Explicit allow-list, no text-change, keyboard, or node inspection.
        info.eventTypes = AccessibilityEvent.TYPE_VIEW_SCROLLED or
            AccessibilityEvent.TYPE_VIEW_CLICKED or AccessibilityEvent.TYPE_VIEW_LONG_CLICKED or
            AccessibilityEvent.TYPE_VIEW_SELECTED or AccessibilityEvent.TYPE_VIEW_FOCUSED or
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_START or AccessibilityEvent.TYPE_TOUCH_INTERACTION_END
        info.notificationTimeout = 0
        if (Build.VERSION.SDK_INT >= 34) info.setMotionEventSources(0)
        serviceInfo = info
        Diagnostics.connect(serviceInfo.packageNames)
        handler.removeCallbacks(heartbeat)
        handler.postDelayed(heartbeat, 2000)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName?.toString() != Diagnostics.LAUNCHER ||
            Diagnostics.filter != Diagnostics.LAUNCHER) {
            Diagnostics.reject()
            return
        }
        val scroll = event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED
        val delta = if (scroll && Build.VERSION.SDK_INT >= 28) event.scrollDeltaY else null
        Diagnostics.record(event, delta)
        // An offset can belong to a child widget, not the launcher canvas.
        if (!scroll || event.scrollY < 0) return
        pendingY = event.scrollY
        pendingDelta = delta
        handler.removeCallbacks(flushScroll)
        handler.postDelayed(flushScroll, (100L - (SystemClock.uptimeMillis() - lastSent)).coerceAtLeast(0L))
    }

    private fun stop() {
        handler.removeCallbacksAndMessages(null)
        pendingY = null
        pendingDelta = null
        Diagnostics.disconnect()
        Benchmark.cancel("Service disconnected")
    }
    override fun onUnbind(intent: Intent?): Boolean {
        stop()
        return super.onUnbind(intent)
    }
    override fun onDestroy() {
        stop()
        super.onDestroy()
    }
    override fun onInterrupt() = Unit
}
