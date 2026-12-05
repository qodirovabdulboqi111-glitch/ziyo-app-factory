package com.ziyo.app.avtotube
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



import android.webkit.CookieManager
import android.webkit.WebStorage



import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val switchDarkMode: Switch = findViewById(R.id.switchDarkMode)
        val btnClearCache: Button = findViewById(R.id.btnClearCache)

        switchDarkMode.isChecked = true
        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) "Tungi Safir rejim faol" else "Kunduzgi rejim"
            Toast.makeText(this, mode, Toast.LENGTH_SHORT).show()
        }

        btnClearCache.setOnClickListener {
            WebStorage.getInstance().deleteAllData()
            CookieManager.getInstance().removeAllCookies(null)
            Toast.makeText(this, "🧹 Veb kesh va kuki xotirasi tozalandi!", Toast.LENGTH_SHORT).show()
        }
    }
}