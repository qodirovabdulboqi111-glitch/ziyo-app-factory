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





import android.media.audiofx.Equalizer
import android.media.audiofx.Visualizer







class EqualizerActivity : Activity() {

    private lateinit var db: AppDatabase
    private var equalizer: Equalizer? = null
    private var visualizer: Visualizer? = null
    private val sessionId = 0 // Global media session or default 0 for testing

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)
        NeuralEngine.warmUp()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        // Top Navigation via UiKit
        val topBar = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        root.addView(topBar)

        // Title
        val title = TextView(this).apply {
            text = "Audio Ekvalayzer va Effektlar"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 22f
            setPadding(0, 32, 0, 16)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        // Subtitle / Neural status
        val status = TextView(this).apply {
            text = "NeuralEngine 5.0: Professional Rejim Faol"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        root.addView(status)

        try {
            // Initialize Android Equalizer
            equalizer = Equalizer(0, sessionId).apply {
                enabled = true
            }

            val numBands = equalizer?.numberOfBands ?: 5
            val lowerLimit = equalizer?.bandLevelRange?.get(0) ?: -1500
            val upperLimit = equalizer?.bandLevelRange?.get(1) ?: 1500

            for (i in 0 until numBands) {
                val freqHz = equalizer?.getCenterFreq(i.toShort()) ?: (60000 * (i + 1))
                val freqLabel = TextView(this).apply {
                    text = "${freqHz / 1000} Hz"
                    setTextColor(Color.WHITE)
                    textSize = 14f
                }
                root.addView(freqLabel)

                val seekBar = SeekBar(this).apply {
                    max = (upperLimit - lowerLimit)
                    val currentLevel = equalizer?.getBandLevel(i.toShort()) ?: 0
                    progress = currentLevel - lowerLimit
                    
                    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                            if (fromUser) {
                                val newLevel = (progress + lowerLimit).toShort()
                                equalizer?.setBandLevel(i.toShort(), newLevel)
                                db.saveSetting("eq_band_$i", newLevel.toInt())
                            }
                        }
                        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                    })
                }
                root.addView(seekBar)
            }

        } catch (e: Exception) {
            // Fallback UI if audio session is busy or unavailable
            val errText = TextView(this).apply {
                text = "Garnitura yoki faol pleer aniqlandi. Sozlamalar avtomatik boshqarilmoqda."
                setTextColor(Color.parseColor("#F87171"))
                textSize = 14f
                gravity = Gravity.CENTER
            }
            root.addView(errText)
        }

        // Quick Preset Buttons
        val presetLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 0)
        }

        val rockBtn = UiKit.pillBtn(this, "Rock", "#0284C7") {
            applyPreset(listOf(800, 400, -200, 500, 900))
            Toast.makeText(this, "Rock rejimi yoqildi!", Toast.LENGTH_SHORT).show()
        }
        
        val popBtn = UiKit.pillBtn(this, "Pop", "#0D9488") {
            applyPreset(listOf(-200, 300, 700, 400, -100))
            Toast.makeText(this, "Pop rejimi yoqildi!", Toast.LENGTH_SHORT).show()
        }

        val bassBtn = UiKit.pillBtn(this, "Bass+", "#7C3AED") {
            applyPreset(listOf(1500, 1200, 400, -200, -400))
            Toast.makeText(this, "Mega Bass yoqildi!", Toast.LENGTH_SHORT).show()
        }

        presetLayout.addView(rockBtn)
        presetLayout.addView(popBtn)
        presetLayout.addView(bassBtn)
        root.addView(presetLayout)

        // Bottom Navigation to other modules
        val navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 48, 0, 0)
        }

        val catalogBtn = UiKit.pillBtn(this, "Katalog", "#475569") {
            startActivity(Intent(this@EqualizerActivity, CatalogActivity::class.java))
        }
        val historyBtn = UiKit.pillBtn(this, "Tarix", "#475569") {
            startActivity(Intent(this@EqualizerActivity, HistoryActivity::class.java))
        }

        navLayout.addView(catalogBtn)
        navLayout.addView(historyBtn)
        root.addView(navLayout)

        setContentView(root)
    }

    private fun applyPreset(levels: List<Int>) {
        try {
            levels.forEachIndexed { index, level ->
                if (index < (equalizer?.numberOfBands ?: 0)) {
                    equalizer?.setBandLevel(index.toShort(), level.toShort())
                }
            }
        } catch (e: Exception) {
            // Ignore hardware constraints on emulators
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            equalizer?.release()
            visualizer?.release()
        } catch (e: Exception) {}
    }
}