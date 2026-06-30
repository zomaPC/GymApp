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
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.theme.MediumBlue

@Composable
fun AnimatedGeminiBackground(modifier: Modifier = Modifier) {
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

        // Fondo base muy oscuro (Casi negro como Gemini)
        drawRect(color = Color(0xFF050505))

        // Brillo Azul Medio que se mueve
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(MediumBlue.copy(alpha = 0.15f), Color.Transparent),
                center = Offset(width * xOffset, height * yOffset),
                radius = width * 1.2f
            ),
            center = Offset(width * xOffset, height * yOffset),
            radius = width * 1.2f
        )

        // Brillo Azul Oscuro en la esquina opuesta
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(DarkBlue.copy(alpha = 0.2f), Color.Transparent),
                center = Offset(width * (1f - xOffset), height * (1f - yOffset)),
                radius = width * 1.5f
            ),
            center = Offset(width * (1f - xOffset), height * (1f - yOffset)),
            radius = width * 1.5f
        )
    }
}
