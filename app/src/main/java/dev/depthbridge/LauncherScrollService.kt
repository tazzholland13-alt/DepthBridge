package dev.depthbridge

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.os.SystemClock

/** Diagnostic only: AccessibilityEvent scrollY can be -1 or local to a scrollable child. */
class LauncherScrollService : AccessibilityService() {
    private var count = 0
    private var lastSent = 0L
    private var lastScroll = Int.MIN_VALUE
    private val minIntervalMs = 100L // cap broadcasts to <=10/sec, not frame-accurate

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return
        if (event.packageName?.toString() != "com.ss.launcher2") return
        val currentY = event.scrollY
        val deltaY = if (android.os.Build.VERSION.SDK_INT >= 28) event.scrollDeltaY else 0
        count++
        val now = SystemClock.uptimeMillis()
        Diagnostics.record(this, currentY, deltaY, count, now)
        // The value may not be the home screen's absolute vertical offset.
        if (now - lastSent < minIntervalMs || currentY == -1 || currentY == lastScroll) return
        lastSent = now
        lastScroll = currentY
        KustomBridge.send(this, "scroll", currentY.toString())
        KustomBridge.send(this, "delta", deltaY.toString())
    }
    override fun onInterrupt() = Unit
}
