package com.kaleb.dungeongear

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.graphics.Color
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val captureRequest = 4102

    private val resultReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val recognized = intent?.getStringExtra(ScreenCaptureService.EXTRA_TEXT).orEmpty()
            status.text = if (recognized.isBlank()) {
                "Capture worked, but no readable text was found. Try opening a gear detail screen."
            } else {
                "Screen read successfully.\n\n$recognized"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filter = IntentFilter(ScreenCaptureService.ACTION_OCR_RESULT)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(resultReceiver, filter, RECEIVER_NOT_EXPORTED)
        else @Suppress("DEPRECATION") registerReceiver(resultReceiver, filter)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.rgb(12, 18, 34))
        }
        scroll.addView(root)
        fun text(value: String, size: Float, color: Int = Color.WHITE): TextView =
            TextView(this).apply { text = value; textSize = size; setTextColor(color); setPadding(0, 8, 0, 8) }

        root.addView(text("Dungeon Gear Optimizer", 26f))
        root.addView(text("Automatic gear reading for ranged DPS and EXP builds", 15f, Color.LTGRAY))
        status = text("Ready. Tap below and approve Android's screen-sharing prompt.", 15f, Color.rgb(255, 210, 120))
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Start screen reading"
            setOnClickListener {
                val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                startActivityForResult(manager.createScreenCaptureIntent(), captureRequest)
            }
        })
        root.addView(text("Your targets", 20f))
        root.addView(text("Ranged DPS: Critical Damage 350–400% · Attack Speed 220–260% · Lifesteal 50–60% · Health 35–45% · Critical Chance 50–60% · Ranged Damage 50–60%", 14f, Color.LTGRAY))
        root.addView(text("EXP: Triple Hit Chance 100% · Ranged Defense 180–200% · Melee Defense 180–200% · Mega Crit Chance 35–40%", 14f, Color.LTGRAY))
        root.addView(text("Privacy: capture starts only after your approval. This app reads the screen; it does not tap or control the game.", 13f, Color.LTGRAY))
        setContentView(scroll)
    }

    @Deprecated("Uses the system screen-capture consent result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequest) {
            if (resultCode == RESULT_OK && data != null) {
                status.text = "Screen capture approved. Reading the current screen…"
                val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                    putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                    putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
                else startService(serviceIntent)
            } else status.text = "Screen capture was not approved."
        }
    }

    override fun onDestroy() {
        try { unregisterReceiver(resultReceiver) } catch (_: Exception) {}
        super.onDestroy()
    }
}
