package com.data.entities

enum class GoalTargetType(val displayname: String) {
    STRENGTH_EXERCISE_WEIGHT("Fuerza - peso en Ejercicio"),   // Levantar X peso en Y ejercicio
    // STRENGTH_EXERCISE_VOLUME, // Podríamos añadirlo después si quieres
    BODY_WEIGHT("Peso Corporal"),                // Alcanzar X peso corporal
    CONSISTENCY_TRAINING_DAYS ("Consistencia en dias de entrenamiento")  // Entrenar X días en un periodo
    // Puedes añadir más tipos después
}