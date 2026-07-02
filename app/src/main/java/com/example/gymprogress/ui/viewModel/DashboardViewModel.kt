package com.example.gymprogress.ui.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.domain.repository.ProfileRepository
import com.example.gymprogress.domain.repository.UserPreferencesRepository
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
    private val sessionRepository: SessionRepository,
    private val profileRepository: ProfileRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeProfileData()
        observeRecentSessions()
        observeOnboarding()
        loadWeeklyProgressData()
    }

    private fun observeProfileData() {
        viewModelScope.launch {
            profileRepository.profileFlow
                .catch { e ->
                    _uiState.update {
                        it.copy(errorMessage = (it.errorMessage ?: "") + "\nError al cargar datos del perfil: ${e.message}")
                    }
                }
                .collect { profileEntity ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            userName = profileEntity.userName,
                            profileImageUri = profileEntity.profileImagePath
                        )
                    }
                }
        }
    }


    private fun observeRecentSessions() {
        viewModelScope.launch {
            sessionRepository.getRecentSessions(3)
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            errorMessage = "Error al cargar sesiones recientes: ${e.message}",
                            isLoading = false
                        )
                    }
                }
                .collect { recentDomainSessions ->
                    val detailedRecentSessions = recentDomainSessions.map { domainSession ->
                        transformSessionToDetailedViewData(domainSession)
                    }
                    _uiState.update {
                        it.copy(
                            recentSessions = detailedRecentSessions,
                            isLoading = false
                        )
                    }
                }
        }
    }

    private fun observeOnboarding() {
        viewModelScope.launch {
            userPreferencesRepository.hasSeenOnboardingFlow.collect { hasSeen ->
                if (!hasSeen) {
                    _uiState.update { it.copy(showOnboarding = true) }
                } else {
                    // Si ya lo vio pero quieres que aparezca si no hay sesiones hoy:
                    sessionRepository.getRecentSessions(1).collect { sessions ->
                        val today = LocalDate.now().toString()
                        val hasSessionToday = sessions.any { it.date == today }
                        _uiState.update { it.copy(showOnboarding = !hasSessionToday) }
                    }
                }
            }
        }
    }

    fun dismissOnboarding() {
        viewModelScope.launch {
            userPreferencesRepository.setOnboardingSeen(true)
        }
    }

    fun loadWeeklyProgressData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    currentWeekVolume = -1,
                    errorMessage = null
                )
            }
            try {
                val today = LocalDate.now()
                val currentWeekSessionsDomain = sessionRepository.getSessionsForWeek(today)
                    .firstOrNull() ?: emptyList()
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
                        isLoading = false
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
                    weight = domainSet.weight,
                    reps = domainSet.reps,
                    notes = domainSet.notes
                )
            }
            val totalVolumeForExercise =
                domainExercise.sets.sumOf { set -> (set.weight * set.reps).toInt() }

            ExerciseViewData(
                id = domainExercise.id,
                name = domainExercise.name,
                sets = setViewDataList,
                totalVolumeForExercise = totalVolumeForExercise,
                notes = domainExercise.notes,
                equipmentPhoto = domainExercise.equipmentPhoto
            )
        }

        val totalSessionVolume = exerciseViewDataList.sumOf { it.totalVolumeForExercise }
        val parsedDate = LocalDate.parse(domainSession.date)
        return DetailedSessionViewData(
            id = domainSession.id,
            date = parsedDate,
            dayOfWeek = parsedDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
            sessionTitle = domainSession.day,
            exercises = exerciseViewDataList,
            totalSessionVolume = totalSessionVolume,
            sessionNotes = domainSession.notes
        )
    }
}