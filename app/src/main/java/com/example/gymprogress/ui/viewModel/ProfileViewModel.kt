package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.repository.UserPreferencesRepository
import com.example.gymprogress.ui.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
): ViewModel() {
    val uiState: StateFlow<ProfileUiState> = userPreferencesRepository.userNameFlow
        .map { userName ->
            ProfileUiState(currentUserName = userName)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState(),

        )
    fun updateUserName(newUserName: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserName(newUserName)
        }

    }
}