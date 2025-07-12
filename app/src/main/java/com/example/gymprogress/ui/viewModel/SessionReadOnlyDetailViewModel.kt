package com.example.gymprogress.ui.viewModel

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.screens.SessionReadOnlyDetailScreen
import com.example.gymprogress.ui.state.SessionReadOnlyDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class SessionReadOnlyDetailViewModel @Inject constructor(
private val sessionRepository: SessionRepository,
    saveStateHandle: SavedStateHandle
): ViewModel(){
    private val _uiState = MutableStateFlow(SessionReadOnlyDetailUiState())
    val uiState: StateFlow<SessionReadOnlyDetailUiState> = _uiState.asStateFlow()

    init {
        val sessionId: String? = saveStateHandle.get<String>(Screen.SessionDetail.SESSION_ID_ARG)
        Log.d("ReadOnlyVM", "ViewModel init, sessionId: $sessionId")
        if(sessionId != null){
            loadSessionDetails(sessionId)
        }else{
            _uiState.update { it.copy(errorMessage = "Session not found") }
            Log.e("ReadOnlyVM", "Error: sessionId es null") // <
        }
    }

    private fun loadSessionDetails(sessionId: String){
        viewModelScope.launch {
            try{
                val session = sessionRepository.getSessionById(sessionId)
                Log.d("ReadOnlyVM", "Sesión cargada desde use case/repo: $session")
                if(session != null){
                    _uiState.update { it.copy(session = session, isLoading = false
                    )
                    }
                    }else{
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Session not found") }
                    }
                }catch (e: Exception){
                Log.e("ReadOnlyVM", "Error cargando sesión", e)
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error loading session") }
                }
        }
    }

}