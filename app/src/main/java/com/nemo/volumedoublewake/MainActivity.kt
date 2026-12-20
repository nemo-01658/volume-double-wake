package com.nemo.volumedoublewake

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.accessibilityservice.AccessibilityService

class MainActivity : android.app.Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(40, 60, 40, 40)
        }
        val title = TextView(this).apply { text = getString(R.string.app_name); textSize = 26f; setTextColor(Color.BLACK) }
        val info = TextView(this).apply {
            text = "Press Volume Down twice quickly to turn the screen on.\n\nUnlocking is not required. Android Accessibility access is needed so the app can detect the button while the screen is off."
            textSize = 17f; setTextColor(Color.DKGRAY); setPadding(0, 32, 0, 24)
        }
        status = TextView(this).apply { textSize = 16f; setPadding(0, 12, 0, 24) }
        val button = Button(this).apply { text = "Enable Accessibility Service"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }
        root.addView(title, ViewGroup.LayoutParams(-1, -2)); root.addView(info, ViewGroup.LayoutParams(-1, -2)); root.addView(status, ViewGroup.LayoutParams(-1, -2)); root.addView(button, ViewGroup.LayoutParams(-1, -2))
        setContentView(root)
    }

    override fun onResume() { super.onResume(); updateStatus() }

    private fun updateStatus() {
        val enabled = getSystemService(AccessibilityService::class.java)?.let { false } ?: false
        val manager = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
        val active = manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName }
        status.text = if (active) "Status: Enabled" else "Status: Not enabled yet"
        status.setTextColor(if (active) Color.rgb(0, 120, 0) else Color.rgb(180, 80, 0))
    }
}
