package com.example.gymprogress.ui.modelsUi

import java.util.stream.DoubleStream

data class SetViewData(
    val setNumber: Int,
    val weight: Double,
    val reps: Int,
    val notes: String? = null
)
