package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.Exercise
import java.util.UUID

data class NewSessionUiState(
    val id: String = UUID.randomUUID().toString(),
    val selectedDay: String = "Lunes",
    val sessionNotes: String = "",
    val aiRoutineRawText: String? = null,
    val sessionImageUri: String? = null,
    val newExerciseName: String = "",
    val exercises: List<Exercise> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false,
    val showStepByStepGuide: Boolean = false
)
