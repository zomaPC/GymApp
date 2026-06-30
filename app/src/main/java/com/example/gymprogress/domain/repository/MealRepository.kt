package com.example.gymprogress.domain.repository

import com.example.gymprogress.data.entities.MealEntity
import kotlinx.coroutines.flow.Flow

interface MealRepository {
    suspend fun insertMeal(meal: MealEntity)
    suspend fun deleteMeal(meal: MealEntity)
    fun getMealsByDate(date: String): Flow<List<MealEntity>>
    fun getAllMeals(): Flow<List<MealEntity>>
}
