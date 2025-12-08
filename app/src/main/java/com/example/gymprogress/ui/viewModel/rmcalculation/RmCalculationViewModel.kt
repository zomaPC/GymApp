package com.example.gymprogress.ui.viewModel.rmcalculation

import androidx.lifecycle.viewModelScope
import com.example.gymprogress.R
import com.example.gymprogress.domain.usecase.CalculateBilboRoutineUseCase
import com.example.gymprogress.domain.usecase.CalculateIntensityZonesUseCase
import com.example.gymprogress.domain.usecase.CalculateOneRmUseCase
import com.example.gymprogress.domain.usecase.RmCalculationUseCase
import com.example.gymprogress.ui.viewModel.StateMachineViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RmCalculationViewModel @Inject constructor(
    private val rmCalculationUseCase: RmCalculationUseCase,
    private val calculationUseCase: CalculateOneRmUseCase,
    private val calculateIntensityZonesUseCase: CalculateIntensityZonesUseCase,
    private val calculateBilboRoutineUseCase: CalculateBilboRoutineUseCase // <-- Inyectado
) : StateMachineViewModel<RmCalculationScreenState>(
    initialState = RmCalculationScreenState(
        screenTitle = R.string.rm_calculation_screen_title,
        header = R.string.rm_calculation_screen_header,
        tableHeaders = R.array.rm_calculation_screen_table_headers,
        tableRows = emptyList(),
        state = State.Idle,
    )
) {
    init {
        viewModelScope.launch {
            rmCalculationUseCase(70.0).onSuccess {
                setState(state.value.copy(tableRows = it))
            }
        }
    }

    fun onEven(event: RmCalculationScreenEvent) {
        when (event) {
            is RmCalculationScreenEvent.OnCalculateClick -> onCalculateClick()
            is RmCalculationScreenEvent.OnRepsChange -> onRepsChange(event.reps)
            is RmCalculationScreenEvent.OnWeightChange -> onWeightChange(event.weight)
        }
    }

    fun onWeightChange(weight: String) {
        setState(state.value.copy(weightInput = weight))
    }

    fun onRepsChange(reps: String) {
        setState(state.value.copy(repsInput = reps))
    }

    fun onCalculateClick() {
        viewModelScope.launch {
            calculationUseCase(
                state.value.weightInput.toInt() to state.value.repsInput.toInt()
            ).onSuccess { result ->
                val oneRm = result.average

                // Calculamos las nuevas tablas y rutinas con los UseCases
                val newTableRows = rmCalculationUseCase(oneRm.toDouble()).getOrThrow()
                val newIntensityZones = calculateIntensityZonesUseCase(oneRm)
                val newBilboRoutine = calculateBilboRoutineUseCase(oneRm)

                setState(
                    state.value.copy(
                        state = State.Success,
                        oneRmResult = result,
                        tableRows = newTableRows,
                        intensityZones = newIntensityZones,
                        bilboRoutine = newBilboRoutine, // <-- Actualizamos el estado
                        hasCalculated = true
                    )
                )
            }.onFailure {
                setState(
                    state.value.copy(
                        state = State.Error(messageId = R.string.rm_calculation_screen_one_error_text)
                    )
                )
            }
        }
    }
}
