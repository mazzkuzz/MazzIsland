package id.mazzkuzz.mazzisland

import android.app.*
import android.content.*
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("mazz", MODE_PRIVATE) }
    private val notes = mutableListOf<Note>()
    private lateinit var listBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createChannel()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 10)
        loadNotes()
        render()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel("mazz_alarm", "Mazz Island Alarm", NotificationManager.IMPORTANCE_HIGH)
            ch.description = "Pengingat dan alarm penting"
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun render() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 28, 22, 18); setBackgroundColor(0xFF10131B.toInt()) }
        val title = TextView(this).apply { text = "MAZZ ISLAND  ✦"; textSize = 25f; setTextColor(0xFFFFFFFF.toInt()) }
        root.addView(title)
        root.addView(TextView(this).apply { text = "Asisten pribadi • Titipan • Alarm • Tugas"; textSize=14f; setTextColor(0xFFB8C2D9.toInt()); setPadding(0,8,0,18) })
        val add = Button(this).apply { text = "+ Catatan / Pengingat baru"; setOnClickListener { addNoteDialog() } }
        root.addView(add)
        val island = Button(this).apply { text = "Aktifkan Dynamic Island (overlay)"; setOnClickListener {
            if (!Settings.canDrawOverlays(this@MainActivity)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else startService(Intent(this@MainActivity, IslandService::class.java))
        } }
        root.addView(island)
        root.addView(Button(this).apply { text = "Timer 5 menit"; setOnClickListener { scheduleQuickAlarm("Timer 5 menit", System.currentTimeMillis()+5*60*1000) } })
        root.addView(TextView(this).apply { text = "\nPENGINGAT AKTIF"; textSize=17f; setTextColor(0xFF72E6C1.toInt()) })
        listBox = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        root.addView(listBox)
        val scroll = ScrollView(this); scroll.addView(root); setContentView(scroll)
        listBox.removeAllViews()
        notes.sortedBy { it.whenMs }.forEach { n ->
            val card = TextView(this).apply {
                text = "● ${n.title}\n${n.detail}\n${if(n.whenMs>0) SimpleDateFormat("EEE, dd MMM • HH:mm", Locale("id")).format(Date(n.whenMs)) else "Tanpa alarm"}\nStatus: ${if(n.done) "SELESAI" else "BELUM SELESAI"}\n"
                textSize=16f; setTextColor(0xFFFFFFFF.toInt()); setPadding(14,18,14,18); setBackgroundColor(0xFF252B39.toInt())
                setOnClickListener { itemActions(n) }
            }
            val lp = LinearLayout.LayoutParams(-1, -2); lp.setMargins(0,8,0,8); listBox.addView(card, lp)
        }
    }

    private fun addNoteDialog() {
        val box = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(20,8,20,0) }
        val title = EditText(this).apply { hint = "Judul (contoh: Titipan Pak Budi)" }
        val detail = EditText(this).apply { hint = "Detail barang / tugas / janji"; minLines=2 }
        val alarm = CheckBox(this).apply { text = "Pasang alarm 1 jam dari sekarang"; isChecked=true }
        box.addView(title); box.addView(detail); box.addView(alarm)
        AlertDialog.Builder(this).setTitle("Catatan baru").setView(box).setPositiveButton("Simpan") { _,_ ->
            if(title.text.isBlank()) return@setPositiveButton
            val time = if(alarm.isChecked) System.currentTimeMillis()+60*60*1000 else 0L
            val n = Note(UUID.randomUUID().toString(), title.text.toString(), detail.text.toString(), time, false)
            notes.add(n); saveNotes()
            if(time>0) schedule(n)
            render()
        }.setNegativeButton("Batal", null).show()
    }

    private fun itemActions(n: Note) {
        val opts = arrayOf("Tandai selesai", "Ingatkan lagi 10 menit", "Hapus")
        AlertDialog.Builder(this).setTitle(n.title).setItems(opts) { _, which ->
            when(which) {
                0 -> { n.done=true; saveNotes(); render() }
                1 -> { scheduleQuickAlarm(n.title, System.currentTimeMillis()+10*60*1000); Toast.makeText(this,"Alarm 10 menit lagi",Toast.LENGTH_SHORT).show() }
                2 -> { notes.remove(n); saveNotes(); render() }
            }
        }.show()
    }

    private fun schedule(n: Note) = scheduleQuickAlarm(n.title, n.whenMs, n.detail, n.id)
    private fun scheduleQuickAlarm(title: String, time: Long, detail: String = "", id: String = UUID.randomUUID().toString()) {
        val intent = Intent(this, AlarmReceiver::class.java).putExtra("title", title).putExtra("detail",detail).putExtra("id",id)
        val pi = PendingIntent.getBroadcast(this, id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val am = getSystemService(AlarmManager::class.java)
        if(Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            Toast.makeText(this,"Izinkan alarm presisi, lalu buat ulang pengingat",Toast.LENGTH_LONG).show()
        } else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi)
    }

    private fun saveNotes() {
        val raw = notes.joinToString("\n") { listOf(it.id,it.title.replace("|"," "),it.detail.replace("|"," "),it.whenMs.toString(),it.done.toString()).joinToString("|") }
        prefs.edit().putString("notes",raw).apply()
    }
    private fun loadNotes() {
        prefs.getString("notes","")!!.lines().filter { it.isNotBlank() }.forEach {
            val p=it.split("|"); if(p.size>=5) try { notes.add(Note(p[0],p[1],p[2],p[3].toLong(),p[4].toBoolean())) } catch(_:Exception){}
        }
    }
    data class Note(val id:String,val title:String,val detail:String,val whenMs:Long,var done:Boolean)
}
