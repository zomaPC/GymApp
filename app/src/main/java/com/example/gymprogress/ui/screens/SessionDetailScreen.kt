package com.example.gymprogress.ui.screens

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.gymprogress.ui.components.ExerciseItem
import com.example.gymprogress.ui.viewModel.SessionDetailViewModel
import java.io.File

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    navController: NavController,
    viewModel: SessionDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? -> viewModel.onSessionImageSelected(uri) }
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
                // Corrección 1: Como estamos en Detail, asumimos que es "Editar Sesión"
                title = { Text("Editar Sesión") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.saveSession() },
                        enabled = !uiState.isLoading && uiState.exercises.any { it.name.isNotBlank() }
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Guardar Sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.addExercise() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Ejercicio")
            }
        }
    ) { paddingValues ->

        when {
            // Corrección 2: Quitamos !uiState.isNewSession ya que esa propiedad no existe.
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.errorMessage != null -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Text(
                        "Error: ${uiState.errorMessage}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .imePadding()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        // Tarjeta para detalles de la sesión
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("Fecha: ${uiState.date}", style = MaterialTheme.typography.titleMedium)
                                OutlinedTextField(
                                    value = uiState.sessionNotes,
                                    onValueChange = viewModel::onSessionNotesChange,
                                    label = { Text("Notas de la Sesión") },
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 5
                                )
                            }
                        }
                    }

                    item {
                        // Tarjeta para la imagen
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val imageToShow = uiState.tempImageUriForDisplay
                                if (!imageToShow.isNullOrBlank()) {
                                    val imageModel: Any = if (imageToShow.startsWith("content://")) {
                                        imageToShow
                                    } else {
                                        File(imageToShow)
                                    }
                                    AsyncImage(
                                        model = imageModel,
                                        contentDescription = "Foto de la sesión",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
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
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.AddAPhoto, contentDescription = "Añadir foto", modifier = Modifier.size(48.dp))
                                        Text("Añadir foto de la sesión")
                                    }
                                }
                            }
                        }
                    }
                    
                    itemsIndexed(uiState.exercises) { index, exercise ->
                        ExerciseItem(
                            exercise = exercise,
                            onExerciseNameChange = { newName -> viewModel.onExerciseNameChange(exercise.id, newName) },
                            onSetChange = { setIndex, weight, reps -> viewModel.updateSet(index, setIndex, weight, reps) },
                            onAddSet = { viewModel.addSetToExercise(exercise.id) },
                            onRemoveSet = { setIndex -> viewModel.removeSetFromExercise(index, setIndex) },
                            onRemoveExercise = { viewModel.removeExercise(index) }
                        )
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) } // Spacer para el FAB
                }
            }
        }
    }
}
