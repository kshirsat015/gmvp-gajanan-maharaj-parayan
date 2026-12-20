package com.gmvp.parayan.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object GmvpNotificationChannels {
    const val CHANNEL_REMINDERS = "gmvp_parayan_reminders"
    const val CHANNEL_FLOATING = "gmvp_floating_handover"
    const val CHANNEL_GROUP_CHAT = "gmvp_group_chat"

    fun createAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminders = NotificationChannel(
            CHANNEL_REMINDERS,
            "Parayan Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Guruvar, Ekadashi-to-Ekadashi, daily 1-page, and custom reading schedules."
        }

        val floating = NotificationChannel(
            CHANNEL_FLOATING,
            "Floating Adhyay Handovers",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Pickup alerts when nobody accepts a released Adhyay in your group."
        }

        val chat = NotificationChannel(
            CHANNEL_GROUP_CHAT,
            "Group Messages",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Welcome messages and group chat updates."
        }

        nm.createNotificationChannels(listOf(reminders, floating, chat))
    }
}
