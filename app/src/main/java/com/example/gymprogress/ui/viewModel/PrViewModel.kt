package com.example.gymprogress.ui.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.ui.events.PrScreenEvent
import com.example.gymprogress.ui.state.PrScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class PrViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrScreenState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            sessionRepository.getSessionsHistoryStream()
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
                .collect { sessions ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sessions = sessions
                        )
                    }
                }
        }
    }

    fun onEvent(event: PrScreenEvent) {
        when (event) {
            is PrScreenEvent.DeleteSession -> {
                viewModelScope.launch {
                    sessionRepository.deleteSessionById(event.sessionId)
                }
            }
        }
    }
}