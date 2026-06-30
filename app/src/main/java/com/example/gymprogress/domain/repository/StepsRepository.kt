package com.example.gymprogress.domain.repository

import com.example.gymprogress.data.entities.DailyStepsEntity
import kotlinx.coroutines.flow.Flow

interface StepsRepository {
    suspend fun insertOrUpdateSteps(dailySteps: DailyStepsEntity)
    suspend fun getStepsByDate(date: String): DailyStepsEntity?
    fun getAllSteps(): Flow<List<DailyStepsEntity>>
    suspend fun deleteSteps(dailySteps: DailyStepsEntity)
}
