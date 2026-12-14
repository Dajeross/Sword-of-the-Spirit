package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SpiritDarkColorScheme = darkColorScheme(
    primary = SpiritCyan,
    onPrimary = VoidBlack,
    primaryContainer = SpiritCyanDark,
    onPrimaryContainer = BoneWhite,
    secondary = SacredGold,
    onSecondary = VoidBlack,
    tertiary = RoyalViolet,
    onTertiary = BoneWhite,
    background = VoidBlack,
    onBackground = BoneWhite,
    surface = ObsidianSurface,
    onSurface = BoneWhite,
    surfaceVariant = TwilightCard,
    onSurfaceVariant = MutedLavender,
    outline = TwilightBorder,
    error = CrimsonEmber,
    onError = BoneWhite
)

@Composable
fun SpiritBladeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SpiritDarkColorScheme,
        typography = SpiritTypography,
        content = content
    )
}
