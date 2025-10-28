package com.example.gymprogress.ui.viewModel.rmcalculation

import androidx.lifecycle.viewModelScope
import com.example.gymprogress.ui.viewModel.StateMachineViewModel
import com.example.gymprogress.R
import com.example.gymprogress.domain.usecase.RmCalculationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RmCalculationViewModel @Inject constructor(
    private val rmCalculationUseCase: RmCalculationUseCase
) : StateMachineViewModel<RmCalculationScreenState>(
    initialState = RmCalculationScreenState(
        screenTitle = R.string.rm_calculation_screen_title,
        header = R.string.rm_calculation_screen_header,
        tableHeaders = R.array.rm_calculation_screen_table_headers,
        tableRows = emptyList(),
        state = State.Idle

    )
) {
    init {
        viewModelScope.launch {
            setState(state.value.copy(state = State.Loading))
            rmCalculationUseCase(70.0).onSuccess {
                setState(
                    state.value.copy(
                        state = State.Success,
                        tableRows = it
                    )
                )
            }
        }
    }
}