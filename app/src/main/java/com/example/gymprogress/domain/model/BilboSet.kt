package com.example.gymprogress.domain.model


data class BilboSet(
    val title: String,          // Ej: "Serie de Activación (Bilbo)"
    val weight: String,         // Ej: "53 kg"
    val reps: String,           // Ej: "15-50 (máximas posibles)"
    val description: String     // Ej: "Dejar 1-3 reps en reserva"
)
