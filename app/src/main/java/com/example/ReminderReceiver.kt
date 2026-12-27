package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val config = ReminderPreferences.getConfig(context)
        val isSnooze = intent.getBooleanExtra("IS_SNOOZE", false)
        val isTest = intent.getBooleanExtra("IS_TEST", false)
        val alarmKind = intent.getStringExtra("ALARM_KIND") ?: ReminderScheduler.KIND_WAKE

        val title = intent.getStringExtra("TITLE") ?: config.title
        val message = intent.getStringExtra("MESSAGE") ?: config.message

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            action = AlarmService.ACTION_START
            putExtra(AlarmService.EXTRA_TITLE, title)
            putExtra(AlarmService.EXTRA_MESSAGE, message)
            putExtra(AlarmService.EXTRA_ALARM_KIND, alarmKind)
        }
        try {
            ContextCompat.startForegroundService(context, serviceIntent)
        } catch (_: Exception) {
            // Even if foreground service start fails on restricted devices, still reschedule next alarm
        }

        // Reagenda automaticamente para o horário configurado do dia seguinte
        if (!isTest && !isSnooze) {
            if (alarmKind == ReminderScheduler.KIND_SLEEP && config.sleepEnabled) {
                ReminderScheduler.scheduleDailySleepAlarm(context)
            } else if (alarmKind == ReminderScheduler.KIND_WAKE && config.enabled) {
                ReminderScheduler.scheduleDailyWakeAlarm(context)
            }
        }
    }
}
