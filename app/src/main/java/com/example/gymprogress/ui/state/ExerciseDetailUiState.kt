package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.ExerciseSet

data class ExerciseDetailUiState(
    val exerciseId: String? = null,
    val sessionId: String? = null,
    val exerciseName: String = "",
    val sets: List<ExerciseSet> = emptyList(),
    val currentWeightInput: String = "",
    val currentRepsInput: String = "",
    val notes: String = "",
    val equipmentPhotoUri: String? = null, // URI como String para la foto
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false,
    val currentEquipmentPhotoPath: String? = null, // Para la ruta del archivo ya guardado
    val tempSelectedPhotoUri: String? = null, // Para la URI recién seleccionada de l
)