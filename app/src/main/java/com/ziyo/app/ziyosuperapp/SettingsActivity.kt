package com.ziyo.app.ziyosuperapp

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import org.json.JSONArray
import org.json.JSONObject

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("ziyo_prefs", Context.MODE_PRIVATE)
        db = AppDatabase.getInstance(this)
        setContentView(buildLayout())
    }

    private fun buildLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            fitsSystemWindows = true
        }

        // --- Yuqori Sarlavha (Header) ---
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#111827"))
        }

        val btnBack = TextView(this).apply {
            text = "‹"
            textSize = 34f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 0, dp(16), 0)
            setOnClickListener { finish() }
        }

        val headerTitle = TextView(this).apply {
            text = "⚙️ Sozlamalar & Boshqaruv"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#F8FAFC"))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        header.addView(btnBack)
        header.addView(headerTitle)
        root.addView(header)

        // --- Asosiy Scroll Bo'limi ---
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isVerticalScrollBarEnabled = false
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(32))
        }

        // 1. UYQU TAYMERI BO'LIMI
        content.addView(createSectionHeader("⏰ Uyqu Taymeri (Sleep Timer)"))
        content.addView(buildSleepTimerCard())

        // 2. MAVZU VA IJRO REJIMLARI
        content.addView(createSectionHeader("🎨 Rejim va Oqim Sozlamalari"))
        content.addView(buildPlaybackModeCard())

        // 3. MA'LUMOTLARNI EKSPORT QILISH VA TOZALASH
        content.addView(createSectionHeader("💾 Ma'lumotlar Boshqaruvi"))
        content.addView(buildDataManagementCard())

        // 4. ILOVA HAQIDA VA MEDIA-ENGINE METADATA
        content.addView(createSectionHeader("ℹ️ Tizim Ma'lumotlari"))
        content.addView(buildAboutAppCard())

        scrollView.addView(content)
        root.addView(scrollView)
        return root
    }

    private fun createSectionHeader(title: String): TextView {
        return TextView(this).apply {
            text = title
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(dp(4), dp(20), dp(4), dp(8))
        }
    }

    // --- 1. Uyqu Taymeri Karti ---
    private fun buildSleepTimerCard(): CardView {
        val card = CardView(this).apply {
            setCardBackgroundColor(Color.parseColor("#111827"))
            radius = dp(12).toFloat()
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }

        val desc = TextView(this).apply {
            text = "Belgilangan vaqt o'tgach, qo'shiq ijrosi avtomatik to'xtatiladi va ilova xavfsiz yopiladi."
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, dp(10))
        }
        container.addView(desc)

        val radioGroup = RadioGroup(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val timerOptions = listOf(
            0 to "O'chirilgan (Uzluksiz ijro)",
            15 to "15 daqiqadan so'ng",
            30 to "30 daqiqadan so'ng",
            45 to "45 daqiqadan so'ng",
            60 to "60 daqiqadan so'ng (1 soat)",
            90 to "90 daqiqadan so'ng (1.5 soat)"
        )

        val savedMinutes = prefs.getInt("sleep_timer_minutes", 0)

        timerOptions.forEach { (minutes, label) ->
            val rb = RadioButton(this).apply {
                text = label
                textSize = 14f
                setTextColor(Color.parseColor("#E2E8F0"))
                isChecked = (savedMinutes == minutes)
                setPadding(dp(8), dp(6), dp(8), dp(6))
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        prefs.edit().putInt("sleep_timer_minutes", minutes).apply()
                        MainActivity.activeSleepTimerMinutes = minutes
                        val msg = if (minutes == 0) "Taymer bekor qilindi" else "$minutes daqiqaga o'rnatildi"
                        Toast.makeText(this@SettingsActivity, "Uyqu taymeri: $msg", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            radioGroup.addView(rb)
        }
        container.addView(radioGroup)
        card.addView(container)
        return card
    }

    // --- 2. Ijro va Mavzu Rejimlari Karti ---
    private fun buildPlaybackModeCard(): CardView {
        val card = CardView(this).apply {
            setCardBackgroundColor(Color.parseColor("#111827"))
            radius = dp(12).toFloat()
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        // Standart Klipsiz Audio-Rejimini yoqish
        val switchAudioOnly = CheckBox(this).apply {
            text = "Boshlang'ich rejim: Klipsiz Audio (Trafik 80% tejaladi)"
            textSize = 14f
            setTextColor(Color.parseColor("#E2E8F0"))
            isChecked = prefs.getBoolean("pref_audio_only_default", false)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("pref_audio_only_default", isChecked).apply()
                Toast.makeText(this@SettingsActivity, "O'zgarish keyingi startda qo'llanadi", Toast.LENGTH_SHORT).show()
            }
        }
        container.addView(switchAudioOnly)

        // Reklama Filtrlarini Kuchaytirish
        val switchAdFilter = CheckBox(this).apply {
            text = "Video o'rtasidagi reklamalarni avtomatik o'tkazib yuborish"
            textSize = 14f
            setTextColor(Color.parseColor("#E2E8F0"))
            isChecked = prefs.getBoolean("pref_ad_filter_active", true)
            setPadding(0, dp(8), 0, 0)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("pref_ad_filter_active", isChecked).apply()
            }
        }
        container.addView(switchAdFilter)

        // Mavzu tanlash (Vizual uslub)
        val themeLabel = TextView(this).apply {
            text = "\nVizual Mavzu (Design Theme):"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, dp(4), 0, dp(4))
        }
        container.addView(themeLabel)

        val themeGroup = RadioGroup(this).apply { orientation = LinearLayout.VERTICAL }
        val themes = listOf(
            "midnight" to "Tungi Safir (Midnight Sapphire - Tavsiya)",
            "amoled" to "Super AMOLED (Mutlaq qora rang)",
            "slate" to "Dark Slate (Chuqur kulrang)"
        )
        val currentTheme = prefs.getString("pref_theme_key", "midnight")

        themes.forEach { (key, label) ->
            val rb = RadioButton(this).apply {
                text = label
                textSize = 13f
                setTextColor(Color.parseColor("#CBD5E1"))
                isChecked = (currentTheme == key)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        prefs.edit().putString("pref_theme_key", key).apply()
                        Toast.makeText(this@SettingsActivity, "Mavzu faollashtirildi: $label", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            themeGroup.addView(rb)
        }
        container.addView(themeGroup)

        card.addView(container)
        return card
    }

    // --- 3. Ma'lumotlarni Eksport va Tozalash Karti ---
    private fun buildDataManagementCard(): CardView {
        val card = CardView(this).apply {
            setCardBackgroundColor(Color.parseColor("#111827"))
            radius = dp(12).toFloat()
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        // Sevimlilarni eksport qilish (JSON / Matnli fayl ko'rinishida ulashish)
        val btnExport = Button(this).apply {
            text = "📤 Sevimlilar Ro'yxatini Eksport Qilish"
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2563EB"))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(10)
            }
            setOnClickListener { exportFavoritesData() }
        }
        container.addView(btnExport)

        // WebView Keshini Tozalash
        val btnClearWebCache = Button(this).apply {
            text = "🧹 Brauzer Keshini Tozalash"
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#334155"))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(10)
            }
            setOnClickListener { clearWebViewData() }
        }
        container.addView(btnClearWebCache)

        // Sevimlilar Bazasini Butunlay O'chirish
        val btnResetFavorites = Button(this).apply {
            text = "🗑 Sevimlilarni Butunlay Tozalash"
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#991B1B"))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(10)
            }
            setOnClickListener { confirmClearFavorites() }
        }
        container.addView(btnResetFavorites)

        // Foydalanuvchi qo'shgan ijrochilarni tozalash
        val btnResetSingers = Button(this).apply {
            text = "🎤 Kiritilgan Yangi Xonandalarni O'chirish"
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#7F1D1D"))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setOnClickListener { confirmClearCustomSingers() }
        }
        container.addView(btnResetSingers)

        card.addView(container)
        return card
    }

    // --- 4. Ilova Haqida va Tizim Metadatasi ---
    private fun buildAboutAppCard(): CardView {
        val card = CardView(this).apply {
            setCardBackgroundColor(Color.parseColor("#0F172A"))
            radius = dp(12).toFloat()
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val appName = TextView(this).apply {
            text = "ZiyoSuperApp: ZiyoStreamPro"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
        }

        val appDetails = TextView(this).apply {
            text = "• Nashr: Tungi Safir (Sapphire Engine v3.4)\n" +
                   "• Maqsadli SDK: Android 14 (API 34)\n" +
                   "• Media Yadro: Fon rejimida to'xtovsiz WebEngine\n" +
                   "• Audio Tejamkorlik: ~80% kam internet sarfi\n" +
                   "• Barqarorlik: Zero-Crash SQLite Architecture\n\n" +
                   "Barcha huquqlar himoyalangan © 2026 Ziyo Media Group."
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(0, dp(8), 0, 0)
        }

        container.addView(appName)
        container.addView(appDetails)
        card.addView(container)
        return card
    }

    // --- Amaliy Harakatlar (Logic Handlers) ---

    private fun exportFavoritesData() {
        val favorites = db.getAllFavorites()
        if (favorites.isEmpty()) {
            Toast.makeText(this, "Eksport qilish uchun sevimlilar ro'yxati bo'sh!", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val jsonArray = JSONArray()
            favorites.forEach { fav ->
                val obj = JSONObject().apply {
                    put("id", fav.id)
                    put("title", fav.title)
                    put("artist", fav.artist)
                    put("url", fav.url)
                    put("category", fav.category)
                }
                jsonArray.put(obj)
            }

            val exportText = jsonArray.toString(2)
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "ZiyoStream Sevimli Qo'shiqlar Zaxirasi:\n\n$exportText")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Zaxira nusxasini ulashish:"))
        } catch (e: Exception) {
            Toast.makeText(this, "Eksportda xatolik yuz berdi: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun clearWebViewData() {
        try {
            WebStorage.getInstance().deleteAllData()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            val tempWebView = WebView(this)
            tempWebView.clearCache(true)
            tempWebView.destroy()
            Toast.makeText(this, "Brauzer keshi va kukilar butunlay tozalandi!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Kesh tozalashda xatolik: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmClearFavorites() {
        AlertDialog.Builder(this)
            .setTitle("Diqqat!")
            .setMessage("Sevimlilar ro'yxatidagi barcha saqlangan qo'shiqlar o'chirilsinmi?")
            .setPositiveButton("O'chirish") { _, _ ->
                val rows = db.writableDatabase.delete(AppDatabase.TABLE_FAVORITES, null, null)
                Toast.makeText(this, "$rows ta sevimli qo'shiq o'chirildi.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun confirmClearCustomSingers() {
        AlertDialog.Builder(this)
            .setTitle("Ijrochilar bazasi")
            .setMessage("Siz kiritgan barcha maxsus xonandalar ro'yxati o'chirilsinmi?")
            .setPositiveButton("Tozalash") { _, _ ->
                val rows = db.writableDatabase.delete(AppDatabase.TABLE_CUSTOM_SINGERS, null, null)
                Toast.makeText(this, "$rows ta ijrochi tozalandi.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun dp(v: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            v.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}