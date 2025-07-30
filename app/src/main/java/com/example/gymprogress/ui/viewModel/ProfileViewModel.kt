package com.example.gymprogress.ui.viewModel

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.domain.repository.ProfileRepository
import com.example.gymprogress.ui.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()



        init {
            viewModelScope.launch {
                profileRepository.ensureProfileExists()
                profileRepository.profileFlow.collect { profile ->
                    _uiState.update {
                        it.copy(
                            currentUserName = profile.userName,
                            profileImageUri = profile.profileImagePath,
                            weight = profile.weight,         // <-- ASEGÚRATE QUE ESTÉN AQUÍ
                            height = profile.height,        // <-- ASEGÚRATE QUE ESTÉN AQUÍ
                            age = profile.age,            // <-- ASEGÚRATE QUE ESTÉN AQUÍ
                            gender = profile.gender,
                            isLoading = false
                        )
                    }
                }
            }
        }

        fun updateUserName(newName: String) {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isLoading = true,
                        saveSuccess = false,
                        errorMessage = null
                    )
                }
                try {
                    profileRepository.updateUserName(newName)
                    _uiState.update { it.copy(isLoading = false, saveSuccess = true) }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al actualizar el nombre: ${e.message}"
                        )
                    }
                }
            }
        }

        fun handleSelectedImage(uri: Uri) {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isLoading = true,
                        saveSuccess = false,
                        errorMessage = null
                    )
                }
                try {
                    // profileRepository.handleSelectedImage(uri) devuelve la ruta
                    val imagePath = profileRepository.handleSelectedImage(uri)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            saveSuccess = true,
                            profileImageUri = imagePath // <--- Actualiza el UiState con la nueva ruta
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al guardar la imagen: ${e.message}"
                        )
                    }
                }
            }
        }

    private fun calculateBmi(weight: Double?, height: Double?): String? {
        return if (weight != null && height != null && weight > 0 && height > 0) {
            val heightInMeters = height / 100.0
            val bmiValue = weight / (heightInMeters * heightInMeters)
            String.format("%.1f", bmiValue)
        } else {
            null
        }
    }
        fun resetErrorMessage() {
            _uiState.update { it.copy(errorMessage = null) }
        }

        fun resetSaveSuccess() {
            _uiState.update { it.copy(saveSuccess = false, errorMessage = null) }
        }

        fun updateProfileDetails(
            weight: Double?,
            height: Double?,
            age: Int?,
            gender: String?
        ) {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isLoading = true,
                        saveSuccess = false,
                        errorMessage = null
                    )
                }
                try {
                    profileRepository.updateProfileDetails(weight, height, age, gender)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            saveSuccess = true,
                            weight = weight,
                            height = height,
                            age = age,
                            gender = gender
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al actualizar los detalles del perfil: ${e.message}"
                        )
                    }
                }
            }
        }
    }
