package com.example.gymprogress.ui.viewModel

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.events.ExerciseDetailEvent
import com.example.gymprogress.ui.state.ExerciseDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExerciseDetailUiState())
    val uiState: StateFlow<ExerciseDetailUiState> = _uiState.asStateFlow()

    init {
        val sessionIdFromNav: String? = savedStateHandle[Screen.ExerciseDetail.SESSION_ID_ARG]
        val exerciseIdFromNav: String? = savedStateHandle[Screen.ExerciseDetail.EXERCISE_ID_ARG]

        if (sessionIdFromNav == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "ID de sesión no proporcionado. No se puede continuar."
                )
            }

        } else {

            if (exerciseIdFromNav != null && exerciseIdFromNav.lowercase() != "new") {

                _uiState.update { it.copy(sessionId = sessionIdFromNav) }
                onEvent(ExerciseDetailEvent.LoadExerciseDetails(exerciseIdFromNav))
            } else if (exerciseIdFromNav != null && exerciseIdFromNav.lowercase() == "new") {

                val newGeneratedExerciseId = UUID.randomUUID().toString()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionId = sessionIdFromNav,
                        exerciseId = newGeneratedExerciseId,
                        exerciseName = "",
                        sets = emptyList(),
                        notes = "",
                        errorMessage = null
                    )
                }

            } else {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionId = sessionIdFromNav,
                        errorMessage = "ID de ejercicio no válido o faltante."
                    )
                }

            }
        }
    }

    fun onEvent(event: ExerciseDetailEvent) {
        when (event) {

            is ExerciseDetailEvent.LoadExerciseDetails -> loadExerciseDetails(event.exerciseId)
            is ExerciseDetailEvent.OnWeightChanged -> _uiState.update { it.copy(currentWeightInput = event.weight) }
            is ExerciseDetailEvent.OnRepsChanged -> _uiState.update { it.copy(currentRepsInput = event.reps) }
            is ExerciseDetailEvent.OnAddSet -> addSet()
            is ExerciseDetailEvent.OnRemoveSet -> removeSet(event.set)
            is ExerciseDetailEvent.OnNotesChanged -> _uiState.update { it.copy(notes = event.notes) }
            is ExerciseDetailEvent.OnEquipmentPhotoAdded -> _uiState.update {
                it.copy(
                    equipmentPhotoUri = event.photoUri
                )
            }

            is ExerciseDetailEvent.ResetSaveSuccess -> _uiState.update { currentState ->
                currentState.copy(saveSuccess = false, errorMessage = null)
            }

            ExerciseDetailEvent.OnSaveExerciseDetails -> TODO()
        }
    }

    private fun loadExerciseDetails(exerciseIdToLoad: String) {
        val currentSessionIdFromState = _uiState.value.sessionId
        if (currentSessionIdFromState == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Error interno: ID de sesión no disponible en UiState para cargar el ejercicio."
                )
            }

            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, exerciseId = exerciseIdToLoad) }
            try {
                val session =
                    sessionRepository.getSessionById(currentSessionIdFromState).firstOrNull()
                val exercise = session?.exercises?.find { it.id == exerciseIdToLoad }

                if (exercise != null) {
                    _uiState.update {
                        it.copy(
                            exerciseName = exercise.name,
                            sets = exercise.sets,
                            notes = exercise.notes ?: "",
                            equipmentPhotoUri = exercise.equipmentPhoto,
                            isLoading = false,
                            errorMessage = null

                        )
                    }

                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No se encontró el ejercicio en la sesión."
                        )
                    }

                }
            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error al cargar: ${e.message}"
                    )
                }
            }
        }
    }

    private fun addSet() {
        val weightStr = _uiState.value.currentWeightInput
        val repsStr = _uiState.value.currentRepsInput
        val weight = weightStr.toDoubleOrNull()
        val reps = repsStr.toIntOrNull()

        val activeSessionId = _uiState.value.sessionId
        if (activeSessionId == null) {
            _uiState.update { it.copy(errorMessage = "ID de sesión no disponible para añadir la serie.") }

            return
        }



        if (weight != null && weight > 0 && reps != null && reps > 0) {
            val newSet = ExerciseSet(
                weight = weight,
                reps = reps,
                sessionId = activeSessionId
            )
            _uiState.update {
                it.copy(
                    sets = it.sets + newSet,
                    currentRepsInput = "",
                    currentWeightInput = ""
                )
            }
        } else {
            _uiState.update { it.copy(errorMessage = "Peso y repeticiones deben ser números válidos.") }
        }
    }

    private fun removeSet(setToRemove: ExerciseSet) {
        _uiState.update {

            it.copy(sets = it.sets.filterNot { currentSet -> currentSet == setToRemove })
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun saveExerciseDetails() {
        val currentState = _uiState.value
        if (currentState.exerciseId == null) {
            _uiState.update { it.copy(errorMessage = "No se puede guardar: ID de ejercicio no válido.") }
            return
        }
        if (currentState.sessionId == null) {
            _uiState.update { it.copy(errorMessage = "No se puede guardar: ID de sesión no válido.") }

            return
        }
        if (currentState.sets.isEmpty() && currentState.exerciseName.isNotBlank()) {
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val exerciseToSave = Exercise(
                    id = currentState.exerciseId,
                    name = currentState.exerciseName,
                    sets = currentState.sets.map { it.copy(sessionId = currentState.sessionId) },
                    notes = currentState.notes,
                    equipmentPhoto = currentState.equipmentPhotoUri

                )

                val session = sessionRepository.getSessionById(currentState.sessionId).firstOrNull()
                if (session != null) {
                    val updatedExercises = session.exercises.toMutableList()
                    val existingExerciseIndex =
                        updatedExercises.indexOfFirst { it.id == exerciseToSave.id }

                    if (existingExerciseIndex != -1) {

                        updatedExercises[existingExerciseIndex] = exerciseToSave
                    } else {

                        updatedExercises.add(exerciseToSave)
                    }

                    val updatedSession = session.copy(exercises = updatedExercises)
                    sessionRepository.updateSession(updatedSession) // Este método debe manejar la actualización en Room

                    _uiState.update { it.copy(isLoading = false, saveSuccess = true) }

                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error: No se encontró la sesión para guardar el ejercicio."
                        )
                    }

                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error al guardar: ${e.message}"
                    )
                }
            }
        }
    }
}

