package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.ui.state.DashboardUiState
import com.example.gymprogress.ui.state.SessionViewData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // Simulación de datos - en una app real esto vendría de un repositorio
                val simulatedSessions = listOf(
                    Session(

                        day = "Lunes",
                        date = "04 junio 2025",
                        exercises = listOf(
                            Exercise(
                                id = UUID.randomUUID().toString(),
                                name = "Sentadilla Libre",
                                sets = listOf(
                                    ExerciseSet(weight = 100, reps = 5),
                                    ExerciseSet(weight = 100, reps = 5),
                                    ExerciseSet(weight = 100, reps = 5)
                                )
                            ),
                            Exercise(
                                id = UUID.randomUUID().toString(),
                                name = "Extensiones Cuádriceps máquina",
                                sets = listOf(
                                    ExerciseSet(weight = 50, reps = 8),
                                    ExerciseSet(weight = 50, reps = 8)
                                )
                            )
                        )
                    ),
                    Session(
                        day = "Miércoles",
                        date = "06 junio 2025",
                        exercises = listOf(
                            Exercise(
                                id = UUID.randomUUID().toString(),
                                name = "Press banca",
                                sets = listOf(
                                    ExerciseSet(weight = 60, reps = 10),
                                    ExerciseSet(weight = 60, reps = 10)
                                )
                            )
                        )
                    )
                )

                // Convertir a ViewData
                val recentSessions = simulatedSessions.map { session ->
                    SessionViewData(
                        id = session.id,
                        day = session.day,
                        date = session.date,
                        exerciseNames = session.exercises.map { it.name },
                        totalVolume = session.totalVolume
                    )
                }

                // Calcular volúmenes semanales
                val currentWeekVolume = simulatedSessions.sumOf { it.totalVolume }
                val lastWeekVolume = (currentWeekVolume * 0.9).toInt() // Simulación

                _uiState.update {
                    it.copy(
                        userName = "Zoma Cruz",
                        currentWeekVolume = currentWeekVolume,
                        lastWeekVolume = lastWeekVolume,
                        recentSessions = recentSessions,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Error al cargar datos: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }
}
