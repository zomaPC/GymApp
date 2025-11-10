package com.example.gymprogress.ui.viewModel.prcalculation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class PrViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(PrScreenState())
    val state: StateFlow<PrScreenState> = _state.asStateFlow()


}