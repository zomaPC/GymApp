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
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "StepsViewModel"

class StepsViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val sensorManager: SensorManager =
        application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private var stepCounterSensor: Sensor? = null

    // Flujo de estado para los pasos de la sesión actual
    private val _currentSessionSteps = MutableStateFlow(0)
    val currentSessionSteps: StateFlow<Int> = _currentSessionSteps.asStateFlow()

    // Flujo de estado para indicar si el sensor está disponible en el dispositivo
    private val _sensorAvailable = MutableStateFlow(true)
    val sensorAvailable: StateFlow<Boolean> = _sensorAvailable.asStateFlow()

    // Variable para guardar el valor inicial de pasos del sensor
    private var initialStepsInSession = -1L
    // Variable para rastrear si el listener está actualmente registrado
    private var isCounting = false

    init {
        Log.d(TAG, "ViewModel init")
        // Verificar el permiso de actividad física al inicio
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    application,
                    android.Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED

        Log.d(TAG, "Permiso de Actividad Física al inicializar ViewModel: $hasPermission")

        if (hasPermission) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            if (stepCounterSensor == null) {
                Log.e(TAG, "Sensor TYPE_STEP_COUNTER NO DISPONIBLE en este dispositivo.")
                _sensorAvailable.value = false
            } else {
                Log.d(TAG, "Sensor TYPE_STEP_COUNTER encontrado: ${stepCounterSensor?.name}")
                _sensorAvailable.value = true
            }
        } else {
            Log.w(TAG, "Permiso de Actividad Física NO concedido al inicializar ViewModel.")
            _sensorAvailable.value = false
        }
    }

    /**
     * Inicia el registro del listener del sensor para comenzar a contar pasos.
     */
    fun startStepCountingSession() {
        Log.d(TAG, "Solicitud para iniciar conteo de pasos. Sensor: ${stepCounterSensor?.name}, Actualmente contando: $isCounting, Sensor disponible UI: ${sensorAvailable.value}")

        // Re-evaluar la disponibilidad del sensor por si el permiso se otorgó después del init
        if (stepCounterSensor == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                getApplication(),
                android.Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Reintentando obtener el sensor después de que se otorgó el permiso...")
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            if (stepCounterSensor == null) {
                Log.e(TAG, "Reintento: Sensor TYPE_STEP_COUNTER sigue NO DISPONIBLE.")
                _sensorAvailable.value = false
            } else {
                Log.d(TAG, "Reintento: Sensor TYPE_STEP_COUNTER encontrado: ${stepCounterSensor?.name}")
                _sensorAvailable.value = true
            }
        }

        if (stepCounterSensor != null && !isCounting) {
            Log.i(TAG, "Iniciando sesión de conteo de pasos. Registrando listener...")

            // Reiniciar pasos de sesión y el valor de inicialización
            _currentSessionSteps.value = 0
            initialStepsInSession = -1L

            val registered = sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
            Log.d(TAG, "Sensor listener registrado: $registered")

            if (registered) {
                isCounting = true
            } else {
                Log.e(TAG, "¡Fallo al registrar el listener del sensor!")
                _sensorAvailable.value = false
            }
        } else if (isCounting) {
            Log.d(TAG, "Intento de iniciar conteo, pero ya se está contando.")
        }
    }

    /**
     * Detiene el registro del listener del sensor.
     */
    fun stopStepCountingSession() {
        if (isCounting) {
            Log.i(TAG, "Deteniendo sesión de conteo de pasos. Anulando registro del listener.")
            sensorManager.unregisterListener(this)
            isCounting = false
            initialStepsInSession = -1L
        } else {
            Log.d(TAG, "Solicitud para detener conteo, pero no se estaba contando.")
        }
    }

    /**
     * Callback cuando los valores del sensor cambian.
     */
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalStepsSinceBoot = event.values[0].toLong()

            // Establecer los pasos iniciales solo la primera vez que se recibe un evento
            if (initialStepsInSession == -1L) {
                initialStepsInSession = totalStepsSinceBoot
                Log.d(TAG, "onSensorChanged - Estableciendo initialStepsInSession: $initialStepsInSession")
            }

            // Calcular los pasos de la sesión actual
            val stepsThisSession = (totalStepsSinceBoot - initialStepsInSession).toInt()

            // Solo actualiza el StateFlow si el valor cambia para evitar recomposiciones innecesarias
            if (_currentSessionSteps.value != stepsThisSession) {
                _currentSessionSteps.value = stepsThisSession
                Log.d(TAG, "onSensorChanged - Pasos de esta sesión: $stepsThisSession")
            }
        }
    }

    /**
     * Callback cuando la precisión del sensor cambia.
     */
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        Log.d(TAG, "onAccuracyChanged - Sensor: ${sensor?.name}, Accuracy: $accuracy")
    }

    /**
     * Se llama cuando el ViewModel está a punto de ser destruido.
     */
    override fun onCleared() {
        Log.d(TAG, "ViewModel onCleared. Deteniendo conteo si es necesario.")
        stopStepCountingSession()
        super.onCleared()
    }
}
