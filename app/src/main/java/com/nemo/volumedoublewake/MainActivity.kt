package com.nemo.volumedoublewake

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : android.app.Activity() {
    private lateinit var statusText: TextView
    private lateinit var statusCard: LinearLayout
    private lateinit var updateButton: Button

    private val navy = Color.rgb(9, 42, 82)
    private val blue = Color.rgb(21, 101, 192)
    private val ink = Color.rgb(19, 36, 56)
    private val muted = Color.rgb(92, 108, 125)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = Color.rgb(5, 25, 48)

        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(246, 248, 251)) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), 0, dp(20), dp(28))
        }
        page.addView(header())
        page.addView(space(18))
        page.addView(statusSection())
        page.addView(space(16))
        page.addView(instructionsSection())
        page.addView(space(16))
        page.addView(updateSection())
        page.addView(space(18))
        page.addView(footer())
        scroll.addView(page)
        setContentView(scroll)
        checkForUpdates()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) updateStatus()
    }

    private fun header(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.BOTTOM
        setPadding(dp(4), dp(42), dp(4), dp(22))
        setBackgroundColor(navy)
        addView(TextView(context).apply {
            text = "NEMOX"
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.08f
            setTextColor(Color.WHITE)
        })
        addView(TextView(context).apply {
            text = "Wake your screen with two quick presses"
            textSize = 14f
            setTextColor(Color.rgb(190, 215, 242))
            setPadding(0, dp(6), 0, 0)
        })
    }.also { it.layoutParams = LinearLayout.LayoutParams(-1, dp(148)) }

    private fun statusSection(): View {
        statusCard = card()
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(16), dp(18), dp(16)) }
        content.addView(label("SERVICE STATUS"))
        statusText = TextView(this).apply { textSize = 18f; typeface = Typeface.DEFAULT_BOLD; setPadding(0, dp(7), 0, dp(4)) }
        content.addView(statusText)
        content.addView(TextView(this).apply {
            text = "Accessibility access is required to listen for the volume button."
            textSize = 13f; setTextColor(muted)
        })
        val button = primaryButton("Open Accessibility Settings") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        content.addView(button, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(14) })
        statusCard.addView(content)
        updateStatus()
        return statusCard
    }

    private fun instructionsSection(): View = card().apply {
        val content = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(16), dp(18), dp(18)) }
        content.addView(label("HOW TO USE"))
        val steps = listOf("1  Lock your phone screen", "2  Press Volume Down twice quickly", "3  Or cover and uncover the proximity sensor twice", "4  The screen will wake; it will stay locked")
        steps.forEach { step ->
            content.addView(TextView(context).apply {
                text = step; textSize = 15f; setTextColor(ink); setPadding(0, dp(12), 0, 0)
            })
        }
        addView(content)
    }

    private fun updateSection(): View = card().apply {
        val content = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(16), dp(18), dp(16)) }
        content.addView(label("APP UPDATES"))
        content.addView(TextView(context).apply {
            text = "Nemox checks GitHub for new releases. You will always approve the Android installation."
            textSize = 13f; setTextColor(muted); setPadding(0, dp(7), 0, dp(10))
        })
        updateButton = secondaryButton("Check for updates (v${BuildConfig.VERSION_NAME})") { checkForUpdates() }
        content.addView(updateButton, LinearLayout.LayoutParams(-1, dp(46)))
        addView(content)
    }

    private fun footer(): View = TextView(this).apply {
        text = "Nemox  •  v${BuildConfig.VERSION_NAME}\nNo internet access is used except for checking GitHub releases."
        textSize = 12f; gravity = Gravity.CENTER; setTextColor(muted)
    }

    private fun updateStatus() {
        val manager = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
        val active = manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName }
        statusText.text = if (active) "●  Ready to wake screen" else "○  Setup required"
        statusText.setTextColor(if (active) Color.rgb(20, 125, 75) else Color.rgb(184, 93, 18))
    }

    private fun checkForUpdates() {
        updateButton.text = "Checking for updates…"
        updateButton.isEnabled = false
        UpdateChecker.check { result -> runOnUiThread {
            updateButton.isEnabled = true
            if (result == null) {
                updateButton.text = "You're up to date  •  v${BuildConfig.VERSION_NAME}"
                updateButton.setOnClickListener { checkForUpdates() }
            } else {
                updateButton.text = "Update available  •  v${result.version}"
                updateButton.setOnClickListener { UpdateChecker.openDownload(this, result.downloadUrl) }
            }
        } }
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(Color.WHITE, dp(14))
        elevation = dp(2).toFloat()
        layoutParams = LinearLayout.LayoutParams(-1, -2)
    }

    private fun label(text: String) = TextView(this).apply {
        this.text = text; textSize = 11f; typeface = Typeface.DEFAULT_BOLD; letterSpacing = 0.12f; setTextColor(blue)
    }

    private fun primaryButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; isAllCaps = false; textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); setOnClickListener { action() }
        background = rounded(blue, dp(10)); stateListAnimator = null
    }

    private fun secondaryButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; isAllCaps = false; textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setTextColor(blue); setOnClickListener { action() }
        background = rounded(Color.rgb(232, 241, 252), dp(10)); stateListAnimator = null
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = radius.toFloat() }
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, height) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
