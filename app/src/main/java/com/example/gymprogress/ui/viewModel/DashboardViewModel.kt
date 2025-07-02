package com.example.gymprogress.ui.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.state.DashboardUiState
import com.example.gymprogress.ui.state.SessionViewData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject


@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val sessionRepository: SessionRepository // Inyecta tu repositorio
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // 1. Obtener las últimas N sesiones del repositorio
                // Asumimos que tienes un método en tu repositorio como getRecentSessions(count: Int)
                // que devuelve un Flow<List<Session>> o Flow<List<SessionWithExercisesAndSets>>
                val numberOfRecentSessionsToLoad = 2 // O el número que desees
                val recentDomainSessions: List<Session> = sessionRepository
                    .getRecentSessions(numberOfRecentSessionsToLoad) // Ajusta el nombre del método
                    .firstOrNull() ?: emptyList() // Toma el primer valor emitido o una lista vacía

                // 2. Convertir las sesiones de dominio/entidad a SessionViewData
                val recentSessionsForView = recentDomainSessions.map { domainSession ->
                    // Necesitarás una forma de calcular el totalVolume si no está en tu domainSession
                    // o si tu domainSession no incluye los sets directamente.
                    // Si sessionRepository.getRecentSessions devuelve SessionWithExercisesAndSets,
                    // el cálculo de totalVolume es más directo aquí.

                    // Ejemplo de cálculo de totalVolume (ajusta según tu modelo de Session)
                    val totalVolume = domainSession.exercises.sumOf { exercise ->
                        exercise.sets.sumOf { set -> (set.weight * set.reps).toInt() }
                    }

                    SessionViewData(
                        id = domainSession.id, // Asegúrate de que Session tiene un id
                        day = domainSession.day.toString(), // O como obtengas el día
                        date = domainSession.date.toString(), // Formatea LocalDate como necesites
                        exerciseNames = domainSession.exercises.map { it.name },
                        totalVolume = totalVolume
                    )
                }

                // 3. Calcular volúmenes semanales (ESTA ES LA PARTE MÁS COMPLEJA)
                // Necesitarás obtener todas las sesiones de la semana actual y de la semana pasada.
                val today = LocalDate.now()

                // Lógica para obtener el volumen de la semana actual
                val currentWeekSessions = sessionRepository.getSessionsForWeek(today).firstOrNull() ?: emptyList()
                val currentWeekVolume = currentWeekSessions.sumOf { session ->
                    session.exercises.sumOf { exercise ->
                        exercise.sets.sumOf { set -> (set.weight * set.reps).toInt() }
                    }
                }

                // Lógica para obtener el volumen de la semana pasada
                val lastWeekStartDate = today.minusWeeks(1)
                // (Necesitarás lógica para definir el inicio y fin de "la semana pasada")
                val lastWeekSessions = sessionRepository.getSessionsForWeek(lastWeekStartDate).firstOrNull() ?: emptyList()
                val lastWeekVolume = lastWeekSessions.sumOf { session ->
                    session.exercises.sumOf { exercise ->
                        exercise.sets.sumOf { set -> (set.weight * set.reps).toInt() }
                    }
                }


                _uiState.update {
                    it.copy(
                        userName = "Zoma Cruz", // Podrías obtenerlo de SharedPreferences o un UserRepo
                        currentWeekVolume = currentWeekVolume,
                        lastWeekVolume = lastWeekVolume,
                        recentSessions = recentSessionsForView,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Error al cargar datos del dashboard: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }
}