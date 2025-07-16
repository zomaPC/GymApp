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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.ui.components.ReadOnlyExerciseItem
import com.example.gymprogress.ui.viewModel.SessionReadOnlyDetailViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import coil.compose.AsyncImage // Asegúrate de tener este import
import java.io.File // Para convertir la ruta a File si es necesario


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


    /*                item {
                        Text("Ruta imagen: ${session.sessionImageFilePath ?: "Sin imagen"}")
                        Log.d("DEBUG_READONLY", "Ruta imagen que puse: ${session.sessionImageFilePath ?: "Sin imagen"}")
                    }*/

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
                    if (session.notes != null) {
                        item {
                            Text("Notas de la Sesión:", style = MaterialTheme.typography.titleMedium)
                            Text(session.notes.toString(), style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        item {
                            Text("No hay notas para esta sesión.", style = MaterialTheme.typography.bodyLarge)
                        }
                    }


                    // Mostrar Ejercicios
                    if (session.exercises.isNotEmpty()) {
                   /*     item {
                            val imagePath = session.sessionImageFilePath
                            Text("Ruta imagen para Carga: ${imagePath ?: "Sin imagen"}")
                            Log.d("DEBUG_READONLY", "Intentando cargar imagen desde ruta: ${imagePath ?: "Sin imagen"}")
                        }*/
                        item {
                            Text("Ejercicios:", style = MaterialTheme.typography.titleMedium)
                        }
                        item {
                            val imagePath = session.sessionImageFilePath
                            //     Text("Ruta imagen para Carga: ${imagePath ?: "Sin imagen"}")
                            //     Log.d("DEBUG_READONLY", "Intentando cargar imagen desde ruta: ${imagePath ?: "Sin imagen"}")

                            if (!imagePath.isNullOrBlank()) {
                                AsyncImage(
                                    model = File(imagePath), // Cargar directamente desde la ruta del archivo
                                    contentDescription = "Imagen de la Sesión",
                                    modifier = Modifier
                                        .fillMaxWidth() // O el tamaño que desees
                                        .height(200.dp), // Ejemplo de altura
                                    contentScale = ContentScale.Crop,
                                    onError = { error ->
                                        Log.e("DEBUG_READONLY", "Error al cargar imagen AsyncImage: ${error.result.throwable}")
                                    },
                                    onSuccess = { success ->
                                        Log.d("DEBUG_READONLY", "Imagen AsyncImage cargada con éxito desde: ${success.result.dataSource}")
                                    }
                                )
                            } else {
                                Text("No hay imagen para mostrar.")
                            }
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
