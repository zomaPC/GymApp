package com.example.gymprogress.ui.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.state.ProgressUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.WeekFields
import java.util.Locale // <-- La importación correcta
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        loadProgressData()
    }

    private fun loadProgressData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            
            // Usamos getSessionsHistoryStream para obtener todas las sesiones para el gráfico
            sessionRepository.getSessionsHistoryStream()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al cargar el progreso: ${e.localizedMessage}"
                        )
                    }
                }
                .collect { sessions ->
                    val weeklyVolume = calculateWeeklyVolume(sessions)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            weeklyVolumeData = weeklyVolume
                        )
                    }
                }
        }
    }

    private fun calculateWeeklyVolume(sessions: List<Session>): List<Pair<String, Int>> {
        if (sessions.isEmpty()) return emptyList()

        val sessionsByWeek = sessions.groupBy {
            try {
                // Usamos un bloque try-catch para evitar crashes si el formato de fecha es incorrecto
                val date = LocalDate.parse(it.date) // Asume formato ISO "YYYY-MM-DD"
                
                // Usamos Locale.getDefault() que es mucho más seguro y estable
                val weekFields = WeekFields.of(Locale.getDefault())
                val weekNumber = date.get(weekFields.weekOfWeekBasedYear())
                "${date.year}-W${weekNumber.toString().padStart(2, '0')}"
            } catch (e: DateTimeParseException) {
                "invalid-date" // Agrupamos las fechas con formato incorrecto para luego filtrarlas
            }
        }

        return sessionsByWeek
            .filterKeys { it != "invalid-date" } // Ignoramos las fechas que no pudimos parsear
            .map { (week, sessionsInWeek) ->
                val totalVolume = sessionsInWeek.sumOf { session ->
                    session.exercises.sumOf { exercise ->
                        exercise.sets.sumOf { (it.weight * it.reps).toInt() }
                    }
                }
                week to totalVolume
            }.sortedBy { it.first } // Ordenamos por semana
    }
}
