package com.example.gymprogress.ui.state

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.gymprogress.domain.model.Exercise
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class SessionDetailUiState @RequiresApi(Build.VERSION_CODES.O) constructor(
    val sessionId: String? = null,
    val sessionNotes: String = "",
    val date: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val exercises: List<Exercise> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSessionSaved: Boolean = false,
    val canSaveSession: Boolean = false, // Nuevo campo
    // ... otros campos ...
    val sessionImageFilePath: String? = null, // NUEVO: para la ruta del archivo
    val tempImageUriForDisplay: String? = null // NUEVO: para mostrar inmediatamente después de seleccionar
        )
