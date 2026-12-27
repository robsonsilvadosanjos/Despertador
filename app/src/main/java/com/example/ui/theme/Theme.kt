package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.example.AppThemeStyle

private val SunsetDarkColorScheme = darkColorScheme(
    primary = DarkSunrisePrimary,
    onPrimary = DarkSunriseOnPrimary,
    primaryContainer = DarkSunrisePrimaryContainer,
    onPrimaryContainer = DarkSunriseOnPrimaryContainer,
    secondary = DarkDuskSecondary,
    onSecondary = DarkDuskOnSecondary,
    secondaryContainer = DarkDuskSecondaryContainer,
    onSecondaryContainer = DarkDuskOnSecondaryContainer,
    tertiary = DarkSageTertiary,
    onTertiary = DarkSageOnTertiary,
    tertiaryContainer = DarkSageTertiaryContainer,
    onTertiaryContainer = DarkSageOnTertiaryContainer,
    background = NightBackground,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant
)

private val SunsetLightColorScheme = lightColorScheme(
    primary = SunrisePrimary,
    onPrimary = SunriseOnPrimary,
    primaryContainer = SunrisePrimaryContainer,
    onPrimaryContainer = SunriseOnPrimaryContainer,
    secondary = DuskSecondary,
    onSecondary = DuskOnSecondary,
    secondaryContainer = DuskSecondaryContainer,
    onSecondaryContainer = DuskOnSecondaryContainer,
    tertiary = SageTertiary,
    onTertiary = SageOnTertiary,
    tertiaryContainer = SageTertiaryContainer,
    onTertiaryContainer = SageOnTertiaryContainer,
    background = WarmBackground,
    onBackground = WarmOnSurface,
    surface = WarmSurface,
    onSurface = WarmOnSurface,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmOnSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val OceanDarkColorScheme = darkColorScheme(
    primary = OceanDarkPrimary,
    onPrimary = OceanDarkOnPrimary,
    primaryContainer = OceanDarkPrimaryContainer,
    onPrimaryContainer = OceanDarkOnPrimaryContainer,
    secondary = OceanDarkSecondary,
    onSecondary = OceanDarkOnSecondary,
    secondaryContainer = OceanDarkSecondaryContainer,
    onSecondaryContainer = OceanDarkOnSecondaryContainer,
    tertiary = OceanDarkTertiary,
    onTertiary = OceanDarkOnTertiary,
    tertiaryContainer = OceanDarkTertiaryContainer,
    onTertiaryContainer = OceanDarkOnTertiaryContainer,
    background = OceanDarkBackground,
    onBackground = OceanDarkOnSurface,
    surface = OceanDarkSurface,
    onSurface = OceanDarkOnSurface,
    surfaceVariant = OceanDarkSurfaceVariant,
    onSurfaceVariant = OceanDarkOnSurfaceVariant,
    outline = OceanDarkOutline,
    outlineVariant = OceanDarkOutlineVariant
)

private val OceanLightColorScheme = lightColorScheme(
    primary = OceanLightPrimary,
    onPrimary = OceanLightOnPrimary,
    primaryContainer = OceanLightPrimaryContainer,
    onPrimaryContainer = OceanLightOnPrimaryContainer,
    secondary = OceanLightSecondary,
    onSecondary = OceanLightOnSecondary,
    secondaryContainer = OceanLightSecondaryContainer,
    onSecondaryContainer = OceanLightOnSecondaryContainer,
    tertiary = OceanLightTertiary,
    onTertiary = OceanLightOnTertiary,
    tertiaryContainer = OceanLightTertiaryContainer,
    onTertiaryContainer = OceanLightOnTertiaryContainer,
    background = OceanLightBackground,
    onBackground = OceanLightOnSurface,
    surface = OceanLightSurface,
    onSurface = OceanLightOnSurface,
    surfaceVariant = OceanLightSurfaceVariant,
    onSurfaceVariant = OceanLightOnSurfaceVariant,
    outline = OceanLightOutline,
    outlineVariant = OceanLightOutlineVariant
)

private val ForestDarkColorScheme = darkColorScheme(
    primary = ForestDarkPrimary,
    onPrimary = ForestDarkOnPrimary,
    primaryContainer = ForestDarkPrimaryContainer,
    onPrimaryContainer = ForestDarkOnPrimaryContainer,
    secondary = ForestDarkSecondary,
    onSecondary = ForestDarkOnSecondary,
    secondaryContainer = ForestDarkSecondaryContainer,
    onSecondaryContainer = ForestDarkOnSecondaryContainer,
    tertiary = ForestDarkTertiary,
    onTertiary = ForestDarkOnTertiary,
    tertiaryContainer = ForestDarkTertiaryContainer,
    onTertiaryContainer = ForestDarkOnTertiaryContainer,
    background = ForestDarkBackground,
    onBackground = ForestDarkOnSurface,
    surface = ForestDarkSurface,
    onSurface = ForestDarkOnSurface,
    surfaceVariant = ForestDarkSurfaceVariant,
    onSurfaceVariant = ForestDarkOnSurfaceVariant,
    outline = ForestDarkOutline,
    outlineVariant = ForestDarkOutlineVariant
)

private val ForestLightColorScheme = lightColorScheme(
    primary = ForestLightPrimary,
    onPrimary = ForestLightOnPrimary,
    primaryContainer = ForestLightPrimaryContainer,
    onPrimaryContainer = ForestLightOnPrimaryContainer,
    secondary = ForestLightSecondary,
    onSecondary = ForestLightOnSecondary,
    secondaryContainer = ForestLightSecondaryContainer,
    onSecondaryContainer = ForestLightOnSecondaryContainer,
    tertiary = ForestLightTertiary,
    onTertiary = ForestLightOnTertiary,
    tertiaryContainer = ForestLightTertiaryContainer,
    onTertiaryContainer = ForestLightOnTertiaryContainer,
    background = ForestLightBackground,
    onBackground = ForestLightOnSurface,
    surface = ForestLightSurface,
    onSurface = ForestLightOnSurface,
    surfaceVariant = ForestLightSurfaceVariant,
    onSurfaceVariant = ForestLightOnSurfaceVariant,
    outline = ForestLightOutline,
    outlineVariant = ForestLightOutlineVariant
)

@Composable
fun MyApplicationTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.POR_DO_SOL,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeStyle) {
        AppThemeStyle.POR_DO_SOL -> if (darkTheme) SunsetDarkColorScheme else SunsetLightColorScheme
        AppThemeStyle.OCEANO -> if (darkTheme) OceanDarkColorScheme else OceanLightColorScheme
        AppThemeStyle.FLORESTA -> if (darkTheme) ForestDarkColorScheme else ForestLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
