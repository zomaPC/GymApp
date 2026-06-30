package com.example.gymprogress.domain.repository

import com.example.gymprogress.data.dao.MealDao
import com.example.gymprogress.data.entities.MealEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MealRepositoryImpl @Inject constructor(
    private val mealDao: MealDao
) : MealRepository {
    override suspend fun insertMeal(meal: MealEntity) = mealDao.insertMeal(meal)
    override suspend fun deleteMeal(meal: MealEntity) = mealDao.deleteMeal(meal)
    override fun getMealsByDate(date: String): Flow<List<MealEntity>> = mealDao.getMealsByDate(date)
    override fun getAllMeals(): Flow<List<MealEntity>> = mealDao.getAllMeals()
}
