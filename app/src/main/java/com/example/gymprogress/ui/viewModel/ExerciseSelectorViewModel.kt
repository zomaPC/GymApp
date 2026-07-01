package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.ExerciseCatalogItem
import com.example.gymprogress.domain.repository.ExerciseCatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class ExerciseSelectorUiState(
    val query: String = "",
    val selectedCategory: String = "Todos",
    val exercises: List<ExerciseCatalogItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ExerciseSelectorViewModel @Inject constructor(
    private val repository: ExerciseCatalogRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("Todos")
    
    val uiState: StateFlow<ExerciseSelectorUiState> = combine(
        _query, _selectedCategory, repository.getCatalog()
    ) { query, category, catalog ->
        val filtered = catalog.filter { item ->
            val matchesQuery = item.name.contains(query, ignoreCase = true)
            val matchesCategory = category == "Todos" || item.category == category
            matchesQuery && matchesCategory
        }
        
        ExerciseSelectorUiState(
            query = query,
            selectedCategory = category,
            exercises = filtered,
            categories = repository.getCategories()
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
}
