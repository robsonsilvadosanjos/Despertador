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

        val title = intent.getStringExtra("TITLE") ?: config.title
        val message = intent.getStringExtra("MESSAGE") ?: config.message

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            action = AlarmService.ACTION_START
            putExtra(AlarmService.EXTRA_TITLE, title)
            putExtra(AlarmService.EXTRA_MESSAGE, message)
        }
        ContextCompat.startForegroundService(context, serviceIntent)

        // Reagenda automaticamente para as 07:00 do dia seguinte
        if (!isTest && !isSnooze && config.enabled) {
            ReminderScheduler.scheduleDailyWakeAlarm(context)
        }
    }
}
