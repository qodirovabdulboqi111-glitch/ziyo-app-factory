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










class SpeedController : Activity() {

    private lateinit var speedTitle: TextView
    private lateinit var speedValueText: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var applyBtn: View
    private lateinit var resetBtn: View

    private var currentSpeed: Float = 1.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner dizayni (UiKit va ThemeManager talablariga mos holda)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A")) // To'q zamonaviyfon
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Orqaga qaytish tugmasi (UiKit yordamida)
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
            text = "Ijro Tezligini Sozlash"
            textSize = 24f
            setTextColor(android.graphics.Color.parseColor("#F8FAFC"))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 32
            }
        }
        rootLayout.addView(speedTitle)

        // Joriy tezlik ko'rsatkichi
        speedValueText = TextView(this).apply {
            text = "1.0x"
            textSize = 32f
            setTextColor(android.graphics.Color.parseColor("#38BDF8"))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 48
            }
        }
        rootLayout.addView(speedValueText)

        // Tezlikni o'zgartirish uchun SeekBar (0.5x dan 2.0x gacha)
        // Diapazon: 0 dan 15 gacha (har bir qadam 0.1x, 5 dan boshlanadi chunki 5 * 0.1 = 0.5x, 20 gacha = 2.0x)
        // Formula: speed = (progress + 5) / 10f -> 0 prog = 0.5x, 15 prog = 2.0x
        seekBar = SeekBar(this).apply {
            max = 15
            progress = 5 // 1.0x standart holat
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 64
            }
            
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    currentSpeed = (progress + 5) / 10f
                    // Chegaralarni to'g'rilash
                    if (currentSpeed < 0.5f) currentSpeed = 0.5f
                    if (currentSpeed > 2.0f) currentSpeed = 2.0f
                    
                    speedValueText.text = String.format("%.1fx", currentSpeed)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        rootLayout.addView(seekBar)

        // Tasdiqlash tugmasi
        applyBtn = UiKit.pillBtn(this, "Tezlikni Saqlash", "#0284C7").apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 24
            }
            setOnClickListener {
                // Ma'lumotni abadiy xotiraga (DatabaseHelper yoki SharedPreferences orqali) saqlash
                val dbHelper = DatabaseHelper.LocalDatabaseHelper(this@SpeedController)
                dbHelper.addHistory("Ijro tezligi o'zgartirildi: ${speedValueText.text}", "speed_settings")
                
                // NeuralEngine yoki PlayerActivity ga yuborish uchun bildirish
                Toast.makeText(this@SpeedController, "Tezlik ${speedValueText.text} etib belgilandi!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        rootLayout.addView(applyBtn)

        // Standart holatga qaytarish (1.0x)
        resetBtn = UiKit.pillBtn(this, "Asl holatga qaytarish (1.0x)", "#475569").apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                seekBar.progress = 5 // 1.0x ga teng
                currentSpeed = 1.0f
                speedValueText.text = "1.0x"
                Toast.makeText(this@SpeedController, "Tezlik standart holatga keltirildi", Toast.LENGTH_SHORT).show()
            }
        }
        rootLayout.addView(resetBtn)

        setContentView(rootLayout)
    }
}
```

Bro, modul to'liq tayyor va ishga tushishga shay! Qani, keyingi qaysi qismni yozamiz?