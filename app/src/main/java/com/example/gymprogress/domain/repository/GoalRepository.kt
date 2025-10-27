package com.example.gymprogress.domain.repository

import com.example.gymprogress.data.entities.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    suspend fun insertGoal(goal: Goal): Long
    suspend fun updateGoal(goal: Goal)
    suspend fun deleteGoalById(goalId: Long)
    fun getGoalById(goalId: Long): Flow<Goal?>
    fun getAllGoals(): Flow<List<Goal>>
    fun getActiveGoals(): Flow<List<Goal>>
    fun getAchievedGoals(): Flow<List<Goal>>
    fun getActiveGoalsByExerciseName(exerciseName: String): Flow<List<Goal>>
}