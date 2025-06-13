package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.Exercise

// Estados de la UI

data class NewSessionUiState(
    val selectedDay: String = "Lunes", // Valor inicial por defecto
    val newExerciseName: String = "",
    val exercises: List<Exercise> = emptyList(),
    val isLoading: Boolean = false,
    // --- AÑADE ESTOS CAMPOS ---
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false
)
