package com.example.gymprogress.ui.modelsUi

import java.time.LocalDate

data class DetailedSessionViewData(
    val id: String,
    val date: LocalDate,
    val dayOfWeek: String,
    val sessionTitle: String? = null,
    val exercises: List<ExerciseViewData>,
    val totalSessionVolume: Int,
    val sessionNotes: String? = null
)
