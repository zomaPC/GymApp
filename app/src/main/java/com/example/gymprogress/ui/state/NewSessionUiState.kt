package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.Exercise

// Estados de la UI

data class NewSessionUiState(
    val selectedDay: String = "Lunes",
    val sessionNotes: String = "",
    val newExerciseName: String = "",
    val exercises: List<Exercise> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false
)
