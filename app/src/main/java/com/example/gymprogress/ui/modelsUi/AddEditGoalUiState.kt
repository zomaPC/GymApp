package com.example.gymprogress.ui.modelsUi

import com.example.gymprogress.data.entities.GoalTargetType

data class AddEditGoalUiState(
    val goalId: Long? = null,
    val description: String = "",
    val targetType: GoalTargetType = GoalTargetType.STRENGTH_EXERCISE_WEIGHT,
    val exerciseName: String = "",
    val targetValue: String = "",
    val unit: String = "kg",
    val initialValue: String = "",
    val notes: String = "",
    val isSaving: Boolean = false,
    val isLoadingGoal: Boolean = false,
    val saveSuccess: Boolean = false
)