package com.example.gymprogress.ui.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.modelsUi.DetailedSessionViewData
import com.example.gymprogress.ui.modelsUi.ExerciseViewData
import com.example.gymprogress.ui.modelsUi.SetViewData
import com.example.gymprogress.ui.state.DashboardUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject




@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        // Iniciar la observación de sesiones recientes
        observeRecentSessions()
        // Cargar los datos del progreso semanal (puede ser una carga única o también un Flow si lo deseas)
        loadWeeklyProgressData()
    }

    private fun observeRecentSessions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) } // Indicar carga inicial para sesiones
            sessionRepository.getRecentSessions(3) // Asume que esto devuelve Flow<List<Session>>
                .catch { e -> // Manejar errores directamente en el Flow
                    _uiState.update {
                        it.copy(
                            errorMessage = "Error al cargar sesiones recientes: ${e.message}",
                            isLoading = false // O maneja el estado de carga según tu lógica
                        )
                    }
                }
                .collect { recentDomainSessions -> // <<<<<<<<<< CAMBIO CLAVE: Usar .collect <<<<<<<<<<
                    val detailedRecentSessions = recentDomainSessions.map { domainSession ->
                        transformSessionToDetailedViewData(domainSession)
                    }
                    _uiState.update {
                        it.copy(
                            recentSessions = detailedRecentSessions,
                            // Solo actualiza isLoading a false si el progreso semanal también está listo,
                            // o maneja estados de carga separados.
                            isLoading = if (it.currentWeekVolume != -1 /*o algún otro indicador*/) false else true
                        )
                    }
                }
        }
    }

    // Función para cargar datos que no necesitan necesariamente observación continua (o que pueden ser recargados)
    fun loadWeeklyProgressData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, currentWeekVolume = -1, errorMessage = null) }
            try {
                val today = LocalDate.now()

                // Simulación, reemplaza con tus llamadas reales a getSessionsForWeek
                val currentWeekSessionsDomain = sessionRepository.getSessionsForWeek(today)
                    .firstOrNull() ?: emptyList() // Si getSessionsForWeek también es Flow y quieres solo el valor actual
                val currentWeekVolume = currentWeekSessionsDomain.sumOf { session ->
                    session.exercises.sumOf { exercise ->
                        exercise.sets.sumOf { set -> (set.weight * set.reps).toInt() }
                    }
                }

                val lastWeekStartDate = today.minusWeeks(1)
                val lastWeekSessionsDomain = sessionRepository.getSessionsForWeek(lastWeekStartDate)
                    .firstOrNull() ?: emptyList()
                val lastWeekVolume = lastWeekSessionsDomain.sumOf { session ->
                    session.exercises.sumOf { exercise ->
                        exercise.sets.sumOf { set -> (set.weight * set.reps).toInt() }
                    }
                }

                _uiState.update {
                    it.copy(
                        currentWeekVolume = currentWeekVolume,
                        lastWeekVolume = lastWeekVolume,
                        isLoading = false // Marcar como no cargando después de que todo esté listo
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Error al cargar datos del progreso: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun transformSessionToDetailedViewData(domainSession: Session): DetailedSessionViewData {
        val exerciseViewDataList = domainSession.exercises.map { domainExercise ->
            val setViewDataList = domainExercise.sets.mapIndexed { index, domainSet ->
                SetViewData(
                    setNumber = index + 1,
                    weight = domainSet.weight, // Asumiendo que domainSet.weight ya es Double o lo conviertes aquí
                    reps = domainSet.reps,
                    notes = domainSet.notes
                )
            }
            val totalVolumeForExercise = domainExercise.sets.sumOf { set -> (set.weight * set.reps).toInt() }

            ExerciseViewData(
                id = domainExercise.id,
                name = domainExercise.name,
                sets = setViewDataList,
                totalVolumeForExercise = totalVolumeForExercise,
                notes = domainExercise.notes
            )
        }

        val totalSessionVolume = exerciseViewDataList.sumOf { it.totalVolumeForExercise }
        val parsedDate = LocalDate.parse(domainSession.date) // Parsear una vez

        return DetailedSessionViewData(
            id = domainSession.id,
            date = parsedDate,
            dayOfWeek = parsedDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()), // Nombre completo del día
            sessionTitle = domainSession.day, // O un título más descriptivo si lo tienes
            exercises = exerciseViewDataList,
            totalSessionVolume = totalSessionVolume,
            sessionNotes = domainSession.notes
        )
    }
}