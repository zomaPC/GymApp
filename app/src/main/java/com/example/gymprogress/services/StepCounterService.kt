package com.example.gymprogress.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.gymprogress.R
import com.example.gymprogress.domain.repository.StepsRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class StepCounterService : Service(), SensorEventListener {

    @Inject
    lateinit var stepsRepository: StepsRepository

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    
    private var initialStepsInSession = -1L

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP_SERVICE") {
            stopForeground(true)
            stopSelf()
            return START_NOT_STICKY
        }

        // Crear y mostrar la notificación obligatoria
        startForeground(1, createNotification())

        // Iniciar el sensor
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        return START_STICKY 
    }

    private fun createNotification(): android.app.Notification {
        val channelId = "step_counter_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, 
                "Contador de Pasos", 
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Entrenamiento en progreso")
            .setContentText("Contando tus pasos en segundo plano...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalStepsSinceBoot = event.values[0].toLong()
            if (initialStepsInSession == -1L) {
                initialStepsInSession = totalStepsSinceBoot
            }
            val stepsThisSession = (totalStepsSinceBoot - initialStepsInSession).toInt()

            // Actualizamos el repositorio (que a su vez actualizará la UI vía Flow)
            stepsRepository.updateSessionSteps(stepsThisSession)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        stepsRepository.updateSessionSteps(0) // Reiniciamos al destruir
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
