package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.domain.usecase.GetSessionPrsUseCase
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.state.PrDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PrDetailViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val getSessionPrsUseCase: GetSessionPrsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sessionId = savedStateHandle.get<String>(Screen.PrDetailScreen.SESSION_ID_ARG)!!

    private val sessionFlow = sessionRepository.getSessionById(sessionId)
    private val exercisesFlow = getSessionPrsUseCase(sessionId)

    val uiState = combine(sessionFlow, exercisesFlow) { session, exercises ->
        PrDetailState(
            session = session,
            exercises = exercises,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PrDetailState(isLoading = true)
    )
}
