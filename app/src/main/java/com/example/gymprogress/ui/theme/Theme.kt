package com.example.gymprogress.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


// Colores para el modo claro (Más limpios y con acentos vibrantes)
private val LightColorPalette = lightColorScheme(
    primary = Color(0xFF0061A4),       // Azul profundo y profesional
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1E4FF), // Contenedor suave para botones secundarios
    onPrimaryContainer = Color(0xFF001D36),

    secondary = Color(0xFF535F70),     // Un gris azulado para elementos menos importantes
    onSecondary = Color.White,

    tertiary = Color(0xFF6B5778),      // Un tono púrpura/vino para destacar logros
    onTertiary = Color.White,

    background = Color(0xFFFDFCFF),    // Fondo casi blanco, muy limpio
    onBackground = Color(0xFF1A1C1E),

    surface = Color(0xFFFDFCFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFDFE2EB), // Este color es CLAVE: para el fondo de las tarjetas
    onSurfaceVariant = Color(0xFF43474E)
)

// Colores para el modo oscuro (Más "OLED" y modernos)
private val DarkColorPalette = darkColorScheme(
    primary = Color(0xFF9ECAFF),       // Azul claro vibrante que brilla en fondo oscuro
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),

    secondary = Color(0xFFBBC7DB),
    onSecondary = Color(0xFF253140),

    tertiary = Color(0xFFD6BEE4),
    onTertiary = Color(0xFF3B2948),

    background = Color(0xFF1A1C1E),    // Fondo oscuro profundo, no negro total
    onBackground = Color(0xFFE2E2E6),

    surface = Color(0xFF1A1C1E),
    onSurface = Color(0xFFE2E2E6),
    surfaceVariant = Color(0xFF43474E), // Tarjetas en modo oscuro
    onSurfaceVariant = Color(0xFFC3C7CF)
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
        shapes = Shapes,
        content = content
    )
}