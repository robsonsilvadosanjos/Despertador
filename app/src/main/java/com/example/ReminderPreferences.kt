package com.example

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeStyle(val key: String, val label: String) {
    POR_DO_SOL("por_do_sol", "Pôr do Sol"),
    OCEANO("oceano", "Oceano"),
    FLORESTA("floresta", "Floresta");

    companion object {
        fun fromKey(key: String?): AppThemeStyle {
            return entries.firstOrNull { it.key == key } ?: POR_DO_SOL
        }
    }
}

data class WakeAlarmConfig(
    val enabled: Boolean,
    val title: String,
    val message: String,
    val vibrate: Boolean,
    val snoozeMinutes: Int,
    val themeStyle: AppThemeStyle = AppThemeStyle.POR_DO_SOL
)

object ReminderPreferences {
    private const val PREFS_NAME = "wake_alarm_prefs"
    private const val KEY_ENABLED = "alarm_enabled"
    private const val KEY_TITLE = "alarm_title"
    private const val KEY_MESSAGE = "alarm_message"
    private const val KEY_VIBRATE = "alarm_vibrate"
    private const val KEY_SNOOZE_MINUTES = "alarm_snooze_minutes"
    private const val KEY_THEME_STYLE = "app_theme_style"

    const val DEFAULT_TITLE = "Bom dia! Hora de acordar"
    const val DEFAULT_MESSAGE = "São 07:00 da manhã. Um ótimo dia começa agora!"

    private val _themeFlow = MutableStateFlow(AppThemeStyle.POR_DO_SOL)
    private var themeInitialized = false

    fun themeFlow(context: Context): StateFlow<AppThemeStyle> {
        if (!themeInitialized) {
            _themeFlow.value = getThemeStyle(context)
            themeInitialized = true
        }
        return _themeFlow.asStateFlow()
    }

    fun getThemeStyle(context: Context): AppThemeStyle {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppThemeStyle.fromKey(prefs.getString(KEY_THEME_STYLE, AppThemeStyle.POR_DO_SOL.key))
    }

    fun setThemeStyle(context: Context, style: AppThemeStyle) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_STYLE, style.key)
            .apply()
        themeInitialized = true
        _themeFlow.value = style
    }

    fun getConfig(context: Context): WakeAlarmConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return WakeAlarmConfig(
            enabled = prefs.getBoolean(KEY_ENABLED, true),
            title = prefs.getString(KEY_TITLE, DEFAULT_TITLE) ?: DEFAULT_TITLE,
            message = prefs.getString(KEY_MESSAGE, DEFAULT_MESSAGE) ?: DEFAULT_MESSAGE,
            vibrate = prefs.getBoolean(KEY_VIBRATE, true),
            snoozeMinutes = prefs.getInt(KEY_SNOOZE_MINUTES, 5),
            themeStyle = AppThemeStyle.fromKey(prefs.getString(KEY_THEME_STYLE, AppThemeStyle.POR_DO_SOL.key))
        )
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    fun setVibrate(context: Context, vibrate: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VIBRATE, vibrate)
            .apply()
    }

    fun setSnoozeMinutes(context: Context, minutes: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SNOOZE_MINUTES, minutes)
            .apply()
    }

    fun saveContent(context: Context, title: String, message: String) {
        val cleanTitle = title.trim().ifEmpty { DEFAULT_TITLE }
        val cleanMessage = message.trim().ifEmpty { DEFAULT_MESSAGE }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TITLE, cleanTitle)
            .putString(KEY_MESSAGE, cleanMessage)
            .apply()
    }
}
