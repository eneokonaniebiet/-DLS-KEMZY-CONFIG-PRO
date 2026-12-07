package com.kemzy.dlsconfig

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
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
            orientation = LinearLayout.VERTICAL; setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(12, 14, 20))
        }
        root.addView(TextView(this).apply {
            text = "DLS KEMZY CONFIG PRO"; textSize = 23f
            setTextColor(Color.rgb(255, 198, 55)); gravity = Gravity.CENTER
        }, matchWrap())
        status = TextView(this).apply {
            text = "STATUS: READY"; textSize = 16f; setTextColor(Color.WHITE)
            gravity = Gravity.CENTER; setPadding(0, 22, 0, 18)
        }
        root.addView(status, matchWrap())
        root.addView(Button(this).apply {
            text = "CONNECT • INJECTING • OPEN DLS"
            setOnClickListener {
                if (connected) {
                    connected = false; status.text = "STATUS: DISCONNECTED"
                    text = "CONNECT • INJECTING • OPEN DLS"
                } else {
                    connected = true; status.text = "STATUS: INJECTING… (SIMULATED)"; text = "DISCONNECT"
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (connected) {
                            status.text = "STATUS: INJECTED (UI DEMO) • OPENING DLS"
                            Toast.makeText(this@MainActivity, "Demo only: no game data or player stats were injected.", Toast.LENGTH_LONG).show()
                            launchDls()
                        }
                    }, 1400)
                }
            }
        }, matchWrap())
        root.addView(Button(this).apply {
            text = "OPEN WIREGUARD VPN"
            setOnClickListener {
                val wg = packageManager.getLaunchIntentForPackage("com.wireguard.android")
                if (wg != null) {
                    startActivity(wg)
                    Toast.makeText(this@MainActivity, "Import your .conf profile and activate it in WireGuard.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@MainActivity, "Install official WireGuard first.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://play.google.com/store/apps/details?id=com.wireguard.android")))
                }
            }
        }, matchWrap())
        root.addView(TextView(this).apply {
            text = "WireGuard manages the VPN separately. This app does not verify tunnel status. Keep your .conf and private key secret."
            textSize = 12f; setTextColor(Color.LTGRAY); setPadding(0, 10, 0, 14)
        }, matchWrap())
        root.addView(Button(this).apply {
            text = "OPEN DREAM LEAGUE SOCCER"; setOnClickListener { launchDls() }
        }, matchWrap())
        root.addView(TextView(this).apply {
            text = "FOOTBALL CONTROL PANEL • Each attribute has an ON/OFF switch and 10–100 slider. Demo companion-app settings; they do not alter DLS gameplay."
            textSize = 12f; setTextColor(Color.LTGRAY); setPadding(0, 20, 0, 10)
        }, matchWrap())
        listOf(
            "Speed", "Acceleration", "Sprint Speed", "Stamina", "Strength",
            "Tackling", "Sliding Tackle", "Marking", "Interceptions", "Aggression",
            "Passing", "Short Passing", "Long Passing", "Vision", "Crossing",
            "Ball Control", "Dribbling", "Agility", "Balance", "First Touch",
            "Shooting", "Finishing", "Shot Power", "Long Shots", "Volleys",
            "Heading", "Jumping", "Positioning", "Reactions", "Goalkeeping",
            "GK Reflexes", "GK Handling", "GK Positioning", "GK Diving",
            "Free Kicks", "Penalties", "Weak Foot", "Teamwork"
        ).forEach { label ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 7, 0, 7) }
            val heading = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val value = TextView(this).apply { text = "$label: 50 / 100"; textSize = 14f; setTextColor(Color.WHITE) }
            val toggle = Switch(this).apply {
                text = "ON"; isChecked = true; setTextColor(Color.rgb(255, 198, 55))
                setOnCheckedChangeListener { _, enabled ->
                    text = if (enabled) "ON" else "OFF"; value.alpha = if (enabled) 1f else 0.45f
                }
            }
            heading.addView(value, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            heading.addView(toggle, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            val slider = SeekBar(this).apply {
                max = 90; progress = 40
                setOnProgressChangedListenerCompat { p -> value.text = "$label: \${p + 10} / 100" }
            }
            row.addView(heading, matchWrap()); row.addView(slider, matchWrap()); root.addView(row, matchWrap())
        }
        setContentView(android.widget.ScrollView(this).apply { addView(root) })
    }
    private fun launchDls() {
        val intent = packageManager.getLaunchIntentForPackage("com.firsttouchgames.dls")
        if (intent != null) startActivity(intent)
        else Toast.makeText(this, "DLS package not found. Open it from your app drawer.", Toast.LENGTH_LONG).show()
    }
    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun SeekBar.setOnProgressChangedListenerCompat(onChange: (Int) -> Unit) {
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { onChange(progress) }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }
}
