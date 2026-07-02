package com.example.gymprogress.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.components.ExerciseItem
import com.example.gymprogress.ui.viewModel.SessionDetailViewModel
import androidx.compose.runtime.livedata.observeAsState

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    navController: NavController,
    viewModel: SessionDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentSearchingExerciseId by androidx.compose.runtime.saveable.rememberSaveable {
        mutableStateOf<String?>(
            null
        )
    }

    // Capturar el ejercicio seleccionado desde la pantalla de catálogo
    val selectedExercise = navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getLiveData<String>("selected_exercise_name")
        ?.observeAsState()

    LaunchedEffect(selectedExercise?.value) {
        val name = selectedExercise?.value
        val exerciseId = currentSearchingExerciseId

        if (name != null && exerciseId != null) {
            viewModel.onExerciseNameChange(exerciseId, name)
            navController.currentBackStackEntry?.savedStateHandle?.remove<String>("selected_exercise_name")
            currentSearchingExerciseId = null
        }
    }

    LaunchedEffect(uiState.isSessionSaved) {
        if (uiState.isSessionSaved) {
            navController.popBackStack()
            viewModel.sessionSaveCompleted()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        com.example.gymprogress.ui.components.AnimatedGeminiBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Editar Sesión",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.saveSession() },
                            enabled = !uiState.isLoading && uiState.exercises.any { it.name.isNotBlank() }
                        ) {
                            Icon(
                                Icons.Default.Save,
                                contentDescription = "Guardar Sesión",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.addExercise() },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir Ejercicio")
                }
            }
        ) { paddingValues ->

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                uiState.errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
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
                            // Tarjeta de detalles de sesión con estilo Glass
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(
                                        alpha = 0.7f
                                    )
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                                ),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.CalendarToday,
                                            null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "Fecha: ${uiState.date}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    OutlinedTextField(
                                        value = uiState.sessionNotes,
                                        onValueChange = viewModel::onSessionNotesChange,
                                        label = { Text("Notas de la Sesión") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedContainerColor = Color.Transparent
                                        )
                                    )
                                }
                            }
                        }

                        itemsIndexed(uiState.exercises) { index, exercise ->
                            ExerciseItem(
                                exercise = exercise,
                                onExerciseNameChange = { newName ->
                                    viewModel.onExerciseNameChange(
                                        exercise.id,
                                        newName
                                    )
                                },
                                onSetChange = { setIndex, weight, reps ->
                                    viewModel.updateSet(
                                        index,
                                        setIndex,
                                        weight,
                                        reps
                                    )
                                },
                                onAddSet = { viewModel.addSetToExercise(exercise.id) },
                                onRemoveSet = { setIndex ->
                                    viewModel.removeSetFromExercise(
                                        index,
                                        setIndex
                                    )
                                },
                                onRemoveExercise = { viewModel.removeExercise(index) },
                                onPhotoAdded = { uri ->
                                    viewModel.onExercisePhotoAdded(
                                        exercise.id,
                                        uri
                                    )
                                },
                                onSearchClick = {
                                    currentSearchingExerciseId = exercise.id
                                    navController.navigate(Screen.ExerciseSelectorScreen.route)
                                }
                            )
                        }

                        item { Spacer(modifier = Modifier.height(80.dp)) } // Spacer para el FAB
                    }
                }
            }
        }
    }
}