package com.ziyo.app.ziyostreampro

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import java.io.File
import java.io.FileOutputStream

class SettingsActivity : AppCompatActivity() {

    private lateinit var themeSwitch: SwitchMaterial
    private lateinit var btnTimer: MaterialButton
    private lateinit var btnExport: MaterialButton
    private lateinit var btnClearData: MaterialButton
    private lateinit var btnAbout: MaterialButton
    private lateinit var toolbar: MaterialToolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        initViews()
        setupToolbar()
        setupThemeSettings()
        setupSleepTimer()
        setupExportData()
        setupClearData()
        setupAbout()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbarSettings)
        themeSwitch = findViewById(R.id.themeSwitch)
        btnTimer = findViewById(R.id.btnTimer)
        btnExport = findViewById(R.id.btnExport)
        btnClearData = findViewById(R.id.btnClearData)
        btnAbout = findViewById(R.id.btnAbout)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Sozlamalar"
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupThemeSettings() {
        val sharedPreferences = getSharedPreferences("ziyo_prefs", Context.MODE_PRIVATE)
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)

        themeSwitch.isChecked = isDarkMode

        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("dark_mode", isChecked).apply()
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }

    private fun setupSleepTimer() {
        btnTimer.setOnClickListener {
            val items = arrayOf("O'chirilgan", "15 daqiqa", "30 daqiqa", "45 daqiqa", "60 daqiqa")
            MaterialAlertDialogBuilder(this)
                .setTitle("Taymer (Sleep Timer)")
                .setItems(items) { _, which ->
                    val selectedTime = when (which) {
                        0 -> "O'chirilgan"
                        1 -> "15 daqiqadan so'ng"
                        2 -> "30 daqiqadan so'ng"
                        3 -> "45 daqiqadan so'ng"
                        else -> "60 daqiqadan so'ng"
                    }
                    Toast.makeText(this, "Taymer: $selectedTime", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
    }

    private fun setupExportData() {
        btnExport.setOnClickListener {
            try {
                val dbFile = getDatabasePath("ziyo_stream.db").apply { parentFile?.mkdirs() }
                if (dbFile.exists()) {
                    val exportDir = File(getExternalFilesDir(null), "Backup")
                    if (!exportDir.exists()) exportDir.mkdirs()
                    
                    val exportFile = File(exportDir, "ziyo_stream_backup.db")
                    dbFile.copyTo(exportFile, overwrite = true)

                    Toast.makeText(this, "Ma'lumotlar eksport qilindi: ${exportFile.absolutePath}", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Eksport qilish uchun ma'lumot topilmadi", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Xatolik yuz berdi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupClearData() {
        btnClearData.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Ma'lumotlarni tozalash")
                .setMessage("Barcha kesh va saqlangan ma'lumotlar o'chib ketadi. Davom etasizmi?")
                .setPositiveButton("Ha") { _, _ ->
                    // Keshni va bazani tozalash mantiqi
                    val cleared = deleteDatabase("ziyo_stream.db")
                    cacheDir.deleteRecursively()
                    if (cleared) {
                        Toast.makeText(this, "Ma'lumotlar muvaffaqiyatli tozalandi", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Tozalashda xatolik yuz berdi", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Yo'q", null)
                .show()
        }
    }

    private fun setupAbout() {
        btnAbout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("ZiyoStreamPro haqida")
                .setMessage("Versiya: 1.0.0 (SDK 34)\nArxitektura: Material Design 3\n\nZiyo Ultra IDE tomonidan yaratilgan zamonaviy media va oqim ilovasi.")
                .setPositiveButton("OK", null)
                .show()
        }
    }
}