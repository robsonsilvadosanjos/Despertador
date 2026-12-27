package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Fundo atmosférico com orbes luminosos sutis que dão profundidade e refração
 * aos cartões em vidro líquido (Liquid Glass) sem sobrecarregar a GPU.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    accentIntensity: Float = 1f
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val background = MaterialTheme.colorScheme.background
    val isDark = isSystemInDarkTheme()

    val infiniteTransition = rememberInfiniteTransition(label = "liquidBackdrop")
    val drift by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbDrift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = drift * 18.dp.toPx()
                    translationY = -drift * 12.dp.toPx()
                }
                .drawWithCache {
                    val topOrbCenter = Offset(size.width * 0.85f, size.height * 0.14f)
                    val topOrbRadius = size.maxDimension * 0.55f
                    val topOrbAlpha = (if (isDark) 0.24f else 0.22f) * accentIntensity

                    val midOrbCenter = Offset(size.width * 0.12f, size.height * 0.45f)
                    val midOrbRadius = size.maxDimension * 0.48f
                    val midOrbAlpha = (if (isDark) 0.22f else 0.16f) * accentIntensity

                    val bottomOrbCenter = Offset(size.width * 0.72f, size.height * 0.88f)
                    val bottomOrbRadius = size.maxDimension * 0.44f
                    val bottomOrbAlpha = (if (isDark) 0.14f else 0.12f) * accentIntensity

                    val topBrush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = topOrbAlpha), Color.Transparent),
                        center = topOrbCenter,
                        radius = topOrbRadius
                    )
                    val midBrush = Brush.radialGradient(
                        colors = listOf(secondary.copy(alpha = midOrbAlpha), Color.Transparent),
                        center = midOrbCenter,
                        radius = midOrbRadius
                    )
                    val bottomBrush = Brush.radialGradient(
                        colors = listOf(tertiary.copy(alpha = bottomOrbAlpha), Color.Transparent),
                        center = bottomOrbCenter,
                        radius = bottomOrbRadius
                    )

                    onDrawBehind {
                        drawCircle(brush = topBrush, radius = topOrbRadius, center = topOrbCenter)
                        drawCircle(brush = midBrush, radius = midOrbRadius, center = midOrbCenter)
                        drawCircle(brush = bottomBrush, radius = bottomOrbRadius, center = bottomOrbCenter)
                    }
                }
        )
    }
}

/**
 * Superfície estilo Apple Liquid Glass com corpo translúcido, brilho especular
 * diagonal e borda refrativa luminosa (rim highlight).
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color = MaterialTheme.colorScheme.surface,
    accentBorderColor: Color = MaterialTheme.colorScheme.primary,
    highlighted: Boolean = false,
    elevation: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val topBodyAlpha = when {
        highlighted && isDark -> 0.56f
        highlighted -> 0.86f
        isDark -> 0.52f
        else -> 0.82f
    }
    val bottomBodyAlpha = when {
        highlighted && isDark -> 0.34f
        highlighted -> 0.68f
        isDark -> 0.30f
        else -> 0.62f
    }

    val specularTopAlpha = if (isDark) 0.16f else 0.55f
    val rimTopAlpha = if (isDark) 0.34f else 0.85f
    val rimBottomAlpha = if (highlighted) {
        if (isDark) 0.28f else 0.34f
    } else {
        if (isDark) 0.10f else 0.22f
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = rimTopAlpha),
            accentBorderColor.copy(alpha = if (highlighted) 0.38f else 0.18f),
            Color.White.copy(alpha = rimBottomAlpha)
        )
    )

    val glassBodyBrush = Brush.verticalGradient(
        colors = listOf(
            tintColor.copy(alpha = topBodyAlpha),
            tintColor.copy(alpha = bottomBodyAlpha)
        )
    )

    val sheenColor = Color.White.copy(alpha = specularTopAlpha)

    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        shadowElevation = elevation,
        border = BorderStroke(1.2.dp, borderBrush)
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(glassBodyBrush)
                .drawBehind {
                    // Reflexo especular superior característico de vidro líquido
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                sheenColor,
                                Color.White.copy(alpha = specularTopAlpha * 0.25f),
                                Color.Transparent
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width * 0.85f, size.height * 0.65f)
                        )
                    )
                },
            content = content
        )
    }
}

/**
 * Cápsula flutuante em vidro líquido para barras, chips e contadores compactos.
 */
@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    tintColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.36f else 0.88f),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
            Color.White.copy(alpha = if (isDark) 0.12f else 0.35f)
        )
    )

    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            tintColor.copy(alpha = if (isDark) 0.62f else 0.86f),
                            tintColor.copy(alpha = if (isDark) 0.40f else 0.68f)
                        )
                    )
                ),
            content = content
        )
    }
}
