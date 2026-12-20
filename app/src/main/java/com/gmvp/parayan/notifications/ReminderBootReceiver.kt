package com.gmvp.parayan.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gmvp.parayan.data.prefs.AppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val prefs = AppPreferences(context)
                val scheduler = ReminderScheduler(context)
                prefs.remindersFlow.first().forEach { rule ->
                    scheduler.scheduleRule(rule)
                }
            }
            pendingResult.finish()
        }
    }
}
