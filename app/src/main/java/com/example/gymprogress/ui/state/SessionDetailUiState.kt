package com.example.gymprogress.ui.state

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.gymprogress.domain.model.Exercise
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter

data class SessionDetailUiState @RequiresApi(Build.VERSION_CODES.O) constructor(
    val sessionId: String? = null,
    val sessionNotes: String = "",
    val date: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val exercises: List<Exercise> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSessionSaved: Boolean = false,
    val canSaveSession: Boolean = false,
    val sessionImageFilePath: String? = null,
    val tempImageUriForDisplay: String? = null
        )
