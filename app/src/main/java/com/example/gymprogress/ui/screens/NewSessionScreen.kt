package com.example.gymprogress.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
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
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Crear Nueva Session", style = MaterialTheme.typography.h4)
        SpacerHorizontal(16.dp)

        DaySelector(
            selectedDay = uiState.selectedDay,
            onDaySelected = { day -> viewModel.onEvent(NewSessionEvent.OnDaySelected(day)) }
        )
        SpacerHorizontal(16.dp)

        OutlinedTextField(
            value = uiState.newExerciseName,
            onValueChange = { name -> viewModel.onEvent(NewSessionEvent.OnExerciseNameChanged(name)) },
            label = { Text("Nombre del Ejercicio") },
            modifier = Modifier.fillMaxWidth()
        )
        SpacerHorizontal(8.dp)

        Button(
            onClick = { viewModel.onEvent(NewSessionEvent.OnAddExercise) },
            enabled = uiState.newExerciseName.isNotBlank() && !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Añadir Ejercicio")
        }
        SpacerHorizontal(16.dp)

        if (uiState.exercises.isNotEmpty()) {
            Text("Ejercicios Añadidos:", style = MaterialTheme.typography.body1)
            SpacerHorizontal(8.dp)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    uiState.exercises,
                    key = { _, exercise -> exercise.id }) { _, exercise ->
                    ExerciseInputCard(
                        exercise = exercise,
                        onRemoveExercise = {
                            viewModel.onEvent(
                                NewSessionEvent.OnRemoveExercise(
                                    exercise.id
                                )
                            )
                        },
                        onAddSet = { viewModel.onEvent(NewSessionEvent.OnAddSetToExercise(exercise.id)) },
                        onUpdateSet = { setIndex, updatedSet ->
                            viewModel.onEvent(
                                NewSessionEvent.OnUpdateSetInExercise(
                                    exercise.id,
                                    setIndex,
                                    updatedSet
                                )
                            )
                                      },
                        onRemoveSet = { setIndex ->
                            viewModel.onEvent(
                                NewSessionEvent.OnRemoveSetFromExercise(
                                    exercise.id,
                                    setIndex
                                )
                            )
                        },
                        isLoading = uiState.isLoading
                    )
                }
            }
        } else {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Aún no has añadido ejercicios.")
            }
            SpacerHorizontal(16.dp)

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage ?: "",
                    color = MaterialTheme.colors.error,
                    style = MaterialTheme.typography.body2
                )
                SpacerHorizontal(8.dp)
            }
            Button(

                onClick = { viewModel.onEvent(NewSessionEvent.OnSaveSession) },
                enabled = uiState.exercises.isNotEmpty() && !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {

                if (uiState.isLoading && uiState.saveSuccess == false) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colors.background
                    )
                } else {
                    Text("Guardar Session")
                }
            }

        }
    }
}

