package com.example.gymprogress.domain.repository

import com.example.gymprogress.data.dao.StepsDao
import com.example.gymprogress.data.entities.DailyStepsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StepsRepositoryImpl @Inject constructor(
    private val stepsDao: StepsDao
) : StepsRepository {
    private val _currentSessionSteps = MutableStateFlow(0)
    override val currentSessionSteps: StateFlow<Int> = _currentSessionSteps.asStateFlow()

    override fun updateSessionSteps(steps: Int) {
        _currentSessionSteps.value = steps
    }

    override suspend fun insertOrUpdateSteps(dailySteps: DailyStepsEntity) = stepsDao.insertOrUpdateSteps(dailySteps)
    override suspend fun getStepsByDate(date: String): DailyStepsEntity? = stepsDao.getStepsByDate(date)
    override fun getAllSteps(): Flow<List<DailyStepsEntity>> = stepsDao.getAllSteps()
    override suspend fun deleteSteps(dailySteps: DailyStepsEntity) = stepsDao.deleteSteps(dailySteps)
}
