package com.example.newsapplication.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.newsapplication.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = NavyLight,
    onPrimaryContainer = Color.White,
    secondary = AccentCyan,
    onSecondary = NavyDark,
    background = SurfaceLight,
    onBackground = Color(0xFF1A1C1E),
    surface = CardLight,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE8EEF8),
    onSurfaceVariant = TextSecondaryLight,
    error = ErrorRed,
    outline = Color(0xFFC5CDD8)
)

private val DarkColors = darkColorScheme(
    primary = NavyLight,
    onPrimary = Color.White,
    primaryContainer = NavyDark,
    onPrimaryContainer = Color.White,
    secondary = AccentCyan,
    onSecondary = NavyDark,
    background = SurfaceDark,
    onBackground = Color.White,
    surface = CardDark,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF252C3D),
    onSurfaceVariant = TextSecondaryDark,
    error = Color(0xFFF2B8B5),
    outline = Color(0xFF3D4555)
)

@Composable
fun NewsTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = NewsTypography,
        shapes = NewsShapes,
        content = content
    )
}
