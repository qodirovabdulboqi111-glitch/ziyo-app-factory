package com.ziyo.app.ziyoapp
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*







import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SettingsActivity : AppCompatActivity() {

    private lateinit var darkModeSwitch: Switch
    private lateinit var unitSwitch: Switch
    private lateinit var tvVersion: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        darkModeSwitch = findViewById(R.id.darkModeSwitch)
        unitSwitch = findViewById(R.id.unitSwitch)
        tvVersion = findViewById(R.id.tvVersion)

        tvVersion.text = "ZiyoApp v1.0.0 (Enterprise Edition)"

        val prefs = getSharedPreferences("ZiyoPrefs", Context.MODE_PRIVATE)
        
        val isDark = prefs.getBoolean("dark_mode", false)
        darkModeSwitch.isChecked = isDark
        
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            Toast.makeText(this, "Rejim o'zgartirildi", Toast.LENGTH_SHORT).show()
        }

        val isFahrenheit = prefs.getBoolean("fahrenheit_mode", false)
        unitSwitch.isChecked = isFahrenheit

        unitSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("fahrenheit_mode", isChecked).apply()
            val unit = if (isChecked) "Farengeyt (°F)" else "Selsiy (°C)"
            Toast.makeText(this, "Birlik: $unit", Toast.LENGTH_SHORT).show()
        }
    }
}