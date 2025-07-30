package com.example.gymprogress.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val BluePrimary = Color(0xFF007BFF)
val White = Color(0xFFFFFFFF)
val DarkGray = Color(0xFF333333)


// Paleta de colores azules
internal val LightBlue = Color(0xFFE3F2FD)
internal val MediumBlue = Color(0xFF64B5F6)
internal val DarkBlue = Color(0xFF1976D2)

val AccentBlue = Color(0xFF4FC3F7)

private val DarkColorScheme = darkColorScheme(
    primary = MediumBlue,
    secondary = LightBlue,
    tertiary = DarkBlue
)

private val LightColorScheme = lightColorScheme(
    primary = DarkBlue,
    secondary = MediumBlue,
    tertiary = LightBlue,
    surfaceVariant = Color(0xFFF5F5F5)
)