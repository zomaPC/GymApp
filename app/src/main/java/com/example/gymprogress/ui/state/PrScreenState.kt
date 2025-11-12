package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.Session

data class PrScreenState(
    val sessions: List<Session> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
