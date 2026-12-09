package com.kemzy.dlsconfig

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); renderHome() }
    override fun onResume() { super.onResume(); FloatingKPanel.refreshHost(this) }

    private fun renderHome() {
        val root = LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_HORIZONTAL
            setPadding(28,32,28,24); setBackgroundColor(Color.rgb(18,19,24))
        }
        root.addView(TextView(this).apply { text="DLS KEMZY"; textSize=26f; setTextColor(Color.rgb(242,190,55)); gravity=Gravity.CENTER })
        root.addView(TextView(this).apply { text="EXCLAVE VPN COMPANION • FLOATING QUICK PANEL"; textSize=12f; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER; setPadding(0,8,0,12) })
        val vpnStatus = TextView(this).apply { textSize=13f; setTextColor(Color.rgb(242,190,55)); gravity=Gravity.CENTER; setPadding(0,0,0,16) }
        root.addView(vpnStatus)
        FloatingKPanel.bindStatus(vpnStatus)
        FloatingKPanel.refreshHost(this)
        root.addView(TextView(this).apply {
            text="Connect your profile inside Exclave. KEMZY can launch DLS and show a floating shortcut panel over the game. Android does not let this companion app read Exclave's live VPN state or run a second VPN tunnel."
            textSize=15f; setTextColor(Color.WHITE); gravity=Gravity.CENTER; setPadding(0,0,0,20)
        })
        root.addView(actionButton("OPEN EXCLAVE VPN") { openExclave() })
        root.addView(actionButton("ENABLE FLOATING K PANEL") { enableFloatingPanel() })
        root.addView(actionButton("LAUNCH DREAM LEAGUE SOCCER") { launchDls() })
        root.addView(actionButton("OPEN DLS + SHOW FLOATING PANEL") { enableFloatingPanel(); launchDls() })
        root.addView(TextView(this).apply {
            text="\nFloating panel includes Exclave/DLS shortcuts and 18 configurable values. Values are saved locally and passed to this app’s native configuration module; they do not modify DLS gameplay."
            textSize=12f; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER
        })
        setContentView(root)
    }

    private fun actionButton(label:String, action:()->Unit)=Button(this).apply {
        text=label; setOnClickListener{action()}; setTextColor(Color.BLACK); setBackgroundColor(Color.rgb(242,190,55))
        layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT).apply{setMargins(0,7,0,7)}
    }
    private fun openExclave() {
        val i=packageManager.getLaunchIntentForPackage(FloatingKPanel.EXCLAVE_PACKAGE)
        if(i!=null) startActivity(i) else Toast.makeText(this,"Exclave not found. Install it first.",Toast.LENGTH_LONG).show()
    }
    private fun launchDls() {
        for(pkg in FloatingKPanel.DLS_PACKAGES) {
            val i=packageManager.getLaunchIntentForPackage(pkg)
            if(i!=null){startActivity(i);return}
        }
        Toast.makeText(this,"DLS wasn't found. Install/open it from your app list.",Toast.LENGTH_LONG).show()
    }
    private fun enableFloatingPanel() {
        if(!Settings.canDrawOverlays(this)) {
            Toast.makeText(this,"Allow display over other apps, return here, then tap Enable again.",Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName"))); return
        }
        FloatingKPanel.show(this)
        Toast.makeText(this,"Floating K button enabled. Tap it to open the quick panel.",Toast.LENGTH_LONG).show()
    }
}

object FloatingKPanel {
    const val EXCLAVE_PACKAGE="com.github.dyhkwong.sagernet"
    val DLS_PACKAGES=listOf("com.firsttouchgames.dls","com.firsttouchgames.dls7","com.firsttouchgames.dls2025","com.firsttouchgames.dls2024","com.firsttouchgames.dls2023")
    private val names=listOf("Speed","Acceleration","Stamina","Strength","Tackling","Passing","Shooting","Ball Control","Dribbling","Finishing","Crossing","Goalkeeping","GK Reflexes","Positioning","Reactions","Sprint Speed","Balance","Jumping")
    private var homeStatus:TextView?=null
    fun bindStatus(view:TextView) { homeStatus=view }
    fun isVpnActive(activity:Activity):Boolean {
        val cm=activity.getSystemService(Activity.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network=cm.activeNetwork ?: return false
        val caps=cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    }
    private fun statusText(activity:Activity)=if(isVpnActive(activity)) "Android reports an active VPN connection" else "No active Android VPN connection detected"
    private var wm:WindowManager?=null
    private var bubble:View?=null
    private var panel:View?=null

    fun refreshHost(activity:Activity) { homeStatus?.text=statusText(activity) }
    fun show(activity:Activity) {
        if(!Settings.canDrawOverlays(activity)||bubble!=null)return
        wm=activity.getSystemService(Activity.WINDOW_SERVICE) as WindowManager
        val b=Button(activity).apply{text="K";textSize=20f;setTextColor(Color.BLACK);setBackgroundColor(Color.rgb(242,190,55));contentDescription="KEMZY floating quick menu"}
        val p=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.START;x=18;y=260}
        b.setOnTouchListener(object:View.OnTouchListener{
            var downX=0f;var downY=0f;var startX=0;var startY=0;var moved=false
            override fun onTouch(v:View,e:MotionEvent):Boolean {
                when(e.action){
                    MotionEvent.ACTION_DOWN->{downX=e.rawX;downY=e.rawY;startX=p.x;startY=p.y;moved=false;return true}
                    MotionEvent.ACTION_MOVE->{val dx=(e.rawX-downX).toInt();val dy=(e.rawY-downY).toInt();if(kotlin.math.abs(dx)>5||kotlin.math.abs(dy)>5)moved=true;p.x=startX+dx;p.y=startY+dy;try{wm?.updateViewLayout(b,p)}catch(_:Exception){};return true}
                    MotionEvent.ACTION_UP->{if(!moved)togglePanel(activity);return true}
                };return false
            }
        })
        bubble=b;try{wm?.addView(b,p)}catch(_:Exception){bubble=null}
    }
    private fun togglePanel(activity:Activity) {
        val manager=wm?:return
        if(panel!=null){try{manager.removeView(panel)}catch(_:Exception){};panel=null;return}
        val box=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setPadding(14,14,14,14);setBackgroundColor(Color.rgb(24,25,31))}
        box.addView(TextView(activity).apply{text="KEMZY QUICK PANEL";textSize=18f;setTextColor(Color.rgb(242,190,55))})
        box.addView(TextView(activity).apply{text=statusText(activity)+"\\nVPN tunnel is managed separately in Exclave.";textSize=12f;setTextColor(Color.LTGRAY);setPadding(0,6,0,8)})
        box.addView(TextView(activity).apply{text=if(NativeConfigBridge.available) "Native config module: loaded" else "Native config module: unavailable";textSize=12f;setTextColor(Color.rgb(242,190,55));setPadding(0,0,0,8)})
        box.addView(panelButton(activity,"OPEN EXCLAVE VPN"){openPackage(activity,EXCLAVE_PACKAGE,"Exclave not installed")})
        box.addView(panelButton(activity,"LAUNCH DLS"){launchDls(activity)})
        box.addView(panelButton(activity,"MINIMIZE TO K BUTTON"){togglePanel(activity)})
        val scroll=ScrollView(activity);val list=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL}
        val prefs=activity.getSharedPreferences("local_presets",Activity.MODE_PRIVATE)
        val initialValues=IntArray(names.size){index->prefs.getInt("preset_$index",50)}
        NativeConfigBridge.apply(initialValues)
        names.forEachIndexed{index,name->
            val label=TextView(activity).apply{text="$name • ${prefs.getInt("preset_$index",50)}";textSize=13f;setTextColor(Color.WHITE);setPadding(0,8,0,2)}
            list.addView(label)
            list.addView(SeekBar(activity).apply{
                max=90;progress=(prefs.getInt("preset_$index",50)-10).coerceIn(0,90)
                setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                    override fun onProgressChanged(seekBar:SeekBar?,progress:Int,fromUser:Boolean){if(fromUser){val value=progress+10;prefs.edit().putInt("preset_$index",value).apply();label.text="$name • $value";NativeConfigBridge.apply(IntArray(names.size){i->if(i==index)value else prefs.getInt("preset_$i",50)})}}
                    override fun onStartTrackingTouch(seekBar:SeekBar?){}
                    override fun onStopTrackingTouch(seekBar:SeekBar?){}
                })
            })
        }
        scroll.addView(list);box.addView(scroll,LinearLayout.LayoutParams(300,390))
        panel=box
        val pp=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.START;x=18;y=330}
        try{manager.addView(box,pp)}catch(_:Exception){panel=null}
    }
    private fun panelButton(activity:Activity,label:String,action:()->Unit)=Button(activity).apply{text=label;setTextColor(Color.BLACK);setBackgroundColor(Color.rgb(242,190,55));setOnClickListener{action()}}
    private fun openPackage(activity:Activity,pkg:String,missing:String){val i=activity.packageManager.getLaunchIntentForPackage(pkg);if(i!=null)activity.startActivity(i)else Toast.makeText(activity,missing,Toast.LENGTH_LONG).show()}
    private fun launchDls(activity:Activity){for(pkg in DLS_PACKAGES){val i=activity.packageManager.getLaunchIntentForPackage(pkg);if(i!=null){activity.startActivity(i);return}};Toast.makeText(activity,"DLS not found; open it from your app list.",Toast.LENGTH_LONG).show()}
}


/**
 * JNI bridge for configuration owned by this app.
 * This does not attach to, inspect, or modify another app's process.
 */
object NativeConfigBridge {
    var available: Boolean = false
        private set

    init {
        try {
            System.loadLibrary("kemzy_config")
            available = true
        } catch (_: UnsatisfiedLinkError) {
            available = false
        }
    }

    external fun nativeApplyConfig(values: IntArray): Boolean

    fun apply(values: IntArray): Boolean {
        if (!available || values.size != 18) return false
        return try { nativeApplyConfig(values) } catch (_: UnsatisfiedLinkError) { false }
    }
}
