package com.example.gymprogress.domain.repository

import com.example.gymprogress.data.dao.GoalDao
import com.example.gymprogress.data.entities.Goal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepositoryImpl @Inject constructor(
    private val goalDao: GoalDao
) : GoalRepository {

    override suspend fun insertGoal(goal: Goal): Long {
        return goalDao.insertGoal(goal)
    }

    override suspend fun updateGoal(goal: Goal) {
        goalDao.updateGoal(goal)
    }

    override suspend fun deleteGoalById(goalId: Long) {
        goalDao.deleteGoalById(goalId)
    }

    override fun getGoalById(goalId: Long): Flow<Goal?> {
        return goalDao.getGoalById(goalId)
    }

    override fun getAllGoals(): Flow<List<Goal>> {
        return goalDao.getAllGoals()
    }

    override fun getActiveGoals(): Flow<List<Goal>> {
        return goalDao.getActiveGoals()
    }

    override fun getAchievedGoals(): Flow<List<Goal>> {
        return goalDao.getAchievedGoals()
    }

    override fun getActiveGoalsByExerciseName(exerciseName: String): Flow<List<Goal>> {
        return goalDao.getActiveGoalsByExerciseName(exerciseName)
    }
}