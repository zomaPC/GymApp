package com.example.gymprogress.ui.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.isEmpty
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.ui.events.NewSessionEvent
import com.example.gymprogress.ui.state.NewSessionUiState
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import com.example.gymprogress.domain.repository.SessionRepository

@HiltViewModel
class NewSessionViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
)  : ViewModel() {
private val _uiState = MutableStateFlow(NewSessionUiState())
    val uiState: StateFlow<NewSessionUiState> = _uiState

    @RequiresApi(Build.VERSION_CODES.O)
    fun onEvent(event: NewSessionEvent) {
        when (event) {
            is NewSessionEvent.OnDaySelected -> updateSelectedDay(event.day)
            is NewSessionEvent.OnExerciseNameChanged -> updateExerciseName(event.name)
            is NewSessionEvent.OnAddExercise -> addExercise()
            is NewSessionEvent.OnRemoveExercise -> removeExercise(event.exerciseId)
            is NewSessionEvent.OnAddSetToExercise -> addSetToExercise(event.exercise)
            is NewSessionEvent.OnUpdateSetInExercise -> updateSetInExercise(event.exerciseId, event.setIndex, event.updatedSet)
            is NewSessionEvent.OnRemoveSetFromExercise -> removeSetFromExercise(event.exerciseId, event.setIndex)
            is NewSessionEvent.OnSaveSession -> saveSession()
        }
    }
    private fun updateSelectedDay(day: String){
        _uiState.update { currentState ->
            currentState.copy(selectedDay = day)
        }
    }
    private fun updateExerciseName(name: String){
        _uiState.update { currentState->
            currentState.copy(newExerciseName = name)
        }
    }
    private fun addExercise() {
        val currentName = _uiState.value.newExerciseName
        if (currentName.isNotBlank()) {
            _uiState.update { currentState ->
                val newExercise = Exercise(
                    id = UUID.randomUUID().toString(),
                    name = currentName,
                    sets = emptyList()

                )
                currentState.copy(
                    exercises = (currentState.exercises + newExercise) ,
                    newExerciseName = ""
                )
            }
        }
    }
    private fun removeExercise(exerciseId: String) {
        _uiState.update { currentState ->
            currentState.copy(
                exercises = currentState.exercises.filter { it.id != exerciseId }
            )
        }
    }
    private fun addSetToExercise(exerciseId: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {
                    exercise.copy(sets = exercise.sets + ExerciseSet(weight = 0, reps = 0))
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }



    private fun updateSetInExercise(exerciseId: String, setIndex: Int, updatedSet: ExerciseSet) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {
                    val newSets = exercise.sets.toMutableList()
                    if (setIndex >= 0 && setIndex < newSets.size) {
                        newSets[setIndex] = updatedSet
                    }
                    exercise.copy(sets = newSets)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }
    private fun removeSetFromExercise(exerciseId: String, setIndex: Int) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {
                    val newSets = exercise.sets.toMutableList()
                    if (setIndex >= 0 && setIndex < newSets.size) {
                        newSets.removeAt(setIndex)
                    }
                    exercise.copy(sets = newSets)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }
    @RequiresApi(Build.VERSION_CODES.O)
    private fun saveSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, saveSuccess = false, errorMessage = null) }
            val currentState = _uiState.value

            // ... tus validaciones (día seleccionado, ejercicios vacíos) ...
            if (currentState.selectedDay.isBlank()) { // Añade validación para el día
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Por favor, selecciona un día para la sesión.")
                }
                return@launch
            }

            if (currentState.exercises.isEmpty()) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Añade al menos un ejercicio.")
                }
                return@launch
            }

            fun onSaveCompleted() {
                _uiState.update { it.copy(saveSuccess = false) }
            }


            val sessionToSave = Session(
                id = UUID.randomUUID().toString(),
                day = currentState.selectedDay,
                date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                exercises = currentState.exercises,
                notes = "" // Podrías tener un campo de notas en la UI
            )

            try {
                sessionRepository.insertSession(sessionToSave) // <-- ¡LLAMA AL REPOSITORIO AQUÍ!

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        saveSuccess = true, // Esto activará la navegación
                        newExerciseName = "", // Limpia el estado para una nueva sesión
                        exercises = emptyList(),
                        selectedDay = "Lunes" // Resetea al valor por defecto
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error al guardar sesión: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

        }





