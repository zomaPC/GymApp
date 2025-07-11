package com.example.gymprogress.ui.screens

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.gymprogress.ui.components.ExerciseItem
import com.example.gymprogress.ui.viewModel.SessionDetailViewModel

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    navController: NavController,
    viewModel: SessionDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? -> // El URI puede ser nulo si el usuario cancela
            viewModel.onSessionImageSelected(uri) // Llama a la nueva función del ViewModel
        }
    )

    // Para manejar la navegación hacia atrás cuando se guarda la sesión
    LaunchedEffect(uiState.isSessionSaved) {
        if (uiState.isSessionSaved) {
            navController.popBackStack()
            viewModel.sessionSaveCompleted() // Resetea el flag
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.sessionId == null) "Nueva Sesión" else "Editar Sesión") },
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding(),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) { // BOTÓN DE VOLVER
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }

                },
                actions = {
                    IconButton(onClick = { viewModel.saveSession() }) { // BOTÓN DE GUARDAR
                        Icon(Icons.Default.Save, contentDescription = "Guardar Sesión")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading && !uiState.isSessionSaved) { // No mostrar loading si es por guardado exitoso
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.errorMessage != null) {
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Error: ${uiState.errorMessage}", color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Selector de Fecha (simplificado, puedes usar un DatePickerDialog)
                    Text("Fecha: ${uiState.date}")
                    // Aquí podrías añadir un botón para abrir un DatePickerDialog
                    // y llamar a viewModel.updateDate(newDate)
                }
                item {
                    OutlinedTextField(
                        value = uiState.sessionNotes, // Necesitas un campo 'sessionNotes' en tu UiState
                        onValueChange = { newNotes ->
                            viewModel.onSessionNotesChange(newNotes) // Necesitas esta función en el ViewModel
                        },
                        label = { Text("Notas de la Sesión") },
                        modifier = Modifier.fillMaxWidth(),
                        // singleLine = false, // Para permitir múltiples líneas si es necesario
                        // maxLines = 5      // Opcional: limita el número de líneas
                    )
                }

                itemsIndexed(uiState.exercises) { exerciseIndex, exercise ->
                    ExerciseItem(
                        exercise = exercise,
                        onExerciseNameChange = { newName ->
                            // Necesitarías una función en el ViewModel para actualizar el nombre del ejercicio
                            viewModel.onExerciseNameChange(exercise.id, newName)
                            // Por ahora, lo dejamos así, la edición de nombre puede ser más compleja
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
                            // Podrías mostrar un diálogo para ingresar el nombre del nuevo ejercicio
                            viewModel.addExercise("Nuevo Ejercicio ${uiState.exercises.size + 1}")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Añadir Ejercicio")
                    }
                }
                item { // O donde tengas tu UI para la imagen
                    Text("Foto de la Sesión:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp) // Ajusta la altura como necesites
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.tempImageUriForDisplay == null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AddAPhoto, "Añadir foto de la sesión")
                                Text("Añadir foto")
                            }
                        } else {
                            AsyncImage(
                                model = uiState.tempImageUriForDisplay, // Usa la URI/Ruta para mostrar
                                contentDescription = "Foto de la sesión",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop // O ContentScale.Fit
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}