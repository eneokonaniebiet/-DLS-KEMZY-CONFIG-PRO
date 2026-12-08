package com.kemzy.dlsconfig

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
import android.net.VpnService
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.StringReader

class MainActivity : Activity() {
    private lateinit var prefs: SharedPreferences
    private val controls = listOf("Speed", "Acceleration", "Stamina", "Strength", "Tackling", "Passing", "Ball Control", "Dribbling", "Goalkeeping", "GK Reflexes", "Finishing", "Sprint Speed")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("local_presets", MODE_PRIVATE)
        renderMain()
    }

    private fun renderMain() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18,18,18,18); setBackgroundColor(Color.rgb(18,19,24)) }
        root.addView(TextView(this).apply { text = "DLS KEMZY CONFIG PRO"; textSize = 23f; setTextColor(Color.rgb(242,190,55)) })
        root.addView(TextView(this).apply { text = "PRESETS • FLOATING PANEL • VPN PROFILE"; setTextColor(Color.LTGRAY); textSize = 12f })
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        controls.forEachIndexed { index, name ->
            val label = TextView(this).apply { text = "$name • ${prefs.getInt("v$index",50)}"; setTextColor(Color.WHITE); textSize = 15f }
            list.addView(label)
            list.addView(SeekBar(this).apply {
                max = 90; progress = prefs.getInt("v$index",50)-10
                setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                        if (fromUser) { prefs.edit().putInt("v$index",p+10).apply(); label.text = "$name • ${p+10}" }
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            })
        }
        scroll.addView(list); root.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        root.addView(Button(this).apply { text = "IMPORT WIREGUARD CONFIG (.conf)"; setOnClickListener {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type = "*/*"; addCategory(Intent.CATEGORY_OPENABLE) }
            startActivityForResult(i, 77)
        }})
        root.addView(Button(this).apply { text = "CONNECT / DISCONNECT WIREGUARD VPN"; setOnClickListener { toggleVpn() } })
        root.addView(Button(this).apply { text = "OPEN WIREGUARD APP"; setOnClickListener { launchPackage("com.wireguard.android", "Install WireGuard app first") } })
        root.addView(Button(this).apply { text = "ENABLE FLOATING MENU"; setOnClickListener {
            if (android.provider.Settings.canDrawOverlays(this@MainActivity)) {
                FloatingMenu.show(this@MainActivity)
                Toast.makeText(this@MainActivity,"Floating K button enabled; return to game to view the panel.",Toast.LENGTH_LONG).show()
            } else startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }})
        root.addView(Button(this).apply { text = "LAUNCH DLS"; setOnClickListener { launchDls() } })
        root.addView(TextView(this).apply { text = "Sliders save local presets only and do not change DLS game stats. Importing a WireGuard profile stores it locally; this build hands it off to WireGuard for activation."; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER; textSize = 12f })
        setContentView(root)
    }

    private val localTunnel = object : Tunnel {
        override fun getName() = "KemzyVPN"
        override fun onStateChange(newState: Tunnel.State) { }
    }
    private lateinit var wireGuardBackend: GoBackend

    private fun toggleVpn() {
        try {
            if (!::wireGuardBackend.isInitialized) wireGuardBackend = GoBackend(this)
            val running = wireGuardBackend.runningTunnelNames.contains(localTunnel.name)
            if (running) {
                wireGuardBackend.setState(localTunnel, Tunnel.State.DOWN, null)
                Toast.makeText(this, "WireGuard VPN disconnected", Toast.LENGTH_LONG).show()
                return
            }
            val raw = getSharedPreferences("vpn_profile", MODE_PRIVATE).getString("wireguard_conf", null)
            if (raw.isNullOrBlank()) {
                Toast.makeText(this, "Import your valid WireGuard .conf profile first", Toast.LENGTH_LONG).show()
                return
            }
            val consent = VpnService.prepare(this)
            if (consent != null) startActivityForResult(consent, 78) else connectVpn(raw)
        } catch (e: Exception) {
            Toast.makeText(this, "VPN setup failed: ${e.localizedMessage ?: e.javaClass.simpleName}", Toast.LENGTH_LONG).show()
        }
    }

    private fun connectVpn(raw: String? = getSharedPreferences("vpn_profile", MODE_PRIVATE).getString("wireguard_conf", null)) {
        try {
            if (raw.isNullOrBlank()) throw IllegalStateException("No WireGuard profile imported")
            if (!::wireGuardBackend.isInitialized) wireGuardBackend = GoBackend(this)
            val config = Config.parse(StringReader(raw).buffered())
            wireGuardBackend.setState(localTunnel, Tunnel.State.UP, config)
            Toast.makeText(this, "WireGuard tunnel started. Opening DLS now.", Toast.LENGTH_LONG).show()
            if (android.provider.Settings.canDrawOverlays(this)) FloatingMenu.show(this)
            launchDls()
        } catch (e: Exception) {
            Toast.makeText(this, "VPN ERROR (${e.javaClass.simpleName}): ${e.localizedMessage ?: "No details returned"}", Toast.LENGTH_LONG).show()
        }
    }


    private fun launchDls() {
        val candidates = listOf("com.firsttouchgames.dls", "com.firsttouchgames.dls7", "com.firsttouchgames.dls2025", "com.firsttouchgames.dls2024", "com.firsttouchgames.dls2023")
        for (pkg in candidates) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                return
            }
        }
        try {
            val launchers = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            packageManager.queryIntentActivities(launchers, 0).forEach { info ->
                val label = info.loadLabel(packageManager).toString().lowercase()
                if (label.contains("dream league") || label == "dls") {
                    val intent = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                    if (intent != null) {
                        startActivity(intent)
                        return
                    }
                }
            }
        } catch (_: Exception) {}
        Toast.makeText(this, "VPN attempt started, but Android could not identify DLS. Tap LAUNCH DLS and open the installed game.", Toast.LENGTH_LONG).show()
    }
\n    private fun launchPackage(pkg: String, missing: String) {
        val i = packageManager.getLaunchIntentForPackage(pkg)
        if (i != null) startActivity(i) else Toast.makeText(this, missing, Toast.LENGTH_LONG).show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 78) {
            if (resultCode == RESULT_OK) connectVpn() else Toast.makeText(this, "VPN permission not granted", Toast.LENGTH_LONG).show()
            return
        }
        if (requestCode == 77 && resultCode == RESULT_OK && data?.data != null) {
            try {
                val text = contentResolver.openInputStream(data.data!!)?.bufferedReader()?.use { it.readText() } ?: ""
                if (text.contains("[Interface]") && text.contains("[Peer]") && text.contains("PrivateKey") && text.contains("PublicKey")) {
                    getSharedPreferences("vpn_profile", MODE_PRIVATE).edit().putString("wireguard_conf", text).apply()
                    Toast.makeText(this, "Profile saved on device. Open WireGuard and import the file there to connect.", Toast.LENGTH_LONG).show()
                } else Toast.makeText(this, "File doesn't look like a valid WireGuard profile.", Toast.LENGTH_LONG).show()
            } catch (e: Exception) { Toast.makeText(this, "Import failed: ${e.message}", Toast.LENGTH_LONG).show() }
        }
    }
}

object FloatingMenu {
    private var bubble: android.view.View? = null
    private var panel: android.view.View? = null
    private var manager: WindowManager? = null

    fun show(activity: Activity) {
        if (bubble != null) return
        manager = activity.getSystemService(Activity.WINDOW_SERVICE) as WindowManager
        val button = Button(activity).apply {
            text = "K"; textSize = 18f; setTextColor(Color.BLACK); setBackgroundColor(Color.rgb(242,190,55))
            setOnClickListener { showPanel(activity) }
        }
        val params = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            android.graphics.PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.END; x = 20; y = 220 }
        bubble = button
        try { manager?.addView(button, params) } catch (_: Exception) { bubble = null }
    }

    private fun showPanel(activity: Activity) {
        val wm = manager ?: return
        if (panel != null) { try { wm.removeView(panel) } catch (_: Exception) {}; panel = null; return }
        val box = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; setPadding(12,12,12,12); setBackgroundColor(Color.rgb(25,25,30)) }
        box.addView(TextView(activity).apply { text = "KEMZY QUICK PANEL"; setTextColor(Color.rgb(242,190,55)); textSize = 18f })
        val prefs = activity.getSharedPreferences("local_presets",0)
        val names = listOf("Speed","Acceleration","Stamina","Strength","Tackling","Passing","Control","Dribbling","Goalkeeping","GK Reflexes","Finishing","Sprint Speed")
        names.forEachIndexed { i, name -> box.addView(TextView(activity).apply { text = "$name: ${prefs.getInt("v$i",50)}"; setTextColor(Color.WHITE); textSize = 12f }) }
        box.addView(Button(activity).apply { text = "OPEN CONFIG APP"; setOnClickListener { activity.startActivity(activity.packageManager.getLaunchIntentForPackage(activity.packageName)) } })
        box.addView(Button(activity).apply { text = "CLOSE PANEL"; setOnClickListener { try { wm.removeView(box) } catch (_: Exception) {}; panel = null } })
        val p = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            android.graphics.PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.END; x = 20; y = 280 }
        panel = box
        try { wm.addView(box,p) } catch (_: Exception) { panel = null }
    }
}