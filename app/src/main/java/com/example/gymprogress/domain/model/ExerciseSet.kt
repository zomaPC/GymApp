package com.example.gymprogress.domain.model


data class ExerciseSet(
    val weight: Int,
    val reps: Int,
    val restTime: Int? = null,
    val notes: String? = null,
    var equipmentPhotoUri: String? = null
    )