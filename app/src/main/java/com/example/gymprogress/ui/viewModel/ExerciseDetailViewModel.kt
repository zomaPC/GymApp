package com.example.gymprogress.ui.viewModel

import android.util.Log.e
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.events.ExerciseDetailEvent
import com.example.gymprogress.ui.state.ExerciseDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    private val saveStateHandle: SavedStateHandle
): ViewModel(){
    private val _uiState = MutableStateFlow(ExerciseDetailUiState())
    val uiState: StateFlow<ExerciseDetailUiState> = _uiState.asStateFlow()

    init {
        // Recupera el exerciseId usando la constante que definiste en Screen.ExerciseDetail
        val exerciseId: String? = saveStateHandle.get<String>(Screen.ExerciseDetail.EXERCISE_ID_ARG)
        if (exerciseId != null) {
            onEvent(ExerciseDetailEvent.LoadExerciseDetails(exerciseId))
        } else {
            // Manejar error: ID no encontrado
            _uiState.update { it.copy(errorMessage = "ID de ejercicio no proporcionado.") }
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
                is ExerciseDetailEvent.OnSaveExerciseDetails -> saveExerciseDetails()
                is ExerciseDetailEvent.ResetSaveSuccess -> _uiState.update{ currentState ->
                    currentState.copy(saveSuccess = false, errorMessage = null)
                }
        }
    }
    private fun loadExerciseDetails(exerciseId: String){ // exerciseId NO es nulo aquí
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, exerciseId = exerciseId) }
            try {
                val exercise = simulacionExerciseData(exerciseId) // exercise SÍ PUEDE SER NULO
                if (exercise != null) {
                _uiState.update {
                    it.copy(
                        exerciseName = exercise.name, // ERROR si exercise es null
                        sets = exercise.sets,         // ERROR si exercise es null
                        notes = exercise?.notes ?: "", // ERROR si exercise es null (antes del ?:)
                        equipmentPhotoUri = exercise?.equipmentPhoto, // ERROR si exercise es null
                        isLoading = false,
                        errorMessage = null
                    )
                }
                } else {
                    uiState.value.errorMessage
                     }
            } catch (e: Exception) {
                uiState.value.errorMessage
            }
        }
    }
    private fun addSet(){
        val weightStr = _uiState.value.currentWeightInput
        val repsStr = _uiState.value.currentRepsInput
        val weight = weightStr.toIntOrNull()
        val reps = repsStr.toIntOrNull()

        if(weight != null && weight >0 && reps != null && reps > 0){
            val newSet = ExerciseSet(weight = weight, reps = reps)
            _uiState.update {
                it.copy(
                    sets = it.sets + newSet,
                    currentRepsInput = "",
                    currentWeightInput = ""
                )
            }
        }else{
            _uiState.update { it.copy(errorMessage = "Peso y repeticiones deben ser números válidos.") }
        }
    }
    private fun removeSet(setToRemove: ExerciseSet) {
        _uiState.update {
            it.copy(sets = it.sets.filterNot { it == setToRemove }) //comparar los ids
        }
    }
    private fun saveExerciseDetails(){
        val currentState = _uiState.value
        if(currentState.exerciseId == null){
            _uiState.update { it.copy(errorMessage = "No se pude guardar el ejercicios")
            return}
        }
        if(currentState.sets.isEmpty()){
            _uiState.update { it.copy(errorMessage = "Añade al menos un ejercicio")
            return}
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val exerciseToSave = Exercise(
                    id = currentState.exerciseId.toString(),
                    name = currentState.exerciseName,
                    sets = currentState.sets,
                    notes = currentState.notes,
                    equipment = currentState.equipmentPhotoUri
                )
                // --- Lógica para guardar en el repositorio ---
                // exerciseRepository.updateExercise(exerciseToSave)
                kotlinx.coroutines.delay(1000) // Simulación
                _uiState.update { it.copy(isLoading = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error al guardar: ${e.message}") }
            }
        }
    }
    // Función de simulación, reemplaza con tu repositorio
    private fun simulacionExerciseData(id: String): Exercise? {
        return when (id) {
            "press_banca_id" -> Exercise(id, "Press Banca", sets = listOf(ExerciseSet(80,5), ExerciseSet(80,5)), notes = "Subir peso la próxima", equipmentPhoto = null)
            else -> null
        }
    }
}