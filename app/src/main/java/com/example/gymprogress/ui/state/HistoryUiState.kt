package com.example.gymprogress.ui.state

import com.example.gymprogress.domain.model.Session


enum class DateFilter{
    ALL, THIS_WEEK, THIS_MONTH
}
data class HistoryUiState(
    val sessions: List<Session> = emptyList(),
    val isLoading: Boolean = false,
    val errorMesaage: String? = null,
    val selectedFilter: DateFilter = DateFilter.ALL
)
