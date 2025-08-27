package com.example.gymprogress.ui.viewModel

import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.events.NewSessionEvent
import com.example.gymprogress.ui.state.NewSessionUiState
import com.example.gymprogress.ui.FileUtils // Asegúrate que la ruta de importación sea correcta
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class NewSessionViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    @ApplicationContext private val applicationContext: Context // Renombrado para claridad y convención
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewSessionUiState())
    val uiState: StateFlow<NewSessionUiState> = _uiState

    @RequiresApi(Build.VERSION_CODES.O)
    fun onEvent(event: NewSessionEvent) {
        when (event) {
            is NewSessionEvent.OnDaySelected -> updateSelectedDay(event.day)
            is NewSessionEvent.OnExerciseNameChanged -> updateExerciseName(event.name)
            is NewSessionEvent.OnAddExercise -> addExercise()
            is NewSessionEvent.OnRemoveExercise -> removeExercise(event.exerciseId)
            is NewSessionEvent.OnAddSetToExercise -> addSetToExercise(event.exerciseId)
            is NewSessionEvent.OnUpdateSetInExercise -> updateSetInExercise(
                event.exerciseId,
                event.setIndex,
                event.updatedSet
            )
            is NewSessionEvent.OnRemoveSetFromExercise -> removeSetFromExercise(
                event.exerciseId,
                event.setIndex
            )
            is NewSessionEvent.OnSaveSession -> saveSession()

            is NewSessionEvent.OnExerciseNotesChanged -> updateExerciseNotes(
                event.exerciseId, // El orden de los parámetros estaba invertido aquí en tu código original
                event.notes
            )
            is NewSessionEvent.OnSessionNotesChanged -> updateSessionNotes(event.notes)

            is NewSessionEvent.OnExercisePhotoAdded -> {

                if (event.uri.isNotBlank()) { // Comprobar que la URI no esté vacía
                    val imageUri = Uri.parse(event.uri) // Convertir String URI a objeto Uri

                    // Genera un nombre de archivo, puedes hacerlo más sofisticado si quieres
                    val desiredFileName = "exercise_${event.exerciseId}_${System.currentTimeMillis()}"
                    // FileUtils se encargará de la extensión

                    val filePath = FileUtils.copyUriToInternalStorage(applicationContext, imageUri, desiredFileName)

                    if (filePath != null) {

                        updateExercisePhotoFilePath(event.exerciseId, filePath)
                    } else {

                        _uiState.update { currentState ->
                            currentState.copy(errorMessage = "Error al guardar la imagen del ejercicio.")
                        }
                    }
                } else {

                    _uiState.update { currentState ->
                        currentState.copy(errorMessage = "No se seleccionó ninguna imagen.")
                    }
                }
            }
        }
    }

    private fun updateSessionNotes(notes: String) {
        _uiState.update { currentState ->
            currentState.copy(sessionNotes = notes)
        }



    }


    private fun updateExerciseNotes(exerciseId: String, notes: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->

                if (exercise.id == exerciseId) {
                    exercise.copy(notes = notes)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }

    private fun updateExercisePhotoFilePath(exerciseId: String, photoFilePath: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {

                    exercise.copy(equipmentPhoto = photoFilePath)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises).also { newState ->

                val updatedExercise = newState.exercises.find { it.id == exerciseId }

            }
        }
    }


    private fun updateSelectedDay(day: String) {
        _uiState.update { currentState ->
            currentState.copy(selectedDay = day)
        }
    }

    private fun updateExerciseName(name: String) {
        _uiState.update { currentState ->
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
                    sets = emptyList(),
                    notes = null,

                    equipmentPhoto = null
                )
                currentState.copy(
                    exercises = (currentState.exercises + newExercise),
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


    fun addSetToExercise(exerciseId: String) {
        val currentSessionId = _uiState.value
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
                        sessionId = currentSessionId.toString()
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


            if (currentState.selectedDay.isBlank()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Por favor, selecciona un día para la sesión."
                    )
                }
                return@launch
            }

            if (currentState.exercises.isEmpty()) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Añade al menos un ejercicio.")
                }
                return@launch
            }


            currentState.exercises.forEach { ex ->

            }


            val sessionToSave = Session(
                id = UUID.randomUUID().toString(),
                day = currentState.selectedDay,
                date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                exercises = currentState.exercises,
                notes = currentState.sessionNotes,
                sessionImageFilePath = ""
            )

            try {
                sessionRepository.insertSession(sessionToSave)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        saveSuccess = true,
                        newExerciseName = "",
                        exercises = emptyList(),
                        selectedDay = "Lunes",
                        sessionNotes = ""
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

