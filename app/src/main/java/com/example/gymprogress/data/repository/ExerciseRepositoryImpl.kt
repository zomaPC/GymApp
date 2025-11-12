package com.example.gymprogress.data.repository

import com.example.gymprogress.data.dao.ExerciseDao
import com.example.gymprogress.domain.model.relations.ExerciseWithSets
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ExerciseRepositoryImpl @Inject constructor(
    private val exerciseDao: ExerciseDao
) : ExerciseRepository {

    override fun getExercisesForSessionStream(sessionId: String): Flow<List<ExerciseWithSets>> {
        return exerciseDao.getExercisesWithSetsForSession(sessionId)
    }
}
