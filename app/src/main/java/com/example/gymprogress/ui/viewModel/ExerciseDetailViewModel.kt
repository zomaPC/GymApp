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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.util.UUID

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository
): ViewModel(){
    private val _uiState = MutableStateFlow(ExerciseDetailUiState())
    val uiState: StateFlow<ExerciseDetailUiState> = _uiState.asStateFlow()

    init {
        val sessionIdFromNav: String? = savedStateHandle[Screen.ExerciseDetail.SESSION_ID_ARG]
        val exerciseIdFromNav: String? = savedStateHandle[Screen.ExerciseDetail.EXERCISE_ID_ARG]
        // val sessionId: String? = saveStateHandle.get<String>("sessionId_arg_if_you_pass_it") // Si pasaras el ID de sesión

        Log.d("ExerciseDetailVM", "Init: sessionIdFromNav = $sessionIdFromNav, exerciseIdFromNav = $exerciseIdFromNav")



        if (sessionIdFromNav == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "ID de sesión no proporcionado. No se puede continuar."
                )
            }
            Log.e("ExerciseDetailVM", "Error: SessionId es null en SavedStateHandle.")
        } else {
            // Tenemos un sessionId, ahora vemos el exerciseId
            if (exerciseIdFromNav != null && exerciseIdFromNav.lowercase() != "new") {
                // Cargamos un ejercicio existente
                _uiState.update { it.copy(sessionId = sessionIdFromNav) } // Guardamos el sessionId en el UiState
                onEvent(ExerciseDetailEvent.LoadExerciseDetails(exerciseIdFromNav))
            } else if (exerciseIdFromNav != null && exerciseIdFromNav.lowercase() == "new") {
                // Creamos un nuevo ejercicio para la sesión existente
                val newGeneratedExerciseId = UUID.randomUUID().toString() // Genera un ID único para el nuevo ejercicio
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionId = sessionIdFromNav,
                        exerciseId = newGeneratedExerciseId, // ID para el nuevo ejercicio
                        exerciseName = "", // O un nombre por defecto
                        sets = emptyList(),
                        notes = "",
                        errorMessage = null
                    )
                }
                Log.d("ExerciseDetailVM", "Modo nuevo ejercicio para sesión: $sessionIdFromNav, nuevo exerciseId: $newGeneratedExerciseId")
            } else {
                // Caso inesperado o exerciseId es null (aunque la ruta lo requiere)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionId = sessionIdFromNav, // Aún podríamos tener el sessionId
                        errorMessage = "ID de ejercicio no válido o faltante."
                    )
                }
                Log.e("ExerciseDetailVM", "Error: exerciseId no es 'new' ni un ID válido, o es null.")
            }
        }
    }
    fun onEvent(event: ExerciseDetailEvent){
        when(event){

                is ExerciseDetailEvent.LoadExerciseDetails -> loadExerciseDetails(event.exerciseId)
                is ExerciseDetailEvent.OnWeightChanged -> _uiState.update { it.copy(currentWeightInput = event.weight) }
                is ExerciseDetailEvent.OnRepsChanged -> _uiState.update { it.copy(currentRepsInput = event.reps) }
                is ExerciseDetailEvent.OnAddSet -> addSet()
                is ExerciseDetailEvent.OnRemoveSet -> removeSet(event.set)
                is ExerciseDetailEvent.OnNotesChanged -> _uiState.update { it.copy(notes = event.notes) }
                is ExerciseDetailEvent.OnEquipmentPhotoAdded -> _uiState.update { it.copy(equipmentPhotoUri = event.photoUri) }

                is ExerciseDetailEvent.ResetSaveSuccess -> _uiState.update{ currentState ->
                    currentState.copy(saveSuccess = false, errorMessage = null)
                }

            ExerciseDetailEvent.OnSaveExerciseDetails -> TODO()
        }
    }
    private fun loadExerciseDetails(exerciseIdToLoad: String) {
        val currentSessionIdFromState = _uiState.value.sessionId
        if (currentSessionIdFromState == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Error interno: ID de sesión no disponible en UiState para cargar el ejercicio.") }
            Log.e("ExerciseDetailVM", "loadExerciseDetails: currentSessionIdFromState es null.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, exerciseId = exerciseIdToLoad /* ya tenemos sessionId en UiState */) }
            try {
                Log.d("ExerciseDetailVM", "Cargando ejercicio $exerciseIdToLoad de sesión $currentSessionIdFromState")
                val session = sessionRepository.getSessionById(currentSessionIdFromState).firstOrNull()
                val exercise = session?.exercises?.find { it.id == exerciseIdToLoad } // Declarar exercise aquí

                if (exercise != null) {
                    _uiState.update {
                        it.copy(
                            exerciseName = exercise.name, // CORREGIDO: usar exercise.name
                            sets = exercise.sets,
                            notes = exercise.notes ?: "",
                            equipmentPhotoUri = exercise.equipmentPhoto, // Asumiendo que Exercise tiene equipmentPhoto
                            isLoading = false,
                            errorMessage = null
                            // sessionId ya está en UiState
                        )
                    }
                    Log.d("ExerciseDetailVM", "Ejercicio cargado: ${exercise.name}")
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "No se encontró el ejercicio en la sesión.") }
                    Log.w("ExerciseDetailVM", "Ejercicio $exerciseIdToLoad no encontrado en sesión $currentSessionIdFromState")
                }
            } catch (e: Exception) {
                Log.e("ExerciseDetailVM", "Error al cargar los detalles del ejercicio $exerciseIdToLoad: ${e.message}", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al cargar: ${e.message}") }
            }
        }
    }
    private fun addSet() {
        val weightStr = _uiState.value.currentWeightInput
        val repsStr = _uiState.value.currentRepsInput
        val weight = weightStr.toIntOrNull()
        val reps = repsStr.toIntOrNull()

        val activeSessionId = _uiState.value.sessionId // Usar el sessionId del UiState
        if (activeSessionId == null) {
            _uiState.update { it.copy(errorMessage = "ID de sesión no disponible para añadir la serie.") }
            Log.e("ExerciseDetailVM", "addSet: activeSessionId es null.")
            return
        }



        if (weight != null && weight > 0 && reps != null && reps > 0) {
            val newSet = ExerciseSet(
                weight = weight,
                reps = reps,
                sessionId = activeSessionId // CORREGIDO: usar activeSessionId del UiState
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
            // Si ExerciseSet tiene un ID único, es mejor filtrar por él.
            // Si no, la comparación de instancias funciona si son las mismas instancias.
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
        if (currentState.sessionId == null) { // Comprobación crucial
            _uiState.update { it.copy(errorMessage = "No se puede guardar: ID de sesión no válido.") }
            Log.e("ExerciseDetailVM", "saveExerciseDetails: sessionId es null en UiState.")
            return
        }
        if (currentState.sets.isEmpty() && currentState.exerciseName.isNotBlank()) { // Permitir guardar sin series si al menos tiene nombre
            Log.w("ExerciseDetailVM", "Guardando ejercicio '${currentState.exerciseName}' sin series.")
            // _uiState.update { it.copy(errorMessage = "Añade al menos una serie.") }
            // return // Comentado para permitir guardar ejercicio sin series si se desea
        }


        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val exerciseToSave = Exercise(
                    id = currentState.exerciseId, // Ya no debería ser nulo aquí
                    name = currentState.exerciseName,
                    // Asegurar que todas las series tengan el sessionId correcto de la sesión actual
                    sets = currentState.sets.map { it.copy(sessionId = currentState.sessionId) },
                    notes = currentState.notes,

                    equipmentPhoto = currentState.equipmentPhotoUri
                    // El modelo Exercise NO tiene sessionId, se asocia a través de la Session
                )
                Log.d("ExerciseDetailVM", "Intentando guardar ejercicio: ${exerciseToSave.id} para sesión ${currentState.sessionId}")

                val session = sessionRepository.getSessionById(currentState.sessionId).firstOrNull()
                if (session != null) {
                    val updatedExercises = session.exercises.toMutableList()
                    val existingExerciseIndex = updatedExercises.indexOfFirst { it.id == exerciseToSave.id }

                    if (existingExerciseIndex != -1) {
                        Log.d("ExerciseDetailVM", "Actualizando ejercicio existente: ${exerciseToSave.id}")
                        updatedExercises[existingExerciseIndex] = exerciseToSave
                    } else {
                        Log.d("ExerciseDetailVM", "Añadiendo nuevo ejercicio: ${exerciseToSave.id}")
                        updatedExercises.add(exerciseToSave)
                    }

                    val updatedSession = session.copy(exercises = updatedExercises)
                    sessionRepository.updateSession(updatedSession) // Este método debe manejar la actualización en Room

                    _uiState.update { it.copy(isLoading = false, saveSuccess = true) }
                    Log.i("ExerciseDetailVM", "Ejercicio guardado exitosamente: ${exerciseToSave.id} en sesión ${currentState.sessionId}")
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error: No se encontró la sesión para guardar el ejercicio.") }
                    Log.e("ExerciseDetailVM", "Error al guardar: Sesión ${currentState.sessionId} no encontrada.")
                }

            } catch (e: Exception) {
                Log.e("ExerciseDetailVM", "Error guardando detalles del ejercicio: ${e.message}", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al guardar: ${e.message}") }
            }
        }
    }

    /*private fun simulacionExerciseData(exerciseIdSim: String, currentSessionId: String): Exercise? {
        return when (exerciseIdSim) {
            "press_banca_id" -> Exercise(
                id = exerciseIdSim, // ID del ejercicio
                name = "Press Banca (Simulado)",
                // Los ExerciseSets necesitan el sessionId
                sets = listOf(
                    ExerciseSet(weight = 80, reps = 5, sessionId = currentSessionId),
                    ExerciseSet(weight = 80, reps = 5, sessionId = currentSessionId)
                ),
                notes = "Subir peso la próxima (Simulado)",
                equipmentPhoto = "",
                sessionId = TODO(),
                equipment = TODO() // o alguna URI de imagen simulada
            )
            // Añade más casos si es necesario
            else -> null
        }*/
    }

