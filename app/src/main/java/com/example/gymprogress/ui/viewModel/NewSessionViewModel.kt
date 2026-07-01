package com.example.gymprogress.ui.viewModel

import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.GoalRepository
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.events.NewSessionEvent
import com.example.gymprogress.ui.state.NewSessionUiState
import com.example.gymprogress.ui.utils.FileUtils
import com.example.gymprogress.ui.utils.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class NewSessionViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val goalRepository: GoalRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val applicationContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewSessionUiState())
    val uiState: StateFlow<NewSessionUiState> = _uiState

    init {
        println("NewSessionViewModel INIT")

        var sourceSessionId = savedStateHandle.get<String>("sourceSessionId")
        println("ID recibido en ViewModel: $sourceSessionId")
        if (sourceSessionId != null && sourceSessionId.contains("=")) {
            sourceSessionId = sourceSessionId.substringAfter("=")
        }
        if (sourceSessionId != null) {
            println("ID LIMPIO para buscar en BD: $sourceSessionId") // Debug
            loadSessionAsTemplate(sourceSessionId)
        }
        val initialNotes = savedStateHandle.get<String>("initialNotes")
        if (!initialNotes.isNullOrBlank()) {
            _uiState.update {
                it.copy(aiRoutineRawText = initialNotes) // Guardamos el texto en el nuevo campo
            }
            // Si las notas contienen una rutina generada por IA, intentamos extraer los ejercicios
            parseAiRoutine(initialNotes)
        }
    }

    private fun parseAiRoutine(aiText: String) {
        // Lógica simple para extraer ejercicios: buscar líneas que parecen ejercicios (ej: "1. Press Banca")
        // O simplemente buscar nombres conocidos. 
        // Para ser más robustos, buscamos patrones comunes en las respuestas de Gemini
        
        val exercisesFound = mutableListOf<Exercise>()
        val lines = aiText.lines()
        
        lines.forEach { line ->
            // Buscamos líneas que empiecen por número o guion y tengan texto
            val exercisePattern = Regex("""^(?:\d+\.|\*|-)\s*(.+)""")
            val match = exercisePattern.find(line.trim())
            
            if (match != null) {
                val exerciseName = match.groupValues[1].trim()
                // Evitamos meter líneas de texto genéricas, solo si tienen sentido
                if (exerciseName.length in 3..40 && !exerciseName.contains("calentamiento", ignoreCase = true)) {
                    exercisesFound.add(
                        Exercise(
                            id = UUID.randomUUID().toString(),
                            name = exerciseName,
                            sets = emptyList(),
                            notes = null,
                            equipmentPhoto = null
                        )
                    )
                }
            }
        }

        if (exercisesFound.isNotEmpty()) {
            _uiState.update { it.copy(exercises = it.exercises + exercisesFound) }
        }
    }

    private fun loadSessionAsTemplate(sourceSessionId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val oldSession = sessionRepository.getSessionById(sourceSessionId).firstOrNull()
          if  (oldSession != null) {
                val clonedExercises = oldSession.exercises.map { oldExercise ->
                    Exercise(
                        id = UUID.randomUUID().toString(), // ID Nuevo
                        name = oldExercise.name,
                        sets = emptyList(), // <--- IMPORTANTE: Empezamos sin series
                        notes = oldExercise.notes,
                        equipmentPhoto = oldExercise.equipmentPhoto
                    )
                }

              _uiState.update {
                  it.copy(
                      isLoading = false,
                      selectedDay = oldSession.day, // Pre-seleccionamos el día (ej: Lunes)
                      exercises = clonedExercises,  // <--- Aquí van los ejercicios
                      sessionNotes = "", // Limpiamos notas viejas
                      sessionImageUri = null // Limpiamos foto vieja
                  )
              }
          } else {
              _uiState.update { it.copy(isLoading = false) }
          }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun onEvent(event: NewSessionEvent) {
        when (event) {
            is NewSessionEvent.OnDaySelected -> updateSelectedDay(event.day)
            is NewSessionEvent.OnExerciseNameChanged -> updateExerciseName(event.name)
            is NewSessionEvent.OnAddExercise -> addExercise()
            is NewSessionEvent.OnAddExerciseWithName -> addExerciseDirectly(event.name)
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
            is NewSessionEvent.OnExerciseNotesChanged -> updateExerciseNotes(event.exerciseId, event.notes)
            is NewSessionEvent.OnSessionNotesChanged -> updateSessionNotes(event.notes)
            is NewSessionEvent.OnExercisePhotoAdded -> handleExercisePhotoAdded(event.exerciseId, event.uri)
            is NewSessionEvent.OnSessionImageSelected -> handleSessionPhotoAdded(event.uri)
        }
    }

    private fun handleSessionPhotoAdded(uriString: String) {
        if (uriString.isNotBlank()) {
            val imageUri = Uri.parse(uriString)
            val desiredFileName = "session_${_uiState.value.id}_${System.currentTimeMillis()}"
            val filePath = FileUtils.copyUriToInternalStorage(applicationContext, imageUri, desiredFileName)

            if (filePath != null) {
                _uiState.update { it.copy(sessionImageUri = filePath) }
            } else {
                _uiState.update { it.copy(errorMessage = "Error al guardar la imagen de la sesión.") }
            }
        } else {
            _uiState.update { it.copy(errorMessage = "No se seleccionó ninguna imagen.") }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun updateStrengthGoalProgress(exerciseName: String, newWeight: Double) {
        viewModelScope.launch {
            val activeGoals = goalRepository.getActiveGoalsByExerciseName(exerciseName).firstOrNull()

            activeGoals?.forEach { goal ->
                // Solo si el nuevo peso es mayor que el progreso actual
                if (newWeight > goal.currentValue) {
                    val goalAchieved = newWeight >= goal.targetValue

                    val achievedDateValue = if (goalAchieved) {
                        Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant())
                    } else {
                        goal.achievedDate
                    }

                    // Lanzar notificación si se acaba de cumplir la meta
                    if (goalAchieved && !goal.isAchieved) {
                        NotificationHelper.showGoalAchievedNotification(
                            applicationContext,
                            exerciseName,
                            "$newWeight kg"
                        )
                    }

                    val updatedGoal = goal.copy(
                        currentValue = newWeight.toFloat().toDouble(),
                        isAchieved = goalAchieved,
                        achievedDate = achievedDateValue
                    )
                    goalRepository.updateGoal(updatedGoal)
                }
            }
        }
    }

    private fun handleExercisePhotoAdded(exerciseId: String, uriString: String) {
        if (uriString.isNotBlank()) {
            val imageUri = Uri.parse(uriString)
            val desiredFileName = "exercise_${exerciseId}_${System.currentTimeMillis()}"
            val filePath = FileUtils.copyUriToInternalStorage(applicationContext, imageUri, desiredFileName)

            if (filePath != null) {
                updateExercisePhotoFilePath(exerciseId, filePath)
            } else {
                _uiState.update { it.copy(errorMessage = "Error al guardar la imagen del ejercicio.") }
            }
        } else {
            _uiState.update { it.copy(errorMessage = "No se seleccionó ninguna imagen.") }
        }
    }

    private fun updateSessionNotes(notes: String) {
        _uiState.update { it.copy(sessionNotes = notes) }
    }

    private fun updateExerciseNotes(exerciseId: String, notes: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map {
                if (it.id == exerciseId) it.copy(notes = notes) else it
            }
            currentState.copy(exercises = updatedExercises)
        }
    }

    private fun updateExercisePhotoFilePath(exerciseId: String, photoFilePath: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map {
                if (it.id == exerciseId) it.copy(equipmentPhoto = photoFilePath) else it
            }
            currentState.copy(exercises = updatedExercises)
        }
    }

    private fun updateSelectedDay(day: String) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    private fun updateExerciseName(name: String) {
        _uiState.update { it.copy(newExerciseName = name) }
    }

    private fun addExerciseDirectly(name: String) {
        if (name.isNotBlank()) {
            val newExercise = Exercise(
                id = UUID.randomUUID().toString(),
                name = name,
                sets = emptyList(),
                notes = null,
                equipmentPhoto = null
            )
            _uiState.update { it.copy(exercises = it.exercises + newExercise) }
        }
    }

    private fun addExercise() {
        val currentName = _uiState.value.newExerciseName
        if (currentName.isNotBlank()) {
            val newExercise = Exercise(
                id = UUID.randomUUID().toString(),
                name = currentName,
                sets = emptyList(),
                notes = null,
                equipmentPhoto = null
            )
            _uiState.update { it.copy(exercises = it.exercises + newExercise, newExerciseName = "") }
        }
    }

    private fun removeExercise(exerciseId: String) {
        _uiState.update { currentState ->
            currentState.copy(exercises = currentState.exercises.filter { it.id != exerciseId })
        }
    }

    fun addSetToExercise(exerciseId: String) {
        val sessionId = _uiState.value.id
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {
                    val newSet = ExerciseSet(
                        id = UUID.randomUUID().toString(),
                        weight = 0.0,
                        reps = 0,
                        sessionId = sessionId,
                        notes = ""
                    )
                    exercise.copy(sets = exercise.sets + newSet)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises, errorMessage = null)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun updateSetInExercise(exerciseId: String, setIndex: Int, updatedSet: ExerciseSet) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {
                    val newSets = exercise.sets.toMutableList().apply { this[setIndex] = updatedSet }

                    // Actualizar progreso de metas
                    _uiState.value.exercises.find { it.id == exerciseId }?.let {
                        updateStrengthGoalProgress(it.name, updatedSet.weight)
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
                    val newSets = exercise.sets.toMutableList().apply { removeAt(setIndex) }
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
                _uiState.update { it.copy(isLoading = false, errorMessage = "Por favor, selecciona un día para la sesión.") }
                return@launch
            }

            if (currentState.exercises.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Añade al menos un ejercicio.") }
                return@launch
            }

            // Asegurar que todas las series tengan el sessionId correcto
            val exercisesWithCorrectSessionId = currentState.exercises.map { exercise ->
                exercise.copy(
                    sets = exercise.sets.map { set ->
                        set.copy(sessionId = currentState.id)
                    }
                )
            }

            val sessionToSave = Session(
                id = currentState.id,
                day = currentState.selectedDay,
                date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                exercises = exercisesWithCorrectSessionId,
                notes = currentState.sessionNotes.ifBlank { null },
                sessionImageFilePath = currentState.sessionImageUri
            )

            try {
                sessionRepository.insertSession(sessionToSave)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        saveSuccess = true,
                        // IMPORTANTE: Limpiamos los ejercicios para que no reaparezcan si el usuario vuelve a entrar rápido
                        exercises = emptyList()
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al guardar sesión: ${e.localizedMessage}") }
            }
        }
    }
}