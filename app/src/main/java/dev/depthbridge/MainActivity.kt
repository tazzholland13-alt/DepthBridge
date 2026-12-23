package dev.depthbridge

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.WindowInsets
import android.view.accessibility.AccessibilityManager
import android.accessibilityservice.AccessibilityServiceInfo
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var benchmarkStatus: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable {
        override fun run() {
            val manager = getSystemService(AccessibilityManager::class.java)
            val component = ComponentName(this@MainActivity, LauncherScrollService::class.java)
            val enabled = manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { ComponentName.unflattenFromString(it.id) == component }
            val installed = try {
                packageManager.getApplicationInfo(Diagnostics.LAUNCHER, 0)
                "Installed"
            } catch (_: PackageManager.NameNotFoundException) { "Not found" }
            status.text = "Android API ${Build.VERSION.SDK_INT}\nTotal Launcher: $installed (${Diagnostics.LAUNCHER})\nService enabled in settings: $enabled\n" +
                Diagnostics.display()
            benchmarkStatus.text = Benchmark.status
            handler.postDelayed(this, 500)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(24))
            setBackgroundColor(Color.rgb(19, 24, 34))
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(19, 24, 34))
            isFillViewport = true
            addView(root)
        }
        if (Build.VERSION.SDK_INT >= 30) {
            scroll.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                insets
            }
        }
        fun text(value: String, size: Float): TextView = TextView(this).apply {
            text = value; textSize = size; setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(12))
        }
        fun button(label: String, action: () -> Unit) {
            root.addView(Button(this).apply { text = label; setOnClickListener { action() } })
        }
        root.addView(text("DepthBridge 0.2.1", 27f))
        root.addView(text("Launcher diagnostics", 20f))
        button("Open Accessibility Settings") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        button("Reset event counters") { Diagnostics.reset(); status.text = Diagnostics.display() }
        status = text("Checking service…", 15f)
        root.addView(status)
        root.addView(text("Manual KLWP connection test", 20f))
        root.addView(text("Text formula: \$br(depthbridge,scroll)\$", 15f))
        val value = text("Scroll: 0", 16f)
        root.addView(value)
        val slider = SeekBar(this).apply { max = 1000 }
        root.addView(slider)
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                value.text = "Scroll: $progress"
                if (fromUser) KustomBridge.send(this@MainActivity, "scroll", progress.toString())
            }
            override fun onStartTrackingTouch(bar: SeekBar?) = Unit
            override fun onStopTrackingTouch(bar: SeekBar?) = Unit
        })
        button("Send test value 500 to KLWP") {
            slider.progress = 500
            KustomBridge.send(this, "scroll", "500")
        }
        root.addView(text("KLWP update benchmark", 20f))
        root.addView(text("Add a second text formula: \$br(depthbridge,bench)\$. Pick a rate, start, then go Home within 4 seconds. Watch the number for 12 seconds. Sender counts are not KLWP FPS.", 15f))
        val rates = intArrayOf(1, 5, 10, 20, 30)
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, rates.map { "$it sends/sec" })
            setSelection(1)
            setBackgroundColor(Color.WHITE)
        }
        root.addView(spinner)
        button("Start 12-second benchmark") {
            Benchmark.start(this, rates[spinner.selectedItemPosition.coerceIn(rates.indices)])
            benchmarkStatus.text = Benchmark.status
        }
        button("Stop benchmark") { Benchmark.cancel(); benchmarkStatus.text = Benchmark.status }
        benchmarkStatus = text(Benchmark.status, 15f)
        root.addView(benchmarkStatus)
        root.addView(text("Privacy: selected numeric launcher event metadata only; counters live in memory. No screen text, node retrieval, internet, raw touch interception or gesture injection. Broadcasts target KLWP.", 13f))
        setContentView(scroll)
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    override fun onResume() { super.onResume(); handler.removeCallbacks(refresh); handler.post(refresh) }
    override fun onPause() { handler.removeCallbacks(refresh); super.onPause() }
}
