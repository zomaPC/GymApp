package com.example.gymprogress.ui.viewModel

import android.os.CountDownTimer
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.TimeUnit

data class TimerState(
    val timeDisplay: String = "01:30",
    val progress: Float = 1.0f,
    val isRunning: Boolean = false,
    val totalTime: Long = 90000L // 90 segundos por defecto
)

class RestTimerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TimerState())
    val uiState = _uiState.asStateFlow()

    private var countDownTimer: CountDownTimer? = null

    fun setTime(minutes: Long, seconds: Long) {
        val totalMillis = (minutes * 60 + seconds) * 1000
        _uiState.update {
            it.copy(
                totalTime = totalMillis,
                timeDisplay = formatTime(totalMillis)
            )
        }
    }

    fun startTimer() {
        if (_uiState.value.isRunning) return

        _uiState.update { it.copy(isRunning = true) }
        countDownTimer = object : CountDownTimer(_uiState.value.totalTime, 100) {
            override fun onTick(millisUntilFinished: Long) {
                _uiState.update {
                    it.copy(
                        timeDisplay = formatTime(millisUntilFinished),
                        progress = millisUntilFinished.toFloat() / _uiState.value.totalTime
                    )
                }
            }

            override fun onFinish() {
                _uiState.update {
                    it.copy(
                        timeDisplay = "00:00",
                        progress = 0f,
                        isRunning = false
                    )
                }
                // Aquí podrías añadir un sonido o vibración
            }
        }.start()
    }

    fun pauseTimer() {
        countDownTimer?.cancel()
        _uiState.update { it.copy(isRunning = false) }
    }

    fun resetTimer() {
        countDownTimer?.cancel()
        _uiState.update {
            it.copy(
                timeDisplay = formatTime(_uiState.value.totalTime),
                progress = 1.0f,
                isRunning = false
            )
        }
    }

    private fun formatTime(millis: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(minutes)
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimer?.cancel()
    }
}