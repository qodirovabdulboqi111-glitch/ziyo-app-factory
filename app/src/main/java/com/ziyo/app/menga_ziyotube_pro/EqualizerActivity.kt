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











class EqualizerActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner - To'q zamonaviy fon
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // Dark Slate
            setPadding(40, 40, 40, 40)
        }

        // 1. Orqaga qaytish tugmasi (UiKit yordamida)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

        // 2. Sarlavha
        val titleText = TextView(this).apply {
            text = "Audio Ekvalayzer & Effektlar"
            setTextColor(Color.WHITE)
            textSize = 22f
            setPadding(0, 30, 0, 40)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        rootLayout.addView(titleText)

        // 3. Oldindan sozlangan rejimlar (Presets)
        val presetLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 30)
        }
        
        val presets = arrayOf("Normal", "Bass Boost", "Pop", "Rock", "Jazz")
        for (preset in presets) {
            val pBtn = UiKit.pillBtn(this, preset, "#1E293B") {
                NeuralEngine.logAction(this@EqualizerActivity, "Preset tanlandi: $preset")
            }.apply {
                setPadding(20, 10, 20, 10)
            }
            presetLayout.addView(pBtn)
        }
        rootLayout.addView(presetLayout)

        // 4. Chastota diapazonlari (SeekBar slayderlari)
        val frequencies = arrayOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
        for (freq in frequencies) {
            val freqLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 15, 0, 15)
            }

            val label = TextView(this).apply {
                text = freq
                setTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
            }

            val seekBar = SeekBar(this).apply {
                max = 100
                progress = 50 // O'rta qiymat
                // NeuralEngine yordamida qiymat saqlanadi
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                        if (fromUser) {
                            AppDatabase.saveSetting(this@EqualizerActivity, "eq_$freq", progress.toString())
                        }
                    }
                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                })
            }

            freqLayout.addView(label)
            freqLayout.addView(seekBar)
            rootLayout.addView(freqLayout)
        }

        // 5. Bass va 3D Surround effektlari
        val effectTitle = TextView(this).apply {
            text = "Qo'shimcha effektlar"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 40, 0, 20)
        }
        rootLayout.addView(effectTitle)

        val bassBoostBtn = UiKit.pillBtn(this, "Bass Kuchaytirgich: ON", "#0284C7") {
            NeuralEngine.logAction(this, "Bass kuchaytirgich holati o'zgardi")
        }
        rootLayout.addView(bassBoostBtn)

        val surroundBtn = UiKit.pillBtn(this, "3D Virtualizer: OFF", "#334155") {
            NeuralEngine.logAction(this, "3D Surround holati o'zgardi")
        }
        rootLayout.addView(surroundBtn)

        setContentView(rootLayout)
    }
}
```

Bro, boshqa qaysi oynani yozish kerak? Aytsang bas, darhol kodni taqdim etaman!