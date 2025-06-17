package com.example.gymprogress.ui.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.simulateHotReload
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.ui.events.HistoryEvent
import com.example.gymprogress.ui.state.DateFilter
import com.example.gymprogress.ui.state.HistoryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjuster
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class HistoryViewModel  @Inject constructor(): ViewModel(){

    private val _uiState  = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private var allLoadedSessions: List<Session> = emptyList()

    init {
        onEvent(HistoryEvent.LoadSessions)
    }
    @RequiresApi(Build.VERSION_CODES.O)
    fun onEvent(event: HistoryEvent){
        when(event){
            is HistoryEvent.LoadSessions -> loadAllSessions()
            is HistoryEvent.FilerSessions ->  applyFilter(event.filter)
        }
    }
    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadAllSessions(){
        viewModelScope.launch{
            _uiState.update { it.copy(isLoading = true, errorMesaage = null) }
            try {
                allLoadedSessions = simulacionSessionData()
                applyFilter(_uiState.value.selectedFilter, isInitialLoad = true)

            }
        }
    }
    @RequiresApi(Build.VERSION_CODES.O)
    private fun applyFilter(filter: DateFilter, isInitialLoad: Boolean = false) {
        val filteredSessions = when (filter) {
            DateFilter.ALL -> allLoadedSessions
            DateFilter.THIS_WEEK -> {
                val today = LocalDate.now()
                val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                allLoadedSessions.filter { session ->
                    try {
                        val sessionDate = LocalDate.parse(session.date,
                            DateTimeFormatter.ISO_LOCAL_DATE)
                        !sessionDate.isBefore(startOfWeek) && !sessionDate.isAfter(endOfWeek)
                    } catch (e: Exception) {
                        false // Si la fecha no se puede parsear, no la incluye
                    }
                }
            }
            DateFilter.THIS_MONTH -> {
                val today = LocalDate.now()
                val startOfMonth = today.withDayOfMonth(1)
                val endOfMonth = today.with(TemporalAdjusters.lastDayOfMonth())
                allLoadedSessions.filter { session ->
                    try {
                        val sessionDate = LocalDate.parse(session.date, DateTimeFormatter.ISO_LOCAL_DATE)
                        !sessionDate.isBefore(startOfMonth) && !sessionDate.isAfter(endOfMonth)
                    } catch (e: Exception) {
                        false
                    }
                }
            }
        }
        _uiState.update {
            it.copy(
                sessions = filteredSessions,
                selectedFilter = filter,
                isLoading = if (isInitialLoad) false else it.isLoading
            )
        }

        if (isInitialLoad) {
            _uiState.update { it.copy(isLoading = false)
            }
        }

    }
    @RequiresApi(Build.VERSION_CODES.O)
    private fun simulacionSessionData(): List<Session> {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        return listOf(
            Session(
                id = "1", day = "Lunes", date = today.minusDays(2).format(formatter),
                exercises = listOf(
                    Exercise("1a", "Press Banca",
                        listOf(ExerciseSet(80, 5), ExerciseSet(80,5)).toString(),"Notas PB"),
                    Exercise("1b", "Sentadillas", listOf(ExerciseSet(100, 8)).toString(),"Notas Squat")
                )
            ),
            Session(
                id = "2", day = "Miércoles", date = today.minusDays(7).format(formatter), // Semana pasada
                exercises = listOf(Exercise("2a", "Peso Muerto",
                    listOf(ExerciseSet(120, 3)).toString()
                ))
            ),
            Session(
                id = "3", day = "Viernes", date = today.minusDays(16).format(formatter), // Mes pasado
                exercises = listOf(Exercise("3a", "Dominadas",
                    listOf(ExerciseSet(0, 10)).toString()
                ))
            ),
            Session(
                id = "4", day = "Lunes", date = today.format(formatter), // Hoy
                exercises = listOf(Exercise("4a", "Press Militar",
                    listOf(ExerciseSet(50, 8)).toString()
                ))
            )
        ).sortedByDescending { LocalDate.parse(it.date, formatter) } // Ordenar por fecha descendente
    }
    }




