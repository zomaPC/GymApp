package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.BuildConfig
import com.example.gymprogress.domain.model.ExerciseCatalogItem
import com.example.gymprogress.domain.repository.ExerciseCatalogRepository
import com.google.ai.client.generativeai.GenerativeModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExerciseSelectorUiState(
    val query: String = "",
    val selectedCategory: String = "Todos",
    val exercises: List<ExerciseCatalogItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val techniqueGuide: String? = null,
    val isGuideLoading: Boolean = false,
    val isNetworkError: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class ExerciseSelectorViewModel @Inject constructor(
    private val repository: ExerciseCatalogRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("Todos")
    private val _guideState = MutableStateFlow<Triple<String?, Boolean, Boolean>>(Triple(null, false, false))

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.API_KEY
    )

    val uiState: StateFlow<ExerciseSelectorUiState> = combine(
        _query, _selectedCategory, repository.getCatalog(), _guideState
    ) { query, category, catalog, guide ->
        val filtered = catalog.filter { item ->
            val matchesQuery = item.name.contains(query, ignoreCase = true)
            val matchesCategory = category == "Todos" || item.category == category
            matchesQuery && matchesCategory
        }
        
        ExerciseSelectorUiState(
            query = query,
            selectedCategory = category,
            exercises = filtered,
            categories = repository.getCategories(),
            techniqueGuide = guide.first,
            isGuideLoading = guide.second,
            isNetworkError = guide.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExerciseSelectorUiState(isLoading = true)
    )

    fun onQueryChanged(newQuery: String) {
        _query.value = newQuery
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun getTechniqueGuide(exerciseName: String) {
        _guideState.value = Triple(null, true, false)
        
        viewModelScope.launch {
            try {
                val prompt = """
                    Eres un entrenador personal experto y kinesiólogo. 
                    Explica de forma profesional y concisa la técnica correcta para el ejercicio: $exerciseName.
                    Responde ÚNICAMENTE con este formato estructurado:
                    
                    POSICIÓN INICIAL:
                    (Breve descripción)
                    
                    EJECUCIÓN:
                    (Pasos clave del movimiento)
                    
                    ERROR COMÚN A EVITAR:
                    (Consejo de seguridad principal)
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                _guideState.value = Triple(response.text, false, false)
            } catch (e: Exception) {
                val isNetwork = e is java.io.IOException || e.message?.contains("Unable to resolve host") == true
                _guideState.value = Triple(
                    if (isNetwork) "Sin conexión a internet." else "No se pudo obtener la guía.", 
                    false, 
                    isNetwork
                )
            }
        }
    }

    fun dismissGuide() {
        _guideState.value = Triple(null, false, false)
    }
}
