package com.example.gymprogress.ui.viewmodels

import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.data.entities.DailyStepsEntity
import com.example.gymprogress.domain.repository.StepsRepository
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
    val isLoading: Boolean = false
)

@HiltViewModel
class StepsViewModel @Inject constructor(
    application: Application,
    private val stepsRepository: StepsRepository
) : AndroidViewModel(application), SensorEventListener {

    private val sensorManager: SensorManager =
        application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private var stepCounterSensor: Sensor? = null

    private val _uiState = MutableStateFlow(StepsUiState())
    val uiState: StateFlow<StepsUiState> = _uiState.asStateFlow()

    private var initialStepsInSession = -1L
    private var isCounting = false

    init {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    application,
                    android.Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            _uiState.update { it.copy(sensorAvailable = stepCounterSensor != null) }
        } else {
            _uiState.update { it.copy(sensorAvailable = false) }
        }

        loadStepsHistory()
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

    fun startStepCountingSession() {
        if (stepCounterSensor == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                getApplication(),
                android.Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            _uiState.update { it.copy(sensorAvailable = stepCounterSensor != null) }
        }

        if (stepCounterSensor != null && !isCounting) {
            _uiState.update { it.copy(currentSessionSteps = 0) }
            initialStepsInSession = -1L

            val registered = sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)

            if (registered) {
                isCounting = true
            } else {
                _uiState.update { it.copy(sensorAvailable = false) }
            }
        }
    }

    fun stopStepCountingSession() {
        if (isCounting) {
            sensorManager.unregisterListener(this)
            isCounting = false
            initialStepsInSession = -1L
        }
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
        }
    }
    
    fun deleteStepsRecord(record: DailyStepsEntity) {
        viewModelScope.launch {
            stepsRepository.deleteSteps(record)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalStepsSinceBoot = event.values[0].toLong()

            if (initialStepsInSession == -1L) {
                initialStepsInSession = totalStepsSinceBoot
            }

            val stepsThisSession = (totalStepsSinceBoot - initialStepsInSession).toInt()

            if (_uiState.value.currentSessionSteps != stepsThisSession) {
                _uiState.update { it.copy(currentSessionSteps = stepsThisSession) }
                // Opcional: Podrías guardar automáticamente aquí cada 100 pasos por ejemplo
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }

    override fun onCleared() {
        stopStepCountingSession()
        super.onCleared()
    }
}
