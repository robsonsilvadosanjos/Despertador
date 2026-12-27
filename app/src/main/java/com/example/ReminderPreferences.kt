package com.example

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeStyle(val key: String, val label: String) {
    POR_DO_SOL("por_do_sol", "Pôr do Sol"),
    OCEANO("oceano", "Oceano"),
    FLORESTA("floresta", "Floresta"),
    INVERNO("inverno", "Inverno"),
    CRISTAL("cristal", "Cristal"),
    LAVA("lava", "Lava"),
    AURORA("aurora", "Aurora"),
    OURO("ouro", "Ouro"),
    LAVANDA("lavanda", "Lavanda"),
    CEU_NOTURNO("ceu_noturno", "Céu Noturno"),
    ESMERALDA("esmeralda", "Esmeralda"),
    SAKURA("sakura", "Sakura");

    companion object {
        private val byKey = entries.associateBy { it.key }

        fun fromKey(key: String?): AppThemeStyle {
            return byKey[key] ?: POR_DO_SOL
        }
    }
}

data class WakeAlarmConfig(
    val enabled: Boolean,
    val wakeHour: Int = 7,
    val wakeMinute: Int = 0,
    val title: String,
    val message: String,
    val vibrate: Boolean,
    val speakPhrase: Boolean = true,
    val snoozeMinutes: Int,
    val themeStyle: AppThemeStyle = AppThemeStyle.POR_DO_SOL,
    val githubRepo: String = "",
    val customAudioPath: String = "",
    val customAudioName: String = "",
    val sleepEnabled: Boolean = true,
    val sleepHour: Int = 22,
    val sleepMinute: Int = 0,
    val sleepMessage: String = ReminderPreferences.DEFAULT_SLEEP_MESSAGE,
    val sleepSubtitle: String = ReminderPreferences.DEFAULT_SLEEP_SUBTITLE
)

object ReminderPreferences {
    private const val PREFS_NAME = "wake_alarm_prefs"
    private const val KEY_ENABLED = "alarm_enabled"
    private const val KEY_WAKE_HOUR = "alarm_wake_hour"
    private const val KEY_WAKE_MINUTE = "alarm_wake_minute"
    private const val KEY_TITLE = "alarm_title"
    private const val KEY_MESSAGE = "alarm_message"
    private const val KEY_VIBRATE = "alarm_vibrate"
    private const val KEY_SPEAK_PHRASE = "alarm_speak_phrase"
    private const val KEY_SNOOZE_MINUTES = "alarm_snooze_minutes"
    private const val KEY_THEME_STYLE = "app_theme_style"
    private const val KEY_GITHUB_REPO = "updater_github_repo"
    private const val KEY_CUSTOM_AUDIO_PATH = "alarm_custom_audio_path"
    private const val KEY_CUSTOM_AUDIO_NAME = "alarm_custom_audio_name"
    private const val KEY_SLEEP_ENABLED = "sleep_alarm_enabled"
    private const val KEY_SLEEP_HOUR = "sleep_alarm_hour"
    private const val KEY_SLEEP_MINUTE = "sleep_alarm_minute"
    private const val KEY_SLEEP_MESSAGE = "sleep_alarm_message"
    private const val KEY_SLEEP_SUBTITLE = "sleep_alarm_subtitle"

    const val DEFAULT_WAKE_HOUR = 7
    const val DEFAULT_WAKE_MINUTE = 0
    const val DEFAULT_SLEEP_HOUR = 22
    const val DEFAULT_SLEEP_MINUTE = 0
    const val DEFAULT_SLEEP_MESSAGE = "Boa noite! Hora de dormir!"
    const val DEFAULT_SLEEP_SUBTITLE = "Descanse bem para acordar renovado!"
    const val DEFAULT_TITLE = "Bom dia! Hora de acordar!"
    const val DEFAULT_MESSAGE = "Hora de despertar! Um ótimo dia começa agora!"

    private val _themeFlow = MutableStateFlow(AppThemeStyle.POR_DO_SOL)
    @Volatile
    private var themeInitialized = false

    fun themeFlow(context: Context): StateFlow<AppThemeStyle> {
        if (!themeInitialized) {
            synchronized(this) {
                if (!themeInitialized) {
                    _themeFlow.value = getThemeStyle(context)
                    themeInitialized = true
                }
            }
        }
        return _themeFlow.asStateFlow()
    }

    fun getThemeStyle(context: Context): AppThemeStyle {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppThemeStyle.fromKey(prefs.getString(KEY_THEME_STYLE, AppThemeStyle.POR_DO_SOL.key))
    }

    fun setThemeStyle(context: Context, style: AppThemeStyle) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_THEME_STYLE, style.key)
        }
        themeInitialized = true
        _themeFlow.value = style
    }

    fun getConfig(context: Context): WakeAlarmConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hour = prefs.getInt(KEY_WAKE_HOUR, DEFAULT_WAKE_HOUR).coerceIn(0, 23)
        val minute = prefs.getInt(KEY_WAKE_MINUTE, DEFAULT_WAKE_MINUTE).coerceIn(0, 59)
        return WakeAlarmConfig(
            enabled = prefs.getBoolean(KEY_ENABLED, true),
            wakeHour = hour,
            wakeMinute = minute,
            title = prefs.getString(KEY_TITLE, DEFAULT_TITLE) ?: DEFAULT_TITLE,
            message = prefs.getString(KEY_MESSAGE, DEFAULT_MESSAGE) ?: DEFAULT_MESSAGE,
            vibrate = prefs.getBoolean(KEY_VIBRATE, true),
            speakPhrase = prefs.getBoolean(KEY_SPEAK_PHRASE, true),
            snoozeMinutes = prefs.getInt(KEY_SNOOZE_MINUTES, 5),
            themeStyle = AppThemeStyle.fromKey(prefs.getString(KEY_THEME_STYLE, AppThemeStyle.POR_DO_SOL.key)),
            githubRepo = prefs.getString(KEY_GITHUB_REPO, "")?.trim().orEmpty(),
            customAudioPath = prefs.getString(KEY_CUSTOM_AUDIO_PATH, "")?.trim().orEmpty(),
            customAudioName = prefs.getString(KEY_CUSTOM_AUDIO_NAME, "")?.trim().orEmpty(),
            sleepEnabled = prefs.getBoolean(KEY_SLEEP_ENABLED, true),
            sleepHour = prefs.getInt(KEY_SLEEP_HOUR, DEFAULT_SLEEP_HOUR).coerceIn(0, 23),
            sleepMinute = prefs.getInt(KEY_SLEEP_MINUTE, DEFAULT_SLEEP_MINUTE).coerceIn(0, 59),
            sleepMessage = (prefs.getString(KEY_SLEEP_MESSAGE, DEFAULT_SLEEP_MESSAGE) ?: DEFAULT_SLEEP_MESSAGE)
                .let { if (it == "É hora de dormir.") DEFAULT_SLEEP_MESSAGE else it },
            sleepSubtitle = prefs.getString(KEY_SLEEP_SUBTITLE, DEFAULT_SLEEP_SUBTITLE) ?: DEFAULT_SLEEP_SUBTITLE
        )
    }

    fun setGithubRepo(context: Context, repo: String) {
        val normalized = normalizeGithubRepo(repo)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_GITHUB_REPO, normalized)
        }
    }

    fun normalizeGithubRepo(input: String): String {
        val trimmed = input.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .trim('/')
        val parts = trimmed.split('/').filter { it.isNotBlank() }
        return if (parts.size >= 2) {
            val repoName = parts[1].removeSuffix(".git")
            "${parts[0]}/$repoName"
        } else {
            trimmed
        }
    }

    fun setWakeTime(context: Context, hour: Int, minute: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putInt(KEY_WAKE_HOUR, hour.coerceIn(0, 23))
            putInt(KEY_WAKE_MINUTE, minute.coerceIn(0, 59))
        }
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_ENABLED, enabled)
        }
    }

    fun setVibrate(context: Context, vibrate: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_VIBRATE, vibrate)
        }
    }

    fun setSpeakPhrase(context: Context, speakPhrase: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_SPEAK_PHRASE, speakPhrase)
        }
    }

    fun setSnoozeMinutes(context: Context, minutes: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putInt(KEY_SNOOZE_MINUTES, minutes)
        }
    }

    fun saveContent(context: Context, title: String, message: String) {
        val cleanTitle = title.trim().ifEmpty { DEFAULT_TITLE }
        val cleanMessage = message.trim().ifEmpty { DEFAULT_MESSAGE }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_TITLE, cleanTitle)
            putString(KEY_MESSAGE, cleanMessage)
        }
    }

    fun setCustomAudio(context: Context, path: String, displayName: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_CUSTOM_AUDIO_PATH, path.trim())
            putString(KEY_CUSTOM_AUDIO_NAME, displayName.trim())
        }
    }

    fun clearCustomAudio(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            remove(KEY_CUSTOM_AUDIO_PATH)
            remove(KEY_CUSTOM_AUDIO_NAME)
        }
    }

    fun setSleepEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_SLEEP_ENABLED, enabled)
        }
    }

    fun setSleepTime(context: Context, hour: Int, minute: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putInt(KEY_SLEEP_HOUR, hour.coerceIn(0, 23))
            putInt(KEY_SLEEP_MINUTE, minute.coerceIn(0, 59))
        }
    }

    fun saveSleepContent(context: Context, message: String, subtitle: String) {
        val cleanMessage = message.trim().ifEmpty { DEFAULT_SLEEP_MESSAGE }
        val cleanSubtitle = subtitle.trim().ifEmpty { DEFAULT_SLEEP_SUBTITLE }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_SLEEP_MESSAGE, cleanMessage)
            putString(KEY_SLEEP_SUBTITLE, cleanSubtitle)
        }
    }
}
