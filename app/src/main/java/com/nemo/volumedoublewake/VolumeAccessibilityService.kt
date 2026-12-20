package com.nemo.volumedoublewake

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.PowerManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class VolumeAccessibilityService : AccessibilityService(), SensorEventListener {
    private var lastDownAt = 0L
    private val doublePressWindowMs = 450L
    private var proximity: Sensor? = null
    private var sensorManager: SensorManager? = null
    private var lastProximityNear = false
    private var firstCoverAt = 0L
    private var coverCount = 0
    private val coverWindowMs = 1_400L

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInfo = serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS }
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        proximity = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        proximity?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN && event.repeatCount == 0) {
            val now = System.currentTimeMillis()
            if (now - lastDownAt in 1..doublePressWindowMs) { wakeScreen(); lastDownAt = 0L } else lastDownAt = now
        }
        return false
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_PROXIMITY) return
        val isNear = event.values.firstOrNull()?.let { it < event.sensor.maximumRange } ?: return
        if (isNear == lastProximityNear) return
        lastProximityNear = isNear
        val now = System.currentTimeMillis()
        if (now - firstCoverAt > coverWindowMs) { firstCoverAt = now; coverCount = 0 }
        if (isNear) {
            coverCount++
            if (coverCount >= 2 && now - firstCoverAt <= coverWindowMs) {
                wakeScreen()
                coverCount = 0
                firstCoverAt = 0L
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        sensorManager?.unregisterListener(this)
        super.onDestroy()
    }

    private fun wakeScreen() {
        val power = getSystemService(POWER_SERVICE) as PowerManager
        @Suppress("DEPRECATION")
        val lock = power.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "Nemox:ScreenWake")
        lock.acquire(2_000L)
        if (lock.isHeld) lock.release()
    }
}
