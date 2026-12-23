package dev.depthbridge

import android.content.Context
import android.os.SystemClock

object Diagnostics {
    private const val PREF = "depthbridge_diagnostics"
    fun record(context: Context, scrollY: Int, deltaY: Int, count: Int, timestamp: Long) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putInt("scrollY", scrollY).putInt("deltaY", deltaY)
            .putInt("count", count).putLong("eventTime", timestamp).apply()
    }
    fun display(context: Context): String {
        val p = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val time = p.getLong("eventTime", 0L)
        val age = if (time == 0L) "none" else "${SystemClock.uptimeMillis() - time} ms ago"
        return "Total Launcher scroll events: ${p.getInt("count", 0)}\n" +
            "Last scrollY: ${p.getInt("scrollY", -1)}\n" +
            "Last deltaY: ${p.getInt("deltaY", 0)}\n" +
            "Last event: $age"
    }
}
