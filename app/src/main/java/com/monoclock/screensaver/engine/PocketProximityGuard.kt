package com.monoclock.screensaver.engine

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import kotlin.math.min

/**
 * Hardware-interrupt proximity guard for AOD / StandBy modes.
 * If the phone is placed in a pocket or face-down for > 1.5s, triggers sleep
 * to avoid unnecessary screen-on drain. Uses 0% polling when uncovered.
 */
class PocketProximityGuard(
    context: Context,
    private val onPocketSleepTriggered: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val handler = Handler(Looper.getMainLooper())
    private var started = false

    private val sleepRunnable = Runnable {
        onPocketSleepTriggered()
    }

    fun start() {
        if (started || proximitySensor == null || sensorManager == null) return
        sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL)
        started = true
    }

    fun stop() {
        if (!started) return
        handler.removeCallbacks(sleepRunnable)
        sensorManager?.unregisterListener(this)
        started = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_PROXIMITY) return
        val maxRange = proximitySensor?.maximumRange ?: 5f
        val threshold = min(maxRange, 4f)
        val isNear = event.values[0] < threshold
        handler.removeCallbacks(sleepRunnable)
        if (isNear) {
            handler.postDelayed(sleepRunnable, 1500L)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
