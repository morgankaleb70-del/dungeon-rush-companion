package com.kaleb.dungeongear

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val captureRequest = 4102
    private var waitingForOverlaySettings = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
        root.addView(text("Small floating panel + continuous screen reading", 15f, Color.LTGRAY))
        status = text("Tap Start. Android will ask you to allow display-over-other-apps and screen sharing.", 15f, Color.rgb(255, 210, 120))
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Start screen reading"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    waitingForOverlaySettings = true
                    status.text = "Enable Display over other apps. Return here and screen sharing will start automatically."
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName"))
                    startActivity(intent)
                } else {
                    launchScreenCapture()
                }
            }
        })
        root.addView(text("Your targets", 20f))
        root.addView(text("Ranged DPS: Critical Damage 350–400% · Attack Speed 220–260% · Lifesteal 50–60% · Health 35–45% · Critical Chance 50–60% · Ranged Damage 50–60%", 14f, Color.LTGRAY))
        root.addView(text("EXP: Triple Hit Chance 100% · Ranged Defense 180–200% · Melee Defense 180–200% · Mega Crit Chance 35–40%", 14f, Color.LTGRAY))
        root.addView(text("Read-only: the app does not tap, control, or change Dungeon Rush. The overlay and screen capture are visible Android permissions; game rules and anti-cheat compatibility are not guaranteed.", 13f, Color.LTGRAY))
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        if (waitingForOverlaySettings && Settings.canDrawOverlays(this)) {
            waitingForOverlaySettings = false
            launchScreenCapture()
        }
    }

    private fun launchScreenCapture() {
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        if (Build.VERSION.SDK_INT >= 34) {
            val config = android.media.projection.MediaProjectionConfig.createConfigForUserChoice()
            status.text = "Choose Dungeon Rush in the Android sharing picker, not the full screen."
            startActivityForResult(manager.createScreenCaptureIntent(config), captureRequest)
        } else {
            status.text = "Approve screen sharing. This Android version may capture the full screen."
            startActivityForResult(manager.createScreenCaptureIntent(), captureRequest)
        }
    }

    @Deprecated("Uses the system screen-capture consent result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequest) {
            if (resultCode == RESULT_OK && data != null) {
                status.text = "Screen reading started. Switch to Dungeon Rush; use the small panel on top."
                val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                    putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                    putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
                else startService(serviceIntent)
            } else status.text = "Screen capture was not approved."
        }
    }
}
