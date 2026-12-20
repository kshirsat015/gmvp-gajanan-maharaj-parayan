package com.gmvp.parayan.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.gmvp.parayan.data.calendar.AstronomicalKalnirnayEngine
import com.gmvp.parayan.data.model.ReminderRule
import com.gmvp.parayan.data.model.ReminderType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val kalnirnay = AstronomicalKalnirnayEngine()

    fun scheduleRule(rule: ReminderRule) {
        val requestCode = rule.id.hashCode()
        if (!rule.enabled) {
            cancelRule(requestCode)
            return
        }

        val triggerMillis = computeNextTriggerMillis(rule)
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, "गजानन महाराज पारायण")
            putExtra(EXTRA_BODY, rule.label)
            putExtra(EXTRA_NOTIFICATION_ID, requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        }
    }

    fun cancelRule(requestCode: Int) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pi)
    }

    private fun computeNextTriggerMillis(rule: ReminderRule): Long {
        val now = LocalDateTime.now()
        val time = LocalTime.of(rule.hour.coerceIn(0, 23), rule.minute.coerceIn(0, 59))
        val today = LocalDate.now()

        val targetDate = when (rule.type) {
            ReminderType.DAILY -> {
                val candidate = LocalDateTime.of(today, time)
                if (candidate.isAfter(now)) today else today.plusDays(1)
            }
            ReminderType.GURUVAR -> {
                if (today.dayOfWeek.value == 4 && LocalDateTime.of(today, time).isAfter(now)) today
                else kalnirnay.nextGuruvarAfter(today)
            }
            ReminderType.EKADASHI_CYCLE -> {
                if (kalnirnay.getDayInfo(today).isEkadashi && LocalDateTime.of(today, time).isAfter(now)) today
                else kalnirnay.nextEkadashiAfter(today)
            }
            ReminderType.CUSTOM -> {
                val dow = rule.dayOfWeek
                if (dow == null) {
                    val candidate = LocalDateTime.of(today, time)
                    if (candidate.isAfter(now)) today else today.plusDays(1)
                } else {
                    var candidate = today
                    for (i in 0..7) {
                        val d = today.plusDays(i.toLong())
                        if (d.dayOfWeek.value == dow && LocalDateTime.of(d, time).isAfter(now)) {
                            candidate = d
                            break
                        }
                    }
                    candidate
                }
            }
        }
        return LocalDateTime.of(targetDate, time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
