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
            Log.d("SessionDetailViewModel", "New session")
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

                Log.d("SessionDetailVM_Load", "Cargando sesión ID: $sessionId. Objeto Session desde repo: $session")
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
                    Log.w("SessionDetailVM_Load", "Sesión NO encontrada para ID: $sessionId")
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Sesión no encontrada") }
                }
            } catch (e: Exception) {
                Log.e("SessionDetailVM_Load", "Error al cargar la sesión: ${e.message}", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al cargar la sesión: ${e.message}") }
            }
        }
    }

    fun onSessionNotesChange(newNotes: String) {
        _uiState.update { it.copy(sessionNotes = newNotes) }
    }


    fun onSessionImageSelected(uri: Uri?) {
        if (uri == null) {
            Log.d("SessionDetailVM_Image", "URI de imagen seleccionada es null.")
            return
        }
        viewModelScope.launch {
            Log.d("SessionDetailVM_Image", "URI de imagen seleccionada: $uri")
            // _uiState.update { it.copy(isImageLoading = true) } // Si quieres un loader para la copia

            val filePath = FileUtils.copyUriToInternalStorage(applicationContext, uri)?.trim()
            Log.d("SessionDetailViewModel", "Imagen guardada en: $filePath") // "SessionDetailViewModel" -> "SessionDetailVM_Image" para consistencia?

            if (!filePath.isNullOrBlank()) {
                Log.d("SessionDetailVM_Image", "filePath NO es null NI BLANK. Actualizando UiState con filePath: $filePath")
                _uiState.update {
                    it.copy(
                        sessionImageFilePath = filePath, // Esta será la ruta para guardar
                        tempImageUriForDisplay = filePath, // Esta se usará para mostrar inmediatamente
                        errorMessage = null // Limpiar error de imagen si lo hubo
                        // isImageLoading = false
                    )
                }
                Log.d("SessionDetailVM_Image", "UiState DESPUÉS de actualizar. sessionImageFilePath: ${_uiState.value.sessionImageFilePath}, tempImageUriForDisplay: ${_uiState.value.tempImageUriForDisplay}")
            } else {
                Log.e("SessionDetailVM_Image", "filePath SÍ ES NULL o BLANK. Error al guardar imagen.")
                _uiState.update {
                    it.copy(
                        errorMessage = "Error al guardar la imagen"
                        // isImageLoading = false
                    )
                }
            }
        }
    }

    fun updateDate(newDate: LocalDate) {
        _uiState.update { it.copy(date = newDate.format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    }

    fun addExercise(exerciseName: String) { // `exerciseName` aquí se usa como nombre inicial
        val currentSessionId = ""
        val initialSet = ExerciseSet(weight = 0, reps = 0, sessionId = currentSessionId)
        val newExercise = Exercise(
            id = UUID.randomUUID().toString(),
            name = exerciseName, // Nombre inicial del ejercicio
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
            val updatedExercises = currentState.exercises.mapIndexed { eIndex, exercise -> // No necesitas toMutableList() aquí
                if (eIndex == exerciseIndex) {
                    val updatedSets = exercise.sets.mapIndexed { sIndex, set -> // Tampoco aquí
                        if (sIndex == setIndex) {
                            set.copy(
                                reps = reps.toIntOrNull() ?: set.reps,
                                weight = weight.toIntOrNull() ?: set.weight
                            )
                        } else {
                            set
                        }
                    } // .toMutableList() no es necesario si solo mapeas
                    exercise.copy(sets = updatedSets)
                } else {
                    exercise
                }
            }
            currentState.copy(exercises = updatedExercises)
        }
    }

    fun addSetToExercise(exerciseId: String) { // Es mejor usar el ID del ejercicio que el índice
        val currentSessionId = _uiState.value.sessionId
        if (currentSessionId == null) {
            Log.e("ViewModel", "No se puede añadir serie, sessionId es null en UiState.")
            _uiState.update { it.copy(errorMessage = "No se puede añadir serie: ID de sesión no disponible.") }
            return
        }

        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { existingExercise ->
                if (existingExercise.id == exerciseId) {
                    val newSet = ExerciseSet(
                        weight = 0,
                        reps = 0,
                        sessionId = currentSessionId // La nueva serie pertenece a la sesión actual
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
            val updatedExercises = currentState.exercises.mapIndexed { eIndex, ex -> // No necesitas toMutableList()
                if (eIndex == exerciseIndex) {
                    val updatedSets = ex.sets.toMutableList() // Aquí sí necesitas mutabilidad para removeAt
                    if (setIndex in updatedSets.indices) {
                        updatedSets.removeAt(setIndex)
                    }
                    ex.copy(sets = updatedSets.toList()) // Convertir de nuevo a List inmutable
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
                Log.d("SessionDetailVM_Save", "Intentando guardar. SessionId actual en UiState: '${currentSessionState.sessionId}'")
                Log.d("SessionDetailVM_Save", "Ruta de imagen a guardar (de UiState): '${currentSessionState.sessionImageFilePath}'") // Correcto, usa la ruta que puede haber sido actualizada por onSessionImageSelected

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

                val isNewSession = currentSessionState.sessionId.isNullOrBlank() // El "new" ya se maneja aquí. Si es "new", sessionId es null en UiState desde el init.
                // O si se navega con "new", loadSession no lo encontrará y sessionId permanecerá null.

                val sessionIdToUse = if (isNewSession) {
                    UUID.randomUUID().toString()
                } else {
                    currentSessionState.sessionId!! // Si no es nueva, sessionId debe estar presente
                }

                val sessionToSave = Session(
                    id = sessionIdToUse,
                    date = currentSessionState.date,
                    exercises = validExercises,
                    day = LocalDate.parse(currentSessionState.date).dayOfWeek.name,
                    notes = currentSessionState.sessionNotes,
                    sessionImageFilePath = currentSessionState.sessionImageFilePath // Crucial: usa el valor del UiState
                )

                Log.d("SessionDetailVM_Save", "Objeto Session preparado: ID='${sessionToSave.id}', ImagePath='${sessionToSave.sessionImageFilePath}', NumExercises=${sessionToSave.exercises.size}")

                if (isNewSession) {
                    Log.d("SessionDetailVM_Save", "Detectada NUEVA sesión. Llamando INSERT con ID: ${sessionToSave.id}")
                    sessionRepository.insertSession(sessionToSave)
                } else {
                    Log.d("SessionDetailVM_Save", "Detectada sesión EXISTENTE. Llamando UPDATE con ID: ${sessionToSave.id}")
                    sessionRepository.updateSession(sessionToSave)
                }

                _uiState.update { it.copy(isLoading = false, isSessionSaved = true, errorMessage = null) }
                Log.d("SessionDetailVM_Save", "Operación completada. isSessionSaved = true")

            } catch (e: Exception) {
                Log.e("SessionDetailVM_Save", "Error al guardar la sesión: ${e.message}", e) // Añadir 'e' para stacktrace
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al guardar: ${e.message}") }
            }
        }
    }

    fun sessionSaveCompleted() {
        _uiState.update { it.copy(isSessionSaved = false) }
    }

    // Esta versión de updateExerciseName por índice parece no ser usada por la pantalla si usas la de ID.
    // fun updateExerciseName(exerciseIndex: Int, newName: String) { ... }

    // updateCanSaveState() no se llama en ninguna parte. Si es para habilitar/deshabilitar el botón de guardar,
    // tu `TopAppBar` ya usa `enabled = !uiState.isLoading`. Podrías añadir más condiciones si es necesario.
    // private fun updateCanSaveState() { ... }

    fun onExerciseNameChange(exerciseId: String, newName: String) {
        _uiState.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.id == exerciseId) {
                    Log.d("ViewModel_NameChange", "Updating name for exercise ID $exerciseId. Old: '${exercise.name}', New: '$newName'.")
                    exercise.copy(name = newName)
                } else {
                    exercise
                }
            }
            // Log.d("ViewModel_NameChange", "Exercises list after map (before state copy): $updatedExercises") // Puede ser muy verboso
            currentState.copy(
                exercises = updatedExercises
                // canSaveSession = true // Si `canSaveSession` se usa para habilitar el botón, esta lógica debe ser más robusta
                // o simplemente depender de `!uiState.isLoading` y que haya datos válidos.
            )
        }
    }
}
