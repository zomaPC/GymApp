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
@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val savedStateHandle: SavedStateHandle,
    private val applicationContext: Application
): ViewModel() {
    private val _uiState = MutableStateFlow(SessionDetailUiState())
    val uiState: StateFlow<SessionDetailUiState> = _uiState.asStateFlow()

    init {

        val sessionId: String? = savedStateHandle.get<String>(Screen.SessionDetail.SESSION_ID_ARG)
        if (sessionId != null && sessionId != "new") {
            _uiState.update { it.copy(sessionId = sessionId) }
            loadSession(sessionId)
        } else {
            Log.d("SessionDetailViewModel", "New session")
            _uiState.update {
                it.copy(
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    sessionId = null ,
                    sessionImageFilePath = null,
                    sessionNotes = "",
                    tempImageUriForDisplay = null

                )
            }
        }
}
        private fun loadSession(sessionId: String) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                try {

                    val session = sessionRepository.getSessionById(sessionId)
                    Log.d("SessionDetailVM_Load", "Cargando sesión ID: $sessionId. Objeto Session desde repo: $session") // <--- LOG AÑADIDO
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
            Log.d("SessionDetailVM_Image", "URI de imagen seleccionada: $uri")
            val filePath = FileUtils.copyUriToInternalStorage(applicationContext, uri)?.trim()
            Log.d("SessionDetailViewModel", "Imagen guardada en: $filePath")
            if(!filePath.isNullOrBlank()){
                Log.d("SessionDetailVM_Image", "filePath NO es null NI BLANK. Actualizando UiState con filePath: $filePath")
                // ...
                _uiState.update { it.copy(sessionImageFilePath = filePath, tempImageUriForDisplay = filePath) }
                Log.d("SessionDetailVM_Image", "UiState DESPUÉS de actualizar. sessionImageFilePath: ${_uiState.value.sessionImageFilePath}, tempImageUriForDisplay: ${_uiState.value.tempImageUriForDisplay}")

            }else{
                Log.e("SessionDetailVM_Image", "filePath SÍ ES NULL o BLANK. Error al guardar imagen.")
                _uiState.update { it.copy(errorMessage = "Error al guardar la imagen") }
            }
        }
    }
    fun updateDate(newDate: LocalDate) {
        _uiState.update { it.copy(date = newDate.format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    }

    fun addExercise(exerciseName: String) {

        val initialSet = ExerciseSet(weight = 0, reps = 0)
        val newExercise = Exercise(
            id = UUID.randomUUID().toString(), // Proporciona el ID
            name = exerciseName,

            sets = listOf(initialSet)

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
                    val newSet = ExerciseSet(reps = 0, weight = 0)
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
                val sessionToSave = Session(

                    id = currentSessionState.sessionId ?: UUID.randomUUID().toString(),
                    date = currentSessionState.date,
                    exercises = currentSessionState.exercises.filter { exercise ->
                        exercise.name.isNotBlank() && exercise.sets.any { set -> set.reps > 0 }
                    },

                    day = LocalDate.parse(currentSessionState.date).dayOfWeek.name,
                    notes = currentSessionState.sessionNotes,
                    sessionImageFilePath = currentSessionState.sessionImageFilePath
                )
                Log.d("ViewModel_Save", "sessionToSave preparing to be saved:")
                sessionToSave.exercises.forEach { ex ->
                    Log.d("ViewModel_Save", "Exercise in sessionToSave: ID=${ex.id}, Name='${ex.name}'")
                }
                sessionRepository.updateSession(sessionToSave)
                Log.d("SessionDetailVM", "saveSession - Session object TO SAVE. ID: ${sessionToSave.id}, ImagePath: ${sessionToSave.sessionImageFilePath}")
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
                e.printStackTrace()
            }
        }
    }

    fun sessionSaveCompleted() {
        _uiState.update { it.copy(isSessionSaved = false) }
    }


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
                    currentState.exercises.all { ex -> ex.name.isNotBlank() && ex.sets.isNotEmpty() } &&
                    !currentState.isLoading
            currentState.copy(canSaveSession = canSave)
        }
    }
    fun onExerciseNameChange(exerciseId: String, newName: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {

                    Log.d("ViewModel_NameChange", "Updating name for exercise ID $exerciseId. Old: '${exercise.name}', New: '$newName'. Exercise object before copy: $exercise")
                    exercise.copy(name = newName)
                } else {
                    exercise
                }
            }

            Log.d("ViewModel_NameChange", "Exercises list after map (before state copy): $updatedExercises")
            currentState.copy(exercises = updatedExercises, canSaveSession = true )
        }
    }
}
