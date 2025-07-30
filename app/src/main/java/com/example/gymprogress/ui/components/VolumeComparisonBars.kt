package com.example.gymprogress.ui.components

import android.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.example.gymprogress.ui.theme.MediumBlue
import kotlin.math.max


@Composable
fun VolumeComparisonBars(
    currentVolume: Int,
    lastVolume: Int,
    modifier: Modifier = Modifier
) {
    val maxVolume = remember(currentVolume, lastVolume) { max(max(currentVolume, lastVolume), 1) } // Evitar división por cero si ambos son 0

    // Animación para las barras
    val currentProgressAnim by animateFloatAsState(
        targetValue = if (maxVolume == 0) 0f else currentVolume.toFloat() / maxVolume,
        animationSpec = tween(durationMillis = 1000), label = "currentVolumeProgress"
    )
    val lastProgressAnim by animateFloatAsState(
        targetValue = if (maxVolume == 0) 0f else lastVolume.toFloat() / maxVolume,
        animationSpec = tween(durationMillis = 1000), label = "lastVolumeProgress"
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Barra Semana Actual
        SingleVolumeBar(
            label = "Esta Semana",
            volume = currentVolume,
            progress = currentProgressAnim,
            color = MediumBlue // O MaterialTheme.colorScheme.primary
        )
        // Barra Semana Pasada
        SingleVolumeBar(
            label = "Semana Pasada",
            volume = lastVolume,
            progress = lastProgressAnim,
            color = Color.LightGray // O MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

