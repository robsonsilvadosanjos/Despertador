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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BedtimeOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.NextAlarmSummary
import com.example.ui.theme.GlassHeroShape
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassPill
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
    val moonProgress by lunarTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "moonArcProgress"
    )
    val twinklePhase by lunarTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starTwinkle"
    )

    Box(
        modifier = modifier.drawWithCache {
            val backHill = Path().apply {
                moveTo(0f, size.height * 0.80f)
                quadraticTo(
                    size.width * 0.30f,
                    size.height * 0.66f,
                    size.width * 0.65f,
                    size.height * 0.82f
                )
                quadraticTo(
                    size.width * 0.86f,
                    size.height * 0.90f,
                    size.width,
                    size.height * 0.74f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            val frontHill = Path().apply {
                moveTo(0f, size.height * 0.90f)
                quadraticTo(
                    size.width * 0.50f,
                    size.height * 0.76f,
                    size.width,
                    size.height * 0.88f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            val moonRadius = 15.dp.toPx()
            val starPoints = NightStars.map { spec ->
                Triple(
                    Offset(size.width * spec.xFraction, size.height * spec.yFraction),
                    spec.radiusDp.dp.toPx(),
                    spec.phase
                )
            }

            onDrawBehind {
                // Twinkling stars
                val phase = twinklePhase
                for ((center, radius, starPhase) in starPoints) {
                    val twinkle = (0.45f + 0.55f * ((sin(phase + starPhase) + 1f) * 0.5f))
                    drawCircle(
                        color = LunarStarWhite.copy(alpha = twinkle * 0.88f),
                        radius = radius,
                        center = center
                    )
                }

                // Moon arc gliding smoothly from side to side
                val progress = moonProgress
                val elevation = sin(progress * PI).toFloat().coerceIn(0f, 1f)
                val moonX = size.width * (0.12f + 0.76f * progress)
                val baseY = size.height * 0.56f
                val peakY = size.height * 0.24f
                val moonY = baseY + (peakY - baseY) * elevation
                val moonCenter = Offset(moonX, moonY)

                // Wide soft moonlight atmosphere
                val haloRadius = moonRadius * 4.2f
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to LunarMoonHalo.copy(alpha = 0.34f),
                            0.42f to LunarMoonHalo.copy(alpha = 0.14f),
                            1.0f to Color.Transparent
                        ),
                        center = moonCenter,
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = moonCenter
                )

                // Moon disc with luminous gradient
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LunarMoonCore, LunarMoonShade),
                        center = Offset(
                            moonCenter.x - moonRadius * 0.28f,
                            moonCenter.y - moonRadius * 0.28f
                        ),
                        radius = moonRadius * 1.4f
                    ),
                    radius = moonRadius,
                    center = moonCenter
                )

                // Subtle craters
                drawCircle(
                    color = LunarCrater.copy(alpha = 0.45f),
                    radius = moonRadius * 0.19f,
                    center = Offset(moonCenter.x - moonRadius * 0.26f, moonCenter.y - moonRadius * 0.12f)
                )
                drawCircle(
                    color = LunarCrater.copy(alpha = 0.35f),
                    radius = moonRadius * 0.13f,
                    center = Offset(moonCenter.x + moonRadius * 0.24f, moonCenter.y + moonRadius * 0.22f)
                )
                drawCircle(
                    color = LunarCrater.copy(alpha = 0.30f),
                    radius = moonRadius * 0.09f,
                    center = Offset(moonCenter.x + moonRadius * 0.16f, moonCenter.y - moonRadius * 0.32f)
                )

                // Nocturnal rolling hills silhouette
                drawPath(path = backHill, color = LunarBackHill.copy(alpha = 0.72f))
                drawPath(path = frontHill, color = LunarFrontHill.copy(alpha = 0.86f))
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
    sleepMessage: String,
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
                colors = listOf(LunarSkyTop, LunarSkyMid, LunarSkyHorizon)
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    LunarSkyMid.copy(alpha = 0.72f),
                    LunarSkyHorizon.copy(alpha = 0.65f)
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassPill(
                        shape = CircleShape,
                        tintColor = LunarSkyHorizon,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (sleepEnabled) Icons.Rounded.Bedtime else Icons.Rounded.BedtimeOff,
                                contentDescription = null,
                                tint = if (sleepEnabled) LunarMoonCore else LunarTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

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

                Column {
                    Text(
                        text = formattedSleepTime,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (sleepEnabled) LunarTextPrimary else LunarTextSecondary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val subtitle = if (sleepSummary != null) {
                        val countdown = when {
                            sleepSummary.remainingHours == 0L && sleepSummary.remainingMinutes <= 1L ->
                                "em menos de 1 min"
                            sleepSummary.remainingHours == 0L ->
                                "em ${sleepSummary.remainingMinutes} min"
                            sleepSummary.remainingMinutes == 0L ->
                                "em ${sleepSummary.remainingHours}h"
                            else ->
                                "em ${sleepSummary.remainingHours}h ${sleepSummary.remainingMinutes}min"
                        }
                        "$sleepMessage • $countdown"
                    } else {
                        "$sleepMessage (desativado)"
                    }

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = LunarTextSecondary
                    )
                }
            }
        }
    }
}
