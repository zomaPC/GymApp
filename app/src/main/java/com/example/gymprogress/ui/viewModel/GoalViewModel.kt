package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.data.entities.GoalTargetType
import com.example.gymprogress.domain.repository.GoalRepository
import com.example.gymprogress.ui.modelsUi.AddEditGoalUiState
import com.example.gymprogress.ui.state.GoalsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class GoalViewModel @Inject constructor(
private val goalRepository: GoalRepository): ViewModel() {

    private val _isLoading = MutableStateFlow(true)


    val activeGoals: StateFlow<List<com.example.gymprogress.data.entities.Goal>> = goalRepository.getActiveGoals()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    val achievedGoals: StateFlow<List<com.example.gymprogress.data.entities.Goal>> = goalRepository.getAchievedGoals()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    val goalsUiState: StateFlow<GoalsUiState> = combine(
        activeGoals,
        achievedGoals,
        _isLoading
    ) { active, achieved, loading ->
        GoalsUiState(activeGoals = active, achievedGoals = achieved, isLoading = loading)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GoalsUiState()
    )
    init {

        viewModelScope.launch {

            _isLoading.value = false
        }
    }
    fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            goalRepository.deleteGoalById(goalId)
        }
    }
    private val _addEditGoalUiState = MutableStateFlow(AddEditGoalUiState())
    val addEditGoalUiState: StateFlow<AddEditGoalUiState> = _addEditGoalUiState.asStateFlow()


    fun loadGoal(goalId: Long?) {
        if (goalId == null || goalId == -1L) { // Nueva meta
            _addEditGoalUiState.value = AddEditGoalUiState(goalId = null)
            return
        }
        _addEditGoalUiState.value = _addEditGoalUiState.value.copy(isLoadingGoal = true)
        viewModelScope.launch {
            goalRepository.getGoalById(goalId).collect { goal ->
                if (goal != null) {
                    _addEditGoalUiState.value = AddEditGoalUiState(
                        goalId = goal.id,
                        description = goal.description,
                        targetType = goal.targetType,
                        exerciseName = goal.exerciseName ?: "",
                        targetValue = goal.targetValue.toString(),
                        unit = goal.unit,
                        initialValue = goal.initialValue.toString(),
                        notes = goal.notes ?: "",
                        isLoadingGoal = false
                    )
                } else {
                    // Manejar caso de meta no encontrada si es necesario
                    _addEditGoalUiState.value = _addEditGoalUiState.value.copy(isLoadingGoal = false)
                }
            }
        }
    }
    fun onDescriptionChange(description: String) {
        _addEditGoalUiState.value = _addEditGoalUiState.value.copy(description = description)
    }

    fun onTargetTypeChange(type: GoalTargetType) {
        _addEditGoalUiState.value = _addEditGoalUiState.value.copy(targetType = type, unit = getDefaultUnitForType(type))
        // Podrías resetear otros campos aquí si cambian significativamente con el tipo
    }

    fun onExerciseNameChange(name: String) {
        if (_addEditGoalUiState.value.targetType == GoalTargetType.STRENGTH_EXERCISE_WEIGHT) {
            _addEditGoalUiState.value = _addEditGoalUiState.value.copy(exerciseName = name)
        }
    }

    fun onTargetValueChange(value: String) {
        _addEditGoalUiState.value = _addEditGoalUiState.value.copy(targetValue = value)
    }

    fun onUnitChange(unit: String) {
        _addEditGoalUiState.value = _addEditGoalUiState.value.copy(unit = unit)
    }
    fun onInitialValueChange(value: String) {
        _addEditGoalUiState.value = _addEditGoalUiState.value.copy(initialValue = value)
    }

    fun onNotesChange(notes: String) {
        _addEditGoalUiState.value = _addEditGoalUiState.value.copy(notes = notes)
    }

    fun saveGoal() {
        val currentState = _addEditGoalUiState.value
        val targetVal = currentState.targetValue.toDoubleOrNull()?:0.0
        val initialVal = currentState.initialValue.toDoubleOrNull()?:0.0

        if (currentState.description.isBlank()
            ) {
            // TODO: Mostrar error al usuario (ej. con un Snackbar o un campo de error)
            return
        }

        _addEditGoalUiState.value = currentState.copy(isSaving = true, saveSuccess = false)

        val goalToSave = com.example.gymprogress.data.entities.Goal(
            id = currentState.goalId ?: 0L,
            description = currentState.description,
            targetType = currentState.targetType,
            exerciseName = if (currentState.targetType == GoalTargetType.STRENGTH_EXERCISE_WEIGHT) currentState.exerciseName.ifBlank { null } else null,
            targetValue = targetVal,
            unit = currentState.unit,
            initialValue = initialVal,
            currentValue = initialVal, // Al crear, el valor actual es el inicial
            startDate = Date(), // Fecha actual
            notes = currentState.notes.ifBlank { null },
            isAchieved = false
        )
        viewModelScope.launch {
            try {
                if (goalToSave.id == 0L) {
                    goalRepository.insertGoal(goalToSave)
                } else {

                    val originalGoal = if(currentState.goalId != null) goalRepository.getGoalById(currentState.goalId).first() else null
                    val updatedGoal = goalToSave.copy(
                        currentValue = originalGoal?.currentValue ?: initialVal,
                        isAchieved = originalGoal?.isAchieved ?: false,
                        startDate = originalGoal?.startDate ?: Date()
                    )
                    goalRepository.updateGoal(updatedGoal)
                }
                _addEditGoalUiState.value = currentState.copy(isSaving = false, saveSuccess = true)
            } catch (e: Exception) {
                // TODO: Manejar error
                _addEditGoalUiState.value = currentState.copy(isSaving = false)
            }
        }
    }
    fun resetSaveSuccess() {
        _addEditGoalUiState.value = _addEditGoalUiState.value.copy(saveSuccess = false)
    }

    private fun getDefaultUnitForType(type: GoalTargetType): String {
        return when (type) {
            GoalTargetType.STRENGTH_EXERCISE_WEIGHT -> "kg"
            GoalTargetType.BODY_WEIGHT -> "kg"
            GoalTargetType.CONSISTENCY_TRAINING_DAYS -> "días"

        }
    }
}