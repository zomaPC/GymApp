package com.example.gymprogress.ui.screens

import android.net.Uri
import android.os.Build
import android.util.Log // Importación de Log añadida
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
// import androidx.compose.animation.core.copy // No se usa
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
// import androidx.compose.foundation.layout.navigationBarsPadding // No se usa directamente aquí
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Edit // Importación de Edit añadida
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.isEmpty
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
// import androidx.compose.ui.platform.LocalContext // No se usa
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.gymprogress.ui.components.ExerciseItem
import com.example.gymprogress.ui.viewModel.SessionDetailViewModel
import java.io.File // Importación de File añadida
// import kotlin.io.path.exists // No se usa si usas java.io.File

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    navController: NavController,
    viewModel: SessionDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // ESTOS ESTADOS SE HAN ELIMINADO DEL VIEWMODEL EN TU ÚLTIMA VERSIÓN
    // DEBERÍAS USAR uiState.tempImageUriForDisplay y uiState.sessionImageFilePath directamente.
    // val newlySelectedImageUri by viewModel.newlySelectedImageUri.collectAsState() --> ELIMINAR
    // val currentSessionImageFilePath by viewModel.currentSessionImageFilePath.collectAsState() --> ELIMINAR

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            // uri puede ser null si el usuario cancela la selección
            // viewModel.onSessionImageSelected(uri) manejará el caso null.
            Log.d("SessionDetailScreen", "Picker result URI: $uri")
            viewModel.onSessionImageSelected(uri) // Llama directamente
        }
    )

    LaunchedEffect(uiState.isSessionSaved) {
        if (uiState.isSessionSaved) {
            navController.popBackStack()
            viewModel.sessionSaveCompleted()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.sessionId.isNullOrBlank()) "Nueva Sesión" else "Editar Sesión") }, // Mejor isNullOrBlank
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.saveSession() },
                        enabled = !uiState.isLoading && uiState.exercises.any { it.name.isNotBlank() } // Ejemplo de condición más robusta para habilitar guardado
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Guardar Sesión")
                    }
                }
            )
        }
    ) { paddingValues ->
        // Indicador de Carga principal (para carga de sesión, no para guardado que ya navega)
        if (uiState.isLoading && uiState.sessionId != null && uiState.sessionId != "new") { // Mostrar solo al cargar sesión existente
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Error: ${uiState.errorMessage}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .imePadding()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp) // Espacio entre items
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    // Aquí podrías querer un DatePickerDialog para cambiar la fecha
                    Text("Fecha: ${uiState.date}") // Asumiendo que uiState.date es un String formateado
                }
                item {
                    OutlinedTextField(
                        value = uiState.sessionNotes,
                        onValueChange = viewModel::onSessionNotesChange,
                        label = { Text("Notas de la Sesión") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 5
                    )
                }

                item {
                    Text("Foto de la Sesión:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Usar uiState.tempImageUriForDisplay para decidir qué mostrar
                        val imageToShow = uiState.tempImageUriForDisplay
                        var displayContentDescription = "Añadir foto de la sesión"

                        if (!imageToShow.isNullOrBlank()) {
                            // Validar si es una URI de contenido (recién seleccionada) o una ruta de archivo (existente/copiada)
                            // Coil puede manejar ambos, pero la validación de File.exists() solo aplica a rutas de archivo.
                            var imageModel: Any = imageToShow
                            if (imageToShow.startsWith("content://")) {
                                displayContentDescription = "Foto de sesión seleccionada"
                                // No necesitamos File(imageToShow).exists() para content URIs
                            } else {
                                // Es una ruta de archivo, verificar si existe
                                val imageFile = File(imageToShow)
                                if (imageFile.exists()) {
                                    displayContentDescription = "Foto de sesión actual"
                                    // imageModel ya está asignado a imageToShow
                                } else {
                                    Log.w("SessionDetailScreen", "El archivo de imagen no se encontró: $imageToShow. Mostrando placeholder.")
                                    imageModel = "" // Para forzar el placeholder de "Añadir foto"
                                }
                            }

                            if (imageModel != null) {
                                AsyncImage(
                                    model = imageModel, // Puede ser Uri o String (ruta de archivo)
                                    contentDescription = displayContentDescription,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                    onError = { error ->
                                        Log.e("SessionDetailScreen", "Error al cargar imagen AsyncImage: $error. Modelo: $imageModel")
                                        // Aquí podrías querer que el ViewModel limpie tempImageUriForDisplay si la carga falla
                                        // viewModel.clearDisplayImageOnError()
                                    }
                                )
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Cambiar imagen",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        .padding(6.dp)
                                        .size(20.dp)
                                )
                            } else {
                                // Esto se mostrará si imageModel se estableció a null (ej. archivo no encontrado)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.AddAPhoto,
                                        contentDescription = "Añadir foto de la sesión",
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text("Añadir foto")
                                }
                            }
                        } else {
                            // Esto se mostrará si imageToShow es null o blank (inicialmente o si se limpia)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.AddAPhoto,
                                    contentDescription = "Añadir foto de la sesión",
                                    modifier = Modifier.size(48.dp)
                                )
                                Text("Añadir foto")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }


                itemsIndexed(uiState.exercises) { exerciseIndex, exercise ->
                    ExerciseItem(
                        exercise = exercise,
                        onExerciseNameChange = { newName ->
                            viewModel.onExerciseNameChange(exercise.id, newName) // Correcto, usa ID
                        },
                        onSetChange = { setIndex, reps, weight ->
                            viewModel.updateSet(exerciseIndex, setIndex, reps, weight)
                        },
                        onAddSet = { viewModel.addSetToExercise(exerciseIndex) },
                        onRemoveSet = { setIndex -> viewModel.removeSetFromExercise(exerciseIndex, setIndex) },
                        onRemoveExercise = { viewModel.removeExercise(exerciseIndex) }
                    )
                }

                item {
                    Button(
                        onClick = {
                            // Considera pasar un nombre vacío o un placeholder que se pueda editar en ExerciseItem
                            viewModel.addExercise("") // Pasar string vacío para que el usuario ponga nombre
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Añadir Ejercicio")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
