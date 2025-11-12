package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.model.relations.ExerciseWithSets

data class PrDetailState(
    val session: Session? = null,
    val exercises: List<ExerciseWithSets> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
