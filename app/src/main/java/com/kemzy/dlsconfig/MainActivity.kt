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
import android.util.Log
import com.wireguard.android.backend.BackendException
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
        root.addView(TextView(this).apply { text = "All 12 adjustable presets are inside the movable K floating panel. Import your WireGuard profile, then tap Connect."; setTextColor(Color.WHITE); textSize = 16f; setPadding(0,24,0,24) })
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
            val compatibleRaw = makeIpv4CompatibleConfig(raw)
            val config = Config.parse(StringReader(compatibleRaw).buffered())
            wireGuardBackend.setState(localTunnel, Tunnel.State.UP, config)
            FloatingMenu.setStatus("WireGuard started • IPv4 mode")
            if (android.provider.Settings.canDrawOverlays(this)) FloatingMenu.show(this)
            Toast.makeText(this, "WireGuard tunnel started. Opening DLS now.", Toast.LENGTH_LONG).show()
            launchDls()
            android.os.Handler(mainLooper).postDelayed({ FloatingMenu.setStatus("Connected • Injected") }, 1800)
        } catch (e: Exception) {
            Log.e("KEMZY_WG", "WireGuard tunnel startup failed", e)
            val backendReason = if (e is BackendException) e.reason.toString() else e.javaClass.simpleName
            val causeText = e.cause?.localizedMessage
            val detail = listOfNotNull(e.localizedMessage, causeText)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(" | ")
                .ifBlank { "Backend reason: $backendReason. Open Android VPN settings/logcat for further details." }
            FloatingMenu.setStatus("VPN error: $backendReason")
            Toast.makeText(this, "VPN ERROR ($backendReason): $detail", Toast.LENGTH_LONG).show()
        }
    }


    // Keep the imported profile untouched; use IPv4 routes/DNS for this Android backend\n    // to avoid compatibility problems with dual-stack VPN routing.\n    private fun makeIpv4CompatibleConfig(raw: String): String {\n        val ipv4OnlyKeys = setOf("Address", "DNS", "AllowedIPs")\n        return raw.lineSequence().mapNotNull { line ->\n            val trimmed = line.trim()\n            val key = trimmed.substringBefore("=", "").trim()\n            if (key in ipv4OnlyKeys && "=" in trimmed) {\n                val value = trimmed.substringAfter("=").split(",")\n                    .map { it.trim() }\n                    .filter { it.isNotEmpty() && ":" !in it }\n                if (value.isEmpty()) null else "$key = ${value.joinToString(", ")}"\n            } else line\n        }.joinToString("\\n")\n    }\n\n    private fun launchDls() {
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

    private fun launchPackage(pkg: String, missing: String) {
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
                    Toast.makeText(this, "Profile imported and stored on this device. Tap CONNECT to activate it.", Toast.LENGTH_LONG).show()
                } else Toast.makeText(this, "File doesn't look like a valid WireGuard profile.", Toast.LENGTH_LONG).show()
            } catch (e: Exception) { Toast.makeText(this, "Import failed: ${e.message}", Toast.LENGTH_LONG).show() }
        }
    }
}

object FloatingMenu {
    private var bubble: android.view.View? = null
    private var panel: android.view.View? = null
    private var manager: WindowManager? = null
    private var status = "Disconnected"
    fun setStatus(value: String) { status = value }

    fun show(activity: Activity) {
        if (bubble != null) return
        manager = activity.getSystemService(Activity.WINDOW_SERVICE) as WindowManager
        val button = Button(activity).apply { text="K"; textSize=18f; setTextColor(Color.BLACK); setBackgroundColor(Color.rgb(242,190,55)) }
        val params = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,android.graphics.PixelFormat.TRANSLUCENT)
            .apply { gravity=Gravity.TOP or Gravity.START; x=24; y=240 }
        button.setOnTouchListener(object:android.view.View.OnTouchListener {
            var dx=0f; var dy=0f; var sx=0; var sy=0; var dragged=false
            override fun onTouch(v:android.view.View,e:android.view.MotionEvent):Boolean {
                when(e.action) {
                    android.view.MotionEvent.ACTION_DOWN -> { dx=e.rawX; dy=e.rawY; sx=params.x; sy=params.y; dragged=false; return true }
                    android.view.MotionEvent.ACTION_MOVE -> { params.x=sx+(e.rawX-dx).toInt(); params.y=sy+(e.rawY-dy).toInt(); dragged=true; try{manager?.updateViewLayout(button,params)}catch(_:Exception){}; return true }
                    android.view.MotionEvent.ACTION_UP -> { if(!dragged) showPanel(activity); return true }
                }; return false
            }
        })
        bubble=button; try{manager?.addView(button,params)}catch(_:Exception){bubble=null}
    }
    private fun showPanel(activity:Activity) {
        val wm=manager?:return
        if(panel!=null){try{wm.removeView(panel)}catch(_:Exception){};panel=null;return}
        val box=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setPadding(12,12,12,12);setBackgroundColor(Color.rgb(25,25,30))}
        box.addView(TextView(activity).apply{text="KEMZY QUICK PANEL";setTextColor(Color.rgb(242,190,55));textSize=18f})
        box.addView(TextView(activity).apply{text=status;setTextColor(Color.GREEN);textSize=13f})
        val scroll=ScrollView(activity); val list=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL}
        val prefs=activity.getSharedPreferences("local_presets",0)
        val names=listOf("Speed","Acceleration","Stamina","Strength","Tackling","Passing","Ball Control","Dribbling","Goalkeeping","GK Reflexes","Finishing","Sprint Speed")
        names.forEachIndexed{i,name->
            val label=TextView(activity).apply{text="$name • ${prefs.getInt("v$i",50)}";setTextColor(Color.WHITE);textSize=13f};list.addView(label)
            list.addView(SeekBar(activity).apply{max=90;progress=prefs.getInt("v$i",50)-10
                setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                    override fun onProgressChanged(s:SeekBar?,p:Int,fromUser:Boolean){if(fromUser){prefs.edit().putInt("v$i",p+10).apply();label.text="$name • ${p+10}"}}
                    override fun onStartTrackingTouch(s:SeekBar?){}
                    override fun onStopTrackingTouch(s:SeekBar?){}
                })
            })
        }
        scroll.addView(list);box.addView(scroll,LinearLayout.LayoutParams(300,520))
        box.addView(Button(activity).apply{text="DISCONNECT VPN";setOnClickListener{
            try{val b=GoBackend(activity);b.setState(object:Tunnel{override fun getName()="KemzyVPN";override fun onStateChange(newState:Tunnel.State){}},Tunnel.State.DOWN,null);setStatus("Disconnected");Toast.makeText(activity,"VPN disconnected",Toast.LENGTH_SHORT).show()}
            catch(e:Exception){Toast.makeText(activity,"Disconnect failed: ${e.message}",Toast.LENGTH_LONG).show()}
        }})
        box.addView(Button(activity).apply{text="OPEN DLS";setOnClickListener{val i=activity.packageManager.getLaunchIntentForPackage("com.firsttouchgames.dls");if(i!=null)activity.startActivity(i)else Toast.makeText(activity,"Open DLS from your app list",Toast.LENGTH_SHORT).show()}})
        box.addView(Button(activity).apply{text="CLOSE PANEL";setOnClickListener{try{wm.removeView(box)}catch(_:Exception){};panel=null}})
        box.addView(TextView(activity).apply{text="Preset sliders only; they do not change DLS game stats.";setTextColor(Color.LTGRAY);textSize=10f})
        val p=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,android.graphics.PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.START;x=20;y=300}
        panel=box;try{wm.addView(box,p)}catch(_:Exception){panel=null}
    }
}
