package com.example.gymprogress.domain.model

/**
 * Modelo de datos para representar un ejercicio en la UI de edición.
 * Usa Strings para el peso y las repeticiones para facilitar la edición en TextFields.
 */
data class ExerciseUI(
    val id: String,
    val name: String,
    val sets: List<SetUI>,
    val photoUri: String? = null
) {
    data class SetUI(
        val weight: String,
        val reps: String
    ) {
        fun toDomain(): ExerciseSet {
            return ExerciseSet(
                weight = weight.toDoubleOrNull() ?: 0.0,
                reps = reps.toIntOrNull() ?: 0,
                sessionId = "" // El sessionId se asignará en el ViewModel al guardar
            )
        }
    }
}