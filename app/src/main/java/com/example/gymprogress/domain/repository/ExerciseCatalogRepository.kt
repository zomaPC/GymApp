package com.example.gymprogress.domain.repository

import com.example.gymprogress.domain.model.ExerciseCatalogItem
import kotlinx.coroutines.flow.Flow

interface ExerciseCatalogRepository {
    fun getCatalog(): Flow<List<ExerciseCatalogItem>>
    fun searchExercises(query: String): Flow<List<ExerciseCatalogItem>>
    fun getCategories(): List<String>
}
