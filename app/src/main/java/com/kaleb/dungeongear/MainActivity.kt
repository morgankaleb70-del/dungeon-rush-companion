package com.kaleb.dungeongear

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.rgb(12, 18, 34))
        }
        scroll.addView(root)
        fun text(value: String, size: Float, color: Int = Color.WHITE): TextView = TextView(this).apply {
            text = value; textSize = size; setTextColor(color); setPadding(0, 8, 0, 8)
        }
        root.addView(text("Dungeon Gear Optimizer", 26f))
        root.addView(text("Automatic gear reading for ranged DPS and EXP builds", 15f, Color.LTGRAY))
        status = text("Ready. Screen reading is not connected yet.", 15f, Color.rgb(255, 210, 120))
        root.addView(status)
        val capture = Button(this).apply {
            text = "Start screen reading"
            setOnClickListener { status.text = "Screen capture will be added in the next build step." }
        }
        root.addView(capture)
        root.addView(text("Your targets", 20f))
        val targets = listOf(
            "Ranged DPS" to "Critical Damage 350–400% · Attack Speed 220–260% · Lifesteal 50–60% · Health 35–45% · Critical Chance 50–60% · Ranged Damage 50–60%",
            "EXP" to "Triple Hit Chance 100% · Ranged Defense 180–200% · Melee Defense 180–200% · Mega Crit Chance 35–40%"
        )
        targets.forEach { (heading, details) ->
            root.addView(text(heading, 18f))
            root.addView(text(details, 14f, Color.LTGRAY))
        }
        root.addView(text("Privacy: screen capture will only start after you approve Android's screen-sharing prompt. The app will analyze screenshots and will not control the game.", 13f, Color.LTGRAY))
        setContentView(scroll)
    }
}
