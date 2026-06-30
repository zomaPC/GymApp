package com.example.gymprogress.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.gymprogress.R.raw.timeline
import com.example.gymprogress.ui.components.StatCard
import com.example.gymprogress.ui.components.VolumeComparisonBars
import com.example.gymprogress.ui.components.AnimatedGeminiBackground
import com.example.gymprogress.ui.viewModel.ProgressViewModel
import androidx.compose.ui.graphics.Color



@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    navController: NavController,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val timeLineComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(timeline))
     val timeAnimation by animateLottieCompositionAsState(
     composition = timeLineComposition,
         iterations = LottieConstants.IterateForever,
         speed = 1.0f,
         isPlaying = true
     )


    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGeminiBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Mi Progreso",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground
                    ),

                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, "Volver", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else if (uiState.errorMessage != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Error: ${uiState.errorMessage}", color = MaterialTheme.colorScheme.error)
                    }
                } else if (uiState.weeklyVolumeData.isEmpty() && !uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay datos de progreso para mostrar todavía.", color = MaterialTheme.colorScheme.onBackground)
                    }
                } else {
                    // Gráfico de progreso
                    Text("Volumen Semanal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))


                    val currentWeekVolume = uiState.weeklyVolumeData.lastOrNull()?.second ?: 0
                    val previousWeekVolume = uiState.weeklyVolumeData.dropLast(1).lastOrNull()?.second ?: 0


                    VolumeComparisonBars(
                        currentVolume = currentWeekVolume,
                        lastVolume = previousWeekVolume,
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Estadísticas
                    val volumeChangePercentage = if (previousWeekVolume > 0) {
                        ((currentWeekVolume.toDouble() - previousWeekVolume) / previousWeekVolume * 100)
                    } else if (currentWeekVolume > 0) {
                        100.0
                    } else {
                        0.0
                    }

                    Text("Estadísticas Clave", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        StatCard(
                            title = "Volumen Últ. Semana",
                            value = "$currentWeekVolume kg",
                            change = String.format("%.1f%%", volumeChangePercentage),
                            isPositive = volumeChangePercentage >= 0,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Semanas Registradas",
                            value = "${uiState.weeklyVolumeData.size}",
                            change = "",
                            isPositive = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Detalle por semana
                    Text("Historial Semanal (Volumen)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (uiState.weeklyVolumeData.isNotEmpty()) {
                        uiState.weeklyVolumeData.reversed()
                        LazyColumn(modifier = Modifier.weight(1f)) {

                        }
                    } else {
                        Text("No hay historial semanal disponible.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                LottieAnimation(
                    composition = timeLineComposition,
                    progress = timeAnimation,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
            }
        }
    }
}
