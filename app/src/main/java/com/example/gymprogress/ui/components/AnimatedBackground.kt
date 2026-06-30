package com.example.gymprogress.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.theme.MediumBlue

@Composable
fun AnimatedGeminiBackground(modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    
    val xOffset by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "xOffset"
    )
    
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "yOffset"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Colores adaptables
        val backgroundColor = if (isDark) Color(0xFF050505) else Color(0xFFE8F0F5)
        val glow1Color = if (isDark) MediumBlue.copy(alpha = 0.15f) else Color(0xFFB3E5FC).copy(alpha = 0.6f)
        val glow2Color = if (isDark) DarkBlue.copy(alpha = 0.2f) else Color(0xFFCE93D8).copy(alpha = 0.4f)

        // Fondo base
        drawRect(color = backgroundColor)

        // Brillo 1
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow1Color, Color.Transparent),
                center = Offset(width * xOffset, height * yOffset),
                radius = width * 1.2f
            ),
            center = Offset(width * xOffset, height * yOffset),
            radius = width * 1.2f
        )

        // Brillo 2
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow2Color, Color.Transparent),
                center = Offset(width * (1f - xOffset), height * (1f - yOffset)),
                radius = width * 1.5f
            ),
            center = Offset(width * (1f - xOffset), height * (1f - yOffset)),
            radius = width * 1.5f
        )
    }
}
