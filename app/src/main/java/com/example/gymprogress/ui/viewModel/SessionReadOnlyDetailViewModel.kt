package com.example.gymprogress.ui.viewModel
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.navigation.Screen // Asegúrate que esta constante es correcta
import com.example.gymprogress.ui.state.SessionReadOnlyDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class SessionReadOnlyDetailViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    savedStateHandle: SavedStateHandle // Renombrado para evitar conflicto con la variable local
): ViewModel() {
    private val _uiState = MutableStateFlow(SessionReadOnlyDetailUiState())
    val uiState: StateFlow<SessionReadOnlyDetailUiState> = _uiState.asStateFlow()

    init {

        val sessionIdFromNav: String? = savedStateHandle.get<String>(Screen.SessionDetail.SESSION_ID_ARG)


        if (sessionIdFromNav != null) {
            loadSessionDetailsFlow(sessionIdFromNav)
        } else {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Session ID no encontrado en argumentos de navegación") }

        }
    }

    private fun loadSessionDetailsFlow(sessionId: String) {
        viewModelScope.launch {
            sessionRepository.getSessionById(sessionId) // Ahora devuelve un Flow
                .onStart {

                    _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                }
                .catch { e ->

                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error al cargar la sesión: ${e.message}") }
                }
                .collect { session ->
                    if (session != null) {

                        _uiState.update {
                            it.copy(
                                session = session,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    } else {

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Sesión no encontrada.",
                                session = null

                            )
                        }
                    }
                }
        }
    }
}