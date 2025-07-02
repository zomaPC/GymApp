package com.example.gymprogress.ui.viewModel

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.ui.text.intl.Locale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.state.ProgressUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.WeekFields
import javax.inject.Inject


@RequiresApi(Build.VERSION_CODES.O)
class ProgressViewModel  @Inject constructor(
    private val sessionRepository: SessionRepository
): ViewModel(){
    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        loadProgressData()
    }
    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadProgressData() {
        viewModelScope.launch {
            _uiState.update {  it.copy(isLoading = true, errorMessage = null)}
            sessionRepository.getRecentSessions(count = 2)
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al cargar el progreso: ${e.localizedMessage}"
                        )

                    }
                }
                .collect {
                    sessions ->
                    val weeklyVolume = calculateWeeklyVolume(sessions)
Log.d("ProgressViewModel", "Weekly Volume: $weeklyVolume")
                    if (weeklyVolume.isNotEmpty() && weeklyVolume.first() !is Pair<*, *>) {
                        Log.e("ProgressViewModel", "ERROR: weeklyVolume no contiene Pairs!")

                        _uiState.update {
                        it.copy(
                            isLoading = false,
                            weeklyVolumeData = weeklyVolume
                        )
                    }
                }
        }
    }
}
    @RequiresApi(Build.VERSION_CODES.O)
    private fun calculateWeeklyVolume(sessions: List<Session>): List<Pair<String, Int>> {
        if (sessions.isEmpty()) return emptyList()

        val sessionsByWeek = sessions.groupBy { session ->
            val date = LocalDate.parse(session.date)
            val weekFields = WeekFields.of(Locale.current.platformLocale)
            "${date.year}-W${date.get(weekFields.weekOfWeekBasedYear()).toString().padStart(2, '0')}"
        }

        return sessionsByWeek.map { (week, sessionsInWeek) ->
            week to sessionsInWeek.sumOf { session ->
                session.exercises.sumOf { exercise ->
                    exercise.sets.sumOf { set -> set.weight * set.reps }
                }
            }
        }.sortedBy { it.first } // Ordenar por semana
    }
}

