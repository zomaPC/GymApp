package com.example.gymprogress.ui.state

import com.example.gymprogress.data.entities.Goal

data class GoalsUiState(
    val activeGoals: List<Goal> = emptyList(),
    val achievedGoals: List<Goal> = emptyList(),
    val isLoading: Boolean = false,

    )
