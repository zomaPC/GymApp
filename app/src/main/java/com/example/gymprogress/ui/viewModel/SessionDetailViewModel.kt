package com.example.gymprogress.ui.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.state.SessionDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel // Si usas Hilt
class SessionDetailViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val savedStateHandle: SavedStateHandle
): ViewModel() {
    private val _uiState = MutableStateFlow(SessionDetailUiState())
    val uiState: StateFlow<SessionDetailUiState> = _uiState.asStateFlow()

    init {
        // savedStateHandle.get<String>("sessionId") es más seguro
        val sessionId: String? = savedStateHandle.get<String>("sessionId")
        if (sessionId != null && sessionId != "new") {
            _uiState.update { it.copy(sessionId = sessionId) } // Guarda el ID en el estado
            loadSession(sessionId)
        } else {
            _uiState.update {
                it.copy(
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    sessionId = null // Asegúrate de que sessionId sea null para nueva sesión
                )
            }
        }
}
        private fun loadSession(sessionId: String) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                try {
                    // Asume que sessionRepository.getSessionById devuelve tu modelo de dominio Session?
                    val session = sessionRepository.getSessionById(sessionId)
                    if (session != null) {
                        _uiState.update {
                            it.copy(
                                // sessionId ya está establecido en init
                                date = session.date,
                                // Asegúrate de que los sets dentro de Exercise sean mutables si los modificas directamente
                                // o prepárate para recrear la lista de ejercicios al modificar sets.
                                // Por ahora, asumimos que Exercise en UiState puede tomar directamente los de la sesión cargada.
                                exercises = session.exercises.map { domainExercise ->
                                    // Si tu Exercise en UiState necesita sets mutables para la UI:
                                    // domainExercise.copy(sets = domainExercise.sets.toMutableList())
                                    // Sino, simplemente:
                                    domainExercise
                                },
                                isLoading = false
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Sesión no encontrada") }
                    }
                } catch (e: Exception) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error al cargar la sesión: ${e.message}") }
                }
            }
        }


    fun updateDate(newDate: LocalDate) {
        _uiState.update { it.copy(date = newDate.format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    }

    fun addExercise(exerciseName: String) {
        // Crea un nuevo ExerciseSet vacío para el nuevo ejercicio
        val initialSet = ExerciseSet(weight = 0, reps = 0) // Usa tu ExerciseSet
        val newExercise = Exercise(
            id = UUID.randomUUID().toString(), // Proporciona el ID
            name = exerciseName,
            // Aquí debes usar List<ExerciseSet> como espera tu modelo Exercise
            // Si quieres empezar con una serie vacía:
            sets = listOf(initialSet)
            // Si quieres empezar sin series:
            // sets = emptyList()
        )
        _uiState.update {
            it.copy(exercises = it.exercises + newExercise)
        }
    }

    fun removeExercise(exerciseIndex: Int) {
        _uiState.update {
            val updatedExercises = it.exercises.toMutableList()
            if (exerciseIndex in updatedExercises.indices) {
                updatedExercises.removeAt(exerciseIndex)
            }
            it.copy(exercises = updatedExercises)
        }
    }
    fun updateSet(exerciseIndex: Int, setIndex: Int, reps: String, weight: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.toMutableList().mapIndexed { eIndex, exercise ->
                if (eIndex == exerciseIndex) {
                    val updatedSets = exercise.sets.toMutableList().mapIndexed { sIndex, set ->
                        if (sIndex == setIndex) {
                            set.copy(
                                reps = reps.toIntOrNull() ?: set.reps,
                                weight = weight.toIntOrNull() ?: set.weight
                            )
                        } else {
                            set
                        }
                    }.toMutableList()
                    exercise.copy(sets = updatedSets)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }

    fun addSetToExercise(exerciseIndex: Int) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.mapIndexed { eIndex, currentExercise ->
                if (eIndex == exerciseIndex) {
                    val newSet = ExerciseSet(reps = 0, weight = 0) // Crea una nueva instancia de ExerciseSet
                    val updatedSets = currentExercise.sets.toMutableList().apply { add(newSet) }
                    currentExercise.copy(sets = updatedSets)
                } else {
                    currentExercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }
    fun removeSetFromExercise(exerciseIndex: Int, setIndex: Int) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.toMutableList().mapIndexed { eIndex, ex ->
                if (eIndex == exerciseIndex) {
                    val updatedSets = ex.sets.toMutableList()
                    if (setIndex in updatedSets.indices) {
                        updatedSets.removeAt(setIndex)
                    }
                    ex.copy(sets = updatedSets)
                } else {
                    ex
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }


    fun saveSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val currentSessionState = _uiState.value
                val sessionToSave = Session( // Usa tu modelo de dominio Session
                    id = currentSessionState.sessionId ?: UUID.randomUUID().toString(),
                    date = currentSessionState.date,
                    // Asegúrate de que los ejercicios y series sean válidos antes de guardar
                    exercises = currentSessionState.exercises.filter { exercise ->
                        exercise.name.isNotBlank() && exercise.sets.any { set -> set.reps > 0 } // O alguna otra lógica de validación
                    },
                    day = LocalDate.parse(currentSessionState.date).dayOfWeek.name, // O como obtengas el 'day'
                    notes = "" // Añade si tienes notas en SessionDetailUiState
                )

                if (sessionToSave.exercises.isEmpty() && currentSessionState.exercises.any { it.name.isNotBlank() }) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Añade al menos una serie válida a los ejercicios.") }
                    return@launch
                }
                if (sessionToSave.exercises.isEmpty()) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "La sesión está vacía. Añade ejercicios.") }
                    return@launch
                }


                if (currentSessionState.sessionId != null) {
                    // Asegúrate de que sessionRepository.updateSession espera tu modelo de dominio Session
                    sessionRepository.updateSession(sessionToSave)
                } else {
                    // Asegúrate de que sessionRepository.insertSession espera tu modelo de dominio Session
                    sessionRepository.insertSession(sessionToSave)
                }
                _uiState.update { it.copy(isLoading = false, isSessionSaved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al guardar la sesión: ${e.message}") }
                e.printStackTrace() // Imprime el stack trace para debugging
            }
        }
    }

    fun sessionSaveCompleted() {
        _uiState.update { it.copy(isSessionSaved = false) }
    }

    // --- Funciones para manejar el nombre del ejercicio (si decides implementarlo) ---
    fun updateExerciseName(exerciseIndex: Int, newName: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.mapIndexed { eIndex, currentExercise ->
                if (eIndex == exerciseIndex) {
                    currentExercise.copy(name = newName)
                } else {
                    currentExercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }
    private fun updateCanSaveState() {
        _uiState.update { currentState ->
            val canSave = currentState.exercises.isNotEmpty() &&
                    currentState.exercises.all { ex -> ex.name.isNotBlank() && ex.sets.isNotEmpty() } && // Todos los ejercicios tienen nombre y al menos una serie
                    !currentState.isLoading
            currentState.copy(canSaveSession = canSave)
        }
    }
}
