package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MedjaiColorScheme = darkColorScheme(
    primary = MedjaiGold,
    onPrimary = MedjaiInkDark,
    primaryContainer = MedjaiGoldContainer,
    onPrimaryContainer = MedjaiGoldBright,
    secondary = MedjaiElixir,
    onSecondary = RoyalEmeraldDark,
    secondaryContainer = MedjaiElixirContainer,
    onSecondaryContainer = MedjaiElixirBright,
    tertiary = MedjaiSandstone,
    onTertiary = MedjaiInkDark,
    background = RoyalEmeraldDark,
    onBackground = MedjaiParchment,
    surface = RoyalEmerald,
    onSurface = MedjaiParchment,
    surfaceVariant = RoyalEmeraldSurface,
    onSurfaceVariant = MedjaiMutedText,
    outline = MedjaiStoneBorder,
    error = MedjaiCrimson,
    onError = MedjaiParchment,
    errorContainer = MedjaiCrimsonDark
)

@Composable
fun KingdomOfMedjaiTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MedjaiColorScheme,
        typography = MedjaiTypography,
        content = content
    )
}
