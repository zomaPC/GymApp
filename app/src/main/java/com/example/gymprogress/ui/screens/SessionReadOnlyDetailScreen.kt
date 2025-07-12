package com.example.gymprogress.ui.screens

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.gymprogress.ui.components.ReadOnlyExerciseItem
import com.example.gymprogress.ui.viewModel.SessionReadOnlyDetailViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionReadOnlyDetailScreen(
    navController: NavController,
    viewModel: SessionReadOnlyDetailViewModel = hiltViewModel()
) {
    Log.d("DEBUG_READONLY", "SessionReadOnlyDetailScreen COMPOSABLE INVOCADO - INICIO") //
    val uiState by viewModel.uiState.collectAsState()
    Log.d("DEBUG_READONLY", "uiState obtenido: isLoading=${uiState.isLoading}, sessionIsNull=${uiState.session == null}")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalles de la Sesión") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.errorMessage != null) {
                Text(
                    text = "Error: ${uiState.errorMessage}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (uiState.session != null) {
                val session = uiState.session!!
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // Mostrar Foto de la Sesión (si existe)
                    if (session.sessionImageFilePath != null) {

                        Log.d("SessionReadOnlyDetailScreen", "Foto de la sesión encontrada: ${session.sessionImageFilePath}")
                        item {
                            AsyncImage(
                                model = session.sessionImageFilePath, // Ruta al archivo
                                contentDescription = "Foto de la sesión",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop,
                                onSuccess = {state ->
                                    Log.d("SessionReadOnlyDetailScreen", "Foto de la sesión cargada: ${session.sessionImageFilePath} desde ${state.result.dataSource.name}")
                                },
                                onError = {
                                    Log.e("AsyncImage", "Error al cargar imagen: ${session.sessionImageFilePath}")
                                }
                            )
                        }
                    }

                    // Mostrar Fecha y Día
                    item {
                        Text(
                            "Fecha: ${
                                LocalDate.parse(session.date).format(
                                    DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
                                )
                            } (${session.day})",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }

                    // Mostrar Notas de la Sesión (si existen)
                    if (session.notes.isNotBlank()) {
                        item {
                            Text("Notas de la Sesión:", style = MaterialTheme.typography.titleMedium)
                            Text(session.notes, style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        item {
                            Text("No hay notas para esta sesión.", style = MaterialTheme.typography.bodyLarge)
                        }
                    }


                    // Mostrar Ejercicios
                    if (session.exercises.isNotEmpty()) {
                        item {
                            Text("Ejercicios:", style = MaterialTheme.typography.titleMedium)
                        }
                        items(session.exercises) { exercise ->
                            ReadOnlyExerciseItem(exercise = exercise)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                        }
                    } else {
                        item {
                            Text("No se registraron ejercicios.", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            } else {
                Text(
                    "Sesión no encontrada.",
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
