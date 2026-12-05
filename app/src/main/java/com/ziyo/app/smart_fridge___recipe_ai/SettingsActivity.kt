package com.ziyo.app.smart_fridge___recipe_ai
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }

        val title = TextView(this).apply {
            text = "⚙️ Ilova Sozlamalari"
            textSize = 22f
            setTextColor(0xFF1F1F1F.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        rootLayout.addView(title)

        val sharedPrefs = getSharedPreferences("SmartFridgePrefs", Context.MODE_PRIVATE)
        val isDarkTheme = sharedPrefs.getBoolean("dark_theme", false)

        val themeSwitch = Switch(this).apply {
            text = "Qorong'i rejim (Dark Theme)"
            isChecked = isDarkTheme
            textSize = 16f
            setPadding(0, 40, 0, 40)
            setOnCheckedChangeListener { _, isChecked ->
                sharedPrefs.edit().putBoolean("dark_theme", isChecked).apply()
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                }
            }
        }
        rootLayout.addView(themeSwitch)

        val clearCacheBtn = Button(this).apply {
            text = "🗑️ Keshni tozalash va Bazani yangilash"
            setBackgroundColor(0xFFD32F2F.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener {
                getDatabasePath("SmartFridgeAI.db").apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.delete()
                Toast.makeText(context, "Baza tozalandi va qayta yuklandi!", Toast.LENGTH_SHORT).show()
            }
        }
        rootLayout.addView(clearCacheBtn)

        val aboutApp = TextView(this).apply {
            text = "\n\n📱 Smart Fridge & Recipe AI\nVersiya: 1.0.0 (Enterprise)\nArxitektor: ZIYO PRIME"
            textSize = 14f
            setTextColor(0xFF5F6368.toInt())
            setPadding(0, 40, 0, 0)
        }
        rootLayout.addView(aboutApp)

        setContentView(rootLayout)
    }
}