package com.example.gymprogress.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


private val LightColorPalette = lightColorScheme(
    primary = Color(0xFF1976D2),       // DarkBlue
    onPrimary = Color.White,
    primaryContainer = Color(0xFF64B5F6),  // MediumBlue
    onPrimaryContainer = Color.Black,
    secondary = Color(0xFF4FC3F7),     // AccentBlue
    onSecondary = Color.Black,
    tertiary = Color(0xFFE3F2FD),      // LightBlue
    onTertiary = Color.Black,
    background = Color(0xFFE3F2FD),    // LightBlue
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF5F5F5),
    error = Color(0xFFB00020)
)

private val DarkColorPalette = darkColorScheme(
    primary = Color(0xFF64B5F6),       // MediumBlue
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF1976D2),  // DarkBlue
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF4FC3F7),     // AccentBlue
    onSecondary = Color.Black,
    tertiary = Color(0xFF121212),      // Fondo oscuro
    onTertiary = Color.White,
    background = Color(0xFF121212),    // Fondo oscuro
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E),       // Superficie oscura
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2D2D2D),
    error = Color(0xFFCF6679)
)

@Composable
fun GymProgressTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        DarkColorPalette
    } else {
        LightColorPalette
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}