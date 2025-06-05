package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.ui.state.DashboardGymSessions
import com.example.gymprogress.ui.state.DashboardUiState
import com.example.gymprogress.ui.state.Exercise
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            try {
                //carga de datos fake

                val simulatedUserName = "Zoma Cruz"
                val simulatedCurrentWeekVolume = 3250
                val simulatedLastWeekVolume = 2900
                val simulatedDashboardGymSessions = listOf(
                    DashboardGymSessions(
                        "1",
                        "Lunes",
                        "04 junio 2025",
                        exercises= listOf(
                            Exercise("Sentadilla Libre", 800),
                            Exercise("Extensiones Cuádriceps máquina", 400)
                        ),
                        totalVolume = 1200
                    ),
                    DashboardGymSessions(
                        id = "2",
                        day = "Miercoles",
                        date = "06 junio 2025",
                       exercises = listOf(
                           Exercise("Press banca" ,60),
                           Exercise("Prees inclinado", 40)
                       ),
                        totalVolume = 100
                    )

                )
                _uiState.update { currentState ->
                    currentState.copy(
                        userName = simulatedUserName,
                        currentWeekVolume = simulatedCurrentWeekVolume,
                        lastWeekVolume = simulatedLastWeekVolume,
                        recentSessions = simulatedDashboardGymSessions
                    )
                }
            }catch (e: Exception){
                _uiState.update {
                    it.copy(
                        errorMessage = "Error al caragar datos del Dashboard: ${e.message}"
                    )
                }
            }
        }
    }
}