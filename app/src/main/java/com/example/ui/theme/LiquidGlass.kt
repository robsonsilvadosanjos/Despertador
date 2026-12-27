package com.example.ui.theme

import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Formas padrão arredondadas e harmônicas (continuous curvature / squircle)
val GlassCardShape = RoundedCornerShape(30.dp)
val GlassHeroShape = RoundedCornerShape(32.dp)
val GlassDialogShape = RoundedCornerShape(32.dp)
val GlassNestedShape = RoundedCornerShape(20.dp)
val GlassPillShape = RoundedCornerShape(50)

// Textura micro-fosca fina em cache global (~36 KB, zero alocação por quadro)
private val FrostedGrainShaderBrush: Brush by lazy {
    val size = 96
    val pixels = IntArray(size * size)
    var seed = 0x5F3759DF
    for (i in pixels.indices) {
        seed = seed * 1664525 + 1013904223
        val v = (seed ushr 24) and 0xFF
        val isBright = (v and 0x01) == 0
        val alpha = if (isBright) (v % 8) + 2 else (v % 6) + 2
        val rgb = if (isBright) 0xFF else 0x00
        pixels[i] = (alpha shl 24) or (rgb shl 16) or (rgb shl 8) or rgb
    }
    val bitmap = Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    ShaderBrush(ImageShader(bitmap.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
}

@Composable
fun adaptiveFrostedSheetContainerColor(
    tintColor: Color = MaterialTheme.colorScheme.surface
): Color {
    val isDark = isSystemInDarkTheme()
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val base = if (isDark) {
        lerp(tintColor, primaryContainer, 0.14f)
    } else {
        lerp(Color.White, lerp(tintColor, primaryContainer, 0.25f), 0.32f)
    }
    return base.copy(alpha = if (isDark) 0.78f else 0.84f)
}

@Composable
fun adaptiveFrostedScrimColor(): Color {
    val isDark = isSystemInDarkTheme()
    return Color.Black.copy(alpha = if (isDark) 0.48f else 0.24f)
}

@Composable
fun AdaptiveFrostedDragHandle() {
    val isDark = isSystemInDarkTheme()
    val handleColor = if (isDark) {
        Color.White.copy(alpha = 0.34f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f)
    }
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .size(width = 38.dp, height = 4.dp)
            .clip(GlassPillShape)
            .background(handleColor)
    )
}

/**
 * Fundo atmosférico otimizado com gradiente de difusão suave (curva gaussiana em
 * múltiplos pontos sem passagem cara de blur offscreen) para alimentar a
 * refração e a vibrância do Vidro Fosco Adaptativo em 60–120 fps.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    accentIntensity: Float = 1f
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val background = MaterialTheme.colorScheme.background
    val isDark = isSystemInDarkTheme()

    val infiniteTransition = rememberInfiniteTransition(label = "liquidBackdrop")
    val driftState = infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbDrift"
    )

    val ambientBackdropBrush = remember(background, primaryContainer, primary, isDark) {
        val topWash = lerp(background, primaryContainer, if (isDark) 0.18f else 0.28f)
        val bottomWash = lerp(background, primary, if (isDark) 0.10f else 0.10f)
        Brush.verticalGradient(
            colors = listOf(topWash, background, bottomWash)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ambientBackdropBrush)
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

                    val topOrbCenter = Offset(w * 0.80f, h * 0.14f)
                    val topOrbRadius = maxD * 0.68f
                    val topOrbAlpha = ((if (isDark) 0.34f else 0.28f) * accentIntensity).coerceIn(0f, 0.65f)

                    val midOrbCenter = Offset(w * 0.10f, h * 0.44f)
                    val midOrbRadius = maxD * 0.60f
                    val midOrbAlpha = ((if (isDark) 0.28f else 0.22f) * accentIntensity).coerceIn(0f, 0.55f)

                    val lowerOrbCenter = Offset(w * 0.80f, h * 0.80f)
                    val lowerOrbRadius = maxD * 0.58f
                    val lowerOrbAlpha = ((if (isDark) 0.24f else 0.18f) * accentIntensity).coerceIn(0f, 0.48f)

                    val coreGlowCenter = Offset(w * 0.36f, h * 0.22f)
                    val coreGlowRadius = maxD * 0.48f
                    val coreGlowAlpha = ((if (isDark) 0.16f else 0.18f) * accentIntensity).coerceIn(0f, 0.40f)

                    // Paradas em curva suave para difusão contínua sem banding nem custo de blur
                    val topBrush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to primary.copy(alpha = topOrbAlpha),
                            0.30f to primary.copy(alpha = topOrbAlpha * 0.64f),
                            0.62f to primary.copy(alpha = topOrbAlpha * 0.20f),
                            1.00f to Color.Transparent
                        ),
                        center = topOrbCenter,
                        radius = topOrbRadius
                    )
                    val midBrush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to secondary.copy(alpha = midOrbAlpha),
                            0.32f to secondary.copy(alpha = midOrbAlpha * 0.58f),
                            0.65f to secondary.copy(alpha = midOrbAlpha * 0.16f),
                            1.00f to Color.Transparent
                        ),
                        center = midOrbCenter,
                        radius = midOrbRadius
                    )
                    val lowerBrush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to tertiary.copy(alpha = lowerOrbAlpha),
                            0.35f to tertiary.copy(alpha = lowerOrbAlpha * 0.52f),
                            0.70f to tertiary.copy(alpha = lowerOrbAlpha * 0.14f),
                            1.00f to Color.Transparent
                        ),
                        center = lowerOrbCenter,
                        radius = lowerOrbRadius
                    )
                    val coreBrush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to primaryContainer.copy(alpha = coreGlowAlpha),
                            0.45f to primaryContainer.copy(alpha = coreGlowAlpha * 0.35f),
                            1.00f to Color.Transparent
                        ),
                        center = coreGlowCenter,
                        radius = coreGlowRadius
                    )

                    onDrawBehind {
                        drawCircle(brush = topBrush, radius = topOrbRadius, center = topOrbCenter)
                        drawCircle(brush = midBrush, radius = midOrbRadius, center = midOrbCenter)
                        drawCircle(brush = lowerBrush, radius = lowerOrbRadius, center = lowerOrbCenter)
                        drawCircle(brush = coreBrush, radius = coreGlowRadius, center = coreGlowCenter)
                    }
                }
        )
    }
}

/**
 * Cartão em Vidro Fosco Adaptativo estilo Apple:
 * - Corpo translúcido adaptativo à luminância (cristal claro no modo dia / obsidiana fosca no escuro)
 * - Micro-textura acetinada em ShaderBrush único
 * - Reflexo especular convexo e chanfro luminoso interno (inner hairline bevel) seguindo o formato real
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
    val isSurfaceDark = isDark || tintColor.luminance() < 0.24f

    val adaptiveTint = if (isSurfaceDark) {
        lerp(tintColor, accentBorderColor, if (highlighted) 0.13f else 0.06f)
    } else {
        val frostBase = lerp(Color.White, tintColor, 0.56f)
        lerp(frostBase, accentBorderColor, if (highlighted) 0.08f else 0.03f)
    }

    val topBodyAlpha = when {
        highlighted && isSurfaceDark -> 0.58f
        highlighted -> 0.78f
        isSurfaceDark -> 0.48f
        else -> 0.70f
    }
    val bottomBodyAlpha = when {
        highlighted && isSurfaceDark -> 0.40f
        highlighted -> 0.60f
        isSurfaceDark -> 0.34f
        else -> 0.52f
    }

    val outerRimBrush = remember(accentBorderColor, highlighted, isSurfaceDark) {
        if (isSurfaceDark) {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = 0.38f),
                    0.42f to accentBorderColor.copy(alpha = if (highlighted) 0.44f else 0.20f),
                    0.78f to Color.White.copy(alpha = 0.08f),
                    1.00f to Color.White.copy(alpha = if (highlighted) 0.24f else 0.14f)
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        } else {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = 0.96f),
                    0.45f to accentBorderColor.copy(alpha = if (highlighted) 0.38f else 0.18f),
                    0.82f to Color.White.copy(alpha = 0.45f),
                    1.00f to Color.White.copy(alpha = 0.78f)
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        }
    }

    val borderStroke = remember(outerRimBrush) {
        BorderStroke(1.dp, outerRimBrush)
    }

    val specularAlpha = if (isSurfaceDark) 0.14f else 0.46f
    val frostGrainAlpha = if (isSurfaceDark) 0.34f else 0.26f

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
                .drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)

                    val bodyBrush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to adaptiveTint.copy(alpha = topBodyAlpha),
                            0.50f to adaptiveTint.copy(alpha = (topBodyAlpha + bottomBodyAlpha) * 0.5f),
                            1.00f to adaptiveTint.copy(alpha = bottomBodyAlpha)
                        ),
                        startY = 0f,
                        endY = h
                    )

                    // Reflexo óptico superior e cáustica suave inferior
                    val refractionSheen = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = specularAlpha),
                            0.26f to Color.White.copy(alpha = specularAlpha * 0.28f),
                            0.65f to Color.Transparent,
                            1.00f to accentBorderColor.copy(alpha = if (highlighted) 0.10f else 0.04f)
                        ),
                        start = Offset.Zero,
                        end = Offset(w * 0.92f, h * 0.85f)
                    )

                    // Chanfro luminoso interno (efeito espessura de vidro Apple)
                    val outline = shape.createOutline(size, layoutDirection, this)
                    val innerBevelBrush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = if (isSurfaceDark) 0.24f else 0.72f),
                            0.35f to Color.Transparent,
                            0.72f to Color.Transparent,
                            1.00f to Color.White.copy(alpha = if (isSurfaceDark) 0.10f else 0.34f)
                        ),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val innerStroke = Stroke(width = 1.5.dp.toPx())

                    onDrawBehind {
                        drawRect(brush = bodyBrush)
                        drawRect(brush = FrostedGrainShaderBrush, alpha = frostGrainAlpha)
                        drawRect(brush = refractionSheen)
                        drawOutline(
                            outline = outline,
                            brush = innerBevelBrush,
                            style = innerStroke
                        )
                    }
                },
            content = content
        )
    }
}

/**
 * Pílula em Vidro Fosco Adaptativo estilo Apple para barra flutuante, relógio e botões.
 */
@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    shape: Shape = GlassPillShape,
    tintColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val isSurfaceDark = isDark || tintColor.luminance() < 0.24f
    val primary = MaterialTheme.colorScheme.primary

    val adaptiveTint = if (isSurfaceDark) {
        lerp(tintColor, primary, 0.10f)
    } else {
        lerp(Color.White, tintColor, 0.58f)
    }

    val borderBrush = remember(primary, isSurfaceDark) {
        if (isSurfaceDark) {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = 0.42f),
                    0.50f to primary.copy(alpha = 0.22f),
                    1.00f to Color.White.copy(alpha = 0.16f)
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        } else {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = 0.95f),
                    0.50f to primary.copy(alpha = 0.18f),
                    1.00f to Color.White.copy(alpha = 0.62f)
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        }
    }

    val borderStroke = remember(borderBrush) {
        BorderStroke(1.dp, borderBrush)
    }

    val topAlpha = if (isSurfaceDark) 0.58f else 0.78f
    val bottomAlpha = if (isSurfaceDark) 0.40f else 0.58f
    val frostHighlightAlpha = if (isSurfaceDark) 0.14f else 0.38f
    val frostGrainAlpha = if (isSurfaceDark) 0.32f else 0.24f

    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 5.dp,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)

                    val bodyBrush = Brush.verticalGradient(
                        colors = listOf(
                            adaptiveTint.copy(alpha = topAlpha),
                            adaptiveTint.copy(alpha = bottomAlpha)
                        ),
                        startY = 0f,
                        endY = h
                    )
                    val crownSheen = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = frostHighlightAlpha),
                            0.46f to Color.Transparent
                        ),
                        startY = 0f,
                        endY = h
                    )
                    val outline = shape.createOutline(size, layoutDirection, this)
                    val innerBevelBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isSurfaceDark) 0.26f else 0.74f),
                            Color.Transparent,
                            Color.White.copy(alpha = if (isSurfaceDark) 0.08f else 0.26f)
                        ),
                        startY = 0f,
                        endY = h
                    )
                    val innerStroke = Stroke(width = 1.25.dp.toPx())

                    onDrawBehind {
                        drawRect(brush = bodyBrush)
                        drawRect(brush = FrostedGrainShaderBrush, alpha = frostGrainAlpha)
                        drawRect(brush = crownSheen)
                        drawOutline(
                            outline = outline,
                            brush = innerBevelBrush,
                            style = innerStroke
                        )
                    }
                },
            content = content
        )
    }
}
