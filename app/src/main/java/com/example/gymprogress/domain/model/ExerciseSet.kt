package com.example.gymprogress.domain.model

import java.util.UUID


data class ExerciseSet(
    val id: String = UUID.randomUUID().toString(),
    val weight: Double,
    val reps: Int,
    val sessionId: String,
    val restTime: Int? = null,
    val notes: String? = null,
    var equipmentPhotoUri: String? = null
    ){
    val estimatedOneRepMax: Double?
        get() {
            if (reps <= 0 || weight <= 0) return null
            if (reps == 1) return weight.toDouble()
            return weight.toDouble() * (1 + (reps / 30.0))
        }
}

