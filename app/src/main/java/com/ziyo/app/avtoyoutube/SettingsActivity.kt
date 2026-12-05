package com.ziyo.app.avtoyoutube

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var db: AppDatabase

    companion object {
        private const val PREFS_NAME = "avtoyoutube_settings"
        const val KEY_AD_SHIELD = "key_ad_shield"
        const val KEY_BATTERY_SAVER = "key_battery_saver"
        const val KEY_AUDIO_ONLY_DEFAULT = "key_audio_only_default"
        const val KEY_THEME_MODE = "key_theme_mode" // "SAPPHIRE", "AMOLED", "AUTO"
        const val KEY_SLEEP_TIMER_DEFAULT = "key_sleep_timer_default" // 0, 15, 30, 60, 90
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        db = AppDatabase(this)

        val scrollView = ScrollView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0A0E17"))
            isFillViewport = true
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 48)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        // Header (Orqaga qaytish va sarlavha)
        val headerBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 32)
        }

        val btnBack = TextView(this).apply {
            text = "←"
            textSize = 28f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(8, 8, 24, 8)
            setOnClickListener { finish() }
        }

        val tvHeaderTitle = TextView(this).apply {
            text = "Sozlamalar & Tizim"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        headerBar.addView(btnBack)
        headerBar.addView(tvHeaderTitle)
        rootLayout.addView(headerBar)

        // 1. BO'LIM: Mavzu va Ko'rinish
        rootLayout.addView(createSectionHeader("🎨  KO'RINISH VA REJIMLAR"))

        val currentTheme = prefs.getString(KEY_THEME_MODE, "SAPPHIRE") ?: "SAPPHIRE"
        val themeSubtitle = when (currentTheme) {
            "AMOLED" -> "To'liq qora (AMOLED #000000)"
            "AUTO" -> "Tizim sozlamasiga qarab"
            else -> "Tungi Safir (Standart #0A0E17)"
        }
        val themeItem = createClickableSetting(
            title = "Ranglar palitrasi (Mavzu)",
            desc = themeSubtitle
        ) {
            showThemeSelectionDialog()
        }
        rootLayout.addView(themeItem)

        val swDefaultAudioOnly = createSwitchSetting(
            title = "Dastlabki rejim: Faqat Audio",
            desc = "Ilova ishga tushganda video oqimni darhol audio rejimida ochish",
            initialState = prefs.getBoolean(KEY_AUDIO_ONLY_DEFAULT, false)
        ) { isChecked ->
            prefs.edit().putBoolean(KEY_AUDIO_ONLY_DEFAULT, isChecked).apply()
        }
        rootLayout.addView(swDefaultAudioOnly)

        // 2. BO'LIM: Himoya va Trafik
        rootLayout.addView(createSectionHeader("🛡️  TRAFIK VA XAVFSIZLIK"))

        val swAdShield = createSwitchSetting(
            title = "Smart Ad-Shield (Reklama Qalqoni)",
            desc = "Videolardagi banner va ommaviy xabarlarni bloklash",
            initialState = prefs.getBoolean(KEY_AD_SHIELD, true)
        ) { isChecked ->
            prefs.edit().putBoolean(KEY_AD_SHIELD, isChecked).apply()
        }
        rootLayout.addView(swAdShield)

        val swBatterySaver = createSwitchSetting(
            title = "Ultra Trafik va Batareya Tejamkorligi",
            desc = "Ekranni qulflanganda video oqimni 144p ga tushirish",
            initialState = prefs.getBoolean(KEY_BATTERY_SAVER, true)
        ) { isChecked ->
            prefs.edit().putBoolean(KEY_BATTERY_SAVER, isChecked).apply()
        }
        rootLayout.addView(swBatterySaver)

        // 3. BO'LIM: Taymer
        rootLayout.addView(createSectionHeader("⏰  UYQU TAYMERI"))

        val defaultTimerMinutes = prefs.getInt(KEY_SLEEP_TIMER_DEFAULT, 0)
        val timerSubtitle = if (defaultTimerMinutes > 0) "$defaultTimerMinutes daqiqaga sozlangan" else "O'chirilgan"
        val timerItem = createClickableSetting(
            title = "Standart taymer muddati",
            desc = timerSubtitle
        ) {
            showTimerSelectionDialog()
        }
        rootLayout.addView(timerItem)

        // 4. BO'LIM: Xotira va Ma'lumotlar
        rootLayout.addView(createSectionHeader("💾  XOTIRA VA MA'LUMOTLAR BOSHQARUVI"))

        val btnExport = createActionButton(
            text = "📤 Sevimlilar ro'yxatini eksport qilish",
            borderColor = "#38BDF8",
            textColor = "#38BDF8"
        ) {
            exportFavoritesData()
        }
        rootLayout.addView(btnExport)

        val btnClearCache = createActionButton(
            text = "🧹 Veb-kesh va Cookie fayllarni tozalash",
            borderColor = "#F59E0B",
            textColor = "#F59E0B"
        ) {
            confirmClearCache()
        }
        rootLayout.addView(btnClearCache)

        val btnResetDatabase = createActionButton(
            text = "🗑️ Sevimlilar va Tarixni tozalash",
            borderColor = "#EF4444",
            textColor = "#F87171"
        ) {
            confirmResetData()
        }
        rootLayout.addView(btnResetDatabase)

        // 5. BO'LIM: Ilova haqida
        rootLayout.addView(createSectionHeader("ℹ️  ILOVA HAQIDA"))

        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#141C2E"))
                cornerRadius = 16f
                setStroke(1, Color.parseColor("#1E293B"))
            }
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 40 }
        }

        val tvAppName = TextView(this).apply {
            text = "Ziyo AvtoYouTube v2.4 (SDK 34)"
            setTextColor(Color.WHITE)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
        }
        val tvAppDesc = TextView(this).apply {
            text = "Uzluksiz fon ijrosi, haydovchilar uchun moslashtirilgan tejamkor aqlli YouTube oqimi pleyeri."
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
            setPadding(0, 8, 0, 16)
        }
        val tvSupportLink = TextView(this).apply {
            text = "Batafsil ma'lumot va aloqa ↗"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/ziyouz"))
                startActivity(intent)
            }
        }

        infoCard.addView(tvAppName)
        infoCard.addView(tvAppDesc)
        infoCard.addView(tvSupportLink)
        rootLayout.addView(infoCard)

        scrollView.addView(rootLayout)
        setContentView(scrollView)
    }

    private fun createSectionHeader(title: String): TextView {
        return TextView(this).apply {
            text = title
            setTextColor(Color.parseColor("#818CF8"))
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(8, 28, 8, 12)
        }
    }

    private fun createSwitchSetting(
        title: String,
        desc: String,
        initialState: Boolean,
        onToggle: (Boolean) -> Unit
    ): LinearLayout {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(24, 20, 24, 20)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#141C2E"))
                cornerRadius = 16f
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 14 }
        }

        val textLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvTitle = TextView(this).apply {
            text = title
            setTextColor(Color.WHITE)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
        }
        val tvDesc = TextView(this).apply {
            text = desc
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 12f
            setPadding(0, 4, 12, 0)
        }
        textLayout.addView(tvTitle)
        textLayout.addView(tvDesc)

        val switchView = Switch(this).apply {
            isChecked = initialState
            setOnCheckedChangeListener { _, isChecked -> onToggle(isChecked) }
        }

        container.addView(textLayout)
        container.addView(switchView)
        return container
    }

    private fun createClickableSetting(
        title: String,
        desc: String,
        onClick: () -> Unit
    ): LinearLayout {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(24, 20, 24, 20)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#141C2E"))
                cornerRadius = 16f
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 14 }
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }

        val textLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvTitle = TextView(this).apply {
            text = title
            setTextColor(Color.WHITE)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
        }
        val tvDesc = TextView(this).apply {
            text = desc
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 13f
            setPadding(0, 4, 8, 0)
        }
        textLayout.addView(tvTitle)
        textLayout.addView(tvDesc)

        val tvArrow = TextView(this).apply {
            text = "›"
            textSize = 24f
            setTextColor(Color.parseColor("#64748B"))
        }

        container.addView(textLayout)
        container.addView(tvArrow)
        return container
    }

    private fun createActionButton(
        text: String,
        borderColor: String,
        textColor: String,
        onClick: () -> Unit
    ): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(Color.parseColor(textColor))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E293B"))
                cornerRadius = 16f
                setStroke(2, Color.parseColor(borderColor))
            }
            setPadding(24, 20, 24, 20)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 14 }
            setOnClickListener { onClick() }
        }
    }

    private fun showThemeSelectionDialog() {
        val themes = arrayOf(
            "Tungi Safir (#0A0E17 - Standart)",
            "To'liq Qora AMOLED (#000000)",
            "Tizimga mos avtomatik"
        )
        val current = prefs.getString(KEY_THEME_MODE, "SAPPHIRE")
        val checkedItem = when (current) {
            "AMOLED" -> 1
            "AUTO" -> 2
            else -> 0
        }

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Mavzuni tanlang")
            .setSingleChoiceItems(themes, checkedItem) { dialog, which ->
                val selectedKey = when (which) {
                    1 -> "AMOLED"
                    2 -> "AUTO"
                    else -> "SAPPHIRE"
                }
                prefs.edit().putString(KEY_THEME_MODE, selectedKey).apply()
                Toast.makeText(this, "Mavzu saqlandi! Ilovani qayta ochganda to'liq qo'llaniladi.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                recreate()
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun showTimerSelectionDialog() {
        val options = arrayOf(
            "O'chirilgan (Standart ijro)",
            "15 daqiqa",
            "30 daqiqa",
            "60 daqiqa",
            "90 daqiqa"
        )
        val currentVal = prefs.getInt(KEY_SLEEP_TIMER_DEFAULT, 0)
        val checkedItem = when (currentVal) {
            15 -> 1
            30 -> 2
            60 -> 3
            90 -> 4
            else -> 0
        }

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Standart Taymer Vaqti")
            .setSingleChoiceItems(options, checkedItem) { dialog, which ->
                val minutes = when (which) {
                    1 -> 15
                    2 -> 30
                    3 -> 60
                    4 -> 90
                    else -> 0
                }
                prefs.edit().putInt(KEY_SLEEP_TIMER_DEFAULT, minutes).apply()
                Toast.makeText(this, "Taymer sozlandi: $minutes daqiqa", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                recreate()
            }
            .setNegativeButton("Yopish", null)
            .show()
    }

    private fun exportFavoritesData() {
        try {
            val favorites = db.getFavorites()
            if (favorites.isEmpty()) {
                Toast.makeText(this, "Sevimli treklar mavjud emas!", Toast.LENGTH_SHORT).show()
                return
            }

            val sb = java.lang.StringBuilder()
            sb.append("🎵 Ziyo AvtoYouTube — Saqlangan Musiqalar Ro'yxati:\n\n")
            favorites.forEachIndexed { index, track ->
                sb.append("${index + 1}. ${track.title} (${track.artist})\n   Manzil: ${track.queryUrl}\n\n")
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Ziyo AvtoYouTube Sevimlilar")
                putExtra(Intent.EXTRA_TEXT, sb.toString())
            }
            startActivity(Intent.createChooser(shareIntent, "Sevimlilarni ulashish"))
        } catch (e: Exception) {
            Toast.makeText(this, "Eksportda xatolik: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmClearCache() {
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Keshni tozalash")
            .setMessage("Barcha veb-kesh, kuki fayllar va saqlangan sahifa ma'lumotlari tozalansinmi?")
            .setPositiveButton("Tozalash") { _, _ ->
                WebStorage.getInstance().deleteAllData()
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
                Toast.makeText(this, "Kesh va kuki fayllar tozalandi!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun confirmResetData() {
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Ma'lumotlarni o'chirish")
            .setMessage("Haqiqatan ham barcha saqlangan sevimli qo'shiqlarni tozalab tashlamoqchimisiz?")
            .setPositiveButton("O'chirish") { _, _ ->
                try {
                    val writableDb = db.writableDatabase
                    writableDb.delete(AppDatabase.TABLE_FAVORITES, null, null)
                    Toast.makeText(this, "Sevimlilar ro'yxati tozalandi!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Xatolik yuz berdi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }
}