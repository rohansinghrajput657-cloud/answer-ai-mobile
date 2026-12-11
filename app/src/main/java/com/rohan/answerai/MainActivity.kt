package com.rohan.answerai

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Settings screen — sirf pehli baar setup ke liye.
 * Yahan se: API key save, bubble ON/OFF, permissions, hide icon.
 */
class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("answer_ai", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val keyInput = findViewById<EditText>(R.id.etApiKey)
        keyInput.setText(prefs.getString("gemini_key", ""))

        findViewById<Button>(R.id.btnSaveKey).setOnClickListener {
            val key = keyInput.text.toString().trim()
            if (key.length < 10) {
                Toast.makeText(this, "Sahi API key daalo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putString("gemini_key", key).apply()
            Toast.makeText(this, "Key save ho gayi", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnGetKey).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/apikey")))
        }

        // 1) Draw over other apps
        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        // 2) Accessibility
        findViewById<Button>(R.id.btnAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "List me 'Answer AI' dhoondh ke ON karo", Toast.LENGTH_LONG).show()
        }
        // 3) Battery optimization off
        findViewById<Button>(R.id.btnBattery).setOnClickListener {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
            } else {
                Toast.makeText(this, "Battery optimization pehle se OFF hai", Toast.LENGTH_SHORT).show()
            }
        }

        // Bubble ON/OFF
        val bubbleSwitch = findViewById<Switch>(R.id.switchBubble)
        bubbleSwitch.isChecked = prefs.getBoolean("bubble_on", false)
        bubbleSwitch.setOnCheckedChangeListener { _, on ->
            prefs.edit().putBoolean("bubble_on", on).apply()
            val svc = Intent(this, FloatingBubbleService::class.java)
            if (on) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                    Toast.makeText(this, "Pehle 'Draw over other apps' ON karo", Toast.LENGTH_LONG).show()
                    bubbleSwitch.isChecked = false
                    return@setOnCheckedChangeListener
                }
                startForegroundService(svc)
                Toast.makeText(this, "Bubble ON — side corner me dikhega", Toast.LENGTH_SHORT).show()
            } else {
                stopService(svc)
            }
        }

        // Hide icon — sirf tab ON karna jab sab set ho
        val hideSwitch = findViewById<Switch>(R.id.switchHide)
        hideSwitch.setOnCheckedChangeListener { _, hide ->
            val pm = packageManager
            val comp = ComponentName(this, MainActivity::class.java)
            pm.setComponentEnabledSetting(
                comp,
                if (hide) PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                else PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            if (hide) {
                Toast.makeText(this, "Icon hide ho gaya. Wapas kholne ke liye: Settings > Apps > Answer AI > Open", Toast.LENGTH_LONG).show()
            }
        }
    }
}
