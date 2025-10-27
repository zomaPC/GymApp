package com.example.gymprogress.ui.viewModel

import android.content.ContentValues.TAG
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.data.entities.BodyMeasurement
import com.example.gymprogress.domain.repository.BodyMeasurementInput
import com.example.gymprogress.domain.repository.ProfileRepository
import com.example.gymprogress.ui.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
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



    val latestBodyMeasurement: StateFlow<BodyMeasurement?> =
        profileRepository.latestBodyMeasurement
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = null
            )


    val bodyMeasurementHistory: StateFlow<List<BodyMeasurement>> =
        profileRepository.allBodyMeasurements
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )



    init {
        viewModelScope.launch {
            profileRepository.ensureProfileExists()
            profileRepository.profileFlow.collect { profile ->
                _uiState.update {
                    it.copy(
                        currentUserName = profile.userName,
                        profileImageUri = profile.profileImagePath,
                        weight = profile.weight,
                        height = profile.height,
                        age = profile.age,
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

    fun handleSelectedImage(uri: Uri) { // O renombrar a updateProfileImage(uri: Uri)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, saveSuccess = false, errorMessage = null) }
            try {
                val imagePath = profileRepository.handleSelectedImage(uri) // Esta función ya guarda y devuelve el path
                _uiState.update {
                    it.copy(isLoading = false, saveSuccess = true, profileImageUri = imagePath)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Error al guardar la imagen: ${e.message}")
                }
            }
        }
    }


    fun calculateBmi(weight: Double?, height: Double?): String? {
        return if (weight != null && height != null && weight > 0 && height > 0) {
            val heightInMeters = if (height < 3.0) {

                height
            } else {

                height / 100.0
            }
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

    // --- NUEVA FUNCIÓN PARA GUARDAR MEDICIONES ---
    fun saveNewBodyMeasurement(
        arm: String?,
        chest: String?,
        waist: String?,
        hip: String?,
        thigh: String?,
        calf: String?,
        bodyFat: String?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, saveSuccess = false) }
            try {
                val input = BodyMeasurementInput(

                    arm = arm?.takeIf { it.isNotBlank() }?.toDoubleOrNull(),
                    chest = chest?.takeIf { it.isNotBlank() }?.toDoubleOrNull(),
                    waist = waist?.takeIf { it.isNotBlank() }?.toDoubleOrNull(),
                    hip = hip?.takeIf { it.isNotBlank() }?.toDoubleOrNull(),
                    thigh = thigh?.takeIf { it.isNotBlank() }?.toDoubleOrNull(),
                    calf = calf?.takeIf { it.isNotBlank() }?.toDoubleOrNull(),
                    bodyFat = bodyFat?.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                )
                profileRepository.saveBodyMeasurement(input)
                _uiState.update { it.copy(isLoading = false, saveSuccess = true) }
                Log.d(TAG, "Body measurements saved successfully.")
            } catch (e: Exception) {
                val errorMsg = "Error al guardar las mediciones: ${e.message}"
                _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                Log.e(TAG, errorMsg, e)
            }
        }
    }
}
