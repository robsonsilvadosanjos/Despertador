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

private val WinterDarkColorScheme = darkColorScheme(
    primary = WinterDarkPrimary,
    onPrimary = WinterDarkOnPrimary,
    primaryContainer = WinterDarkPrimaryContainer,
    onPrimaryContainer = WinterDarkOnPrimaryContainer,
    secondary = WinterDarkSecondary,
    onSecondary = WinterDarkOnSecondary,
    secondaryContainer = WinterDarkSecondaryContainer,
    onSecondaryContainer = WinterDarkOnSecondaryContainer,
    tertiary = WinterDarkTertiary,
    onTertiary = WinterDarkOnTertiary,
    tertiaryContainer = WinterDarkTertiaryContainer,
    onTertiaryContainer = WinterDarkOnTertiaryContainer,
    background = WinterDarkBackground,
    onBackground = WinterDarkOnSurface,
    surface = WinterDarkSurface,
    onSurface = WinterDarkOnSurface,
    surfaceVariant = WinterDarkSurfaceVariant,
    onSurfaceVariant = WinterDarkOnSurfaceVariant,
    outline = WinterDarkOutline,
    outlineVariant = WinterDarkOutlineVariant
)

private val WinterLightColorScheme = lightColorScheme(
    primary = WinterLightPrimary,
    onPrimary = WinterLightOnPrimary,
    primaryContainer = WinterLightPrimaryContainer,
    onPrimaryContainer = WinterLightOnPrimaryContainer,
    secondary = WinterLightSecondary,
    onSecondary = WinterLightOnSecondary,
    secondaryContainer = WinterLightSecondaryContainer,
    onSecondaryContainer = WinterLightOnSecondaryContainer,
    tertiary = WinterLightTertiary,
    onTertiary = WinterLightOnTertiary,
    tertiaryContainer = WinterLightTertiaryContainer,
    onTertiaryContainer = WinterLightOnTertiaryContainer,
    background = WinterLightBackground,
    onBackground = WinterLightOnSurface,
    surface = WinterLightSurface,
    onSurface = WinterLightOnSurface,
    surfaceVariant = WinterLightSurfaceVariant,
    onSurfaceVariant = WinterLightOnSurfaceVariant,
    outline = WinterLightOutline,
    outlineVariant = WinterLightOutlineVariant
)

private val CrystalDarkColorScheme = darkColorScheme(
    primary = CrystalDarkPrimary,
    onPrimary = CrystalDarkOnPrimary,
    primaryContainer = CrystalDarkPrimaryContainer,
    onPrimaryContainer = CrystalDarkOnPrimaryContainer,
    secondary = CrystalDarkSecondary,
    onSecondary = CrystalDarkOnSecondary,
    secondaryContainer = CrystalDarkSecondaryContainer,
    onSecondaryContainer = CrystalDarkOnSecondaryContainer,
    tertiary = CrystalDarkTertiary,
    onTertiary = CrystalDarkOnTertiary,
    tertiaryContainer = CrystalDarkTertiaryContainer,
    onTertiaryContainer = CrystalDarkOnTertiaryContainer,
    background = CrystalDarkBackground,
    onBackground = CrystalDarkOnSurface,
    surface = CrystalDarkSurface,
    onSurface = CrystalDarkOnSurface,
    surfaceVariant = CrystalDarkSurfaceVariant,
    onSurfaceVariant = CrystalDarkOnSurfaceVariant,
    outline = CrystalDarkOutline,
    outlineVariant = CrystalDarkOutlineVariant
)

private val CrystalLightColorScheme = lightColorScheme(
    primary = CrystalLightPrimary,
    onPrimary = CrystalLightOnPrimary,
    primaryContainer = CrystalLightPrimaryContainer,
    onPrimaryContainer = CrystalLightOnPrimaryContainer,
    secondary = CrystalLightSecondary,
    onSecondary = CrystalLightOnSecondary,
    secondaryContainer = CrystalLightSecondaryContainer,
    onSecondaryContainer = CrystalLightOnSecondaryContainer,
    tertiary = CrystalLightTertiary,
    onTertiary = CrystalLightOnTertiary,
    tertiaryContainer = CrystalLightTertiaryContainer,
    onTertiaryContainer = CrystalLightOnTertiaryContainer,
    background = CrystalLightBackground,
    onBackground = CrystalLightOnSurface,
    surface = CrystalLightSurface,
    onSurface = CrystalLightOnSurface,
    surfaceVariant = CrystalLightSurfaceVariant,
    onSurfaceVariant = CrystalLightOnSurfaceVariant,
    outline = CrystalLightOutline,
    outlineVariant = CrystalLightOutlineVariant
)

private val LavaDarkColorScheme = darkColorScheme(
    primary = LavaDarkPrimary,
    onPrimary = LavaDarkOnPrimary,
    primaryContainer = LavaDarkPrimaryContainer,
    onPrimaryContainer = LavaDarkOnPrimaryContainer,
    secondary = LavaDarkSecondary,
    onSecondary = LavaDarkOnSecondary,
    secondaryContainer = LavaDarkSecondaryContainer,
    onSecondaryContainer = LavaDarkOnSecondaryContainer,
    tertiary = LavaDarkTertiary,
    onTertiary = LavaDarkOnTertiary,
    tertiaryContainer = LavaDarkTertiaryContainer,
    onTertiaryContainer = LavaDarkOnTertiaryContainer,
    background = LavaDarkBackground,
    onBackground = LavaDarkOnSurface,
    surface = LavaDarkSurface,
    onSurface = LavaDarkOnSurface,
    surfaceVariant = LavaDarkSurfaceVariant,
    onSurfaceVariant = LavaDarkOnSurfaceVariant,
    outline = LavaDarkOutline,
    outlineVariant = LavaDarkOutlineVariant
)

private val LavaLightColorScheme = lightColorScheme(
    primary = LavaLightPrimary,
    onPrimary = LavaLightOnPrimary,
    primaryContainer = LavaLightPrimaryContainer,
    onPrimaryContainer = LavaLightOnPrimaryContainer,
    secondary = LavaLightSecondary,
    onSecondary = LavaLightOnSecondary,
    secondaryContainer = LavaLightSecondaryContainer,
    onSecondaryContainer = LavaLightOnSecondaryContainer,
    tertiary = LavaLightTertiary,
    onTertiary = LavaLightOnTertiary,
    tertiaryContainer = LavaLightTertiaryContainer,
    onTertiaryContainer = LavaLightOnTertiaryContainer,
    background = LavaLightBackground,
    onBackground = LavaLightOnSurface,
    surface = LavaLightSurface,
    onSurface = LavaLightOnSurface,
    surfaceVariant = LavaLightSurfaceVariant,
    onSurfaceVariant = LavaLightOnSurfaceVariant,
    outline = LavaLightOutline,
    outlineVariant = LavaLightOutlineVariant
)

private val AuroraDarkColorScheme = darkColorScheme(
    primary = AuroraDarkPrimary,
    onPrimary = AuroraDarkOnPrimary,
    primaryContainer = AuroraDarkPrimaryContainer,
    onPrimaryContainer = AuroraDarkOnPrimaryContainer,
    secondary = AuroraDarkSecondary,
    onSecondary = AuroraDarkOnSecondary,
    secondaryContainer = AuroraDarkSecondaryContainer,
    onSecondaryContainer = AuroraDarkOnSecondaryContainer,
    tertiary = AuroraDarkTertiary,
    onTertiary = AuroraDarkOnTertiary,
    tertiaryContainer = AuroraDarkTertiaryContainer,
    onTertiaryContainer = AuroraDarkOnTertiaryContainer,
    background = AuroraDarkBackground,
    onBackground = AuroraDarkOnSurface,
    surface = AuroraDarkSurface,
    onSurface = AuroraDarkOnSurface,
    surfaceVariant = AuroraDarkSurfaceVariant,
    onSurfaceVariant = AuroraDarkOnSurfaceVariant,
    outline = AuroraDarkOutline,
    outlineVariant = AuroraDarkOutlineVariant
)

private val AuroraLightColorScheme = lightColorScheme(
    primary = AuroraLightPrimary,
    onPrimary = AuroraLightOnPrimary,
    primaryContainer = AuroraLightPrimaryContainer,
    onPrimaryContainer = AuroraLightOnPrimaryContainer,
    secondary = AuroraLightSecondary,
    onSecondary = AuroraLightOnSecondary,
    secondaryContainer = AuroraLightSecondaryContainer,
    onSecondaryContainer = AuroraLightOnSecondaryContainer,
    tertiary = AuroraLightTertiary,
    onTertiary = AuroraLightOnTertiary,
    tertiaryContainer = AuroraLightTertiaryContainer,
    onTertiaryContainer = AuroraLightOnTertiaryContainer,
    background = AuroraLightBackground,
    onBackground = AuroraLightOnSurface,
    surface = AuroraLightSurface,
    onSurface = AuroraLightOnSurface,
    surfaceVariant = AuroraLightSurfaceVariant,
    onSurfaceVariant = AuroraLightOnSurfaceVariant,
    outline = AuroraLightOutline,
    outlineVariant = AuroraLightOutlineVariant
)

private val GoldDarkColorScheme = darkColorScheme(
    primary = GoldDarkPrimary,
    onPrimary = GoldDarkOnPrimary,
    primaryContainer = GoldDarkPrimaryContainer,
    onPrimaryContainer = GoldDarkOnPrimaryContainer,
    secondary = GoldDarkSecondary,
    onSecondary = GoldDarkOnSecondary,
    secondaryContainer = GoldDarkSecondaryContainer,
    onSecondaryContainer = GoldDarkOnSecondaryContainer,
    tertiary = GoldDarkTertiary,
    onTertiary = GoldDarkOnTertiary,
    tertiaryContainer = GoldDarkTertiaryContainer,
    onTertiaryContainer = GoldDarkOnTertiaryContainer,
    background = GoldDarkBackground,
    onBackground = GoldDarkOnSurface,
    surface = GoldDarkSurface,
    onSurface = GoldDarkOnSurface,
    surfaceVariant = GoldDarkSurfaceVariant,
    onSurfaceVariant = GoldDarkOnSurfaceVariant,
    outline = GoldDarkOutline,
    outlineVariant = GoldDarkOutlineVariant
)

private val GoldLightColorScheme = lightColorScheme(
    primary = GoldLightPrimary,
    onPrimary = GoldLightOnPrimary,
    primaryContainer = GoldLightPrimaryContainer,
    onPrimaryContainer = GoldLightOnPrimaryContainer,
    secondary = GoldLightSecondary,
    onSecondary = GoldLightOnSecondary,
    secondaryContainer = GoldLightSecondaryContainer,
    onSecondaryContainer = GoldLightOnSecondaryContainer,
    tertiary = GoldLightTertiary,
    onTertiary = GoldLightOnTertiary,
    tertiaryContainer = GoldLightTertiaryContainer,
    onTertiaryContainer = GoldLightOnTertiaryContainer,
    background = GoldLightBackground,
    onBackground = GoldLightOnSurface,
    surface = GoldLightSurface,
    onSurface = GoldLightOnSurface,
    surfaceVariant = GoldLightSurfaceVariant,
    onSurfaceVariant = GoldLightOnSurfaceVariant,
    outline = GoldLightOutline,
    outlineVariant = GoldLightOutlineVariant
)

private val LavenderDarkColorScheme = darkColorScheme(
    primary = LavenderDarkPrimary,
    onPrimary = LavenderDarkOnPrimary,
    primaryContainer = LavenderDarkPrimaryContainer,
    onPrimaryContainer = LavenderDarkOnPrimaryContainer,
    secondary = LavenderDarkSecondary,
    onSecondary = LavenderDarkOnSecondary,
    secondaryContainer = LavenderDarkSecondaryContainer,
    onSecondaryContainer = LavenderDarkOnSecondaryContainer,
    tertiary = LavenderDarkTertiary,
    onTertiary = LavenderDarkOnTertiary,
    tertiaryContainer = LavenderDarkTertiaryContainer,
    onTertiaryContainer = LavenderDarkOnTertiaryContainer,
    background = LavenderDarkBackground,
    onBackground = LavenderDarkOnSurface,
    surface = LavenderDarkSurface,
    onSurface = LavenderDarkOnSurface,
    surfaceVariant = LavenderDarkSurfaceVariant,
    onSurfaceVariant = LavenderDarkOnSurfaceVariant,
    outline = LavenderDarkOutline,
    outlineVariant = LavenderDarkOutlineVariant
)

private val LavenderLightColorScheme = lightColorScheme(
    primary = LavenderLightPrimary,
    onPrimary = LavenderLightOnPrimary,
    primaryContainer = LavenderLightPrimaryContainer,
    onPrimaryContainer = LavenderLightOnPrimaryContainer,
    secondary = LavenderLightSecondary,
    onSecondary = LavenderLightOnSecondary,
    secondaryContainer = LavenderLightSecondaryContainer,
    onSecondaryContainer = LavenderLightOnSecondaryContainer,
    tertiary = LavenderLightTertiary,
    onTertiary = LavenderLightOnTertiary,
    tertiaryContainer = LavenderLightTertiaryContainer,
    onTertiaryContainer = LavenderLightOnTertiaryContainer,
    background = LavenderLightBackground,
    onBackground = LavenderLightOnSurface,
    surface = LavenderLightSurface,
    onSurface = LavenderLightOnSurface,
    surfaceVariant = LavenderLightSurfaceVariant,
    onSurfaceVariant = LavenderLightOnSurfaceVariant,
    outline = LavenderLightOutline,
    outlineVariant = LavenderLightOutlineVariant
)

private val MidnightDarkColorScheme = darkColorScheme(
    primary = MidnightDarkPrimary,
    onPrimary = MidnightDarkOnPrimary,
    primaryContainer = MidnightDarkPrimaryContainer,
    onPrimaryContainer = MidnightDarkOnPrimaryContainer,
    secondary = MidnightDarkSecondary,
    onSecondary = MidnightDarkOnSecondary,
    secondaryContainer = MidnightDarkSecondaryContainer,
    onSecondaryContainer = MidnightDarkOnSecondaryContainer,
    tertiary = MidnightDarkTertiary,
    onTertiary = MidnightDarkOnTertiary,
    tertiaryContainer = MidnightDarkTertiaryContainer,
    onTertiaryContainer = MidnightDarkOnTertiaryContainer,
    background = MidnightDarkBackground,
    onBackground = MidnightDarkOnSurface,
    surface = MidnightDarkSurface,
    onSurface = MidnightDarkOnSurface,
    surfaceVariant = MidnightDarkSurfaceVariant,
    onSurfaceVariant = MidnightDarkOnSurfaceVariant,
    outline = MidnightDarkOutline,
    outlineVariant = MidnightDarkOutlineVariant
)

private val MidnightLightColorScheme = lightColorScheme(
    primary = MidnightLightPrimary,
    onPrimary = MidnightLightOnPrimary,
    primaryContainer = MidnightLightPrimaryContainer,
    onPrimaryContainer = MidnightLightOnPrimaryContainer,
    secondary = MidnightLightSecondary,
    onSecondary = MidnightLightOnSecondary,
    secondaryContainer = MidnightLightSecondaryContainer,
    onSecondaryContainer = MidnightLightOnSecondaryContainer,
    tertiary = MidnightLightTertiary,
    onTertiary = MidnightLightOnTertiary,
    tertiaryContainer = MidnightLightTertiaryContainer,
    onTertiaryContainer = MidnightLightOnTertiaryContainer,
    background = MidnightLightBackground,
    onBackground = MidnightLightOnSurface,
    surface = MidnightLightSurface,
    onSurface = MidnightLightOnSurface,
    surfaceVariant = MidnightLightSurfaceVariant,
    onSurfaceVariant = MidnightLightOnSurfaceVariant,
    outline = MidnightLightOutline,
    outlineVariant = MidnightLightOutlineVariant
)

private val EmeraldDarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = EmeraldDarkOnPrimary,
    primaryContainer = EmeraldDarkPrimaryContainer,
    onPrimaryContainer = EmeraldDarkOnPrimaryContainer,
    secondary = EmeraldDarkSecondary,
    onSecondary = EmeraldDarkOnSecondary,
    secondaryContainer = EmeraldDarkSecondaryContainer,
    onSecondaryContainer = EmeraldDarkOnSecondaryContainer,
    tertiary = EmeraldDarkTertiary,
    onTertiary = EmeraldDarkOnTertiary,
    tertiaryContainer = EmeraldDarkTertiaryContainer,
    onTertiaryContainer = EmeraldDarkOnTertiaryContainer,
    background = EmeraldDarkBackground,
    onBackground = EmeraldDarkOnSurface,
    surface = EmeraldDarkSurface,
    onSurface = EmeraldDarkOnSurface,
    surfaceVariant = EmeraldDarkSurfaceVariant,
    onSurfaceVariant = EmeraldDarkOnSurfaceVariant,
    outline = EmeraldDarkOutline,
    outlineVariant = EmeraldDarkOutlineVariant
)

private val EmeraldLightColorScheme = lightColorScheme(
    primary = EmeraldLightPrimary,
    onPrimary = EmeraldLightOnPrimary,
    primaryContainer = EmeraldLightPrimaryContainer,
    onPrimaryContainer = EmeraldLightOnPrimaryContainer,
    secondary = EmeraldLightSecondary,
    onSecondary = EmeraldLightOnSecondary,
    secondaryContainer = EmeraldLightSecondaryContainer,
    onSecondaryContainer = EmeraldLightOnSecondaryContainer,
    tertiary = EmeraldLightTertiary,
    onTertiary = EmeraldLightOnTertiary,
    tertiaryContainer = EmeraldLightTertiaryContainer,
    onTertiaryContainer = EmeraldLightOnTertiaryContainer,
    background = EmeraldLightBackground,
    onBackground = EmeraldLightOnSurface,
    surface = EmeraldLightSurface,
    onSurface = EmeraldLightOnSurface,
    surfaceVariant = EmeraldLightSurfaceVariant,
    onSurfaceVariant = EmeraldLightOnSurfaceVariant,
    outline = EmeraldLightOutline,
    outlineVariant = EmeraldLightOutlineVariant
)

private val SakuraDarkColorScheme = darkColorScheme(
    primary = SakuraDarkPrimary,
    onPrimary = SakuraDarkOnPrimary,
    primaryContainer = SakuraDarkPrimaryContainer,
    onPrimaryContainer = SakuraDarkOnPrimaryContainer,
    secondary = SakuraDarkSecondary,
    onSecondary = SakuraDarkOnSecondary,
    secondaryContainer = SakuraDarkSecondaryContainer,
    onSecondaryContainer = SakuraDarkOnSecondaryContainer,
    tertiary = SakuraDarkTertiary,
    onTertiary = SakuraDarkOnTertiary,
    tertiaryContainer = SakuraDarkTertiaryContainer,
    onTertiaryContainer = SakuraDarkOnTertiaryContainer,
    background = SakuraDarkBackground,
    onBackground = SakuraDarkOnSurface,
    surface = SakuraDarkSurface,
    onSurface = SakuraDarkOnSurface,
    surfaceVariant = SakuraDarkSurfaceVariant,
    onSurfaceVariant = SakuraDarkOnSurfaceVariant,
    outline = SakuraDarkOutline,
    outlineVariant = SakuraDarkOutlineVariant
)

private val SakuraLightColorScheme = lightColorScheme(
    primary = SakuraLightPrimary,
    onPrimary = SakuraLightOnPrimary,
    primaryContainer = SakuraLightPrimaryContainer,
    onPrimaryContainer = SakuraLightOnPrimaryContainer,
    secondary = SakuraLightSecondary,
    onSecondary = SakuraLightOnSecondary,
    secondaryContainer = SakuraLightSecondaryContainer,
    onSecondaryContainer = SakuraLightOnSecondaryContainer,
    tertiary = SakuraLightTertiary,
    onTertiary = SakuraLightOnTertiary,
    tertiaryContainer = SakuraLightTertiaryContainer,
    onTertiaryContainer = SakuraLightOnTertiaryContainer,
    background = SakuraLightBackground,
    onBackground = SakuraLightOnSurface,
    surface = SakuraLightSurface,
    onSurface = SakuraLightOnSurface,
    surfaceVariant = SakuraLightSurfaceVariant,
    onSurfaceVariant = SakuraLightOnSurfaceVariant,
    outline = SakuraLightOutline,
    outlineVariant = SakuraLightOutlineVariant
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
        AppThemeStyle.INVERNO -> if (darkTheme) WinterDarkColorScheme else WinterLightColorScheme
        AppThemeStyle.CRISTAL -> if (darkTheme) CrystalDarkColorScheme else CrystalLightColorScheme
        AppThemeStyle.LAVA -> if (darkTheme) LavaDarkColorScheme else LavaLightColorScheme
        AppThemeStyle.AURORA -> if (darkTheme) AuroraDarkColorScheme else AuroraLightColorScheme
        AppThemeStyle.OURO -> if (darkTheme) GoldDarkColorScheme else GoldLightColorScheme
        AppThemeStyle.LAVANDA -> if (darkTheme) LavenderDarkColorScheme else LavenderLightColorScheme
        AppThemeStyle.CEU_NOTURNO -> if (darkTheme) MidnightDarkColorScheme else MidnightLightColorScheme
        AppThemeStyle.ESMERALDA -> if (darkTheme) EmeraldDarkColorScheme else EmeraldLightColorScheme
        AppThemeStyle.SAKURA -> if (darkTheme) SakuraDarkColorScheme else SakuraLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
