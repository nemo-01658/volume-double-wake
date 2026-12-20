package com.nemo.volumedoublewake

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.os.PowerManager

class VolumeAccessibilityService : AccessibilityService() {
    private var lastDownAt = 0L
    private val doublePressWindowMs = 450L

    override fun onServiceConnected() { super.onServiceConnected(); serviceInfo = serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS } }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN && event.repeatCount == 0) {
            val now = System.currentTimeMillis()
            if (now - lastDownAt in 1..doublePressWindowMs) { wakeScreen(); lastDownAt = 0L } else lastDownAt = now
        }
        return false
    }

    private fun wakeScreen() {
        val power = getSystemService(POWER_SERVICE) as PowerManager
        @Suppress("DEPRECATION")
        val lock = power.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "VolumeDoubleWake:ScreenWake")
        lock.acquire(2_000L)
        if (lock.isHeld) lock.release()
    }
}
