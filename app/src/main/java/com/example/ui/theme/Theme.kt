package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val HolyDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = SpotifyBlack,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = NeonGreen,
    secondary = NeonCyan,
    onSecondary = SpotifyBlack,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = NeonCyan,
    tertiary = NeonPink,
    onTertiary = SpotifyBlack,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = BorderDark
)

@Composable
fun RemixHolyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HolyDarkColorScheme,
        typography = Typography,
        content = content
    )
}
