package com.example.gymprogress.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.gymprogress.ui.components.AnimatedGeminiBackground
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.gymprogress.ui.viewModel.RestTimerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestTimerScreen(
    navController: NavController,
    viewModel: RestTimerViewModel = viewModel() // Usamos viewModel() para ViewModels sin inyección
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGeminiBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Temporizador de Descanso",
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
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Círculo de Progreso
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(250.dp)) {
                    CircularProgressIndicator(
                        progress = { uiState.progress },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 12.dp,
                        strokeCap = StrokeCap.Round,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                    Text(
                        text = uiState.timeDisplay,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Botones de Control
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botón de Reiniciar
                    IconButton(onClick = { viewModel.resetTimer() }, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.Default.Replay, contentDescription = "Reiniciar", modifier = Modifier.fillMaxSize(0.7f), tint = MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Botón principal (Play/Pause)
                    FilledIconButton(
                        onClick = {
                            if (uiState.isRunning) viewModel.pauseTimer() else viewModel.startTimer()
                        },
                        modifier = Modifier.size(80.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (uiState.isRunning) "Pausar" else "Iniciar",
                            modifier = Modifier.fillMaxSize(0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Espacio vacío para simetría
                    Spacer(modifier = Modifier.size(64.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Tiempos predefinidos
                Text("Tiempos rápidos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { viewModel.setTime(0, 30); viewModel.resetTimer() }) {
                        Text("0:30")
                    }
                    OutlinedButton(onClick = { viewModel.setTime(1, 30); viewModel.resetTimer() }) {
                        Text("1:30")
                    }
                    OutlinedButton(onClick = { viewModel.setTime(3, 0); viewModel.resetTimer() }) {
                        Text("3:00")
                    }
                    OutlinedButton(onClick = { viewModel.setTime(5, 0); viewModel.resetTimer() }) {
                        Text("5:00")
                    }
                }
            }
        }
    }
}
