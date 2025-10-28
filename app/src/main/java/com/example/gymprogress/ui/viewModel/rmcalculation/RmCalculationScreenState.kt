package com.example.gymprogress.ui.viewModel.rmcalculation

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import com.example.gymprogress.domain.model.WarmUpSet

data class RmCalculationScreenState(
    @StringRes val screenTitle: Int,
    @StringRes val header: Int,
    @ArrayRes val tableHeaders: Int,
    val tableRows: List<WarmUpSet>,
    val state: State
)

sealed class State() {
    object Loading : State()
    object Idle : State()
    class Error(val message: String) : State()
    object Success : State()
}