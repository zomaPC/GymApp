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
        if (ContextCompat.checkSelfPermission(
                application,
                android.Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
        ) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            if (stepCounterSensor == null) {
                _sensorAvailable.value = false
            }
        } else {

            _sensorAvailable.value = false
        }
    }

    fun startStepCountingSession() {
        if (stepCounterSensor != null && !isCounting) {
            initialStepsInSession = -1L
            _currentSessionSteps.value = 0
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
            isCounting = true
        } else if (stepCounterSensor == null) {
            _sensorAvailable.value = false
        }
    }

    fun stopStepCountingSession() {
        if (isCounting) {
            sensorManager.unregisterListener(this)
            isCounting = false
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                val totalStepsSinceBoot = it.values[0].toLong()

                if (initialStepsInSession == -1L) {
                    initialStepsInSession = totalStepsSinceBoot
                }
                _currentSessionSteps.value = (totalStepsSinceBoot - initialStepsInSession).toInt()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }

}

