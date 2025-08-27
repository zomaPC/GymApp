package com.example.gymprogress.ui.state

import com.data.entities.Goal

data class GoalsUiState(
    val activeGoals: List<Goal> = emptyList(),
    val achievedGoals: List<Goal> = emptyList(),
    val isLoading: Boolean = false,

    )
