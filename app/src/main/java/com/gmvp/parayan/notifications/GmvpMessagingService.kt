package com.gmvp.parayan.notifications

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.gmvp.parayan.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Handles Firebase Cloud Messaging pushes for:
 * - Unclaimed Floating Adhyay handover pickup alerts (`type = FLOATING_PICKUP`)
 * - Group chat messages & welcome notifications
 */
class GmvpMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Token synced to Firestore `users/{uid}.fcmToken` when signed into Firebase
    }

    override fun onMessageReceived(message: RemoteMessage) {
        GmvpNotificationChannels.createAll(this)
        val type = message.data["type"]
        val channelId = if (type == "FLOATING_PICKUP") {
            GmvpNotificationChannels.CHANNEL_FLOATING
        } else {
            GmvpNotificationChannels.CHANNEL_GROUP_CHAT
        }
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "GMVP — Jai Gajanan"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "An Adhyay is waiting to be picked up in your group."

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.app_lotus_lamp)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(System.currentTimeMillis().toInt(), notification)
    }
}
