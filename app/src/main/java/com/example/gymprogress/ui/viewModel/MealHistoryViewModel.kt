package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.data.entities.MealEntity
import com.example.gymprogress.domain.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class MealHistoryUiState(
    val meals: List<MealEntity> = emptyList(),
    val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val totalCalories: Double = 0.0,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFats: Double = 0.0,
    val isLoading: Boolean = false
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class MealHistoryViewModel @Inject constructor(
    private val mealRepository: MealRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    
    val uiState: StateFlow<MealHistoryUiState> = _selectedDate
        .flatMapLatest { date ->
            mealRepository.getMealsByDate(date).map { meals ->
                MealHistoryUiState(
                    meals = meals,
                    selectedDate = date,
                    totalCalories = meals.sumOf { it.calories },
                    totalProtein = meals.sumOf { it.protein },
                    totalCarbs = meals.sumOf { it.carbs },
                    totalFats = meals.sumOf { it.fats }
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MealHistoryUiState(isLoading = true)
        )

    fun onDateSelected(date: LocalDate) {
        _selectedDate.value = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun deleteMeal(meal: MealEntity) {
        viewModelScope.launch {
            mealRepository.deleteMeal(meal)
        }
    }
}
