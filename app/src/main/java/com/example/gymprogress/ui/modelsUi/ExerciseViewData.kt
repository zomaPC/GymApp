package com.example.gymprogress.ui.modelsUi

data class ExerciseViewData(
    val id: String,
    val name: String,
    val sets: List<SetViewData>,
    val totalVolumeForExercise: Int,
    val notes: String?,
    val equipmentPhoto: String?
)
