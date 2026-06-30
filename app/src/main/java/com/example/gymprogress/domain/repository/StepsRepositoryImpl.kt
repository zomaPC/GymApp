package com.example.gymprogress.domain.repository

import com.example.gymprogress.data.dao.StepsDao
import com.example.gymprogress.data.entities.DailyStepsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StepsRepositoryImpl @Inject constructor(
    private val stepsDao: StepsDao
) : StepsRepository {
    override suspend fun insertOrUpdateSteps(dailySteps: DailyStepsEntity) = stepsDao.insertOrUpdateSteps(dailySteps)
    override suspend fun getStepsByDate(date: String): DailyStepsEntity? = stepsDao.getStepsByDate(date)
    override fun getAllSteps(): Flow<List<DailyStepsEntity>> = stepsDao.getAllSteps()
    override suspend fun deleteSteps(dailySteps: DailyStepsEntity) = stepsDao.deleteSteps(dailySteps)
}
