package dev.depthbridge

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.util.Locale

/** Bounded sender benchmark. No claim of receiver acknowledgement or render FPS. */
object Benchmark {
    private val handler = Handler(Looper.getMainLooper())
    var status = "Not run"
        private set
    private var active = false
    private var start = 0L
    private var next = 0L
    private var sent = 0
    private var rate = 5
    private var app: Context? = null
    private const val DURATION = 12000L
    private val tick = object : Runnable {
        override fun run() {
            if (!active || !Diagnostics.connected) { cancel("Service disconnected"); return }
            val now = SystemClock.uptimeMillis()
            val elapsed = now - start
            if (elapsed >= DURATION) {
                status = "Finished: $sent broadcasts / ${elapsed / 1000.0}s; ${format(sent * 1000.0 / elapsed)} sends/s (target $rate)."
                active = false
                app = null
                return
            }
            KustomBridge.send(app ?: return, "bench", (++sent).toString())
            status = "Running: $sent sent, target $rate/s, ${(DURATION - elapsed + 999) / 1000}s left"
            // Skip missed slots rather than emitting catch-up bursts.
            val interval = 1000L / rate
            next += interval
            if (next <= now) next = now + interval
            handler.postAtTime(this, next)
        }
    }
    fun start(context: Context, hz: Int) {
        cancel("Restarting")
        if (!Diagnostics.connected) { status = "Enable the accessibility service first."; return }
        rate = hz.coerceIn(1, 30)
        sent = 0
        app = context.applicationContext
        active = true
        start = SystemClock.uptimeMillis() + 4000
        next = start
        KustomBridge.send(context, "bench", "0")
        status = "Starting in 4 seconds — go Home. Target $rate sends/s for 12 seconds."
        handler.postAtTime(tick, start)
    }
    fun cancel(reason: String = "Cancelled") {
        handler.removeCallbacks(tick)
        if (active) status = reason
        active = false
        app = null
    }
    private fun format(value: Double) = String.format(Locale.US, "%.1f", value)
}
