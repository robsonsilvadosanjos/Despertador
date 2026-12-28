package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GlassCardShape
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassPill
import com.example.ui.theme.LunarAccentBorder
import com.example.ui.theme.LunarMoonCore
import com.example.ui.theme.LunarMoonHalo
import com.example.ui.theme.LunarSkyHorizon
import com.example.ui.theme.LunarSkyMid
import com.example.ui.theme.LunarSkyTop
import com.example.ui.theme.LunarStarWhite
import com.example.ui.theme.LunarTextPrimary
import com.example.ui.theme.LunarTextSecondary
import com.example.ui.theme.SolarGold
import java.util.Calendar
import java.util.TimeZone

private val DayInspirationPhrases = listOf(
    "O dia começou com uma nova chance. Faça valer cada momento!",
    "O sol voltou a brilhar — leve sua melhor energia para hoje.",
    "Um novo amanhecer chegou! Pequenos passos criam grandes conquistas.",
    "A luz do dia renova os sonhos. Respire fundo e siga em frente.",
    "Que a claridade deste dia ilumine suas ideias e seus caminhos.",
    "Cada manhã é uma página em branco. Escreva algo que te dê orgulho hoje!"
)

private val NightInspirationPhrases = listOf(
    "A noite chegou para acalmar o ritmo. Você fez o seu melhor hoje!",
    "O sol descansou e as estrelas apareceram. Hora de desacelerar e cuidar de você.",
    "A lua tomou conta do céu — solte o que pesa e abra espaço para a paz.",
    "Mais um dia concluído! Deixe a serenidade da noite renovar suas forças.",
    "Silêncio lá fora, tranquilidade por dentro. Tenha um descanso leve e merecido.",
    "A noite é o abraço suave antes do próximo recomeço. Boa noite!"
)

private data class AmbientStar(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val alpha: Float
)

private val CardAmbientStars = listOf(
    AmbientStar(0.76f, 0.22f, 1.3f, 0.72f),
    AmbientStar(0.84f, 0.14f, 1.7f, 0.85f),
    AmbientStar(0.91f, 0.30f, 1.1f, 0.60f),
    AmbientStar(0.69f, 0.34f, 0.9f, 0.50f),
    AmbientStar(0.88f, 0.52f, 1.2f, 0.55f),
    AmbientStar(0.78f, 0.62f, 0.9f, 0.42f)
)

@Composable
fun DailyInspirationCard(
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    val bahiaTimeZone = remember { TimeZone.getTimeZone("America/Bahia") }
    val (hourOfDay, dayOfYear) = remember(nowMillis, bahiaTimeZone) {
        val calendar = Calendar.getInstance(bahiaTimeZone).apply {
            timeInMillis = nowMillis
        }
        calendar.get(Calendar.HOUR_OF_DAY) to calendar.get(Calendar.DAY_OF_YEAR)
    }

    // Dia: 05:00 até 17:59 | Noite: 18:00 até 04:59
    val isDaytime = hourOfDay in 5..17
    val periodSubtitle = when (hourOfDay) {
        in 5..11 -> "Manhã"
        in 12..17 -> "Tarde"
        in 18..23 -> "Noite"
        else -> "Madrugada"
    }

    val phrases = if (isDaytime) DayInspirationPhrases else NightInspirationPhrases
    var manualOffset by rememberSaveable(isDaytime) { mutableIntStateOf(0) }
    val phraseIndex = (dayOfYear + manualOffset).mod(phrases.size)
    val currentPhrase = phrases[phraseIndex]

    val colorScheme = MaterialTheme.colorScheme

    val backgroundBrush = if (isDaytime) {
        val top = lerp(colorScheme.secondaryContainer, colorScheme.primaryContainer, 0.36f)
        val bottom = colorScheme.primaryContainer
        Brush.verticalGradient(
            colors = listOf(
                top.copy(alpha = 0.52f),
                bottom.copy(alpha = 0.60f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                LunarSkyTop.copy(alpha = 0.80f),
                LunarSkyMid.copy(alpha = 0.74f),
                LunarSkyHorizon.copy(alpha = 0.66f)
            )
        )
    }

    val cardTint = if (isDaytime) colorScheme.primaryContainer else LunarSkyMid
    val accentBorder = if (isDaytime) colorScheme.primary else LunarAccentBorder
    val primaryTextColor = if (isDaytime) colorScheme.onPrimaryContainer else LunarTextPrimary
    val secondaryTextColor = if (isDaytime) {
        colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
    } else {
        LunarTextSecondary
    }
    val iconTint = if (isDaytime) SolarGold else LunarMoonCore
    val iconPillTint = if (isDaytime) {
        colorScheme.primary.copy(alpha = 0.24f)
    } else {
        LunarAccentBorder.copy(alpha = 0.24f)
    }
    val headerLabel = if (isDaytime) "O dia começou" else "A noite chegou"
    val periodIcon = if (isDaytime) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    val ambientGlowColor = if (isDaytime) colorScheme.primary else LunarMoonHalo

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_inspiration_card"),
        shape = GlassCardShape,
        tintColor = cardTint,
        accentBorderColor = accentBorder,
        highlighted = true,
        elevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundBrush)
                .clickable { manualOffset += 1 }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val glowCenter = Offset(w * 0.86f, h * 0.22f)
                    val glowRadius = size.maxDimension * 0.56f
                    val glowBrush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to ambientGlowColor.copy(alpha = if (isDaytime) 0.28f else 0.30f),
                            0.48f to ambientGlowColor.copy(alpha = if (isDaytime) 0.10f else 0.12f),
                            1.00f to Color.Transparent
                        ),
                        center = glowCenter,
                        radius = glowRadius
                    )
                    val starPoints = CardAmbientStars.map { star ->
                        Triple(
                            Offset(w * star.xFraction, h * star.yFraction),
                            star.radiusDp.dp.toPx(),
                            star.alpha
                        )
                    }

                    onDrawBehind {
                        drawCircle(
                            brush = glowBrush,
                            radius = glowRadius,
                            center = glowCenter
                        )
                        if (!isDaytime) {
                            for (i in starPoints.indices) {
                                val (center, radius, alpha) = starPoints[i]
                                drawCircle(
                                    color = LunarStarWhite,
                                    radius = radius,
                                    center = center,
                                    alpha = alpha
                                )
                            }
                        }
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassPill(
                            shape = CircleShape,
                            tintColor = iconPillTint,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = periodIcon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = headerLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = primaryTextColor
                            )
                            Text(
                                text = periodSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = secondaryTextColor
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accentBorder.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedContent(
                    targetState = currentPhrase,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 4 }) togetherWith
                            (fadeOut() + slideOutVertically { -it / 4 })
                    },
                    label = "dailyInspirationPhrase"
                ) { phrase ->
                    Text(
                        text = phrase,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            lineHeight = 24.sp
                        ),
                        color = primaryTextColor
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (isDaytime) {
                        "Toque para outra inspiração do dia"
                    } else {
                        "Toque para outra inspiração da noite"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryTextColor.copy(alpha = 0.80f)
                )
            }
        }
    }
}
