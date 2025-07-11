package com.example.gymprogress.ui.viewModel

import android.app.Application
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.FileUtils
import com.example.gymprogress.ui.state.SessionDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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
    private val savedStateHandle: SavedStateHandle,
    private val applicationContext: Application
): ViewModel() {
    private val _uiState = MutableStateFlow(SessionDetailUiState())
    val uiState: StateFlow<SessionDetailUiState> = _uiState.asStateFlow()

    init {
        // savedStateHandle.get<String>("sessionId") es más seguro
        val sessionId: String? = savedStateHandle.get<String>(Screen.SessionDetail.SESSION_ID_ARG)
        if (sessionId != null && sessionId != "new") {
            _uiState.update { it.copy(sessionId = sessionId) } // Guarda el ID en el estado
            loadSession(sessionId)
        } else {
            Log.d("SessionDetailViewModel", "New session")
            _uiState.update {
                it.copy(
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    sessionId = null ,
                    sessionImageFilePath = null,
                    sessionNotes = "",
                    tempImageUriForDisplay = null// Asegúrate de que sessionId sea null para nueva sesión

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
                                sessionId = session.id,
                                date = session.date,
                                sessionImageFilePath = session.sessionImageFilePath,
                                tempImageUriForDisplay = session.sessionImageFilePath,
                                sessionNotes = session.notes?: "",
                                exercises = session.exercises.map { domainExercise ->
                                    domainExercise
                                },
                                isLoading = false
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Sessión no encontrada") }
                    }
                } catch (e: Exception) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error al cargar la sessión: ${e.message}") }
                }
            }
        }
    fun onSessionNotesChange(newNotes: String) {
        _uiState.update { it.copy(sessionNotes = newNotes) }
    }

    fun onSessionImageSelected(uri: Uri?) {
        if(uri == null){
            return
        }
        viewModelScope.launch {
            val filePath = FileUtils.copyUriToInternalStorage(applicationContext, uri)
            Log.d("SessionDetailViewModel", "Imagen guardada en: $filePath")
            if(filePath != null){
                Log.d("SessionDetailViewModel", "onSessionImageSelected - Updating UiState with filePath: $filePath")
                _uiState.update { it.copy(sessionImageFilePath = filePath, tempImageUriForDisplay = filePath
                )
                }
            }else{
                _uiState.update { it.copy(errorMessage = "Error al guardar la imagen") }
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
                Log.d("SessionDetailVM", "SAVE_SESSION: currentSessionState.sessionId = '${currentSessionState.sessionId}'") // <-- LOG CRUCIAL
                Log.d("SessionDetailVM", "SAVE_SESSION: currentSessionState.sessionImageFilePath = '${currentSessionState.sessionImageFilePath}'")
                Log.d("SessionDetailVM", "SAVE_SESSION: exercises = '${currentSessionState.exercises}'")
                val sessionToSave = Session( // Usa tu modelo de dominio Session

                    id = currentSessionState.sessionId ?: UUID.randomUUID().toString(),
                    date = currentSessionState.date,
                    exercises = currentSessionState.exercises.filter { exercise ->
                        exercise.name.isNotBlank() && exercise.sets.any { set -> set.reps > 0 } // O alguna otra lógica de validación
                    },

                    day = LocalDate.parse(currentSessionState.date).dayOfWeek.name, // O como obtengas el 'day'
                    notes = currentSessionState.sessionNotes, // Añade si tienes notas en SessionDetailUiState
                    sessionImageFilePath = currentSessionState.sessionImageFilePath//guardar la rutota
                )
                Log.d("ViewModel_Save", "sessionToSave preparing to be saved:")
                sessionToSave.exercises.forEach { ex ->
                    Log.d("ViewModel_Save", "Exercise in sessionToSave: ID=${ex.id}, Name='${ex.name}'")
                }
                sessionRepository.updateSession(sessionToSave)
                Log.d("SessionDetailVM", "saveSession - Session object TO SAVE. ID: ${sessionToSave.id}, ImagePath: ${sessionToSave.sessionImageFilePath}") // AÑADE ESTE LOG
                // --- INICIO DE LA SECCIÓN DE DEPURACIÓN CRUCIAL ---
                val idForConditionCheck = currentSessionState.sessionId
                Log.d("SessionDetailVM", "SAVE_SESSION - ID for condition check (currentSessionState.sessionId): '$idForConditionCheck'")
                Log.d("SessionDetailVM", "SAVE_SESSION - Is idForConditionCheck null? ${idForConditionCheck == null}")
                Log.d("SessionDetailVM", "SAVE_SESSION - Is idForConditionCheck blank? ${idForConditionCheck?.isBlank()}")

                if (idForConditionCheck != null && idForConditionCheck.isNotBlank()) {
                    Log.d("SessionDetailVM", "SAVE_SESSION - Condition for UPDATE is TRUE. Calling updateSession for ID: ${sessionToSave.id}")
                    sessionRepository.updateSession(sessionToSave)
                } else {
                    Log.d("SessionDetailVM", "SAVE_SESSION - Condition for UPDATE is FALSE. Calling insertSession. ID used for insert: ${sessionToSave.id}. Original currentSessionState.sessionId was: '$idForConditionCheck'")
                    sessionRepository.insertSession(sessionToSave)
                }

                // ... validaciones ...

                if (sessionToSave.exercises.isEmpty() && currentSessionState.exercises.any { it.name.isNotBlank() }) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Añade al menos una serie válida a los ejercicios.") }
                    return@launch
                }
                if (sessionToSave.exercises.isEmpty()) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "La sesión está vacía. Añade ejercicios.") }
                    return@launch
                }


                if (currentSessionState.sessionId != null) {
                    Log.d("SessionDetailVM", "Calling UPDATE session for ID: ${sessionToSave.id}")
                    sessionRepository.updateSession(sessionToSave)
                } else {
                    Log.d("SessionDetailVM", "Calling INSERT new session. Generated ID: ${sessionToSave.id}")
                    sessionRepository.insertSession(sessionToSave)
                }
                _uiState.update { it.copy(isLoading = false, isSessionSaved = true) }
            } catch (e: Exception) {
                Log.e("SessionDetailVM", "saveSession - Error: ${e.message}", e)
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
    fun onExerciseNameChange(exerciseId: String, newName: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {
                    // ESTE LOG ES CRUCIAL
                    Log.d("ViewModel_NameChange", "Updating name for exercise ID $exerciseId. Old: '${exercise.name}', New: '$newName'. Exercise object before copy: $exercise")
                    exercise.copy(name = newName)
                } else {
                    exercise
                }
            }
            // Y ESTE TAMBIÉN ES IMPORTANTE
            Log.d("ViewModel_NameChange", "Exercises list after map (before state copy): $updatedExercises")
            currentState.copy(exercises = updatedExercises, canSaveSession = true /* o tu lógica */)
        }
    }
}
