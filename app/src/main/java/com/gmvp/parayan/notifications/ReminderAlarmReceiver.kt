package com.gmvp.parayan.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.gmvp.parayan.R

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        GmvpNotificationChannels.createAll(context)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "GMVP Parayan"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "Time for your daily reading."
        val notificationId = intent.getIntExtra(ReminderScheduler.EXTRA_NOTIFICATION_ID, 1001)

        val notification = NotificationCompat.Builder(context, GmvpNotificationChannels.CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.app_lotus_lamp)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notificationId, notification)
    }
}
