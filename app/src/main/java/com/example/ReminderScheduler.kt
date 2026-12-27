package com.example

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

data class NextAlarmSummary(
    val hour: Int,
    val minute: Int,
    val title: String,
    val triggerTimeMillis: Long,
    val remainingHours: Long,
    val remainingMinutes: Long,
    val isToday: Boolean
)

object ReminderScheduler {
    const val WAKE_HOUR = 7
    const val WAKE_MINUTE = 0
    const val KIND_WAKE = "WAKE"
    const val KIND_SLEEP = "SLEEP"
    private const val ALARM_REQUEST_CODE = 700
    private const val SNOOZE_REQUEST_CODE = 701
    private const val SLEEP_REQUEST_CODE = 703

    fun scheduleAlarms(context: Context) {
        val config = ReminderPreferences.getConfig(context)
        if (config.enabled) {
            scheduleDailyWakeAlarm(context)
        } else {
            cancelDailyWakeAlarm(context)
        }
        if (config.sleepEnabled) {
            scheduleDailySleepAlarm(context)
        } else {
            cancelDailySleepAlarm(context)
        }
    }

    fun scheduleDailyWakeAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val config = ReminderPreferences.getConfig(context)
        val triggerAtMillis = nextTriggerMillis(config.wakeHour, config.wakeMinute)

        val alarmPendingIntent = buildAlarmPendingIntent(
            context = context,
            requestCode = ALARM_REQUEST_CODE,
            title = config.title,
            message = config.message,
            isSnooze = false,
            isTest = false,
            alarmKind = KIND_WAKE
        )

        scheduleExactAlarmClock(context, alarmManager, triggerAtMillis, alarmPendingIntent)
    }

    fun scheduleDailySleepAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val config = ReminderPreferences.getConfig(context)
        val triggerAtMillis = nextTriggerMillis(config.sleepHour, config.sleepMinute)

        val sleepPendingIntent = buildAlarmPendingIntent(
            context = context,
            requestCode = SLEEP_REQUEST_CODE,
            title = config.sleepMessage,
            message = config.sleepSubtitle,
            isSnooze = false,
            isTest = false,
            alarmKind = KIND_SLEEP
        )

        scheduleExactAlarmClock(context, alarmManager, triggerAtMillis, sleepPendingIntent)
    }

    fun scheduleSnooze(
        context: Context,
        minutes: Int,
        alarmKind: String = KIND_WAKE
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val config = ReminderPreferences.getConfig(context)
        val triggerAtMillis = System.currentTimeMillis() + minutes * 60_000L
        val isSleep = alarmKind == KIND_SLEEP
        val snoozeTitle = if (isSleep) "Soneca • ${config.sleepMessage}" else "Soneca • ${config.title}"
        val snoozeMessage = if (isSleep) config.sleepSubtitle else config.message

        val snoozePendingIntent = buildAlarmPendingIntent(
            context = context,
            requestCode = SNOOZE_REQUEST_CODE,
            title = snoozeTitle,
            message = snoozeMessage,
            isSnooze = true,
            isTest = false,
            alarmKind = alarmKind
        )

        scheduleExactAlarmClock(context, alarmManager, triggerAtMillis, snoozePendingIntent)
    }

    fun cancelDailyWakeAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val config = ReminderPreferences.getConfig(context)
        val pendingIntent = buildAlarmPendingIntent(
            context = context,
            requestCode = ALARM_REQUEST_CODE,
            title = config.title,
            message = config.message,
            isSnooze = false,
            isTest = false,
            alarmKind = KIND_WAKE
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun cancelDailySleepAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val config = ReminderPreferences.getConfig(context)
        val pendingIntent = buildAlarmPendingIntent(
            context = context,
            requestCode = SLEEP_REQUEST_CODE,
            title = config.sleepMessage,
            message = config.sleepSubtitle,
            isSnooze = false,
            isTest = false,
            alarmKind = KIND_SLEEP
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun canScheduleExact(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun getNextAlarmSummary(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): NextAlarmSummary? {
        val config = ReminderPreferences.getConfig(context)
        if (!config.enabled) return null
        return buildSummary(config.wakeHour, config.wakeMinute, config.title, nowMillis)
    }

    fun getNextSleepSummary(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): NextAlarmSummary? {
        val config = ReminderPreferences.getConfig(context)
        if (!config.sleepEnabled) return null
        return buildSummary(config.sleepHour, config.sleepMinute, config.sleepMessage, nowMillis)
    }

    private fun buildSummary(
        hourOfDay: Int,
        minuteOfHour: Int,
        title: String,
        nowMillis: Long
    ): NextAlarmSummary {
        val triggerMillis = nextTriggerMillis(hourOfDay, minuteOfHour, nowMillis)
        val diffMinutes = ((triggerMillis - nowMillis).coerceAtLeast(0L) + 59_999L) / 60_000L
        val hours = diffMinutes / 60L
        val minutes = diffMinutes % 60L

        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val triggerCal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
        val isToday = nowCal.get(Calendar.YEAR) == triggerCal.get(Calendar.YEAR) &&
            nowCal.get(Calendar.DAY_OF_YEAR) == triggerCal.get(Calendar.DAY_OF_YEAR)

        return NextAlarmSummary(
            hour = hourOfDay,
            minute = minuteOfHour,
            title = title,
            triggerTimeMillis = triggerMillis,
            remainingHours = hours,
            remainingMinutes = minutes,
            isToday = isToday
        )
    }

    private fun scheduleExactAlarmClock(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        operation: PendingIntent
    ) {
        val showIntent = PendingIntent.getActivity(
            context,
            702,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            val clockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
            alarmManager.setAlarmClock(clockInfo, operation)
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                operation
            )
        }
    }

    private fun nextTriggerMillis(
        wakeHour: Int,
        wakeMinute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, wakeHour)
            set(Calendar.MINUTE, wakeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return calendar.timeInMillis
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        requestCode: Int,
        title: String,
        message: String,
        isSnooze: Boolean,
        isTest: Boolean,
        alarmKind: String
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("TITLE", title)
            putExtra("MESSAGE", message)
            putExtra("IS_SNOOZE", isSnooze)
            putExtra("IS_TEST", isTest)
            putExtra("ALARM_KIND", alarmKind)
        }

        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
