package dev.depthbridge

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.os.Handler
import android.os.Looper

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable {
        override fun run() { status.text = Diagnostics.display(this@MainActivity); handler.postDelayed(this, 750) }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 32)
            setBackgroundColor(Color.rgb(19, 24, 34))
        }
        fun text(value: String, size: Float): TextView = TextView(this).apply {
            text = value; textSize = size; setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 24)
        }
        root.addView(text("DEPTHBRIDGE / 0.1", 24f))
        root.addView(text("Manual KLWP test: add a text item with formula \$br(depthbridge,scroll)\$ and move the slider.", 15f))
        val value = text("Scroll: 0", 19f)
        root.addView(value)
        val slider = SeekBar(this).apply { max = 1000; progress = 0 }
        root.addView(slider)
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                value.text = "Scroll: $progress"
                if (fromUser) KustomBridge.send(this@MainActivity, "scroll", progress.toString())
            }
            override fun onStartTrackingTouch(bar: SeekBar?) = Unit
            override fun onStopTrackingTouch(bar: SeekBar?) = Unit
        })
        root.addView(Button(this).apply {
            text = "Send test value 500 to KLWP"
            setOnClickListener { slider.progress = 500; KustomBridge.send(this@MainActivity, "scroll", "500") }
        })
        root.addView(Button(this).apply {
            text = "Open Accessibility Settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        status = text("No readings yet", 15f)
        root.addView(status)
        root.addView(text("Privacy: listens only for Total Launcher scroll events. No screen content retrieval and no internet permission. The service needs explicit user activation.", 13f))
        setContentView(root)
    }
    override fun onResume() { super.onResume(); handler.post(refresh) }
    override fun onPause() { handler.removeCallbacks(refresh); super.onPause() }
}
