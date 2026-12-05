package com.ziyo.app.ziyostream_pro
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






import android.net.Uri







import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import java.io.File

class SettingsActivity : AppCompatActivity() {

    private val PREF_NAME = "ziyostream_prefs"
    private val KEY_THEME = "tungi_safir_mode"
    private val KEY_TIMER = "sleep_timer_active"

    private lateinit var switchTheme: SwitchMaterial
    private lateinit var switchTimer: SwitchMaterial
    private lateinit var btnExport: MaterialButton
    private lateinit var btnClearCache: MaterialButton
    private lateinit var btnAbout: MaterialButton

    private val timerHandler = Handler(Looper.getMainLooper())
    private var sleepTimerRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0A0E17")
        window.navigationBarColor = Color.parseColor("#0A0E17")

        val sharedPrefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        // Asosiy konteyner (Tungi Safir dizayni: #0A0E17)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(48, 48, 48, 48)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "⚙️ ZiyoStream Pro Sozlamalari"
            textSize = 22f
            setTextColor(Color.parseColor("#00F0FF"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 48)
        }
        rootLayout.addView(titleView)

        // 1. Mavzu / Rejim sozlamasi (Tungi Safir Dolby Rejimi)
        switchTheme = SwitchMaterial(this).apply {
            text = "Tungi Safir Dolby Rejimi"
            textSize = 16f
            setTextColor(Color.parseColor("#FFFFFF"))
            isChecked = sharedPrefs.getBoolean(KEY_THEME, true)
            setPadding(0, 24, 0, 24)
            setOnCheckedChangeListener { _, isChecked ->
                sharedPrefs.edit().putBoolean(KEY_THEME, isChecked).apply()
                val modeText = if (isChecked) "faollashtirildi" else "o'chirildi"
                Toast.makeText(context, "Tungi Safir Dolby $modeText", Toast.LENGTH_SHORT).show()
            }
        }
        rootLayout.addView(switchTheme)

        // 2. Taymer (Uyqu rejimi / Sleep Timer)
        switchTimer = SwitchMaterial(this).apply {
            text = "30 daqiqalik Taymer (Sleep Timer)"
            textSize = 16f
            setTextColor(Color.parseColor("#FFFFFF"))
            isChecked = sharedPrefs.getBoolean(KEY_TIMER, false)
            setPadding(0, 24, 0, 24)
            setOnCheckedChangeListener { _, isChecked ->
                sharedPrefs.edit().putBoolean(KEY_TIMER, isChecked).apply()
                if (isChecked) {
                    startSleepTimer()
                } else {
                    cancelSleepTimer()
                }
            }
        }
        rootLayout.addView(switchTimer)

        // 3. Ma'lumotlarni eksport qilish tugmasi
        btnExport = MaterialButton(this).apply {
            text = "📁 Ma'lumotlarni Eksport Qilish"
            setBackgroundColor(Color.parseColor("#1B2236"))
            setTextColor(Color.parseColor("#00F0FF"))
            textSize = 15f
            cornerRadius = 16
            setPadding(0, 24, 0, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 24, 0, 12) }
            
            setOnClickListener {
                exportAppData()
            }
        }
        rootLayout.addView(btnExport)

        // 4. Ma'lumotlarni tozalash / Keshni tozalash tugmasi
        btnClearCache = MaterialButton(this).apply {
            text = "🗑️ Aggressiv Keshni Tozalash"
            setBackgroundColor(Color.parseColor("#1B2236"))
            setTextColor(Color.parseColor("#FF5252"))
            textSize = 15f
            cornerRadius = 16
            setPadding(0, 24, 0, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 12, 0, 12) }

            setOnClickListener {
                showClearCacheDialog()
            }
        }
        rootLayout.addView(btnClearCache)

        // 5. Ilova haqida ma'lumot (About) tugmasi
        btnAbout = MaterialButton(this).apply {
            text = "ℹ️ Ilova Haqida (About)"
            setBackgroundColor(Color.parseColor("#121826"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 15f
            cornerRadius = 16
            setPadding(0, 24, 0, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 12, 0, 0) }

            setOnClickListener {
                showAboutDialog()
            }
        }
        rootLayout.addView(btnAbout)

        setContentView(rootLayout)
    }

    private fun startSleepTimer() {
        Toast.makeText(this, "Taymer ishga tushdi: 30 daqiqadan so'ng to'xtaydi", Toast.LENGTH_LONG).show()
        sleepTimerRunnable = Runnable {
            // Taymer tugaganda bajariladigan amal (masalan, ilovani yopish yoki ijroni To'xtatish)
            Toast.makeText(this, "Vaqt tugadi. ZiyoStream Pro to'xtatilmoqda...", Toast.LENGTH_LONG).show()
            finishAffinity()
        }
        // 30 daqiqa = 30 * 60 * 1000 ms. Sinov uchun qisqartirilishi mumkin, talabga ko'ra 30 daqiqa:
        timerHandler.postDelayed(sleepTimerRunnable!!, 30 * 60 * 1000L)
    }

    private fun cancelSleepTimer() {
        sleepTimerRunnable?.let {
            timerHandler.removeCallbacks(it)
            Toast.makeText(this, "Taymer o'chirildi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportAppData() {
        try {
            val dbFile = getDatabasePath("ziyostream_safir.db").apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }
            if (dbFile.exists()) {
                Toast.makeText(this, "Ma'lumotlar bazasi topildi: ${dbFile.absolutePath}", Toast.LENGTH_LONG).show()
                // Eksport mantiqi (Share Intent)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/octet-stream"
                    putExtra(Intent.EXTRA_STREAM, Uri.fromFile(dbFile))
                    putExtra(Intent.EXTRA_SUBJECT, "ZiyoStream Pro Backup")
                }
                startActivity(Intent.createChooser(intent, "Ma'lumotlarni ulashish"))
            } else {
                Toast.makeText(this, "Eksport qilish uchun ma'lumot topilmadi", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Eksport qilishda xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showClearCacheDialog() {
        AlertDialog.Builder(this)
            .setTitle("Keshni tozalash")
            .setMessage("Barcha kesh va vaqtinchalik ma'lumotlar o'chirib tashlansinmi?")
            .setPositiveButton("Ha") { _, _ ->
                try {
                    cacheDir.deleteRecursively()
                    externalCacheDir?.deleteRecursively()
                    Toast.makeText(this, "Kesh muvaffaqiyatli tozalandi!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Xatolik yuz berdi: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Yo'q", null)
            .show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("ZiyoStream Pro haqida")
            .setMessage("Paket: com.ziyo.app.ziyostream_pro\nVersiya: 3.4 (SDK 34)\nDizayn Tizimi: Tungi Safir\n\nBarcha huquqlar himoyalangan.")
            .setPositiveButton("Yopish", null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        sleepTimerRunnable?.let { timerHandler.removeCallbacks(it) }
    }
}