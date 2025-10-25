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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StepsViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val sensorManager: SensorManager =
        application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private var stepCounterSensor: Sensor? = null

    private val _currentSessionSteps = MutableStateFlow(0)
    val currentSessionSteps: StateFlow<Int> = _currentSessionSteps.asStateFlow()

    private val _sensorAvailable = MutableStateFlow(true)
    val sensorAvailable: StateFlow<Boolean> = _sensorAvailable.asStateFlow()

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
            if (stepCounterSensor == null) {
                _sensorAvailable.value = false
            } else {
                _sensorAvailable.value = true
            }
        } else {
            _sensorAvailable.value = false
        }
    }

    fun startStepCountingSession() {
        if (stepCounterSensor == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                getApplication(),
                android.Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            if (stepCounterSensor == null) {
                _sensorAvailable.value = false
            } else {
                _sensorAvailable.value = true
            }
        }

        if (stepCounterSensor != null && !isCounting) {
            _currentSessionSteps.value = 0
            initialStepsInSession = -1L

            val registered = sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)

            if (registered) {
                isCounting = true
            } else {
                _sensorAvailable.value = false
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

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalStepsSinceBoot = event.values[0].toLong()

            if (initialStepsInSession == -1L) {
                initialStepsInSession = totalStepsSinceBoot
            }

            val stepsThisSession = (totalStepsSinceBoot - initialStepsInSession).toInt()

            if (_currentSessionSteps.value != stepsThisSession) {
                _currentSessionSteps.value = stepsThisSession
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No es necesario hacer nada aquí
    }

    override fun onCleared() {
        stopStepCountingSession()
        super.onCleared()
    }
}
