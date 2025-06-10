package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.Exercise

// Estados de la UI
data class NewSessionUiState(
    val selectedDay: String = "Lunes",
    val availableDays: List<String> = listOf(
        "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"
    ),
    val newExerciseName: String = "",
    val exercises: List<Exercise> = emptyList(),
    val isLoading: Boolean = false
)
