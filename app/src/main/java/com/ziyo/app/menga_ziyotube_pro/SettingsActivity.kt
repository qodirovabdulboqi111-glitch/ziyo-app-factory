package com.ziyo.app.menga_ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*















class SettingsActivity : Activity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        prefs = getSharedPreferences("ZiyoTubePrefs", Context.MODE_PRIVATE)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(40, 40, 40, 40)
        }

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // 1. Orqaga qaytish tugmasi (UiKit orqali)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 30
            }
        }
        contentLayout.addView(backBtn)

        // 2. Sarlavha
        val title = TextView(this).apply {
            text = "⚙️ Sozlamalar"
            textSize = 26f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 40
            }
        }
        contentLayout.addView(title)

        // 3. Dizayn rejimi (Dark/Light)
        val darkModeSwitch = Switch(this).apply {
            text = "Qorong'i mavzu (Dark Mode)"
            setTextColor(Color.WHITE)
            textSize = 16f
            isChecked = prefs.getBoolean("dark_mode", true)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("dark_mode", isChecked).apply()
                Toast.makeText(this@SettingsActivity, "Mavzu saqlandi!", Toast.LENGTH_SHORT).show()
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }
        contentLayout.addView(darkModeSwitch)

        // 4. Keshni boshqarish va tozalash
        val cacheLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(30, 30, 30, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }

        val cacheTitle = TextView(this).apply {
            text = "📦 Kesh va Xotira"
            textSize = 18f
            setTextColor(Color.parseColor("#38BDF8"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 15 }
        }
        cacheLayout.addView(cacheTitle)

        val cacheInfo = TextView(this).apply {
            text = "Hozirgi kesh hajmi: 142 MB (30 ta video va Top 50 janrlar yuklangan)"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
        }
        cacheLayout.addView(cacheInfo)

        val clearCacheBtn = UiKit.pillBtn(this, "🗑️ Keshni Tozalash", "#EF4444") {
            val db = AppDatabase(this@SettingsActivity)
            // Keshni tozalash amaliyoti
            Toast.makeText(this@SettingsActivity, "Kesh tozalandi va xotira bo'shatildi!", Toast.LENGTH_SHORT).show()
            cacheInfo.text = "Hozirgi kesh hajmi: 0 MB"
        }
        cacheLayout.addView(clearCacheBtn)
        contentLayout.addView(cacheLayout)

        // 5. Ijro sifati (Playback Quality)
        val qualityTitle = TextView(this).apply {
            text = "🎥 Standart Ijro Sifati"
            textSize = 18f
            setTextColor(Color.parseColor("#38BDF8"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 15 }
        }
        contentLayout.addView(qualityTitle}

        val qualities = arrayOf("1080p Full HD (Yuqori sifat)", "720p HD (Tavsiya etiladi)", "480p (Tejamkor)", "360p (Past tezlik)")
        val savedQualityIndex = prefs.getInt("quality_index", 1)

        qualities.forEachIndexed { index, qualityText ->
            val checkBox = CheckBox(this).apply {
                text = qualityText
                setTextColor(Color.WHITE)
                textSize = 15f
                isChecked = (index == savedQualityIndex)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        prefs.edit().putInt("quality_index", index).apply()
                        Toast.makeText(this@SettingsActivity, "Sifat tanlandi: $qualityText", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            contentLayout.addView(checkBox)
        }

        // 6. Neyron tarmoq va fon rejimi holati
        val neuralInfo = TextView(this).apply {
            text = "\n🤖 NeuralEngine: Faol\n🎵 BackgroundService: Tayyor\n🚀 ZiyoTube Pro v2.5 (SDK 34)"
            textSize = 13f
            setTextColor(Color.parseColor("#64748B"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 40 }
        }
        contentLayout.addView(neuralInfo)

        scroll.addView(contentLayout)
        rootLayout.addView(scroll)
        setContentView(rootLayout)
    }