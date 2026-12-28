package com.example.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.AppThemeStyle
import com.example.AppUpdater
import com.example.AudioPreviewPlayer
import com.example.BuildConfig
import com.example.CustomAudioManager
import com.example.NextAlarmSummary
import com.example.R
import com.example.ReminderPreferences
import com.example.ReminderReceiver
import com.example.ReminderScheduler
import com.example.SpeechHelper
import com.example.UpdateCheckResult
import com.example.WakeAlarmConfig
import com.example.ui.theme.AuroraDarkPrimary
import com.example.ui.theme.AuroraDarkSecondary
import com.example.ui.theme.AuroraDarkTertiary
import com.example.ui.theme.CrystalDarkSecondary
import com.example.ui.theme.CrystalLightPrimary
import com.example.ui.theme.CrystalLightTertiary
import com.example.ui.theme.DuskSecondary
import com.example.ui.theme.EmeraldDarkPrimary
import com.example.ui.theme.EmeraldDarkSecondary
import com.example.ui.theme.EmeraldLightPrimary
import com.example.ui.theme.ForestDarkPrimary
import com.example.ui.theme.ForestLightPrimary
import com.example.ui.theme.GoldDarkPrimary
import com.example.ui.theme.GoldDarkSecondary
import com.example.ui.theme.GoldLightPrimary
import com.example.ui.theme.LavaDarkPrimary
import com.example.ui.theme.LavaDarkSecondary
import com.example.ui.theme.LavaLightPrimary
import com.example.ui.theme.LavenderDarkPrimary
import com.example.ui.theme.LavenderDarkSecondary
import com.example.ui.theme.LavenderLightPrimary
import com.example.ui.theme.LunarMoonHalo
import com.example.ui.theme.MidnightDarkPrimary
import com.example.ui.theme.MidnightLightPrimary
import com.example.ui.theme.SakuraDarkPrimary
import com.example.ui.theme.SakuraDarkSecondary
import com.example.ui.theme.SakuraLightPrimary
import com.example.ui.theme.AdaptiveFrostedDragHandle
import com.example.ui.theme.GlassCardShape
import com.example.ui.theme.GlassDialogShape
import com.example.ui.theme.GlassHeroShape
import com.example.ui.theme.GlassNestedShape
import com.example.ui.theme.GlassPillShape
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassPill
import com.example.ui.theme.adaptiveFrostedScrimColor
import com.example.ui.theme.adaptiveFrostedSheetContainerColor
import com.example.ui.theme.LunarAccentBorder
import com.example.ui.theme.LunarMoonCore
import com.example.ui.theme.LunarSkyMid
import com.example.ui.theme.LunarSkyTop
import com.example.ui.theme.LunarTextPrimary
import com.example.ui.theme.LunarTextSecondary
import com.example.ui.theme.OceanDarkPrimary
import com.example.ui.theme.OceanDarkSecondary
import com.example.ui.theme.OceanLightPrimary
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarCoreWhite
import com.example.ui.theme.SolarCrimsonDusk
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarWarmBloom
import com.example.ui.theme.SunrisePrimary
import com.example.ui.theme.WinterDarkPrimary
import com.example.ui.theme.WinterLightPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ReminderScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var config by remember { mutableStateOf(ReminderPreferences.getConfig(context)) }
    var hasNotificationPermission by remember { mutableStateOf(checkNotificationPermission(context)) }
    var hasExactAlarmPermission by remember { mutableStateOf(ReminderScheduler.canScheduleExact(context)) }
    var hasInstallPermission by remember { mutableStateOf(canInstallPackages(context)) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showEditSleepDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showSleepTimePickerDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showSchedulesSheet by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var showSoundsSheet by remember { mutableStateOf(false) }
    var isVisible by remember { mutableStateOf(false) }

    val formattedTime = remember(config.wakeHour, config.wakeMinute) {
        formatAlarmTime(config.wakeHour, config.wakeMinute)
    }
    val formattedSleepTime = remember(config.sleepHour, config.sleepMinute) {
        formatAlarmTime(config.sleepHour, config.sleepMinute)
    }
    var ringtoneTitle by remember(context) { mutableStateOf(resolveAlarmRingtoneTitle(context)) }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            ReminderScheduler.scheduleAlarms(context)
            val wakePrep = timePreposition(config.wakeHour)
            val msg = if (config.enabled) {
                "Permissão concedida! Alarme $wakePrep $formattedTime ativo."
            } else {
                "Permissão de notificações concedida!"
            }
            scope.launch {
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    LaunchedEffect(Unit) {
        isVisible = true
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = checkNotificationPermission(context)
                hasExactAlarmPermission = ReminderScheduler.canScheduleExact(context)
                hasInstallPermission = canInstallPackages(context)
                config = ReminderPreferences.getConfig(context)
                ringtoneTitle = resolveAlarmRingtoneTitle(context)
                nowMillis = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val nextAlarm = remember(config, nowMillis) {
        ReminderScheduler.getNextAlarmSummary(context, nowMillis)
    }
    val nextSleepAlarm = remember(config, nowMillis) {
        ReminderScheduler.getNextSleepSummary(context, nowMillis)
    }

    val previewSpeech = remember(context) {
        SpeechHelper(context = context, forAlarm = false)
    }
    val audioPreviewPlayer = remember { AudioPreviewPlayer() }
    DisposableEffect(previewSpeech, audioPreviewPlayer) {
        onDispose {
            previewSpeech.shutdown()
            audioPreviewPlayer.stop()
        }
    }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = CustomAudioManager.importAudioFromUri(context, uri)
                result.fold(
                    onSuccess = { imported ->
                        ReminderPreferences.setCustomAudio(
                            context = context,
                            path = imported.filePath,
                            displayName = imported.displayName
                        )
                        ReminderPreferences.setSpeakPhrase(context, true)
                        config = ReminderPreferences.getConfig(context)
                        showMessage("Áudio \"${imported.displayName}\" salvo no despertador!")
                    },
                    onFailure = { error ->
                        showMessage(error.message ?: "Não foi possível carregar o áudio.")
                    }
                )
            }
        }
    }

    fun speakPreview(title: String, message: String, useCustomIfSet: Boolean = true) {
        val customFile = if (useCustomIfSet) {
            CustomAudioManager.getValidAudioFile(config.customAudioPath)
        } else {
            null
        }
        if (customFile != null) {
            previewSpeech.stop()
            audioPreviewPlayer.play(
                audioFile = customFile,
                onError = {
                    showMessage("Erro ao reproduzir o arquivo de áudio.")
                }
            )
            return
        }
        audioPreviewPlayer.stop()
        val phrase = listOf(title.trim(), message.trim())
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .joinToString(". ")
        if (phrase.isNotEmpty()) {
            previewSpeech.speak(phrase)
        }
    }

    fun toggleAlarm(enabled: Boolean) {
        ReminderPreferences.setEnabled(context, enabled)
        if (enabled) {
            ReminderScheduler.scheduleDailyWakeAlarm(context)
        } else {
            ReminderScheduler.cancelDailyWakeAlarm(context)
        }
        config = ReminderPreferences.getConfig(context)
        nowMillis = System.currentTimeMillis()
        showMessage(
            if (enabled) "Despertador diário das $formattedTime ativado!" else "Despertador das $formattedTime desativado."
        )
    }

    fun toggleSleepAlarm(enabled: Boolean) {
        ReminderPreferences.setSleepEnabled(context, enabled)
        if (enabled) {
            ReminderScheduler.scheduleDailySleepAlarm(context)
        } else {
            ReminderScheduler.cancelDailySleepAlarm(context)
        }
        config = ReminderPreferences.getConfig(context)
        nowMillis = System.currentTimeMillis()
        val sleepTimeText = formatAlarmTime(config.sleepHour, config.sleepMinute)
        val sleepPrep = timePreposition(config.sleepHour)
        showMessage(
            if (enabled) "Lembrete para dormir $sleepPrep $sleepTimeText ativado!" else "Lembrete para dormir desativado."
        )
    }

    fun triggerTestAlarm() {
        val testIntent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("TITLE", config.title)
            putExtra("MESSAGE", config.message)
            putExtra("IS_TEST", true)
            putExtra("ALARM_KIND", ReminderScheduler.KIND_WAKE)
        }
        context.sendBroadcast(testIntent)
    }

    fun triggerTestSleepAlarm() {
        val testIntent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("TITLE", config.sleepMessage)
            putExtra("MESSAGE", config.sleepSubtitle)
            putExtra("IS_TEST", true)
            putExtra("ALARM_KIND", ReminderScheduler.KIND_SLEEP)
        }
        context.sendBroadcast(testIntent)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LiquidGlassBackdrop(accentIntensity = if (config.enabled) 1f else 0.55f)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                BottomSettingsBar(
                    isSchedulesOpen = showSchedulesSheet,
                    isThemeOpen = showThemeSheet,
                    isSoundsOpen = showSoundsSheet,
                    isSettingsOpen = showSettingsSheet,
                    onOpenSchedules = {
                        showThemeSheet = false
                        showSoundsSheet = false
                        showSettingsSheet = false
                        showSchedulesSheet = true
                    },
                    onOpenTheme = {
                        showSchedulesSheet = false
                        showSoundsSheet = false
                        showSettingsSheet = false
                        showThemeSheet = true
                    },
                    onOpenSounds = {
                        showSchedulesSheet = false
                        showThemeSheet = false
                        showSettingsSheet = false
                        showSoundsSheet = true
                    },
                    onOpenSettings = {
                        showSchedulesSheet = false
                        showThemeSheet = false
                        showSoundsSheet = false
                        showSettingsSheet = true
                    }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 860.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = innerPadding.calculateTopPadding() + 14.dp,
                        bottom = innerPadding.calculateBottomPadding() + 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        HeaderSection(
                            formattedTime = formattedTime,
                            wakeHour = config.wakeHour
                        )
                    }

                    item {
                        AnimatedVisibility(
                            visible = isVisible,
                            enter = fadeIn(spring()) + slideInVertically(spring()) { it / 6 }
                        ) {
                            NextWakeHeroCard(
                                nextAlarm = nextAlarm,
                                formattedTime = formattedTime,
                                wakeHour = config.wakeHour,
                                enabled = config.enabled,
                                onToggle = ::toggleAlarm,
                                onPickTime = { showTimePickerDialog = true }
                            )
                        }
                    }

                    item {
                        AnimatedVisibility(
                            visible = isVisible,
                            enter = fadeIn(spring()) + slideInVertically(spring()) { it / 5 }
                        ) {
                            NightSleepHeroCard(
                                sleepSummary = nextSleepAlarm,
                                sleepEnabled = config.sleepEnabled,
                                sleepHour = config.sleepHour,
                                sleepMinute = config.sleepMinute,
                                onToggleSleep = ::toggleSleepAlarm,
                                onPickSleepTime = { showSleepTimePickerDialog = true }
                            )
                        }
                    }

                    item {
                        WakeAlarmControlCard(
                            config = config,
                            onToggle = ::toggleAlarm,
                            onEdit = { showEditDialog = true },
                            onTest = ::triggerTestAlarm,
                            onPreviewSpeech = {
                                speakPreview(config.title, config.message)
                            }
                        )
                    }

                    item {
                        SleepAlarmControlCard(
                            config = config,
                            onToggle = ::toggleSleepAlarm,
                            onEdit = { showEditSleepDialog = true },
                            onTest = ::triggerTestSleepAlarm,
                            onPreviewSpeech = {
                                speakPreview(
                                    config.sleepMessage,
                                    config.sleepSubtitle,
                                    useCustomIfSet = false
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (showTimePickerDialog) {
        WakeTimePickerDialog(
            initialHour = config.wakeHour,
            initialMinute = config.wakeMinute,
            onDismiss = { showTimePickerDialog = false },
            onConfirm = { newHour, newMinute ->
                ReminderPreferences.setWakeTime(context, newHour, newMinute)
                ReminderPreferences.setEnabled(context, true)
                ReminderScheduler.scheduleDailyWakeAlarm(context)
                config = ReminderPreferences.getConfig(context)
                showTimePickerDialog = false
                nowMillis = System.currentTimeMillis()
                val newTimeText = formatAlarmTime(newHour, newMinute)
                showMessage("Horário alterado e programado para $newTimeText!")
            }
        )
    }

    if (showSleepTimePickerDialog) {
        WakeTimePickerDialog(
            title = "Escolher horário de dormir",
            initialHour = config.sleepHour,
            initialMinute = config.sleepMinute,
            onDismiss = { showSleepTimePickerDialog = false },
            onConfirm = { newHour, newMinute ->
                ReminderPreferences.setSleepTime(context, newHour, newMinute)
                ReminderPreferences.setSleepEnabled(context, true)
                ReminderScheduler.scheduleDailySleepAlarm(context)
                config = ReminderPreferences.getConfig(context)
                showSleepTimePickerDialog = false
                nowMillis = System.currentTimeMillis()
                val newTimeText = formatAlarmTime(newHour, newMinute)
                showMessage("Hora de dormir programada para $newTimeText!")
            }
        )
    }

    if (showEditDialog) {
        EditWakeAlarmDialog(
            config = config,
            formattedTime = formattedTime,
            onDismiss = { showEditDialog = false },
            onPreviewSpeech = { newTitle, newMessage ->
                speakPreview(newTitle, newMessage, useCustomIfSet = false)
            },
            onSave = { newTitle, newMessage ->
                ReminderPreferences.saveContent(context, newTitle, newMessage)
                if (config.enabled) {
                    ReminderScheduler.scheduleDailyWakeAlarm(context)
                }
                config = ReminderPreferences.getConfig(context)
                showEditDialog = false
                nowMillis = System.currentTimeMillis()
                showMessage("Mensagem do despertador atualizada!")
            }
        )
    }

    if (showEditSleepDialog) {
        EditWakeAlarmDialog(
            initialTitle = config.sleepMessage,
            initialMessage = config.sleepSubtitle,
            dialogTitle = "Personalizar Hora de Dormir $formattedSleepTime",
            titleLabel = "Frase da noite",
            messageLabel = "Mensagem de descanso",
            onDismiss = { showEditSleepDialog = false },
            onPreviewSpeech = { newTitle, newMessage ->
                speakPreview(newTitle, newMessage, useCustomIfSet = false)
            },
            onSave = { newTitle, newMessage ->
                ReminderPreferences.saveSleepContent(context, newTitle, newMessage)
                if (config.sleepEnabled) {
                    ReminderScheduler.scheduleDailySleepAlarm(context)
                }
                config = ReminderPreferences.getConfig(context)
                showEditSleepDialog = false
                nowMillis = System.currentTimeMillis()
                showMessage("Mensagem da hora de dormir atualizada!")
            }
        )
    }

    if (showSchedulesSheet) {
        SchedulesBottomSheet(
            formattedTime = formattedTime,
            formattedSleepTime = formattedSleepTime,
            onDismiss = { showSchedulesSheet = false },
            onPickWakeTime = { showTimePickerDialog = true },
            onPickSleepTime = { showSleepTimePickerDialog = true }
        )
    }

    if (showThemeSheet) {
        ThemeBottomSheet(
            selectedTheme = config.themeStyle,
            onDismiss = { showThemeSheet = false },
            onThemeSelected = { style ->
                ReminderPreferences.setThemeStyle(context, style)
                config = ReminderPreferences.getConfig(context)
            }
        )
    }

    if (showSoundsSheet) {
        SoundsBottomSheet(
            config = config,
            ringtoneTitle = ringtoneTitle,
            onDismiss = { showSoundsSheet = false },
            onVibrateChange = { vibrate ->
                ReminderPreferences.setVibrate(context, vibrate)
                config = ReminderPreferences.getConfig(context)
            },
            onSpeakPhraseChange = { speak ->
                ReminderPreferences.setSpeakPhrase(context, speak)
                config = ReminderPreferences.getConfig(context)
            },
            onPreviewSpeech = {
                speakPreview(config.title, config.message)
            },
            onPickCustomAudio = {
                audioPickerLauncher.launch(arrayOf("audio/mpeg", "audio/mp3", "audio/*"))
            },
            onRemoveCustomAudio = {
                audioPreviewPlayer.stop()
                CustomAudioManager.deleteCustomAudio(context)
                ReminderPreferences.clearCustomAudio(context)
                config = ReminderPreferences.getConfig(context)
                showMessage("Áudio personalizado removido.")
            },
            onSnoozeChange = { minutes ->
                ReminderPreferences.setSnoozeMinutes(context, minutes)
                config = ReminderPreferences.getConfig(context)
            }
        )
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            config = config,
            hasNotificationPermission = hasNotificationPermission,
            hasExactAlarmPermission = hasExactAlarmPermission,
            hasInstallPermission = hasInstallPermission,
            onDismiss = { showSettingsSheet = false },
            onGithubRepoChange = { repo ->
                ReminderPreferences.setGithubRepo(context, repo)
                config = ReminderPreferences.getConfig(context)
            },
            onRequestNotifications = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    openAppNotificationSettings(context)
                }
            },
            onConfigureExactAlarm = { openExactAlarmSettings(context) },
            onConfigureInstallPermission = { openInstallPackagesSettings(context) },
            onEditMessage = {
                showSettingsSheet = false
                showEditDialog = true
            },
            onOpenBatterySettings = { openBatteryOptimizationSettings(context) }
        )
    }
}

@Composable
private fun HeaderSection(
    formattedTime: String,
    wakeHour: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Despertador diário ${timePreposition(wakeHour)} $formattedTime",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        AndaraiClockCard()
    }
}

@Composable
private fun AndaraiClockCard() {
    val bahiaTimeZone = remember { TimeZone.getTimeZone("America/Bahia") }
    var currentMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val locale = LocalLocale.current.platformLocale
    val calendar = remember { Calendar.getInstance(bahiaTimeZone) }
    val (hourMin, seconds, amPm) = remember(currentMillis, locale) {
        calendar.timeInMillis = currentMillis
        Triple(
            String.format(
                locale,
                "%02d:%02d",
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE)
            ),
            String.format(
                locale,
                ":%02d",
                calendar.get(Calendar.SECOND)
            ),
            if (calendar.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        )
    }

    LiquidGlassCard(
        modifier = Modifier.testTag("andarai_clock_card"),
        shape = GlassNestedShape,
        highlighted = true,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Andaraí - BA",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = hourMin,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = seconds,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Text(
                    text = amPm,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.Top)
                        .padding(start = 4.dp, top = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun CelestialSolarCanvas(
    modifier: Modifier = Modifier,
    sunGlowColor: Color
) {
    val solarTransition = rememberInfiniteTransition(label = "celestialSolarCycle")
    val solarProgressState = solarTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "solarArcProgress"
    )
    val coronaPulseState = solarTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "coronaPulse"
    )

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height

            val backHill = Path().apply {
                moveTo(0f, h * 0.82f)
                quadraticTo(w * 0.35f, h * 0.68f, w * 0.72f, h * 0.84f)
                quadraticTo(w * 0.88f, h * 0.90f, w, h * 0.76f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            val frontHill = Path().apply {
                moveTo(0f, h * 0.92f)
                quadraticTo(w * 0.45f, h * 0.78f, w, h * 0.90f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            val backHillColor = sunGlowColor.copy(alpha = 0.16f)
            val frontHillColor = sunGlowColor.copy(alpha = 0.28f)
            val sunRadius = 11.5.dp.toPx()
            val rayStroke = 2.dp.toPx()
            val rayCount = 10
            val rayStepDeg = 360f / rayCount
            val innerRay = sunRadius * 1.4f
            val baseOuterRay = sunRadius * 4.4f
            val skyBloomBaseRadius = w * 0.82f
            val coronaBaseRadius = sunRadius * 3.5f
            val discOuterRadius = sunRadius * 1.30f

            // Persistent warm daylight/dawn wash so the card never looks dark before the sun arrives
            val ambientSkyBrush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to SolarWarmBloom.copy(alpha = 0.14f),
                    0.55f to SolarGold.copy(alpha = 0.22f),
                    1.0f to SolarAmber.copy(alpha = 0.28f)
                ),
                startY = 0f,
                endY = h
            )

            // Cached local-origin brushes drawn via translate/scale/rotate with zero per-frame allocations
            val skyBloomBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to SolarWarmBloom.copy(alpha = 0.48f),
                    0.42f to sunGlowColor.copy(alpha = 0.20f),
                    1.0f to Color.Transparent
                ),
                center = Offset.Zero,
                radius = skyBloomBaseRadius
            )

            val rayBrush = Brush.linearGradient(
                colors = listOf(
                    SolarGold.copy(alpha = 0.34f),
                    Color.Transparent
                ),
                start = Offset(innerRay, 0f),
                end = Offset(baseOuterRay, 0f)
            )

            val coronaBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to SolarGold.copy(alpha = 0.58f),
                    0.46f to SolarAmber.copy(alpha = 0.26f),
                    1.0f to Color.Transparent
                ),
                center = Offset.Zero,
                radius = coronaBaseRadius
            )

            val discDayBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to SolarCoreWhite.copy(alpha = 0.98f),
                    0.38f to SolarGold.copy(alpha = 0.90f),
                    0.72f to SolarAmber.copy(alpha = 0.62f),
                    1.00f to Color.Transparent
                ),
                center = Offset.Zero,
                radius = discOuterRadius
            )

            val discDawnBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to SolarCoreWhite.copy(alpha = 0.94f),
                    0.36f to SolarGold.copy(alpha = 0.80f),
                    0.72f to SolarCrimsonDusk.copy(alpha = 0.56f),
                    1.00f to Color.Transparent
                ),
                center = Offset.Zero,
                radius = discOuterRadius
            )

            val rayStart = Offset(innerRay, 0f)
            val rayEnd = Offset(baseOuterRay, 0f)
            val horizonBaseY = h * 0.84f
            val peakY = h * 0.25f

            onDrawBehind {
                val progress = solarProgressState.value
                val pulse = coronaPulseState.value
                val elevation = sin(progress * PI).toFloat().coerceIn(0f, 1f)
                val edgeVisibility = when {
                    progress < 0.05f -> (progress / 0.05f).coerceIn(0f, 1f)
                    progress > 0.95f -> ((1f - progress) / 0.05f).coerceIn(0f, 1f)
                    else -> 1f
                }

                val sunLight = (edgeVisibility * elevation).coerceIn(0f, 1f)

                // Slightly dark before sunrise/after sunset, brightening as the sun climbs into the sky
                val dimAlpha = 0.24f * (1f - sunLight)
                if (dimAlpha > 0.01f) {
                    drawRect(color = Color.Black, alpha = dimAlpha)
                }
                if (sunLight > 0.01f) {
                    drawRect(brush = ambientSkyBrush, alpha = sunLight)
                }

                val sunX = w * (0.93f - 0.86f * progress)
                val sunY = horizonBaseY + (peakY - horizonBaseY) * elevation

                val bloomAlpha = (0.14f + 0.86f * sunLight) * edgeVisibility
                val rayAlpha = edgeVisibility * (0.45f + 0.55f * elevation)
                val rotationOffsetDeg = progress * 45f
                val bloomScale = 0.88f + 0.20f * elevation

                translate(left = sunX, top = sunY) {
                    scale(scale = bloomScale, pivot = Offset.Zero) {
                        drawCircle(
                            brush = skyBloomBrush,
                            radius = skyBloomBaseRadius,
                            center = Offset.Zero,
                            alpha = bloomAlpha
                        )
                    }

                    if (rayAlpha > 0.02f) {
                        val rayScale = (0.86f + 0.26f * elevation) * pulse
                        scale(scale = rayScale, pivot = Offset.Zero) {
                            for (i in 0 until rayCount) {
                                rotate(degrees = rotationOffsetDeg + i * rayStepDeg, pivot = Offset.Zero) {
                                    drawLine(
                                        brush = rayBrush,
                                        start = rayStart,
                                        end = rayEnd,
                                        strokeWidth = rayStroke,
                                        cap = StrokeCap.Round,
                                        alpha = rayAlpha
                                    )
                                }
                            }
                        }
                    }

                    scale(scale = pulse, pivot = Offset.Zero) {
                        drawCircle(
                            brush = coronaBrush,
                            radius = coronaBaseRadius,
                            center = Offset.Zero,
                            alpha = 0.32f + 0.68f * edgeVisibility
                        )
                    }

                    if (elevation < 0.99f) {
                        drawCircle(
                            brush = discDawnBrush,
                            radius = discOuterRadius,
                            center = Offset.Zero,
                            alpha = edgeVisibility * (1f - elevation)
                        )
                    }
                    if (elevation > 0.01f) {
                        drawCircle(
                            brush = discDayBrush,
                            radius = discOuterRadius,
                            center = Offset.Zero,
                            alpha = edgeVisibility * elevation
                        )
                    }
                }

                drawPath(path = backHill, color = backHillColor)
                drawPath(path = frontHill, color = frontHillColor)
            }
        }
    )
}

@Composable
private fun NextWakeHeroCard(
    nextAlarm: NextAlarmSummary?,
    formattedTime: String,
    wakeHour: Int,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isActive = nextAlarm != null
    val skyTopColor = if (isActive) {
        lerp(colorScheme.secondaryContainer, colorScheme.primaryContainer, 0.38f)
    } else {
        colorScheme.surfaceVariant
    }
    val skyHorizonColor = if (isActive) {
        colorScheme.primaryContainer
    } else {
        colorScheme.surfaceVariant
    }
    val sunGlowColor = if (isActive) {
        colorScheme.primary
    } else {
        colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
    }
    val contentColor = if (isActive) {
        colorScheme.onPrimaryContainer
    } else {
        colorScheme.onSurfaceVariant
    }
    val skyBrush = remember(skyTopColor, skyHorizonColor, isActive) {
        Brush.verticalGradient(
            colors = listOf(
                skyTopColor.copy(alpha = if (isActive) 0.54f else 0.46f),
                skyHorizonColor.copy(alpha = if (isActive) 0.64f else 0.54f)
            )
        )
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_alarm_hero_card"),
        shape = GlassHeroShape,
        tintColor = skyHorizonColor,
        accentBorderColor = sunGlowColor,
        highlighted = isActive,
        elevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(skyBrush)
                .clickable(onClick = onPickTime)
        ) {
            if (isActive) {
                CelestialSolarCanvas(
                    modifier = Modifier.matchParentSize(),
                    sunGlowColor = sunGlowColor
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 172.dp)
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Switch(
                        checked = enabled,
                        onCheckedChange = onToggle,
                        modifier = Modifier.testTag("wake_hero_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (nextAlarm != null) {
                    val countdownText = buildCountdownText(nextAlarm.remainingHours, nextAlarm.remainingMinutes)

                    Column {
                        Text(
                            text = formatAlarmTime(nextAlarm.hour, nextAlarm.minute),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = contentColor
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Todos os dias • $countdownText",
                            style = MaterialTheme.typography.bodyLarge,
                            color = contentColor.copy(alpha = 0.92f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Despertador desativado",
                            style = MaterialTheme.typography.headlineSmall,
                            color = contentColor
                        )
                        Text(
                            text = "Ative o botão acima para acordar todos os dias ${timePreposition(wakeHour)} $formattedTime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WakeAlarmControlCard(
    config: WakeAlarmConfig,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onTest: () -> Unit,
    onPreviewSpeech: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wake_alarm_card_7h"),
        shape = GlassCardShape,
        highlighted = config.enabled,
        elevation = if (config.enabled) 6.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = GlassPillShape,
                        color = if (config.enabled) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        }
                    ) {
                        Text(
                            text = if (config.enabled) {
                                stringResource(R.string.status_active)
                            } else {
                                stringResource(R.string.status_paused)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (config.enabled) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = GlassPillShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = "Todos os dias",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Switch(
                    checked = config.enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("switch_7h"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = config.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = config.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_button_7h"),
                    shape = GlassNestedShape
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.edit_label),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = onTest,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_button_7h"),
                    shape = GlassNestedShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.test_alarm_label),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = onPreviewSpeech,
                    shape = GlassNestedShape,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_voice_button_7h")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = if (config.customAudioPath.isNotBlank()) {
                                "Ouvir áudio do despertar"
                            } else {
                                "Ouvir frase do despertar"
                            },
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepAlarmControlCard(
    config: WakeAlarmConfig,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onTest: () -> Unit,
    onPreviewSpeech: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGreenBg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.90f)
    val activeGreenText = MaterialTheme.colorScheme.onTertiaryContainer
    val inactivePillBg = LunarSkyTop.copy(alpha = 0.70f)
    val cardGradient = remember(config.sleepEnabled) {
        Brush.verticalGradient(
            colors = listOf(
                LunarSkyTop.copy(alpha = if (config.sleepEnabled) 0.42f else 0.28f),
                LunarSkyMid.copy(alpha = if (config.sleepEnabled) 0.52f else 0.36f)
            )
        )
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sleep_alarm_control_card"),
        shape = GlassCardShape,
        tintColor = LunarSkyMid,
        accentBorderColor = if (config.sleepEnabled) LunarAccentBorder else LunarTextSecondary.copy(alpha = 0.35f),
        highlighted = config.sleepEnabled,
        elevation = if (config.sleepEnabled) 6.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = GlassPillShape,
                        color = if (config.sleepEnabled) activeGreenBg else inactivePillBg
                    ) {
                        Text(
                            text = if (config.sleepEnabled) {
                                stringResource(R.string.status_active)
                            } else {
                                stringResource(R.string.status_paused)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (config.sleepEnabled) activeGreenText else LunarTextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = GlassPillShape,
                        color = LunarAccentBorder.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "Todas as noites",
                            style = MaterialTheme.typography.labelSmall,
                            color = LunarMoonCore,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Switch(
                    checked = config.sleepEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("switch_sleep_control"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LunarMoonCore,
                        checkedTrackColor = LunarAccentBorder.copy(alpha = 0.75f),
                        uncheckedThumbColor = LunarTextSecondary,
                        uncheckedTrackColor = LunarSkyTop.copy(alpha = 0.6f)
                    )
                )
            }

            HorizontalDivider(color = LunarAccentBorder.copy(alpha = 0.24f))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = config.sleepMessage,
                    style = MaterialTheme.typography.titleMedium,
                    color = LunarTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = config.sleepSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LunarTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_button_sleep"),
                    shape = GlassNestedShape,
                    border = BorderStroke(1.dp, LunarAccentBorder.copy(alpha = 0.42f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = LunarTextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.edit_label),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = onTest,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_button_sleep"),
                    shape = GlassNestedShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = LunarAccentBorder.copy(alpha = 0.30f),
                        contentColor = LunarMoonCore
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.test_alarm_label),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = onPreviewSpeech,
                    shape = GlassNestedShape,
                    color = LunarSkyTop.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, LunarAccentBorder.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_voice_button_sleep")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = "Ouvir frase da noite",
                            tint = LunarMoonCore,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmPreferencesCard(
    config: WakeAlarmConfig,
    ringtoneTitle: String,
    onVibrateChange: (Boolean) -> Unit,
    onSpeakPhraseChange: (Boolean) -> Unit,
    onPreviewSpeech: () -> Unit,
    onPickCustomAudio: () -> Unit,
    onRemoveCustomAudio: () -> Unit,
    onSnoozeChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("alarm_preferences_card"),
        shape = GlassCardShape,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.alarm_settings_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.vibration_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Switch(
                    checked = config.vibrate,
                    onCheckedChange = onVibrateChange,
                    modifier = Modifier.testTag("vibrate_switch")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.speak_phrase_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Switch(
                        checked = config.speakPhrase,
                        onCheckedChange = onSpeakPhraseChange,
                        modifier = Modifier.testTag("speak_phrase_switch")
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.custom_audio_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (config.customAudioPath.isNotBlank() && config.customAudioName.isNotBlank()) {
                                config.customAudioName
                            } else {
                                stringResource(R.string.custom_audio_none)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPickCustomAudio,
                        shape = GlassPillShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pick_custom_audio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.choose_audio_label),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FilledTonalButton(
                        onClick = onPreviewSpeech,
                        shape = GlassPillShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_preview_voice_button")
                    ) {
                        Icon(
                            imageVector = if (config.customAudioPath.isNotBlank()) {
                                Icons.Rounded.GraphicEq
                            } else {
                                Icons.Rounded.RecordVoiceOver
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.listen_short_label),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (config.customAudioPath.isNotBlank()) {
                        Surface(
                            onClick = onRemoveCustomAudio,
                            shape = GlassPillShape,
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("remove_custom_audio_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.remove_audio_label),
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Snooze,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.snooze_duration_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 15).forEach { minutes ->
                        FilterChip(
                            selected = config.snoozeMinutes == minutes,
                            onClick = { onSnoozeChange(minutes) },
                            label = { Text("$minutes min") },
                            shape = GlassPillShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("snooze_chip_${minutes}m")
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.ringtone_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = ringtoneTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemReliabilityCard(
    hasNotificationPermission: Boolean,
    hasExactAlarmPermission: Boolean,
    hasInstallPermission: Boolean,
    onRequestNotifications: () -> Unit,
    onConfigureExactAlarm: () -> Unit,
    onConfigureInstallPermission: () -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("system_reliability_card"),
        shape = GlassCardShape,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.system_status_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            StatusRow(
                icon = Icons.Rounded.NotificationsActive,
                label = stringResource(R.string.notifications_permission_label),
                isOk = hasNotificationPermission,
                actionLabel = if (!hasNotificationPermission) stringResource(R.string.configure_label) else null,
                actionTestTag = "grant_notifications_button",
                onAction = onRequestNotifications
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            StatusRow(
                icon = Icons.Rounded.Schedule,
                label = stringResource(R.string.exact_alarm_permission_label),
                isOk = hasExactAlarmPermission,
                actionLabel = if (!hasExactAlarmPermission) stringResource(R.string.configure_label) else null,
                actionTestTag = "configure_exact_alarm_button",
                onAction = onConfigureExactAlarm
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            StatusRow(
                icon = Icons.Rounded.CloudDownload,
                label = "Instalar apps desconhecidos",
                isOk = hasInstallPermission,
                actionLabel = if (!hasInstallPermission) stringResource(R.string.configure_label) else null,
                actionTestTag = "configure_install_permission_button",
                onAction = onConfigureInstallPermission
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            StatusRow(
                icon = Icons.Rounded.RestartAlt,
                label = stringResource(R.string.boot_reschedule_label),
                isOk = true,
                actionLabel = null,
                actionTestTag = "",
                onAction = {}
            )
        }
    }
}

@Composable
private fun StatusRow(
    icon: ImageVector,
    label: String,
    isOk: Boolean,
    actionLabel: String?,
    actionTestTag: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isOk) stringResource(R.string.granted_label) else stringResource(R.string.pending_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            }
        }

        if (actionLabel != null) {
            TextButton(
                onClick = onAction,
                modifier = Modifier
                    .height(48.dp)
                    .testTag(actionTestTag)
            ) {
                Text(actionLabel)
            }
        } else {
            Icon(
                imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = if (isOk) stringResource(R.string.granted_label) else stringResource(R.string.pending_label),
                tint = if (isOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun QuickActionsCard(
    formattedTime: String,
    onPickTime: () -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quick_actions_card"),
        shape = GlassCardShape,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassPill(
                shape = GlassNestedShape,
                tintColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("choose_time_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onPickTime)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Escolher horário de acordar",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Toque para alterar a hora de acordar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepQuickActionCard(
    formattedSleepTime: String,
    onPickSleepTime: () -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sleep_quick_actions_card"),
        shape = GlassCardShape,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassPill(
                shape = GlassNestedShape,
                tintColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("choose_sleep_time_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onPickSleepTime)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Escolher horário de dormir",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Toque para alterar a hora de dormir",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = formattedSleepTime,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WakeTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
    title: String = "Escolher horário de acordar"
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            shape = GlassDialogShape,
            highlighted = true,
            elevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )

                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        selectorColor = MaterialTheme.colorScheme.primary,
                        containerColor = Color.Transparent,
                        clockDialSelectedContentColor = MaterialTheme.colorScheme.onPrimary,
                        clockDialUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
                        timeSelectorSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        timeSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(stringResource(R.string.cancel_label))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(timePickerState.hour, timePickerState.minute) },
                        shape = GlassNestedShape,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("confirm_time_button")
                    ) {
                        Text("Confirmar")
                    }
                }
            }
        }
    }
}

@Composable
private fun EditWakeAlarmDialog(
    config: WakeAlarmConfig? = null,
    formattedTime: String = "",
    initialTitle: String = config?.title.orEmpty(),
    initialMessage: String = config?.message.orEmpty(),
    dialogTitle: String = "Personalizar Despertador $formattedTime",
    titleLabel: String = "Título ao acordar",
    messageLabel: String = "Mensagem motivacional",
    onDismiss: () -> Unit,
    onPreviewSpeech: (String, String) -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var message by remember(initialMessage) { mutableStateOf(initialMessage) }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            shape = GlassDialogShape,
            highlighted = true,
            elevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = dialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(titleLabel) },
                    singleLine = true,
                    shape = GlassNestedShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_title_input")
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(messageLabel) },
                    minLines = 2,
                    maxLines = 4,
                    shape = GlassNestedShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_message_input")
                )

                FilledTonalButton(
                    onClick = { onPreviewSpeech(title, message) },
                    shape = GlassPillShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dialog_preview_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.listen_preview_label))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(stringResource(R.string.cancel_label))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(title, message) },
                        shape = GlassNestedShape,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("save_alarm_button")
                    ) {
                        Text(stringResource(R.string.save_label))
                    }
                }
            }
        }
    }
}

private fun formatAlarmTime(hour: Int, minute: Int): String {
    return String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
}

private fun timePreposition(hour: Int): String = if (hour == 1) "à" else "às"

private fun buildCountdownText(hours: Long, minutes: Long): String {
    return when {
        hours == 0L && minutes <= 1L -> "toca em menos de 1 min"
        hours == 0L -> "toca em $minutes min"
        minutes == 0L -> "toca em ${hours}h"
        else -> "toca em ${hours}h ${minutes}min"
    }
}

private fun resolveAlarmRingtoneTitle(context: Context): String {
    return try {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val ringtone = uri?.let { RingtoneManager.getRingtone(context, it) }
        ringtone?.getTitle(context)?.takeIf { it.isNotBlank() } ?: "Toque padrão do sistema"
    } catch (_: Exception) {
        "Toque padrão do sistema"
    }
}

private fun checkNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

private fun openAppNotificationSettings(context: Context) {
    try {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = "package:${context.packageName}".toUri()
            }
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${context.packageName}".toUri()
        }
        runCatching { context.startActivity(fallback) }
    }
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = "package:${context.packageName}".toUri()
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = "package:${context.packageName}".toUri()
            }
            runCatching { context.startActivity(fallback) }
        }
    }
}

private fun openBatteryOptimizationSettings(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        context.startActivity(intent)
    } catch (_: Exception) {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${context.packageName}".toUri()
        }
        runCatching { context.startActivity(fallback) }
    }
}

@Composable
private fun BottomSettingsBar(
    isSchedulesOpen: Boolean,
    isThemeOpen: Boolean,
    isSoundsOpen: Boolean,
    isSettingsOpen: Boolean,
    onOpenSchedules: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenSounds: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassPill(
            shape = GlassPillShape,
            tintColor = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth()
                .height(62.dp)
                .testTag("bottom_navigation_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                BottomBarDockItem(
                    icon = Icons.Rounded.Schedule,
                    label = "Horários",
                    selected = isSchedulesOpen,
                    testTag = "bottom_schedules_button",
                    onClick = onOpenSchedules,
                    modifier = Modifier.weight(1f)
                )

                BottomBarDockItem(
                    icon = Icons.Rounded.Palette,
                    label = "Temas",
                    selected = isThemeOpen,
                    testTag = "bottom_theme_button",
                    onClick = onOpenTheme,
                    modifier = Modifier.weight(1f)
                )

                BottomBarDockItem(
                    icon = Icons.Rounded.MusicNote,
                    label = "Sons",
                    selected = isSoundsOpen,
                    testTag = "bottom_sounds_button",
                    onClick = onOpenSounds,
                    modifier = Modifier.weight(1f)
                )

                BottomBarDockItem(
                    icon = Icons.Rounded.Settings,
                    label = "Configurações",
                    selected = isSettingsOpen,
                    testTag = "bottom_settings_button",
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1.18f)
                )
            }
        }
    }
}

@Composable
private fun BottomBarDockItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBrush = remember(MaterialTheme.colorScheme.primaryContainer, selected) {
        if (selected) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.26f),
                    Color.Transparent
                )
            )
        } else {
            null
        }
    }
    val activeBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.66f)
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val selectedBorderModifier = if (selected) {
        Modifier.border(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.48f),
            shape = GlassPillShape
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(GlassPillShape)
            .background(if (selected) activeBg else Color.Transparent)
            .then(if (activeBrush != null) Modifier.background(activeBrush) else Modifier)
            .then(selectedBorderModifier)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SchedulesBottomSheet(
    formattedTime: String,
    formattedSleepTime: String,
    onDismiss: () -> Unit,
    onPickWakeTime: () -> Unit,
    onPickSleepTime: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = adaptiveFrostedSheetContainerColor(),
        scrimColor = adaptiveFrostedScrimColor(),
        dragHandle = { AdaptiveFrostedDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassPill(
                    shape = CircleShape,
                    tintColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Text(
                    text = "Horários",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            QuickActionsCard(
                formattedTime = formattedTime,
                onPickTime = onPickWakeTime
            )

            SleepQuickActionCard(
                formattedSleepTime = formattedSleepTime,
                onPickSleepTime = onPickSleepTime
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeBottomSheet(
    selectedTheme: AppThemeStyle,
    onDismiss: () -> Unit,
    onThemeSelected: (AppThemeStyle) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = adaptiveFrostedSheetContainerColor(),
        scrimColor = adaptiveFrostedScrimColor(),
        dragHandle = { AdaptiveFrostedDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassPill(
                    shape = CircleShape,
                    tintColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Text(
                    text = "Temas",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            ThemeSelectionCard(
                selectedTheme = selectedTheme,
                onThemeSelected = onThemeSelected
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SoundsBottomSheet(
    config: WakeAlarmConfig,
    ringtoneTitle: String,
    onDismiss: () -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onSpeakPhraseChange: (Boolean) -> Unit,
    onPreviewSpeech: () -> Unit,
    onPickCustomAudio: () -> Unit,
    onRemoveCustomAudio: () -> Unit,
    onSnoozeChange: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = adaptiveFrostedSheetContainerColor(),
        scrimColor = adaptiveFrostedScrimColor(),
        dragHandle = { AdaptiveFrostedDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassPill(
                    shape = CircleShape,
                    tintColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Text(
                    text = "Sons",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            AlarmPreferencesCard(
                config = config,
                ringtoneTitle = ringtoneTitle,
                onVibrateChange = onVibrateChange,
                onSpeakPhraseChange = onSpeakPhraseChange,
                onPreviewSpeech = onPreviewSpeech,
                onPickCustomAudio = onPickCustomAudio,
                onRemoveCustomAudio = onRemoveCustomAudio,
                onSnoozeChange = onSnoozeChange
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    config: WakeAlarmConfig,
    hasNotificationPermission: Boolean,
    hasExactAlarmPermission: Boolean,
    hasInstallPermission: Boolean,
    onDismiss: () -> Unit,
    onGithubRepoChange: (String) -> Unit,
    onRequestNotifications: () -> Unit,
    onConfigureExactAlarm: () -> Unit,
    onConfigureInstallPermission: () -> Unit,
    onEditMessage: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = adaptiveFrostedSheetContainerColor(),
        scrimColor = adaptiveFrostedScrimColor(),
        dragHandle = { AdaptiveFrostedDragHandle() }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassPill(
                        shape = CircleShape,
                        tintColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        text = "Configurações",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                SystemReliabilityCard(
                    hasNotificationPermission = hasNotificationPermission,
                    hasExactAlarmPermission = hasExactAlarmPermission,
                    hasInstallPermission = hasInstallPermission,
                    onRequestNotifications = onRequestNotifications,
                    onConfigureExactAlarm = onConfigureExactAlarm,
                    onConfigureInstallPermission = onConfigureInstallPermission
                )

                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_more_options_card"),
                    shape = GlassCardShape,
                    elevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Personalização e Bateria",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        SettingsActionRow(
                            icon = Icons.Outlined.Edit,
                            title = "Personalizar mensagem do despertar",
                            subtitle = config.title,
                            onClick = onEditMessage
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                        SettingsActionRow(
                            icon = Icons.Rounded.BatterySaver,
                            title = "Otimização de bateria",
                            subtitle = "Evitar bloqueio do alarme em segundo plano",
                            onClick = onOpenBatterySettings
                        )
                    }
                }

                AppUpdaterCard(
                    githubRepo = config.githubRepo,
                    onSaveRepo = onGithubRepoChange
                )
            }
        }
    }
}

@Composable
private fun AppUpdaterCard(
    githubRepo: String,
    onSaveRepo: (String) -> Unit
) {
    val context = LocalContext.current
    val locale = LocalLocale.current.platformLocale
    val scope = rememberCoroutineScope()
    var checkState by remember { mutableStateOf<UpdateCheckResult>(UpdateCheckResult.Idle) }
    var showRepoDialog by remember { mutableStateOf(false) }

    fun runUpdateCheck(repoToUse: String) {
        scope.launch {
            checkState = UpdateCheckResult.Checking
            checkState = AppUpdater.checkLatestRelease(repoToUse)
        }
    }

    fun startDownloadAndInstall(updateInfo: UpdateCheckResult.UpdateAvailable) {
        val apkUrl = updateInfo.downloadUrl
        if (apkUrl.isNullOrBlank()) {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, updateInfo.releaseUrl.toUri()).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(browserIntent)
            } catch (_: Exception) {
                checkState = UpdateCheckResult.Error(
                    "Esta versão não possui arquivo APK anexado na release."
                )
            }
            return
        }
        scope.launch {
            checkState = UpdateCheckResult.Downloading(
                latestTag = updateInfo.latestTag,
                progress = 0f,
                downloadedBytes = 0L,
                totalBytes = updateInfo.assetSizeBytes
            )
            val downloadResult = AppUpdater.downloadApk(
                context = context,
                downloadUrl = apkUrl,
                assetName = updateInfo.assetName,
                latestTag = updateInfo.latestTag
            ) { progress, downloaded, total ->
                checkState = UpdateCheckResult.Downloading(
                    latestTag = updateInfo.latestTag,
                    progress = progress,
                    downloadedBytes = downloaded,
                    totalBytes = total
                )
            }

            downloadResult.fold(
                onSuccess = { apkFile ->
                    checkState = UpdateCheckResult.ReadyToInstall(
                        latestTag = updateInfo.latestTag,
                        apkFile = apkFile
                    )
                    if (canInstallPackages(context)) {
                        val installResult = AppUpdater.installApk(context, apkFile)
                        if (installResult.isFailure) {
                            android.widget.Toast.makeText(
                                context,
                                "Erro ao abrir o instalador: ${installResult.exceptionOrNull()?.message}",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            "Permita a instalação de apps desconhecidos para prosseguir com a atualização.",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                        openInstallPackagesSettings(context)
                    }
                },
                onFailure = { error ->
                    checkState = UpdateCheckResult.Error(
                        error.message ?: "Falha ao baixar atualização."
                    )
                }
            )
        }
    }

    fun launchInstallation(apkFile: File) {
        if (canInstallPackages(context)) {
            val installResult = AppUpdater.installApk(context, apkFile)
            if (installResult.isFailure) {
                android.widget.Toast.makeText(
                    context,
                    "Erro ao abrir o instalador: ${installResult.exceptionOrNull()?.message}",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        } else {
            android.widget.Toast.makeText(
                context,
                "Permita a instalação de apps desconhecidos para atualizar.",
                android.widget.Toast.LENGTH_LONG
            ).show()
            openInstallPackagesSettings(context)
        }
    }

    val handleUpdateAction = {
        if (githubRepo.isBlank()) {
            showRepoDialog = true
        } else {
            when (val st = checkState) {
                is UpdateCheckResult.ReadyToInstall -> launchInstallation(st.apkFile)
                is UpdateCheckResult.UpdateAvailable -> startDownloadAndInstall(st)
                is UpdateCheckResult.Downloading, UpdateCheckResult.Checking -> { /* aguardando */ }
                else -> runUpdateCheck(githubRepo)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Atualizações do Aplicativo",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_updater_card"),
            shape = GlassCardShape,
            elevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = handleUpdateAction)
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Icon in circular pill
                    LiquidGlassPill(
                        shape = CircleShape,
                        tintColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Middle Title and Subtitle
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Verificar atualizações",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        val subtitleText = when (val st = checkState) {
                            UpdateCheckResult.Idle -> "Versão atual: v${BuildConfig.VERSION_NAME} • Toque para verificar"
                            is UpdateCheckResult.UpToDate -> "Você está na versão mais recente (v${BuildConfig.VERSION_NAME})"
                            UpdateCheckResult.Checking -> "Verificando atualizações no GitHub..."
                            is UpdateCheckResult.UpdateAvailable -> if (st.downloadUrl != null) {
                                "Nova versão disponível: ${st.latestTag} • Toque para baixar"
                            } else {
                                "Nova versão disponível: ${st.latestTag} • Toque para abrir"
                            }
                            is UpdateCheckResult.Downloading -> {
                                if (st.progress >= 0f && st.totalBytes > 0L) {
                                    val pct = (st.progress * 100).toInt()
                                    val currentMb = String.format(locale, "%.1f", st.downloadedBytes / (1024f * 1024f))
                                    val totalMb = String.format(locale, "%.1f", st.totalBytes / (1024f * 1024f))
                                    "Baixando atualização... $pct% ($currentMb / $totalMb MB)"
                                } else {
                                    val currentMb = String.format(locale, "%.1f", st.downloadedBytes / (1024f * 1024f))
                                    "Baixando atualização... ($currentMb MB)"
                                }
                            }
                            is UpdateCheckResult.ReadyToInstall -> "Download concluído! Toque em Instalar."
                            is UpdateCheckResult.Error -> st.message
                        }

                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (checkState is UpdateCheckResult.Error) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Right side action pill button
                    val buttonText = when (val st = checkState) {
                        is UpdateCheckResult.ReadyToInstall -> "Instalar"
                        is UpdateCheckResult.UpdateAvailable -> if (st.downloadUrl != null) "Atualizar" else "Abrir"
                        is UpdateCheckResult.Downloading -> {
                            if (st.progress >= 0f) "${(st.progress * 100).toInt()}%" else "..."
                        }
                        UpdateCheckResult.Checking -> "..."
                        is UpdateCheckResult.Error -> "Tentar"
                        is UpdateCheckResult.UpToDate -> "Atualizado"
                        UpdateCheckResult.Idle -> "Verificar"
                    }

                    val isHighlight = checkState is UpdateCheckResult.UpdateAvailable ||
                        checkState is UpdateCheckResult.ReadyToInstall

                    Surface(
                        shape = GlassPillShape,
                        color = if (isHighlight) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("check_updates_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = buttonText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isHighlight) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }

                // If downloading, show linear progress bar
                if (checkState is UpdateCheckResult.Downloading) {
                    val progress = (checkState as UpdateCheckResult.Downloading).progress
                    if (progress >= 0f) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showRepoDialog) {
        EditGithubRepoDialog(
            initialRepo = githubRepo,
            onDismiss = { showRepoDialog = false },
            onSave = { rawRepo ->
                val normalized = ReminderPreferences.normalizeGithubRepo(rawRepo)
                onSaveRepo(normalized)
                showRepoDialog = false
                if (normalized.contains("/")) {
                    runUpdateCheck(normalized)
                }
            }
        )
    }
}

@Composable
private fun EditGithubRepoDialog(
    initialRepo: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var repoText by remember(initialRepo) { mutableStateOf(initialRepo) }
    var showError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            shape = GlassDialogShape,
            highlighted = true,
            elevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Repositório de atualizações",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Digite o nome no formato usuário/repositório ou cole o link do GitHub.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = repoText,
                    onValueChange = {
                        repoText = it
                        showError = false
                    },
                    label = { Text("usuário/repositório") },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Use o formato usuário/repositório") }
                    } else {
                        null
                    },
                    singleLine = true,
                    shape = GlassNestedShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(stringResource(R.string.cancel_label))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val normalized = ReminderPreferences.normalizeGithubRepo(repoText)
                            val segments = normalized.split("/")
                            if (repoText.isBlank() || (segments.size == 2 && segments.all { it.isNotBlank() && !it.contains("..") })) {
                                onSave(repoText)
                            } else {
                                showError = true
                            }
                        },
                        shape = GlassNestedShape,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("save_github_repo_button")
                    ) {
                        Text(stringResource(R.string.save_label))
                    }
                }
            }
        }
    }
}

private data class ThemeTileSpec(
    val style: AppThemeStyle,
    val icon: ImageVector,
    val swatchBrush: Brush
)

private val ThemeTilePairs: List<List<ThemeTileSpec>> = listOf(
    ThemeTileSpec(
        style = AppThemeStyle.POR_DO_SOL,
        icon = Icons.Rounded.WbTwilight,
        swatchBrush = Brush.linearGradient(listOf(SunrisePrimary, DuskSecondary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.OCEANO,
        icon = Icons.Rounded.Water,
        swatchBrush = Brush.linearGradient(listOf(OceanDarkPrimary, OceanLightPrimary, OceanDarkSecondary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.FLORESTA,
        icon = Icons.Rounded.Park,
        swatchBrush = Brush.linearGradient(listOf(ForestDarkPrimary, ForestLightPrimary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.INVERNO,
        icon = Icons.Rounded.AcUnit,
        swatchBrush = Brush.linearGradient(listOf(WinterDarkPrimary, WinterLightPrimary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.CRISTAL,
        icon = Icons.Rounded.Diamond,
        swatchBrush = Brush.linearGradient(listOf(CrystalLightPrimary, CrystalDarkSecondary, CrystalLightTertiary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.LAVA,
        icon = Icons.Rounded.LocalFireDepartment,
        swatchBrush = Brush.linearGradient(listOf(LavaDarkPrimary, LavaLightPrimary, LavaDarkSecondary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.AURORA,
        icon = Icons.Rounded.AutoAwesome,
        swatchBrush = Brush.linearGradient(listOf(AuroraDarkPrimary, AuroraDarkSecondary, AuroraDarkTertiary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.OURO,
        icon = Icons.Rounded.WorkspacePremium,
        swatchBrush = Brush.linearGradient(listOf(GoldDarkPrimary, GoldLightPrimary, GoldDarkSecondary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.LAVANDA,
        icon = Icons.Rounded.Spa,
        swatchBrush = Brush.linearGradient(listOf(LavenderDarkPrimary, LavenderLightPrimary, LavenderDarkSecondary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.CEU_NOTURNO,
        icon = Icons.Rounded.NightsStay,
        swatchBrush = Brush.linearGradient(listOf(MidnightDarkPrimary, MidnightLightPrimary, LunarMoonHalo))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.ESMERALDA,
        icon = Icons.Rounded.Eco,
        swatchBrush = Brush.linearGradient(listOf(EmeraldDarkPrimary, EmeraldLightPrimary, EmeraldDarkSecondary))
    ),
    ThemeTileSpec(
        style = AppThemeStyle.SAKURA,
        icon = Icons.Rounded.LocalFlorist,
        swatchBrush = Brush.linearGradient(listOf(SakuraDarkPrimary, SakuraLightPrimary, SakuraDarkSecondary))
    )
).chunked(2)

@Composable
private fun ThemeSelectionCard(
    selectedTheme: AppThemeStyle,
    onThemeSelected: (AppThemeStyle) -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_themes_card"),
        shape = GlassCardShape,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Temas",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            ThemeTilePairs.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { spec ->
                        ThemeOptionTile(
                            spec = spec,
                            selected = selectedTheme == spec.style,
                            onClick = { onThemeSelected(spec.style) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionTile(
    spec: ThemeTileSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val borderBrush = remember(selected, colorScheme.primary, colorScheme.outlineVariant) {
        if (selected) {
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.72f), colorScheme.primary)
            )
        } else {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.45f),
                    colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
            )
        }
    }
    val borderStroke = remember(selected, borderBrush) {
        BorderStroke(width = if (selected) 1.8.dp else 1.dp, brush = borderBrush)
    }

    val tileSheen = remember(selected) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (selected) 0.24f else 0.16f),
                Color.Transparent
            )
        )
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 96.dp)
            .testTag("theme_option_${spec.style.key}"),
        shape = GlassNestedShape,
        color = if (selected) {
            colorScheme.primaryContainer.copy(alpha = 0.58f)
        } else {
            colorScheme.surfaceVariant.copy(alpha = 0.44f)
        },
        border = borderStroke
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tileSheen)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(spec.swatchBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = spec.style.label,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = spec.style.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    colorScheme.onPrimaryContainer
                } else {
                    colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    LiquidGlassPill(
        shape = GlassNestedShape,
        tintColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun canInstallPackages(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.packageManager.canRequestPackageInstalls()
    } else {
        true
    }
}

private fun openInstallPackagesSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        try {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = "package:${context.packageName}".toUri()
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            val intent = Intent(Settings.ACTION_SETTINGS)
            runCatching { context.startActivity(intent) }
        }
    }
}
