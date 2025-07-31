package com.example.gymprogress.domain.model

import java.util.UUID


data class ExerciseSet(
    val id: String = UUID.randomUUID().toString(),
    val weight: Int,
    val reps: Int,
    val sessionId: String,
    val restTime: Int? = null,
    val notes: String? = null,
    var equipmentPhotoUri: String? = null
    )