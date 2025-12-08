package com.example.gymprogress.ui.viewModel.rmcalculation

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import com.example.gymprogress.domain.model.BilboRoutine
import com.example.gymprogress.domain.model.IntensityZone
import com.example.gymprogress.domain.model.OneRmResult
import com.example.gymprogress.domain.model.TrainingObjective
import com.example.gymprogress.domain.model.WarmUpSet

data class RmCalculationScreenState(
    @StringRes val screenTitle: Int,
    @StringRes val header: Int,
    @ArrayRes val tableHeaders: Int,
    val tableRows: List<WarmUpSet>,
    val state: State,
    val weightInput: String = "0",
    val repsInput: String = "0",
    val oneRmResult: OneRmResult = OneRmResult(),
    val hasCalculated: Boolean = false,
    val intensityZones: Map<TrainingObjective, List<IntensityZone>> = emptyMap(),
    val bilboRoutine: BilboRoutine? = null // <-- Añadido
)

sealed class State {
    object Loading : State()
    object Idle : State()
    class Error(
        val message: String? = null,
        @StringRes val messageId: Int? = null
    ) : State()
    object Success : State()
}

sealed class RmCalculationScreenEvent {
    data class OnWeightChange(val weight: String) : RmCalculationScreenEvent()
    data class OnRepsChange(val reps: String) : RmCalculationScreenEvent()
    object OnCalculateClick : RmCalculationScreenEvent()
}
