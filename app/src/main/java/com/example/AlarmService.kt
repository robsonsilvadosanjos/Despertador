package com.example

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

class AlarmService : Service() {

    private val speechHandler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var customAudioPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var speechHelper: SpeechHelper? = null
    private var isDucking = false
    private var currentSpeechText: String? = null
    private var currentCustomAudioPath: String? = null
    private var currentAlarmKind: String = ReminderScheduler.KIND_WAKE
    private var isAlarmActive = false

    private val repeatSpeechRunnable = Runnable {
        if (isAlarmActive) {
            val audioPath = currentCustomAudioPath
            if (!audioPath.isNullOrBlank()) {
                val file = CustomAudioManager.getValidAudioFile(audioPath)
                if (file != null) {
                    playCustomAudioOnce(file)
                    return@Runnable
                }
            }
            val text = currentSpeechText
            if (!text.isNullOrBlank()) {
                speechHelper?.speak(text)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_DISMISS -> {
                stopAlarmAndFinish()
                return START_NOT_STICKY
            }
            ACTION_SNOOZE -> {
                val snoozeMinutes = ReminderPreferences.getConfig(this).snoozeMinutes
                val kind = intent.getStringExtra(EXTRA_ALARM_KIND) ?: currentAlarmKind
                ReminderScheduler.scheduleSnooze(this, snoozeMinutes, kind)
                stopAlarmAndFinish()
                return START_NOT_STICKY
            }
            else -> {
                val config = ReminderPreferences.getConfig(this)
                val alarmKind = intent?.getStringExtra(EXTRA_ALARM_KIND) ?: ReminderScheduler.KIND_WAKE
                val isSleep = alarmKind == ReminderScheduler.KIND_SLEEP
                val title = intent?.getStringExtra(EXTRA_TITLE) ?: if (isSleep) config.sleepMessage else config.title
                val message = intent?.getStringExtra(EXTRA_MESSAGE) ?: if (isSleep) config.sleepSubtitle else config.message

                currentAlarmKind = alarmKind
                createNotificationChannel()
                val notification = buildAlarmNotification(title, message, config.snoozeMinutes, alarmKind)

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ServiceCompat.startForeground(
                            this,
                            NOTIFICATION_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                        )
                    } else {
                        startForeground(NOTIFICATION_ID, notification)
                    }
                } catch (_: Exception) {
                    // Fallback: continue trying to ring and surface AlarmActivity
                }

                isAlarmActive = true
                startAlarmSound()
                if (config.vibrate) {
                    startVibration()
                }
                if (config.speakPhrase) {
                    val customFile = if (!isSleep) {
                        CustomAudioManager.getValidAudioFile(config.customAudioPath)
                    } else {
                        null
                    }
                    if (customFile != null) {
                        startCustomAudioLoop(customFile.absolutePath)
                    } else {
                        val phrase = buildSpeechPhrase(title, message)
                        startSpeechLoop(phrase)
                    }
                }
                launchAlarmScreen(title, message, alarmKind)
                return START_NOT_STICKY
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Despertador Diário",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alarme diário programado para despertar"
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildAlarmNotification(
        title: String,
        message: String,
        snoozeMinutes: Int,
        alarmKind: String
    ): android.app.Notification {
        val fullScreenIntent = Intent(this, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_ALARM_KIND, alarmKind)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            1001,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_DISMISS
        }
        val dismissPendingIntent = PendingIntent.getService(
            this,
            1002,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_ALARM_KIND, alarmKind)
        }
        val snoozePendingIntent = PendingIntent.getService(
            this,
            1003,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(0, "Desligar", dismissPendingIntent)
            .addAction(0, "Soneca $snoozeMinutes min", snoozePendingIntent)
            .build()
    }

    private fun launchAlarmScreen(title: String, message: String, alarmKind: String) {
        try {
            val activityIntent = Intent(this, AlarmActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_MESSAGE, message)
                putExtra(EXTRA_ALARM_KIND, alarmKind)
            }
            startActivity(activityIntent)
        } catch (_: Exception) {
            // FullScreenIntent notification still surfaces AlarmActivity on lock screen
        }
    }

    private fun startAlarmSound() {
        stopAlarmSound()
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return

        try {
            val player = MediaPlayer()
            mediaPlayer = player
            player.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmService, alarmUri)
                isLooping = true
                setOnPreparedListener { mp ->
                    if (mediaPlayer === mp) {
                        val vol = if (isDucking) DUCKED_VOLUME else FULL_VOLUME
                        try {
                            mp.setVolume(vol, vol)
                        } catch (_: Exception) {
                        }
                        mp.start()
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    if (mediaPlayer === mp) {
                        stopAlarmSound()
                    }
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            stopAlarmSound()
        }
    }

    private fun stopAlarmSound() {
        val player = mediaPlayer
        mediaPlayer = null
        try {
            player?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
            try {
                player?.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun startVibration() {
        stopVibration()
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vib.hasVibrator()) return
        vibrator = vib

        val pattern = longArrayOf(0L, 600L, 400L)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(pattern, 0)
            }
        } catch (_: Exception) {
            vibrator = null
        }
    }

    private fun stopVibration() {
        try {
            vibrator?.cancel()
        } catch (_: Exception) {
        } finally {
            vibrator = null
        }
    }

    private fun buildSpeechPhrase(title: String, message: String): String {
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        return when {
            cleanTitle.isEmpty() -> cleanMessage
            cleanMessage.isEmpty() || cleanMessage.equals(cleanTitle, ignoreCase = true) -> cleanTitle
            else -> "$cleanTitle. $cleanMessage"
        }
    }

    private fun startSpeechLoop(phrase: String) {
        stopSpeech()
        if (phrase.isBlank()) return
        currentSpeechText = phrase
        speechHelper = SpeechHelper(
            context = this,
            forAlarm = true,
            onStart = { setAlarmDucking(true) },
            onDone = {
                setAlarmDucking(false)
                if (isAlarmActive) {
                    speechHandler.removeCallbacks(repeatSpeechRunnable)
                    speechHandler.postDelayed(repeatSpeechRunnable, SPEECH_REPEAT_DELAY_MS)
                }
            },
            onError = { setAlarmDucking(false) }
        )
        speechHandler.postDelayed({
            if (isAlarmActive) {
                speechHelper?.speak(phrase)
            }
        }, 600L)
    }

    private fun startCustomAudioLoop(path: String) {
        stopSpeech()
        currentCustomAudioPath = path
        speechHandler.postDelayed({
            if (isAlarmActive) {
                val file = CustomAudioManager.getValidAudioFile(path)
                if (file != null) {
                    playCustomAudioOnce(file)
                }
            }
        }, 500L)
    }

    private fun playCustomAudioOnce(file: java.io.File) {
        stopCustomAudioPlayer()
        try {
            val player = MediaPlayer()
            customAudioPlayer = player
            player.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    if (customAudioPlayer === mp && isAlarmActive) {
                        setAlarmDucking(true)
                        mp.start()
                    }
                }
                setOnCompletionListener { mp ->
                    if (customAudioPlayer === mp) {
                        stopCustomAudioPlayer()
                        setAlarmDucking(false)
                        if (isAlarmActive) {
                            speechHandler.removeCallbacks(repeatSpeechRunnable)
                            speechHandler.postDelayed(repeatSpeechRunnable, CUSTOM_AUDIO_REPEAT_DELAY_MS)
                        }
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    if (customAudioPlayer === mp) {
                        stopCustomAudioPlayer()
                        setAlarmDucking(false)
                    }
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            stopCustomAudioPlayer()
            setAlarmDucking(false)
        }
    }

    private fun stopCustomAudioPlayer() {
        val player = customAudioPlayer
        customAudioPlayer = null
        try {
            player?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
            try {
                player?.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun setAlarmDucking(duck: Boolean) {
        isDucking = duck
        val vol = if (duck) DUCKED_VOLUME else FULL_VOLUME
        try {
            mediaPlayer?.setVolume(vol, vol)
        } catch (_: Exception) {
        }
    }

    private fun stopSpeech() {
        speechHandler.removeCallbacksAndMessages(null)
        currentSpeechText = null
        currentCustomAudioPath = null
        stopCustomAudioPlayer()
        setAlarmDucking(false)
        speechHelper?.shutdown()
        speechHelper = null
    }

    private fun stopAlarmAndFinish() {
        isAlarmActive = false
        stopSpeech()
        stopAlarmSound()
        stopVibration()
        sendBroadcast(Intent(ACTION_ALARM_STOPPED).setPackage(packageName))
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        isAlarmActive = false
        stopSpeech()
        stopAlarmSound()
        stopVibration()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.example.action.ALARM_START"
        const val ACTION_DISMISS = "com.example.action.ALARM_DISMISS"
        const val ACTION_SNOOZE = "com.example.action.ALARM_SNOOZE"
        const val ACTION_ALARM_STOPPED = "com.example.action.ALARM_STOPPED"
        const val EXTRA_TITLE = "EXTRA_TITLE"
        const val EXTRA_MESSAGE = "EXTRA_MESSAGE"
        const val EXTRA_ALARM_KIND = "EXTRA_ALARM_KIND"
        private const val CHANNEL_ID = "wake_alarm_channel_v1"
        private const val NOTIFICATION_ID = 7001
        private const val DUCKED_VOLUME = 0.22f
        private const val FULL_VOLUME = 1.0f
        private const val SPEECH_REPEAT_DELAY_MS = 4500L
        private const val CUSTOM_AUDIO_REPEAT_DELAY_MS = 3500L
    }
}
