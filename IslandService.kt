package id.mazzkuzz.mazzisland

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*

class IslandService : Service() {
    private var window: WindowManager? = null
    private var pill: View? = null
    override fun onBind(intent: Intent?) = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if(!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        if(pill!=null) return START_STICKY
        window=getSystemService(WINDOW_SERVICE) as WindowManager
        val text=TextView(this).apply { text="  ◉  MAZZ ISLAND  •  Pengingat  "; setTextColor(0xFFFFFFFF.toInt()); textSize=12f; gravity=Gravity.CENTER; setPadding(22,12,22,12); setBackgroundColor(0xFF090A0E.toInt()) }
        text.setOnClickListener { startActivity(Intent(this,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        pill=text
        val type=if(Build.VERSION.SDK_INT>=26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT)
        params.gravity=Gravity.TOP or Gravity.CENTER_HORIZONTAL; params.y=24
        window!!.addView(text,params)
        return START_STICKY
    }
    override fun onDestroy(){ try { if(pill!=null) window?.removeView(pill) } catch(_:Exception){}; pill=null; super.onDestroy() }
}
