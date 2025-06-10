package com.example.gymprogress.domain.model


import java.util.UUID

data class Session(
    val id: String = UUID.randomUUID().toString(),
    val day: String,
    val date: String,
    val exercises: List<Exercise> = emptyList()
){
    // Cálculo del volumen total de la sesión
    val totalVolume: Int
        get() = exercises.sumOf { it.volume }
}