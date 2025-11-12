package com.example.gymprogress.data.repository

import com.example.gymprogress.domain.model.relations.ExerciseWithSets
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    fun getExercisesForSessionStream(sessionId: String): Flow<List<ExerciseWithSets>>
}
