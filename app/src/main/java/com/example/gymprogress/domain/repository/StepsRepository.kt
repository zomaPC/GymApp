package com.example.gymprogress.domain.repository

import com.example.gymprogress.data.entities.DailyStepsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface StepsRepository {
    suspend fun insertOrUpdateSteps(dailySteps: DailyStepsEntity)
    suspend fun getStepsByDate(date: String): DailyStepsEntity?
    fun getAllSteps(): Flow<List<DailyStepsEntity>>
    suspend fun deleteSteps(dailySteps: DailyStepsEntity)
    
    // Para comunicación con el servicio en segundo plano
    val currentSessionSteps: StateFlow<Int>
    fun updateSessionSteps(steps: Int)
}
