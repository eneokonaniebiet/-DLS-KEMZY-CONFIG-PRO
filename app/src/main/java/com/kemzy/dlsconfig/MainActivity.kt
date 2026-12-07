package com.kemzy.dlsconfig
import android.app.Activity
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*
class MainActivity : Activity() {
 private lateinit var prefs: SharedPreferences
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  prefs=getSharedPreferences("local_presets",MODE_PRIVATE)
  val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(18,18,18,18); setBackgroundColor(Color.rgb(18,19,24)) }
  root.addView(TextView(this).apply { text="DLS KEMZY CONFIG PRO"; textSize=23f; setTextColor(Color.rgb(242,190,55)) })
  root.addView(TextView(this).apply { text="LOCAL PRESET CONTROLS • COMPANION ONLY"; setTextColor(Color.LTGRAY); textSize=12f })
  val scroll=ScrollView(this); val list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
  val names=listOf("Speed","Acceleration","Stamina","Strength","Tackling","Passing","Ball Control","Dribbling","Goalkeeping","GK Reflexes","Finishing","Sprint Speed")
  names.forEachIndexed { index,name ->
   list.addView(TextView(this).apply { text="$name • ${prefs.getInt("v$index",50)}"; setTextColor(Color.WHITE); textSize=15f })
   list.addView(SeekBar(this).apply { max=90; progress=prefs.getInt("v$index",50)-10; setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
    override fun onProgressChanged(s:SeekBar?,p:Int,fromUser:Boolean) { if(fromUser)prefs.edit().putInt("v$index",p+10).apply() }
    override fun onStartTrackingTouch(s:SeekBar?) {}
    override fun onStopTrackingTouch(s:SeekBar?) {}
   }) })
  }
  scroll.addView(list); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  root.addView(Button(this).apply { text="OPEN WIREGUARD"; setOnClickListener { val i=packageManager.getLaunchIntentForPackage("com.wireguard.android"); if(i!=null)startActivity(i) else Toast.makeText(this@MainActivity,"Install WireGuard first",Toast.LENGTH_SHORT).show() } })
  root.addView(Button(this).apply { text="OPEN DLS"; setOnClickListener { Toast.makeText(this@MainActivity,"Open DLS from launcher. Sliders don't alter game stats.",Toast.LENGTH_LONG).show() } })
  root.addView(TextView(this).apply { text="Sliders save local values only. They do not inject into DLS or create a VPN tunnel."; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER; textSize=12f })
  setContentView(root)
 }
}