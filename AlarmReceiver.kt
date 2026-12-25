package id.mazzkuzz.mazzisland

import android.app.*
import android.content.*
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Pengingat Mazz"
        val detail = intent.getStringExtra("detail") ?: "Waktunya cek pengingat."
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val done = PendingIntent.getBroadcast(context, 1, Intent(context, ActionReceiver::class.java).putExtra("action","done"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val b = Notification.Builder(context).setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("⏰ $title").setContentText(detail.ifBlank { "Pengingat waktunya!" }).setStyle(Notification.BigTextStyle().bigText(detail)).setContentIntent(open).setAutoCancel(false).setOngoing(true).addAction(android.R.drawable.checkbox_on_background,"Buka aplikasi",open)
        if(Build.VERSION.SDK_INT>=26) b.setChannelId("mazz_alarm")
        context.getSystemService(NotificationManager::class.java).notify(intent.getStringExtra("id")?.hashCode() ?: 100, b.build())
    }
}
class ActionReceiver : BroadcastReceiver() { override fun onReceive(context: Context, intent: Intent) { context.getSystemService(NotificationManager::class.java).cancelAll() } }
