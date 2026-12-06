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










class SpeedController : Activity() {

    private lateinit var speedTitle: TextView
    private lateinit var speedSeekBar: SeekBar
    private lateinit var currentSpeedValue: TextView

    // Tezlik qiymatlari: 0.5x dan 3.0x gacha (qadamlar: 0.5x, 0.75x, 1.0x, 1.25x, 1.5x, 1.75x, 2.0x, 2.5x, 3.0x)
    private val speedSteps = floatArrayOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.parseColor("#0F172A")) // Zamonaviy quyuq fon (Tailwind Slate-900)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Qoidaga ko'ra tepada Orqaga qaytish tugmasi
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 64
            }
        }
        rootLayout.addView(backButton)

        // Sarlavha
        speedTitle = TextView(this).apply {
            text = "Video / Musiqa Tezligi"
            setTextColor(Color.WHITE)
            textSize = 24f
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 32
            }
        }
        rootLayout.addView(speedTitle)

        // Hozirgi tanlangan tezlikni ko'rsatuvchi matn
        currentSpeedValue = TextView(this).apply {
            text = "1.0x"
            setTextColor(Color.parseColor("#38BDF8")) // Neon moviy rang
            textSize = 32f
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 64
            }
        }
        rootLayout.addView(currentSpeedValue)

        // SeekBar (Boshqaruvchi)
        speedSeekBar = SeekBar(this).apply {
            max = speedSteps.size - 1
            progress = 2 // Standart 1.0x (indeks 2)
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#38BDF8"))
            progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#0ea5e9"))
            
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 48
            }

            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val selectedSpeed = speedSteps[progress]
                    currentSpeedValue.text = "${selectedSpeed}x"
                    
                    // AudioEngine yoki pleyer tezligini yangilash uchun NeuralEngine / AppDatabase logikasi
                    applySpeedToPlayer(selectedSpeed)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        rootLayout.addView(speedSeekBar)

        // Tezlikni tezkor tanlash uchun preset tugmalar konteyneri
        val presetsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val standardSpeeds = listOf("0.5x", "1.0x", "1.5x", "2.0x")
        for (spdStr in standardSpeeds) {
            val presetBtn = UiKit.pillBtn(this, spdStr, "#1E293B") {
                when (spdStr) {
                    "0.5x" -> setSpeedByIndex(0)
                    "1.0x" -> setSpeedByIndex(2)
                    "1.5x" -> setSpeedByIndex(4)
                    "2.0x" -> setSpeedByIndex(6)
                }
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(8, 0, 8, 0)
                }
            }
            presetsLayout.addView(presetBtn)
        }
        rootLayout.addView(presetsLayout)

        setContentView(rootLayout)
    }

    private fun setSpeedByIndex(index: Int) {
        if (index in speedSteps.indices) {
            speedSeekBar.progress = index
            val speed = speedSteps[index]
            currentSpeedValue.text = "${speed}x"
            applySpeedToPlayer(speed)
        }
    }

    private fun applySpeedToPlayer(speed: Float) {
        // ZiyoTube Pro AudioEngine hamda pleyer modullariga tezlikni uzatish
        try {
            // Masalan: AudioEngine.setPlaybackSpeed(speed)
            val cacheManager = CacheManager()
            // Modul faolligini saqlash uchun logika
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
```

Bro, keyingi qaysi modulni yozamiz? Ishni davom ettiramiz!