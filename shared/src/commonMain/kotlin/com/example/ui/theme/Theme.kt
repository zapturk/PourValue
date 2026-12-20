package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BurnishedCopper,
    onPrimary = CrispWhiteSurface,
    primaryContainer = CopperTintContainer,
    onPrimaryContainer = DeepCopperInk,
    secondary = CraftEmerald,
    onSecondary = CrispWhiteSurface,
    secondaryContainer = EmeraldSoftContainer,
    onSecondaryContainer = DeepEmeraldInk,
    tertiary = RichMahogany,
    onTertiary = CrispWhiteSurface,
    tertiaryContainer = MahoganyContainer,
    onTertiaryContainer = DeepMahoganyInk,
    background = AlabasterCanvas,
    onBackground = EspressoInk,
    surface = AlabasterCanvas,
    onSurface = EspressoInk,
    surfaceVariant = WarmLinenMid,
    onSurfaceVariant = UmberSlate,
    surfaceContainerLowest = CrispWhiteSurface,
    surfaceContainerLow = WarmLinenLow,
    surfaceContainer = WarmLinenMid,
    surfaceContainerHigh = WarmLinenHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = CraftCrimson,
    onError = CrispWhiteSurface,
    errorContainer = CrimsonContainer,
    onErrorContainer = CraftCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = DarkCopperInk,
    primaryContainer = DarkCopperContainer,
    onPrimaryContainer = LightCopperText,
    secondary = MintEmerald,
    onSecondary = DarkEmeraldInk,
    secondaryContainer = DarkEmeraldContainer,
    onSecondaryContainer = LightEmeraldText,
    tertiary = WarmTerracotta,
    onTertiary = DarkMahoganyInk,
    tertiaryContainer = DarkMahoganyContainer,
    onTertiaryContainer = WarmCreamInk,
    background = StoutCharcoal,
    onBackground = WarmCreamInk,
    surface = StoutCharcoal,
    onSurface = WarmCreamInk,
    surfaceVariant = DarkCardMid,
    onSurfaceVariant = MutedSandInk,
    surfaceContainerLowest = DarkCardLowest,
    surfaceContainerLow = DarkCardLow,
    surfaceContainer = DarkCardMid,
    surfaceContainerHigh = DarkCardHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = BrightCrimson,
    onError = DarkCrimsonContainer,
    errorContainer = DarkCrimsonContainer,
    onErrorContainer = BrightCrimson
)

val PourValueShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PourValueTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = pourValueTypography(),
        shapes = PourValueShapes,
        content = content
    )
}
