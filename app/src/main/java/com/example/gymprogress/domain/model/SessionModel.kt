package com.example.gymprogress.domain.model


import java.util.UUID

data class Session(
    val id: String = UUID.randomUUID().toString(),
    val day: String,
    val date: String,
    val exercises: List<Exercise> = emptyList(),
    val notes: String? = null,
    val sessionImageFilePath: String? = null
){
    // Cálculo del volumen total de la sesión
    val totalVolume: Double
        get() = exercises.sumOf { exercise ->
            exercise.sets.sumOf { set ->
                (set.weight.toDouble() * set.reps.toDouble()).coerceAtLeast(0.0)
            }
        }
}
