package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.Session

data class SessionReadOnlyDetailUiState(
    val session: Session? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null

)
