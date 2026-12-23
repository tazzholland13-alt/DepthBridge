package dev.depthbridge

import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

/** Main-thread, process-local numeric telemetry only. Never reads event text or node content. */
object Diagnostics {
    const val LAUNCHER = "com.ss.launcher2"
    var connected = false
        private set
    var heartbeat = 0L
        private set
    var beats = 0
        private set
    var filter = "Not connected"
        private set
    private val counts = linkedMapOf<Int, Int>()
    private var scrollY = -1
    private var deltaY: Int? = null
    private var maxY = -1
    private var usable = 0
    private var sent = 0
    private var lastEvent = 0L
    private var rejected = 0

    fun connect(packages: Array<String>?) {
        connected = true
        filter = if (packages?.contentEquals(arrayOf(LAUNCHER)) == true) LAUNCHER else "Unexpected filter (events discarded)"
        beat()
    }
    fun beat() {
        heartbeat = SystemClock.elapsedRealtime()
        beats++
    }
    fun disconnect() { connected = false }
    fun reject() { rejected++ }
    fun record(event: AccessibilityEvent, delta: Int?) {
        val type = event.eventType
        counts[type] = (counts[type] ?: 0) + 1
        lastEvent = SystemClock.elapsedRealtime()
        if (type == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            scrollY = event.scrollY
            maxY = event.maxScrollY
            deltaY = delta
            if (scrollY >= 0) usable++
        }
    }
    fun broadcast() { sent++ }
    fun reset() {
        counts.clear()
        scrollY = -1
        maxY = -1
        deltaY = null
        usable = 0
        sent = 0
        lastEvent = 0L
        rejected = 0
    }
    private fun age(time: Long): String = if (time == 0L) "none" else "${(SystemClock.elapsedRealtime() - time) / 1000}s ago"
    fun display(): String = buildString {
        appendLine("Service: ${if (connected) "CONNECTED" else "NOT CONNECTED"}")
        appendLine("Heartbeat: $beats • ${age(heartbeat)}")
        appendLine("Package filter: $filter")
        appendLine("Total Launcher events: ${counts.values.sum()}")
        appendLine("Scroll events: ${counts[AccessibilityEvent.TYPE_VIEW_SCROLLED] ?: 0}")
        appendLine("Usable scrollY readings: $usable")
        appendLine("Last scrollY / maxY: $scrollY / $maxY")
        appendLine("Last deltaY: ${deltaY ?: "unavailable"}")
        appendLine("Scroll updates sent: $sent")
        appendLine("Last launcher event: ${age(lastEvent)}")
        appendLine("Rejected callbacks: $rejected")
        appendLine("Event breakdown:")
        if (counts.isEmpty()) appendLine("  No matching events yet")
        counts.forEach { (type, count) ->
            appendLine("  ${AccessibilityEvent.eventTypeToString(type).removePrefix("TYPE_")}: $count")
        }
    }
}
