package com.example.gymprogress.ui.viewModel

// import com.example.gymprogress.domain.model.Exercise // Ya no es necesario si Session contiene Exercises
// import com.example.gymprogress.domain.model.ExerciseSet // Ya no es necesario
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.events.HistoryEvent
import com.example.gymprogress.ui.state.DateFilter
import com.example.gymprogress.ui.state.HistoryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O) // Si usas LocalDate extensivamente en el ViewModel
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val sessionRepository: SessionRepository // <-- Inyecta el Repositorio
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()


    private val _currentFilter = MutableStateFlow(DateFilter.ALL)

    init {

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            sessionRepository.getSessionsHistoryStream()
                .combine(_currentFilter) { allSessions, filter ->

                    val filtered = when (filter) {
                        DateFilter.ALL -> allSessions
                        DateFilter.THIS_WEEK -> filterSessionsForThisWeek(allSessions)
                        DateFilter.THIS_MONTH -> filterSessionsForThisMonth(allSessions)
                    }

                    _uiState.update {
                        it.copy(
                            sessions = filtered,
                            selectedFilter = filter,
                            isLoading = false,
                            errorMesaage = null
                        )
                    }
                }
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMesaage = "Error al cargar sesiones: ${e.localizedMessage}"
                        )
                    }
                }
                .collect()
        }
    }

    fun onEvent(event: HistoryEvent) {
        when (event) {

            is HistoryEvent.LoadSessions -> {

            }
            is HistoryEvent.FilerSessions -> {

                _currentFilter.value = event.filter
            }

            is HistoryEvent.DeleteSession ->{
                viewModelScope.launch {
                    try {
                        Log.d("HistoryViewModel", "Intentando borrar sesión con ID: ${event.sessionId}")
                        sessionRepository.deleteSessionById(event.sessionId)
                        Log.d("HistoryViewModel", "Sesión ${event.sessionId} borrada (o intento enviado). El stream debería actualizar.")
                    } catch (e: Exception) {
                        Log.e("HistoryViewModel", "Error al borrar sesión ${event.sessionId}: ${e.localizedMessage}", e)
                        _uiState.update {
                            it.copy(errorMesaage = "Error al borrar sesión: ${e.localizedMessage}")
                        }
                    }
                }

            }
        }
    }

    private fun filterSessionsForThisWeek(sessions: List<Session>): List<Session> {
        val today = LocalDate.now()
        val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        return sessions.filter { session ->
            try {
                val sessionDate = LocalDate.parse(session.date, DateTimeFormatter.ISO_LOCAL_DATE)
                !sessionDate.isBefore(startOfWeek) && !sessionDate.isAfter(endOfWeek)
            } catch (e: DateTimeParseException) {

                false
            }
        }
    }

    private fun filterSessionsForThisMonth(sessions: List<Session>): List<Session> {
        val today = LocalDate.now()
        val startOfMonth = today.withDayOfMonth(1)
        val endOfMonth = today.with(TemporalAdjusters.lastDayOfMonth())
        return sessions.filter { session ->
            try {
                val sessionDate = LocalDate.parse(session.date, DateTimeFormatter.ISO_LOCAL_DATE)
                !sessionDate.isBefore(startOfMonth) && !sessionDate.isAfter(endOfMonth)
            } catch (e: DateTimeParseException) {

                false
            }
        }
    }


}