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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Formas padrão arredondadas e harmônicas (continuous curvature / squircle)
val GlassCardShape = RoundedCornerShape(30.dp)
val GlassHeroShape = RoundedCornerShape(32.dp)
val GlassDialogShape = RoundedCornerShape(32.dp)
val GlassNestedShape = RoundedCornerShape(20.dp)
val GlassPillShape = RoundedCornerShape(50)

/**
 * Fundo atmosférico com orbes luminosos dinâmicos de alta profundidade e refração
 * óptica líquida (Liquid Glass) otimizado com drawWithCache para taxa de quadros perfeita.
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
    val driftState = infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = FastOutSlowInEasing),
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
                    val drift = driftState.value
                    translationX = drift * 22.dp.toPx()
                    translationY = -drift * 14.dp.toPx()
                }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val maxD = size.maxDimension

                    val topOrbCenter = Offset(w * 0.82f, h * 0.12f)
                    val topOrbRadius = maxD * 0.58f
                    val topOrbAlpha = (if (isDark) 0.28f else 0.24f) * accentIntensity

                    val midOrbCenter = Offset(w * 0.10f, h * 0.42f)
                    val midOrbRadius = maxD * 0.50f
                    val midOrbAlpha = (if (isDark) 0.24f else 0.18f) * accentIntensity

                    val bottomOrbCenter = Offset(w * 0.75f, h * 0.86f)
                    val bottomOrbRadius = maxD * 0.48f
                    val bottomOrbAlpha = (if (isDark) 0.18f else 0.14f) * accentIntensity

                    val topBrush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = topOrbAlpha),
                            primary.copy(alpha = topOrbAlpha * 0.35f),
                            Color.Transparent
                        ),
                        center = topOrbCenter,
                        radius = topOrbRadius
                    )
                    val midBrush = Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = midOrbAlpha),
                            secondary.copy(alpha = midOrbAlpha * 0.30f),
                            Color.Transparent
                        ),
                        center = midOrbCenter,
                        radius = midOrbRadius
                    )
                    val bottomBrush = Brush.radialGradient(
                        colors = listOf(
                            tertiary.copy(alpha = bottomOrbAlpha),
                            Color.Transparent
                        ),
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
 * Cartão estilo Apple Liquid Glass aprimorado: curvatura contínua suavizada,
 * reflexo de refração especular no topo e borda de vidro multifásica fosca.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = GlassCardShape,
    tintColor: Color = MaterialTheme.colorScheme.surface,
    accentBorderColor: Color = MaterialTheme.colorScheme.primary,
    highlighted: Boolean = false,
    elevation: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()

    val topBodyAlpha = when {
        highlighted && isDark -> 0.60f
        highlighted -> 0.88f
        isDark -> 0.54f
        else -> 0.84f
    }
    val bottomBodyAlpha = when {
        highlighted && isDark -> 0.36f
        highlighted -> 0.70f
        isDark -> 0.32f
        else -> 0.64f
    }

    val rimTopAlpha = if (isDark) 0.42f else 0.90f
    val rimBottomAlpha = if (highlighted) {
        if (isDark) 0.32f else 0.40f
    } else {
        if (isDark) 0.12f else 0.25f
    }
    val specularAlpha = if (isDark) 0.18f else 0.50f

    val borderBrush = remember(accentBorderColor, highlighted, isDark, rimTopAlpha, rimBottomAlpha) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = rimTopAlpha),
                accentBorderColor.copy(alpha = if (highlighted) 0.45f else 0.22f),
                Color.White.copy(alpha = rimBottomAlpha)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }

    val borderStroke = remember(borderBrush) {
        BorderStroke(1.2.dp, borderBrush)
    }

    val glassBodyBrush = remember(tintColor, topBodyAlpha, bottomBodyAlpha) {
        Brush.verticalGradient(
            colors = listOf(
                tintColor.copy(alpha = topBodyAlpha),
                tintColor.copy(alpha = bottomBodyAlpha)
            )
        )
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        shadowElevation = elevation,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(glassBodyBrush)
                .drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val sheenBrush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = specularAlpha),
                            0.35f to Color.White.copy(alpha = specularAlpha * 0.28f),
                            0.70f to Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(w * 0.85f, h * 0.65f)
                    )

                    val topGlowBrush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = specularAlpha * 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.30f, 0f),
                        radius = (w * 0.55f).coerceAtLeast(1f)
                    )

                    onDrawBehind {
                        drawRect(brush = sheenBrush)
                        drawRect(brush = topGlowBrush)
                    }
                },
            content = content
        )
    }
}

/**
 * Pílula em vidro líquido para botões e contadores compactos com curvatura orgânica.
 */
@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    shape: Shape = GlassPillShape,
    tintColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()

    val borderBrush = remember(isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.40f else 0.90f),
                Color.White.copy(alpha = if (isDark) 0.15f else 0.35f)
            ),
            start = Offset(0f, 0f),
            end = Offset(0f, Float.POSITIVE_INFINITY)
        )
    }

    val borderStroke = remember(borderBrush) {
        BorderStroke(1.dp, borderBrush)
    }

    val bodyBrush = remember(tintColor, isDark) {
        Brush.verticalGradient(
            colors = listOf(
                tintColor.copy(alpha = if (isDark) 0.65f else 0.88f),
                tintColor.copy(alpha = if (isDark) 0.42f else 0.70f)
            )
        )
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 4.dp,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(bodyBrush),
            content = content
        )
    }
}
