package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.repository.UserPreferencesRepository
import com.example.gymprogress.ui.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesRepository.userNameFlow
                .catch { e->
                    _uiState.update{it.copy(errorMessage = (it.errorMessage?: "Error al cargar el nombre de usuario ${e.message}"))}
                }
                .collect { userName ->
                    _uiState.update { it.copy(currentUserName = userName) }
                }
        }
        viewModelScope.launch {
            userPreferencesRepository.profileImageUriFlow
                .catch { e->
                    _uiState.update{it.copy(errorMessage = (it.errorMessage?: "Error al cargar la imagen de perfil ${e.message}"))}
                }
                .collect { profileImageUri ->
                    _uiState.update { it.copy(profileImageUri = profileImageUri, isLoading = false) }
                }
        }
    }
    fun updateUserName(newName: String){
        viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, saveSuccess = false, errorMessage = null) }
            try {
                userPreferencesRepository.updateUserName(newName)
                _uiState.update { it.copy(currentUserName = newName, isLoading = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = (it.errorMessage?: "Error al actualizar el nombre de usuario ${e.message}")) }
            }
        }
    }
    fun updateProfileImageUri(uriString: String?){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, saveSuccess = false, errorMessage = null) }
    try{
            userPreferencesRepository.updateProfileImageUri(uriString)
        _uiState.update { it.copy(profileImageUri = uriString, isLoading = false, saveSuccess = true) }
        }catch (e: Exception){
            _uiState.update { it.copy(isLoading = false, errorMessage = (it.errorMessage?: "Error al actualizar la imagen de perfil ${e.message}")) }
        }
    }
    }
    fun resetSaveSuccess(){
        _uiState.update { it.copy(saveSuccess = false, errorMessage = null) }
    }
}