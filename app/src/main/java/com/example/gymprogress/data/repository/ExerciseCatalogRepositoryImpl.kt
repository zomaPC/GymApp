package com.example.gymprogress.data.repository

import android.content.Context
import com.example.gymprogress.R
import com.example.gymprogress.domain.model.ExerciseCatalogItem
import com.example.gymprogress.domain.repository.ExerciseCatalogRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseCatalogRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val moshi: Moshi
) : ExerciseCatalogRepository {

    private var cachedCatalog: List<ExerciseCatalogItem> = emptyList()

    override fun getCatalog(): Flow<List<ExerciseCatalogItem>> = flow {
        if (cachedCatalog.isEmpty()) {
            val jsonString = context.resources.openRawResource(R.raw.exercises_catalog)
                .bufferedReader().use { it.readText() }
            val type = Types.newParameterizedType(List::class.java, ExerciseCatalogItem::class.java)
            val adapter = moshi.adapter<List<ExerciseCatalogItem>>(type)
            cachedCatalog = adapter.fromJson(jsonString) ?: emptyList()
        }
        emit(cachedCatalog)
    }

    override fun searchExercises(query: String): Flow<List<ExerciseCatalogItem>> = flow {
        if (cachedCatalog.isEmpty()) {
            // Cargar si no está en cache
            val jsonString = context.resources.openRawResource(R.raw.exercises_catalog)
                .bufferedReader().use { it.readText() }
            val type = Types.newParameterizedType(List::class.java, ExerciseCatalogItem::class.java)
            val adapter = moshi.adapter<List<ExerciseCatalogItem>>(type)
            cachedCatalog = adapter.fromJson(jsonString) ?: emptyList()
        }
        
        val filtered = if (query.isBlank()) {
            cachedCatalog
        } else {
            cachedCatalog.filter { it.name.contains(query, ignoreCase = true) }
        }
        emit(filtered)
    }

    override fun getCategories(): List<String> {
        return listOf("Todos", "Pecho", "Espalda", "Piernas", "Hombros", "Brazos", "Core")
    }
}
