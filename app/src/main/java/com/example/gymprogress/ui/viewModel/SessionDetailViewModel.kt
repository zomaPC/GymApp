package com.example.gymprogress.ui.viewModel

import android.app.Application
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseUI
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.state.SessionDetailUiState
import com.example.gymprogress.ui.utils.FileUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val savedStateHandle: SavedStateHandle,
    private val application: Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionDetailUiState())
    val uiState: StateFlow<SessionDetailUiState> = _uiState.asStateFlow()

    init {
        savedStateHandle.get<String>(Screen.SessionDetail.SESSION_ID_ARG)?.let {
            loadSession(it)
        }
    }

    private fun loadSession(sessionId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val session = sessionRepository.getSessionById(sessionId).firstOrNull()
            if (session != null) {
                _uiState.update {
                    it.copy(
                        sessionId = session.id,
                        date = session.date,
                        sessionNotes = session.notes ?: "",
                        sessionImageFilePath = session.sessionImageFilePath,
                        tempImageUriForDisplay = session.sessionImageFilePath,
                        exercises = session.exercises.map { exercise ->
                            ExerciseUI(
                                id = exercise.id,
                                name = exercise.name,
                                sets = exercise.sets.map { set ->
                                    ExerciseUI.SetUI(
                                        weight = set.weight.toString(),
                                        reps = set.reps.toString()
                                    )
                                },
                                photoUri = exercise.equipmentPhoto
                            )
                        },
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Sesión no encontrada") }
            }
        }
    }

    fun onSessionNotesChange(notes: String) {
        _uiState.update { it.copy(sessionNotes = notes) }
    }

    fun onExercisePhotoAdded(exerciseId: String, uri: Uri?) {
        uri?.let { selectedUri ->
            viewModelScope.launch {
                val filePath = FileUtils.copyUriToInternalStorage(application, selectedUri, "exercise_${exerciseId}_${System.currentTimeMillis()}")
                if (filePath != null) {
                    _uiState.update { state ->
                        state.copy(exercises = state.exercises.map {
                            if (it.id == exerciseId) it.copy(photoUri = filePath) else it
                        })
                    }
                }
            }
        }
    }

    fun addExercise() {
        val newExercise = ExerciseUI(
            id = UUID.randomUUID().toString(),
            name = "",
            sets = mutableListOf(ExerciseUI.SetUI(weight = "0", reps = "0")),
            photoUri = null
        )
        _uiState.update { it.copy(exercises = it.exercises + newExercise) }
    }

    fun onExerciseNameChange(id: String, newName: String) {
        _uiState.update { state ->
            state.copy(exercises = state.exercises.map {
                if (it.id == id) it.copy(name = newName) else it
            })
        }
    }

    fun updateSet(exerciseIndex: Int, setIndex: Int, weight: String, reps: String) {
        _uiState.update { state ->
            val updatedExercises = state.exercises.toMutableList()
            val exercise = updatedExercises[exerciseIndex]
            val updatedSets = exercise.sets.toMutableList()
            updatedSets[setIndex] = updatedSets[setIndex].copy(weight = weight, reps = reps)
            updatedExercises[exerciseIndex] = exercise.copy(sets = updatedSets)
            state.copy(exercises = updatedExercises)
        }
    }

    fun addSetToExercise(exerciseId: String) {
        _uiState.update { state ->
            state.copy(exercises = state.exercises.map {
                if (it.id == exerciseId) {
                    it.copy(sets = it.sets + ExerciseUI.SetUI(weight = "0", reps = "0"))
                } else it
            })
        }
    }

    fun removeSetFromExercise(exerciseIndex: Int, setIndex: Int) {
        _uiState.update { state ->
            val updatedExercises = state.exercises.toMutableList()
            val exercise = updatedExercises[exerciseIndex]
            val updatedSets = exercise.sets.toMutableList()
            updatedSets.removeAt(setIndex)
            updatedExercises[exerciseIndex] = exercise.copy(sets = updatedSets)
            state.copy(exercises = updatedExercises)
        }
    }
    
    fun removeExercise(exerciseIndex: Int) {
        _uiState.update { state ->
            val updatedExercises = state.exercises.toMutableList()
            updatedExercises.removeAt(exerciseIndex)
            state.copy(exercises = updatedExercises)
        }
    }

    fun saveSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            val session = Session(
                id = state.sessionId ?: UUID.randomUUID().toString(),
                date = state.date,
                day = LocalDate.parse(state.date).dayOfWeek.name,
                notes = state.sessionNotes,
                sessionImageFilePath = state.sessionImageFilePath, // Keep the original image
                exercises = state.exercises.map { uiExercise ->
                    Exercise(id = uiExercise.id, name = uiExercise.name, sets = uiExercise.sets.map { it.toDomain() }, notes = null, equipmentPhoto = uiExercise.photoUri)
                }
            )
            sessionRepository.updateSession(session)
            _uiState.update { it.copy(isLoading = false, isSessionSaved = true) }
        }
    }

    fun sessionSaveCompleted() {
        _uiState.update { it.copy(isSessionSaved = false) }
    }
}