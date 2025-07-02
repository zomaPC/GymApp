package com.example.gymprogress.ui.viewModel

// import com.example.gymprogress.domain.model.Exercise // Ya no es necesario si Session contiene Exercises
// import com.example.gymprogress.domain.model.ExerciseSet // Ya no es necesario
import android.os.Build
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

    // Este StateFlow interno manejará el filtro actual.
    // Lo hacemos privado para controlar cuándo se dispara la refiltración.
    private val _currentFilter = MutableStateFlow(DateFilter.ALL)

    init {
        // Observa el Flow del repositorio y el Flow del filtro.
        // Combina ambos para que cada vez que cambien los datos o el filtro,
        // se actualice la lista de sesiones filtradas en el UIState.
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) } // Indicar carga inicial

            sessionRepository.getRecentSessions(count = 2) // Obtiene el Flow de todas las sesiones
                .combine(_currentFilter) { allSessions, filter -> // Combina con el filtro actual
                    // Lógica de filtrado
                    val filtered = when (filter) {
                        DateFilter.ALL -> allSessions
                        DateFilter.THIS_WEEK -> filterSessionsForThisWeek(allSessions)
                        DateFilter.THIS_MONTH -> filterSessionsForThisMonth(allSessions)
                    }
                    // Actualiza el UiState con las sesiones filtradas y el filtro aplicado
                    _uiState.update {
                        it.copy(
                            sessions = filtered,
                            selectedFilter = filter,
                            isLoading = false, // La carga (de la BD o inicial) ha terminado
                            errorMesaage = null // Limpiar errores previos
                        )
                    }
                }
                .catch { e -> // Manejar errores del Flow del repositorio
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMesaage = "Error al cargar sesiones: ${e.localizedMessage}"
                        )
                    }
                }
                .collect() // Inicia la recolección del Flow combinado
        }
    }

    fun onEvent(event: HistoryEvent) {
        when (event) {
            // LoadSessions ya no es necesario llamarlo explícitamente desde la UI
            // si el init ya está observando el Flow del repositorio.
            // Si quieres un "pull-to-refresh" o recarga manual, podrías tener un evento para ello
            // que quizás fuerce una nueva emisión del repositorio si es necesario, pero
            // con Room y Flow, esto es a menudo automático.
            is HistoryEvent.LoadSessions -> {
                // Podrías forzar una recarga aquí si tu repositorio lo permite,
                // o simplemente confiar en el Flow que ya está activo.
                // Por ahora, este evento podría no hacer nada adicional si init ya carga.
                // Si aún lo necesitas para algo específico (como resetear el estado de carga):
                // _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                // La colección en init() se encargará de repoblar.
            }
            is HistoryEvent.FilerSessions -> {
                // Actualiza el _currentFilter StateFlow, lo que disparará la
                // lógica de filtrado en el bloque .combine dentro de init.
                _currentFilter.value = event.filter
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
                // Loggear el error o manejarlo si es necesario
                // e.printStackTrace()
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
                // Loggear el error o manejarlo si es necesario
                // e.printStackTrace()
                false
            }
        }
    }

    // Ya no necesitas simulacionSessionData() aquí si el repositorio provee los datos reales.
    // Si necesitas datos de simulación para pruebas unitarias del ViewModel,
    // puedes inyectar un "FakeSessionRepository".

    // Corrección en tu HistoryEvent (si no lo has hecho ya):
    // sealed interface HistoryEvent {
    //     object LoadSessions : HistoryEvent
    //     data class FilterSessions(val filter: DateFilter) : HistoryEvent // Cambié FilerSessions a FilterSessions
    // }

    // Corrección en tu HistoryUiState (si no lo has hecho ya):
    // data class HistoryUiState(
    //     // ...
    //     val errorMessage: String? = null, // Cambié errorMesaage a errorMessage
    //     // ...
    // )
}