package com.gramayatri.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary            = GreenPrimary,
    onPrimary          = TextOnPrimary,
    primaryContainer   = GreenSurface,
    onPrimaryContainer = GreenDark,
    secondary          = AmberAccent,
    onSecondary        = TextPrimary,
    secondaryContainer = Color(0xFFFFF3CD),
    onSecondaryContainer = AmberDark,
    tertiary           = LiveGreen,
    onTertiary         = TextOnPrimary,
    error              = AlertRed,
    background         = BackgroundLight,
    onBackground       = TextPrimary,
    surface            = SurfaceLight,
    onSurface          = TextPrimary,
    surfaceVariant     = SurfaceCard,
    onSurfaceVariant   = TextSecondary,
    outline            = Divider
)

private val DarkColorScheme = darkColorScheme(
    primary            = GreenLight,
    onPrimary          = BackgroundDark,
    primaryContainer   = GreenDark,
    onPrimaryContainer = GreenSurface,
    secondary          = AmberLight,
    onSecondary        = TextPrimary,
    secondaryContainer = Color(0xFF3D2E00),
    onSecondaryContainer = AmberLight,
    tertiary           = LiveGreen,
    onTertiary         = BackgroundDark,
    error              = Color(0xFFFF6B6B),
    background         = BackgroundDark,
    onBackground       = Color(0xFFE0EDE6),
    surface            = SurfaceDark,
    onSurface          = Color(0xFFDEEDE5),
    surfaceVariant     = SurfaceCardDark,
    onSurfaceVariant   = Color(0xFF9EB5A8),
    outline            = DividerDark
)

@Composable
fun GramaYatriTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
