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
// import kotlinx.coroutines.flow.firstOrNull // No estás usando el .firstOrNull() aquí, lo cual es una diferencia clave con mi sugerencia anterior
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull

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

            _uiState.update {
                it.copy(
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    sessionId = null,
                    sessionImageFilePath = null,
                    tempImageUriForDisplay = null,
                    sessionNotes = "",
                    isLoading = false,
                    isSessionSaved = false,
                    errorMessage = null,
                    exercises = emptyList()
                )
            }
        }
    }


    private fun loadSession(sessionId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {

                val session = sessionRepository.getSessionById(sessionId).firstOrNull()


                if (session != null) {

                    _uiState.update {
                        it.copy(

                            date = session.date,
                            sessionImageFilePath = session.sessionImageFilePath,
                            tempImageUriForDisplay = session.sessionImageFilePath,
                            sessionNotes = session.notes ?: "",
                            exercises = session.exercises,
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

    fun onSessionNotesChange(newNotes: String) {
        _uiState.update { it.copy(sessionNotes = newNotes) }
    }


    fun onSessionImageSelected(uri: Uri?) {
        if (uri == null) {

            return
        }
        viewModelScope.launch {



            val filePath = FileUtils.copyUriToInternalStorage(applicationContext, uri)?.trim()


            if (!filePath.isNullOrBlank()) {

                _uiState.update {
                    it.copy(
                        sessionImageFilePath = filePath,
                        tempImageUriForDisplay = filePath,
                        errorMessage = null

                    )
                }

            } else {

                _uiState.update {
                    it.copy(
                        errorMessage = "Error al guardar la imagen"

                    )
                }
            }
        }
    }

    fun updateDate(newDate: LocalDate) {
        _uiState.update { it.copy(date = newDate.format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    }

    fun addExercise(exerciseName: String) {
        val currentSessionId = ""
        val initialSet = ExerciseSet(weight = 0, reps = 0, sessionId = currentSessionId)
        val newExercise = Exercise(
            id = UUID.randomUUID().toString(),
            name = exerciseName,
            sets = listOf(initialSet),
            equipmentPhoto = null,
            notes = null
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
            val updatedExercises = currentState.exercises.mapIndexed { eIndex, exercise ->
                if (eIndex == exerciseIndex) {
                    val updatedSets = exercise.sets.mapIndexed { sIndex, set ->
                        if (sIndex == setIndex) {
                            set.copy(
                                reps = reps.toIntOrNull() ?: set.reps,
                                weight = weight.toIntOrNull() ?: set.weight
                            )
                        } else {
                            set
                        }
                    }
                    exercise.copy(sets = updatedSets)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }

    fun addSetToExercise(exerciseId: String) {
        val currentSessionId = _uiState.value.sessionId
        if (currentSessionId == null) {

            _uiState.update { it.copy(errorMessage = "No se puede añadir serie: ID de sesión no disponible.") }
            return
        }

        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { existingExercise ->
                if (existingExercise.id == exerciseId) {
                    val newSet = ExerciseSet(
                        weight = 0,
                        reps = 0,
                        sessionId = currentSessionId
                    )
                    existingExercise.copy(sets = existingExercise.sets + newSet)
                } else {
                    existingExercise
                }
            }
            currentState.copy(
                exercises = updatedExercises,
                errorMessage = null
            )
        }
    }

    fun removeSetFromExercise(exerciseIndex: Int, setIndex: Int) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.mapIndexed { eIndex, ex ->
                if (eIndex == exerciseIndex) {
                    val updatedSets = ex.sets.toMutableList()
                    if (setIndex in updatedSets.indices) {
                        updatedSets.removeAt(setIndex)
                    }
                    ex.copy(sets = updatedSets.toList())
                } else {
                    ex
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun saveSession() {
        viewModelScope.launch {
            val currentSessionState = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {


                val validExercises = currentSessionState.exercises.filter { exercise ->
                    exercise.name.isNotBlank() && exercise.sets.any { (it.reps ?: 0) > 0 }
                }

                if (validExercises.isEmpty()) {
                    val errorMsg = if (currentSessionState.exercises.any { it.name.isNotBlank() }) {
                        "Añade al menos una serie válida (con repeticiones > 0) a los ejercicios."
                    } else {
                        "La sesión está vacía. Añade ejercicios."
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                    return@launch
                }

                val isNewSession = currentSessionState.sessionId.isNullOrBlank()

                val sessionIdToUse = if (isNewSession) {
                    UUID.randomUUID().toString()
                } else {
                    currentSessionState.sessionId!!
                }

                val sessionToSave = Session(
                    id = sessionIdToUse,
                    date = currentSessionState.date,
                    exercises = validExercises,
                    day = LocalDate.parse(currentSessionState.date).dayOfWeek.name,
                    notes = currentSessionState.sessionNotes,
                    sessionImageFilePath = currentSessionState.sessionImageFilePath
                )



                if (isNewSession) {

                    sessionRepository.insertSession(sessionToSave)
                } else {

                    sessionRepository.updateSession(sessionToSave)
                }

                _uiState.update { it.copy(isLoading = false, isSessionSaved = true, errorMessage = null) }


            } catch (e: Exception) {

                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al guardar: ${e.message}") }
            }
        }
    }

    fun sessionSaveCompleted() {
        _uiState.update { it.copy(isSessionSaved = false) }
    }

    fun onExerciseNameChange(exerciseId: String, newName: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {

                    exercise.copy(name = newName)
                } else {
                    exercise
                }
            }

            currentState.copy(
                exercises = updatedExercises

            )
        }
    }
}
