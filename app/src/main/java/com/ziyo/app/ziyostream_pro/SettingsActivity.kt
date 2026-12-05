package com.ziyo.app.ziyostream_pro
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileWriter
import java.util.Calendar

class SettingsActivity : AppCompatActivity() {

    private var sleepTimer: CountDownTimer? = null
    private lateinit var tvTimerStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.setBackgroundColor(Color.parseColor("#0A0E17"))

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Title
        val title = TextView(this).apply {
            text = "⚙️ ZiyoStream Pro Sozlamalari"
            setTextColor(Color.parseColor("#00FF66"))
            textSize = 22f
            setPadding(0, 0, 0, 32)
        }
        mainLayout.addView(title)

        // 1. Mavzu / Rejim sozlamalari (Dark/Emerald Mode Switch)
        val themeLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 16, 0, 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val tvTheme = TextView(this).apply {
            text = "Qora-Zumrad Rejimi (Dark Mode)"
            setTextColor(Color.WHITE)
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val switchTheme = Switch(this).apply {
            isChecked = true
            setOnCheckedChangeListener { _, isChecked ->
                val msg = if (isChecked) "Qora-Zumrad rejimi yoqildi" else "Standart rejim"
                Toast.makeText(this@SettingsActivity, msg, Toast.LENGTH_SHORT).show()
            }
        }
        themeLayout.addView(tvTheme)
        themeLayout.addView(switchTheme)
        mainLayout.addView(themeLayout)

        // 2. Taymer (Sleep Timer) sozlamasi
        tvTimerStatus = TextView(this).apply {
            text = "Taymer: O'chirilgan"
            setTextColor(Color.GRAY)
            textSize = 14f
            setPadding(0, 8, 0, 8)
        }
        mainLayout.addView(tvTimerStatus)

        val btnTimer = Button(this).apply {
            text = "⏰ O'chirish taymerini sozlash"
            setBackgroundColor(Color.parseColor("#121826"))
            setTextColor(Color.parseColor("#00FF66"))
            setPadding(16, 16, 16, 16)
            setOnClickListener {
                showTimerPickerDialog()
            }
        }
        mainLayout.addView(btnTimer, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 16, 0, 16) })

        // 3. Ma'lumotlarni eksport qilish
        val btnExport = Button(this).apply {
            text = "📤 Ma'lumotlarni eksport qilish"
            setBackgroundColor(Color.parseColor("#121826"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                exportData()
            }
        }
        mainLayout.addView(btnExport, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 8, 0, 8) })

        // 4. Ma'lumotlarni tozalash (Kesh va bazani tozalash)
        val btnClear = Button(this).apply {
            text = "🗑 Kesh va ma'lumotlarni tozalash"
            setBackgroundColor(Color.parseColor("#121826"))
            setTextColor(Color.parseColor("#FF4444"))
            setOnClickListener {
                showClearConfirmationDialog()
            }
        }
        mainLayout.addView(btnClear, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 8, 0, 16) })

        // 5. Ilova haqida ma'lumot (About)
        val info = TextView(this).apply {
            text = "\n\nIlova haqida:\nVersiya: 2.0.0 Ultra\nArxitektura: Google Principal Android Standard\nYadro: WebView Secure & ExoPlayer Media3"
            setTextColor(Color.GRAY)
            textSize = 14f
        }
        mainLayout.addView(info)

        setContentView(mainLayout)
    }

    private fun showTimerPickerDialog() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            val currentTimeMillis = System.currentTimeMillis()
            val targetCalendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, selectedHour)
                set(Calendar.MINUTE, selectedMinute)
                set(Calendar.SECOND, 0)
            }
            
            var diffMillis = targetCalendar.timeInMillis - currentTimeMillis
            if (diffMillis < 0) {
                diffMillis += 24 * 60 * 60 * 1000 // Agar vaqt o'tib ketgan bo'lsa, keyingi kunga
            }

            startSleepTimer(diffMillis)
        }, hour, minute, true).show()
    }

    private fun startSleepTimer(millisInFuture: Long) {
        sleepTimer?.cancel()
        sleepTimer = object : CountDownTimer(millisInFuture, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                val minutes = seconds / 60
                val remainingSeconds = seconds % 60
                tvTimerStatus.text = String.format("Taymer: %02d:%02d qoldi", minutes, remainingSeconds)
            }

            override fun onFinish() {
                tvTimerStatus.text = "Taymer: Vaqt tugadi, ilova yopilmoqda..."
                Toast.makeText(this@SettingsActivity, "ZiyoStream Pro uyqu rejimiga o'tdi", Toast.LENGTH_LONG).show()
                finishAffinity()
            }
        }.start()

        Toast.makeText(this, "Taymer muvaffaqiyatli o'rnatildi!", Toast.LENGTH_SHORT).show()
    }

    private fun exportData() {
        try {
            val exportFile = File(getExternalFilesDir(null), "ziyostream_settings_export.txt")
            FileWriter(exportFile).use { writer ->
                writer.append("ZiyoStream Pro - User Settings & Logs Export\n")
                writer.append("Package: com.ziyo.app.ziyostream_pro\n")
                writer.append("Timestamp: ${System.currentTimeMillis()}\n")
            }
            Toast.makeText(this, "Eksport qilindi: ${exportFile.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Eksport qilishda xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showClearConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Ma'lumotlarni tozalash")
            .setMessage("Barcha kesh va ma'lumotlar o'chirib yuborilishini tasdiqlaysizmi?")
            .setPositiveButton("Ha") { _, _ ->
                try {
                    cacheDir.deleteRecursively()
                    val dbFile = getDatabasePath("ziyostream_pro.db").apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }
                    if (dbFile.exists()) {
                        dbFile.delete()
                    }
                    Toast.makeText(this, "Barcha kesh va ma'lumotlar tozalandi!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Xatolik yuz berdi: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Yo'q", null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        sleepTimer?.cancel()
    }
}