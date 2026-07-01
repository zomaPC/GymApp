package com.example.gymprogress.ui.viewmodels

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.data.entities.DailyStepsEntity
import com.example.gymprogress.domain.repository.StepsRepository
import com.example.gymprogress.services.StepCounterService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class StepsUiState(
    val currentSessionSteps: Int = 0,
    val sensorAvailable: Boolean = true,
    val stepsHistory: List<DailyStepsEntity> = emptyList(),
    val todaySteps: Int = 0,
    val dailyGoal: Int = 10000,
    val isLoading: Boolean = false
)

@HiltViewModel
class StepsViewModel @Inject constructor(
    application: Application,
    private val stepsRepository: StepsRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(StepsUiState())
    val uiState: StateFlow<StepsUiState> = _uiState.asStateFlow()

    init {
        checkSensorAvailability()
        loadStepsHistory()
        observeSessionSteps()
    }

    private fun checkSensorAvailability() {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    getApplication(),
                    android.Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED

        _uiState.update { it.copy(sensorAvailable = hasPermission) }
    }

    private fun loadStepsHistory() {
        viewModelScope.launch {
            stepsRepository.getAllSteps().collect { history ->
                val todayDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val todayRecord = history.find { it.date == todayDate }
                _uiState.update { 
                    it.copy(
                        stepsHistory = history,
                        todaySteps = todayRecord?.steps ?: 0
                    )
                }
            }
        }
    }

    private fun observeSessionSteps() {
        viewModelScope.launch {
            stepsRepository.currentSessionSteps.collect { steps ->
                _uiState.update { it.copy(currentSessionSteps = steps) }
            }
        }
    }

    fun startStepCountingSession() {
        val application = getApplication<Application>()
        val intent = Intent(application, StepCounterService::class.java)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            application.startForegroundService(intent)
        } else {
            application.startService(intent)
        }
    }

    fun stopStepCountingSession() {
        val application = getApplication<Application>()
        val intent = Intent(application, StepCounterService::class.java).apply {
            action = "STOP_SERVICE"
        }
        application.startService(intent)
    }

    fun saveManualSteps(steps: Int) {
        viewModelScope.launch {
            val todayDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val currentSteps = stepsRepository.getStepsByDate(todayDate)?.steps ?: 0
            val newRecord = DailyStepsEntity(
                date = todayDate,
                steps = currentSteps + steps
            )
            stepsRepository.insertOrUpdateSteps(newRecord)
            
            // Si guardamos los pasos de la sesión, detenemos el servicio para reiniciar el conteo
            if (steps == _uiState.value.currentSessionSteps && steps > 0) {
                stopStepCountingSession()
            }
        }
    }
    
    fun deleteStepsRecord(record: DailyStepsEntity) {
        viewModelScope.launch {
            stepsRepository.deleteSteps(record)
        }
    }
}
