package com.example.gymprogress.ui.viewModel.prcalculation

import com.example.gymprogress.domain.model.PersonalRecord

data class PrScreenState(
    val records: List<PersonalRecord> = emptyList(),
    val searchQuery: String = "",
    val filter: String = "Todos",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRefreshing: Boolean = false
)
