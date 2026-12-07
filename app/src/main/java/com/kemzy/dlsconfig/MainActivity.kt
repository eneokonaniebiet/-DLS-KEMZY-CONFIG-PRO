package com.kemzy.dlsconfig

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var connected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 14, 20)
        window.navigationBarColor = Color.rgb(12, 14, 20)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(12, 14, 20))
        }
        val title = TextView(this).apply {
            text = "DLS KEMZY CONFIG PRO"
            textSize = 23f
            setTextColor(Color.rgb(255, 198, 55))
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        status = TextView(this).apply {
            text = "STATUS: DISCONNECTED"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 18)
        }
        root.addView(status, matchWrap())

        val connect = Button(this).apply {
            text = "CONNECT / DISCONNECT"
            setOnClickListener {
                connected = !connected
                status.text = if (connected) "STATUS: CONNECTED (DEMO)" else "STATUS: DISCONNECTED"
                Toast.makeText(this@MainActivity,
                    if (connected) "Demo status only — no VPN tunnel is active" else "Disconnected",
                    Toast.LENGTH_LONG).show()
            }
        }
        root.addView(connect, matchWrap())

        val launch = Button(this).apply {
            text = "OPEN DREAM LEAGUE SOCCER"
            setOnClickListener {
                val intent = packageManager.getLaunchIntentForPackage("com.firsttouchgames.dls")
                if (intent != null) startActivity(intent)
                else Toast.makeText(this@MainActivity,
                    "DLS package not found. Open the game from your app drawer.", Toast.LENGTH_LONG).show()
            }
        }
        root.addView(launch, matchWrap())

        val note = TextView(this).apply {
            text = "CONTROL PREVIEW • sliders are local demo values and do not change game attributes."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 20, 0, 10)
        }
        root.addView(note, matchWrap())

        listOf("Speed", "Acceleration", "Stamina", "Strength", "Tackling",
            "Passing", "Ball Control", "Goalkeeping").forEach { label ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val value = TextView(this).apply {
                text = "$label: 50 / 100"
                textSize = 14f
                setTextColor(Color.WHITE)
            }
            val slider = SeekBar(this).apply {
                max = 100
                progress = 50
                setOnProgressChangedListenerCompat { p -> value.text = "$label: $p / 100" }
            }
            row.addView(value, matchWrap())
            row.addView(slider, matchWrap())
            root.addView(row, matchWrap())
        }

        val scroll = android.widget.ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun SeekBar.setOnProgressChangedListenerCompat(onChange: (Int) -> Unit) {
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                onChange(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }
}
