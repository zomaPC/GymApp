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
        // Asegúrate que Screen.SessionDetail.SESSION_ID_ARG es la clave correcta usada en tu NavGraph
        val sessionIdFromNav: String? = savedStateHandle.get<String>(Screen.SessionDetail.SESSION_ID_ARG)
        Log.d("ReadOnlyVM", "ViewModel init, sessionId from Nav: $sessionIdFromNav")

        if (sessionIdFromNav != null) {
            loadSessionDetailsFlow(sessionIdFromNav)
        } else {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Session ID no encontrado en argumentos de navegación") }
            Log.e("ReadOnlyVM", "Error: sessionId es null en init.")
        }
    }

    private fun loadSessionDetailsFlow(sessionId: String) {
        viewModelScope.launch {
            sessionRepository.getSessionById(sessionId) // Ahora devuelve un Flow
                .onStart {
                    Log.d("ReadOnlyVM", "Flow: Iniciando carga para sessionId: $sessionId")
                    _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                }
                .catch { e ->
                    Log.e("ReadOnlyVM", "Flow: Error cargando sesión para ID $sessionId", e)
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error al cargar la sesión: ${e.message}") }
                }
                .collect { session ->
                    if (session != null) {
                        Log.d("ReadOnlyVM", "Flow: Sesión cargada/actualizada: ID=${session.id}, ImagePath='${session.sessionImageFilePath}'")
                        _uiState.update {
                            it.copy(
                                session = session,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    } else {
                        Log.w("ReadOnlyVM", "Flow: Sesión no encontrada para ID $sessionId (null devuelto por el Flow)")
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Sesión no encontrada.",
                                session = null // Limpia la sesión si no se encuentra
                            )
                        }
                    }
                }
        }
    }

    // Puedes mantener la versión anterior si la usas para una carga única,
    // pero la versión con Flow es mejor para actualizaciones automáticas.
    // private fun loadSessionDetails(sessionId: String){
    //     viewModelScope.launch {
    //         Log.d("ReadOnlyVM", "Cargando detalles para sessionId: $sessionId")
    //         _uiState.update { it.copy(isLoading = true, errorMessage = null) }
    //         try{
    //             // Esta llamada ahora es suspend fun, pero si getSessionById se convierte en Flow,
    //             // esta lógica necesitaría cambiar o usar un método diferente del repo.
    //             val session = sessionRepository.getSessionById(sessionId) // Si getSessionById es suspend fun
    //             Log.d("ReadOnlyVM", "Sesión cargada desde use case/repo: $session")
    //             if(session != null){
    //                 _uiState.update { it.copy(session = session, isLoading = false) }
    //             } else {
    //                 _uiState.update { it.copy(isLoading = false, errorMessage = "Session not found") }
    //             }
    //         } catch (e: Exception){
    //             Log.e("ReadOnlyVM", "Error cargando sesión", e)
    //             _uiState.update { it.copy(isLoading = false, errorMessage = "Error loading session") }
    //         }
    //     }
    // }
}