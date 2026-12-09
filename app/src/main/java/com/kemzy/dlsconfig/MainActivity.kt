package com.kemzy.dlsconfig

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val exclavePackage = "com.github.dyhkwong.sagernet"
    private val dlsPackages = listOf(
        "com.firsttouchgames.dls",
        "com.firsttouchgames.dls7",
        "com.firsttouchgames.dls2025",
        "com.firsttouchgames.dls2024",
        "com.firsttouchgames.dls2023"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderHome()
    }

    private fun renderHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 32, 28, 24)
            setBackgroundColor(Color.rgb(18, 19, 24))
        }

        root.addView(TextView(this).apply {
            text = "DLS KEMZY"
            textSize = 26f
            setTextColor(Color.rgb(242, 190, 55))
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "VPN COMPANION • GAME LAUNCHER"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 28)
        })

        root.addView(TextView(this).apply {
            text = "Use Exclave to connect your VPN profile. Then return here and launch Dream League Soccer. Android only permits one active VPN at a time, so this app does not start a second WireGuard tunnel."
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 22)
        })

        root.addView(actionButton("1. OPEN EXCLAVE VPN") { openExclave() })
        root.addView(actionButton("2. LAUNCH DREAM LEAGUE SOCCER") { launchDls() })
        root.addView(actionButton("OPEN EXCLAVE, THEN RETURN HERE") {
            openExclave()
            Toast.makeText(this, "Connect your profile in Exclave, then return and tap LAUNCH DLS.", Toast.LENGTH_LONG).show()
        })

        root.addView(TextView(this).apply {
            text = "\nConnection status is not read from Exclave. Connect/disconnect inside Exclave and check its status there. This app does not inject into DLS or alter game stats. Any future sliders would be local presets only."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        })
        setContentView(root)
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            setOnClickListener { action() }
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.rgb(242, 190, 55))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 8, 0, 8)
            layoutParams = params
        }

    private fun openExclave() {
        val intent = packageManager.getLaunchIntentForPackage(exclavePackage)
        if (intent != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "Exclave is not installed. Install it first, then try again.", Toast.LENGTH_LONG).show()
        }
    }

    private fun launchDls() {
        for (pkg in dlsPackages) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                startActivity(intent)
                return
            }
        }

        Toast.makeText(this, "DLS wasn't found. Install/open Dream League Soccer from your app list.", Toast.LENGTH_LONG).show()
    }
}
