package com.example.gymprogress.domain.model

data class Exercise(
    val id: String,
    //val sessionId: String,
    val name: String,
    val equipment: String? = null,
    val equipmentPhoto: String? = null,
    val sets: List<ExerciseSet> = emptyList(),
    val notes: String? = null
){
    val volume: Double
        get() = sets.sumOf { it.weight * it.reps }
}



