package com.example.gymprogress.domain.repository

import java.util.Date

data class BodyMeasurementInput(
    val date: Date = Date(), // Fecha actual por defecto
    val arm: Double?,
    val chest: Double?,
    val waist: Double?,
    val hip: Double?,
    val thigh: Double?,
    val calf: Double?,     // Opcional
    val bodyFat: Double?  // Opcional
)