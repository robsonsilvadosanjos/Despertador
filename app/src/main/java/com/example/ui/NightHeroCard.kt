package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.NextAlarmSummary
import com.example.ui.theme.GlassHeroShape
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LunarAccentBorder
import com.example.ui.theme.LunarBackHill
import com.example.ui.theme.LunarCrater
import com.example.ui.theme.LunarFrontHill
import com.example.ui.theme.LunarMoonCore
import com.example.ui.theme.LunarMoonHalo
import com.example.ui.theme.LunarMoonShade
import com.example.ui.theme.LunarSkyHorizon
import com.example.ui.theme.LunarSkyMid
import com.example.ui.theme.LunarSkyTop
import com.example.ui.theme.LunarStarWhite
import com.example.ui.theme.LunarTextPrimary
import com.example.ui.theme.LunarTextSecondary
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

private data class StarSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phase: Float
)

private val NightStars = listOf(
    StarSpec(0.10f, 0.18f, 1.4f, 0.0f),
    StarSpec(0.22f, 0.30f, 1.0f, 1.2f),
    StarSpec(0.31f, 0.14f, 1.7f, 2.4f),
    StarSpec(0.45f, 0.24f, 1.1f, 0.7f),
    StarSpec(0.57f, 0.16f, 1.5f, 3.1f),
    StarSpec(0.68f, 0.28f, 1.2f, 1.8f),
    StarSpec(0.79f, 0.15f, 1.6f, 2.9f),
    StarSpec(0.90f, 0.26f, 1.1f, 0.4f),
    StarSpec(0.16f, 0.46f, 0.9f, 2.1f),
    StarSpec(0.62f, 0.42f, 1.0f, 1.5f),
    StarSpec(0.84f, 0.45f, 1.2f, 3.7f)
)

@Composable
private fun CelestialLunarCanvas(
    modifier: Modifier = Modifier
) {
    val lunarTransition = rememberInfiniteTransition(label = "celestialLunarCycle")
    val moonProgressState = lunarTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "moonArcProgress"
    )
    val twinklePhaseState = lunarTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starTwinkle"
    )

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height

            val backHill = Path().apply {
                moveTo(0f, h * 0.80f)
                quadraticTo(w * 0.30f, h * 0.66f, w * 0.65f, h * 0.82f)
                quadraticTo(w * 0.86f, h * 0.90f, w, h * 0.74f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            val frontHill = Path().apply {
                moveTo(0f, h * 0.90f)
                quadraticTo(w * 0.50f, h * 0.76f, w, h * 0.88f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            val backHillColor = LunarBackHill.copy(alpha = 0.92f)
            val moonRadius = 15.dp.toPx()
            val haloBaseRadius = moonRadius * 4.0f
            val horizonBaseY = h * 0.88f
            val peakY = h * 0.25f

            val starPoints = NightStars.map { spec ->
                Triple(
                    Offset(w * spec.xFraction, h * spec.yFraction),
                    spec.radiusDp.dp.toPx(),
                    spec.phase
                )
            }

            // Soft moonlight sky wash that appears as the moon rises
            val ambientMoonWash = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to LunarMoonHalo.copy(alpha = 0.16f),
                    0.6f to LunarMoonHalo.copy(alpha = 0.10f),
                    1.0f to Color.Transparent
                ),
                startY = 0f,
                endY = h
            )

            // Cached local-origin brushes drawn via translate/scale with zero per-frame allocations
            val haloBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to LunarMoonHalo.copy(alpha = 0.42f),
                    0.42f to LunarMoonHalo.copy(alpha = 0.16f),
                    1.0f to Color.Transparent
                ),
                center = Offset.Zero,
                radius = haloBaseRadius
            )

            val moonDiscBrush = Brush.radialGradient(
                colors = listOf(LunarMoonCore, LunarMoonShade),
                center = Offset(-moonRadius * 0.28f, -moonRadius * 0.28f),
                radius = moonRadius * 1.4f
            )

            val crater1Center = Offset(-moonRadius * 0.26f, -moonRadius * 0.12f)
            val crater2Center = Offset(moonRadius * 0.24f, moonRadius * 0.22f)
            val crater3Center = Offset(moonRadius * 0.16f, -moonRadius * 0.32f)
            val crater1Radius = moonRadius * 0.19f
            val crater2Radius = moonRadius * 0.13f
            val crater3Radius = moonRadius * 0.09f

            onDrawBehind {
                val progress = moonProgressState.value
                val elevation = sin(progress * PI).toFloat().coerceIn(0f, 1f)
                val edgeVisibility = when {
                    progress < 0.05f -> (progress / 0.05f).coerceIn(0f, 1f)
                    progress > 0.95f -> ((1f - progress) / 0.05f).coerceIn(0f, 1f)
                    else -> 1f
                }
                val moonLight = (edgeVisibility * elevation).coerceIn(0f, 1f)

                // Keep night card slightly darker until the moon rises and illuminates the sky
                val dimAlpha = 0.26f * (1f - moonLight)
                if (dimAlpha > 0.01f) {
                    drawRect(color = Color.Black, alpha = dimAlpha)
                }
                if (moonLight > 0.01f) {
                    drawRect(brush = ambientMoonWash, alpha = moonLight)
                }

                // Twinkling stars
                val phase = twinklePhaseState.value
                for (i in starPoints.indices) {
                    val (center, radius, starPhase) = starPoints[i]
                    val twinkle = 0.45f + 0.55f * ((sin(phase + starPhase) + 1f) * 0.5f)
                    drawCircle(
                        color = LunarStarWhite,
                        radius = radius,
                        center = center,
                        alpha = twinkle * 0.88f
                    )
                }

                val moonX = w * (0.93f - 0.86f * progress)
                val moonY = horizonBaseY + (peakY - horizonBaseY) * elevation
                val haloScale = 0.90f + 0.20f * elevation

                translate(left = moonX, top = moonY) {
                    scale(scale = haloScale, pivot = Offset.Zero) {
                        drawCircle(
                            brush = haloBrush,
                            radius = haloBaseRadius,
                            center = Offset.Zero,
                            alpha = (0.18f + 0.82f * moonLight) * edgeVisibility
                        )
                    }

                    if (edgeVisibility > 0.01f) {
                        drawCircle(
                            brush = moonDiscBrush,
                            radius = moonRadius,
                            center = Offset.Zero,
                            alpha = edgeVisibility
                        )

                        drawCircle(
                            color = LunarCrater,
                            radius = crater1Radius,
                            center = crater1Center,
                            alpha = 0.45f * edgeVisibility
                        )
                        drawCircle(
                            color = LunarCrater,
                            radius = crater2Radius,
                            center = crater2Center,
                            alpha = 0.35f * edgeVisibility
                        )
                        drawCircle(
                            color = LunarCrater,
                            radius = crater3Radius,
                            center = crater3Center,
                            alpha = 0.30f * edgeVisibility
                        )
                    }
                }

                // Nocturnal rolling hills silhouette drawn over the moon so it rises and sets behind them
                drawPath(path = backHill, color = backHillColor)
                drawPath(path = frontHill, color = LunarFrontHill)
            }
        }
    )
}

@Composable
fun NightSleepHeroCard(
    sleepSummary: NextAlarmSummary?,
    sleepEnabled: Boolean,
    sleepHour: Int,
    sleepMinute: Int,
    onToggleSleep: (Boolean) -> Unit,
    onPickSleepTime: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedSleepTime = remember(sleepHour, sleepMinute) {
        String.format(Locale.ROOT, "%02d:%02d", sleepHour, sleepMinute)
    }

    val skyBrush = remember(sleepEnabled) {
        if (sleepEnabled) {
            Brush.verticalGradient(
                colors = listOf(
                    LunarSkyTop.copy(alpha = 0.78f),
                    LunarSkyMid.copy(alpha = 0.72f),
                    LunarSkyHorizon.copy(alpha = 0.66f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    LunarSkyMid.copy(alpha = 0.54f),
                    LunarSkyHorizon.copy(alpha = 0.48f)
                )
            )
        }
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("night_sleep_hero_card"),
        shape = GlassHeroShape,
        tintColor = LunarSkyMid,
        accentBorderColor = if (sleepEnabled) LunarAccentBorder else LunarTextSecondary.copy(alpha = 0.3f),
        highlighted = sleepEnabled,
        elevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(skyBrush)
                .clickable(onClick = onPickSleepTime)
        ) {
            if (sleepEnabled) {
                CelestialLunarCanvas(modifier = Modifier.matchParentSize())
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
                        checked = sleepEnabled,
                        onCheckedChange = onToggleSleep,
                        modifier = Modifier.testTag("sleep_alarm_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = LunarMoonCore,
                            checkedTrackColor = LunarAccentBorder.copy(alpha = 0.75f),
                            uncheckedThumbColor = LunarTextSecondary,
                            uncheckedTrackColor = LunarSkyTop.copy(alpha = 0.6f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (sleepSummary != null) {
                        val countdown = when {
                            sleepSummary.remainingHours == 0L && sleepSummary.remainingMinutes <= 1L ->
                                "lembra em menos de 1 min"
                            sleepSummary.remainingHours == 0L ->
                                "lembra em ${sleepSummary.remainingMinutes} min"
                            sleepSummary.remainingMinutes == 0L ->
                                "lembra em ${sleepSummary.remainingHours}h"
                            else ->
                                "lembra em ${sleepSummary.remainingHours}h ${sleepSummary.remainingMinutes}min"
                        }

                        Text(
                            text = formattedSleepTime,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = LunarTextPrimary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Todas as noites • $countdown",
                            style = MaterialTheme.typography.bodyLarge,
                            color = LunarTextSecondary
                        )
                    } else {
                        Text(
                            text = "Hora de dormir desativada",
                            style = MaterialTheme.typography.headlineSmall,
                            color = LunarTextSecondary
                        )
                        val sleepPreposition = if (sleepHour == 1) "à" else "às"
                        Text(
                            text = "Ative o botão acima para lembrar todas as noites $sleepPreposition $formattedSleepTime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LunarTextSecondary.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}
