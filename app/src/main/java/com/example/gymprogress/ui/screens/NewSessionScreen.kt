package com.example.gymprogress.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.ui.components.DaySelector
import com.example.gymprogress.ui.components.ExerciseEditCard
import com.example.gymprogress.ui.components.ExerciseInputCard
import com.example.gymprogress.ui.components.SpacerHorizontal
import com.example.gymprogress.ui.events.NewSessionEvent
import com.example.gymprogress.ui.viewModel.NewSessionViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NewSessionScreen(navController: NavController, viewModel: NewSessionViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            navController.popBackStack()
            // Considera resetear uiState.saveSuccess en el ViewModel
            // viewModel.onEvent(NewSessionEvent.OnSaveCompleted)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding(),
        topBar = {
            TopAppBar(
                title = { Text("Nueva Sesión") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        },
        bottomBar = { // ESTE ES EL BOTÓN QUE SE QUEDA
            Surface(  tonalElevation = 16.dp) { // Opcional: para darle un look de barra
                Button(
                    onClick = { viewModel.onEvent(NewSessionEvent.OnSaveSession) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    enabled = uiState.exercises.isNotEmpty() && !uiState.isLoading && uiState.newExerciseName.isBlank()
                    // Revisa la condición 'enabled' según tus necesidades.
                    // Quizás quieras permitir guardar incluso si hay texto en newExerciseName,
                    // y simplemente no añadir ese último ejercicio.
                ) {
                    if (uiState.isLoading && !uiState.saveSuccess) { // Muestra progreso solo si está guardando
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colors.onPrimary // O el color adecuado para tu botón
                        )
                    } else {
                        Text("Guardar Sesión")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // Aplica el padding del Scaffold
                .padding(horizontal = 16.dp, vertical = 8.dp), // Padding general
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Crear Nueva Sesión", style = MaterialTheme.typography.h4)

            DaySelector(
                selectedDay = uiState.selectedDay,
                onDaySelected = { day -> viewModel.onEvent(NewSessionEvent.OnDaySelected(day)) }
            )

            OutlinedTextField(
                value = uiState.newExerciseName,
                onValueChange = { name -> viewModel.onEvent(NewSessionEvent.OnExerciseNameChanged(name)) },
                label = { Text("Nombre del Ejercicio") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { viewModel.onEvent(NewSessionEvent.OnAddExercise) },
                enabled = uiState.newExerciseName.isNotBlank() && !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Añadir Ejercicio")
            }

            if (uiState.exercises.isNotEmpty()) {
                Text("Ejercicios Añadidos:", style = MaterialTheme.typography.body1)
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp) // Espacio al final de la lista
                ) {
                    itemsIndexed(
                        items = uiState.exercises,
                        key = { _, exercise -> exercise.id }
                    ) { _, exercise ->
                        ExerciseEditCard(
                            exercise = exercise,
                            onNotesChanged = { notes ->
                                viewModel.onEvent(NewSessionEvent.OnExerciseNotesChanged(exercise.id, notes))
                            },
                            onPhotoAdded = { uri ->
                                viewModel.onEvent(NewSessionEvent.OnExercisePhotoAdded(exercise.id, uri.toString()))
                            },
                            onRemoveExercise = { viewModel.onEvent(NewSessionEvent.OnRemoveExercise(exercise.id)) },
                            onAddSet = {
                                viewModel.onEvent(NewSessionEvent.OnAddSetToExercise(exercise.id)) },
                            onUpdateSet = { setIndex, updatedSet ->
                                viewModel.onEvent(NewSessionEvent.OnUpdateSetInExercise(exercise.id, setIndex, updatedSet))
                            },
                            onRemoveSet = { setIndex ->
                                viewModel.onEvent(NewSessionEvent.OnRemoveSetFromExercise(exercise.id, setIndex))
                            },
                            isLoading = uiState.isLoading
                        )
                    }
                }
            } else {
                // Solo el mensaje cuando no hay ejercicios
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aún no has añadido ejercicios.")
                }
                // YA NO HAY BOTÓN DE GUARDAR AQUÍ
            }

            // Mensaje de error (puede mostrarse haya o no ejercicios)
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage ?: "",
                    color = MaterialTheme.colors.error,
                    style = MaterialTheme.typography.body2,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
