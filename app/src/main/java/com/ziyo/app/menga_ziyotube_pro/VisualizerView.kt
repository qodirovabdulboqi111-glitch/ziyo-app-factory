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













import java.util.Random

class VisualizerView : Activity() {

    private lateinit var canvasView: AudioVisualizerCanvasView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A")) // To'q zamonaviy fon
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Yuqori panel va Orqaga tugmasi (Sening talabing bo'yicha UiKit orqali)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 32, 32, 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        topBar.addView(backButton)
        rootLayout.addView(topBar)

        // Sarlavha
        val titleParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(32, 16, 32, 24)
        }
        
        val titleView = android.widget.TextView(this).apply {
            text = "ZiyoTube Pro — Audio Vizualizator"
            textSize = 20f
            setTextColor(android.graphics.Color.WHITE
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = titleParams
        }
        rootLayout.addView(titleView)

        // Canvas 2D Custom Visualizer View
        canvasView = AudioVisualizerCanvasView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply {
                setMargins(32, 0, 32, 32)
            }
        }
        rootLayout.addView(canvasView)

        // Kontrol tugmalari (Play/Pause, Efektni o'zgartirish)
        val controlLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER
            setPadding(32, 16, 32, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val toggleBtn = UiKit.pillBtn(this, "▶ Animatsiyani Yoqish/O'chirish", "#2563EB") {
            canvasView.toggleAnimation()
            Toast.makeText(this, "Vizualizator holati o'zgardi", Toast.LENGTH_SHORT).show()
        }
        controlLayout.addView(toggleBtn)
        rootLayout.addView(controlLayout)

        setContentView(rootLayout)
    }

    override fun onResume() {
        super.onResume()
        canvasView.startVisualizer()
    }

    override fun onPause() {
        super.onPause()
        canvasView.stopVisualizer()
    }
}

// Canvas 2D yordamida chastota tebranishlarini chizuvchi maxsus View klassi
class AudioVisualizerCanvasView(context: Context) : View(context) {

    private val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
    }
    
    private val glowPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        setShadowLayer(25f, 0f, 0f, android.graphics.Color.parseColor("#38BDF8"))
    }

    private val random = Random()
    private val barCount = 28
    private val barHeights = FloatArray(barCount) { 0f }
    private val targetHeights = FloatArray(barCount) { 0f }
    
    private var isRunning = true
    private val updateRunnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                updateBars()
                invalidate()
                postDelayed(this, 50) // Silliq 20 FPS / 50ms kadr yangilanishi
            }
        }
    }

    init {
        setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
        startVisualizer()
    }

    fun startVisualizer() {
        if (!isRunning) {
            isRunning = true
            post(updateRunnable)
        }
    }

    fun stopVisualizer() {
        isRunning = false
        removeCallbacks(updateRunnable)
    }

    fun toggleAnimation() {
        isRunning = !isRunning
        if (isRunning) {
            startVisualizer()
        }
    }

    private fun updateBars() {
        for (i in 0 until barCount) {
            if (random.nextFloat() > 0.15f) {
                targetHeights[i] = random.nextFloat() * 0.85f + 0.15f
            }
            // Silliq o'tish (lerp)
            barHeights[i] += (targetHeights[i] - barHeights[i]) * 0.4f
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()
        
        // Orqa fon ramkasi va rounded corner
        val bgRect = RectF(16f, 16f, width - 16f, height - 16f)
        paint.color = android.graphics.Color.parseColor("#0F172A")
        canvas.drawRoundRect(bgRect, 24f, 24f, paint)

        val totalSpacing = 16f * (barCount + 1)
        val availableWidth = (width - 32f) - totalSpacing
        val barWidth = availableWidth / barCount

        for (i in 0 until barCount) {
            val left = 32f + 16f + i * (barWidth + 16f)
            val barH = barHeights[i] * (height - 120f)
            val top = height - 60f - barH
            val right = left + barWidth
            val bottom = height - 60f

            val barRect = RectF(left, top, right, bottom)

            // Neon ranglar gradienti o'rniga dinamik tanlov
            paint.color = when {
                i % 3 == 0 -> android.graphics.Color.parseColor("#38BDF8") // Osmon rangi
                i % 3 == 1 -> android.graphics.Color.parseColor("#818CF8") // Binafsha
                else -> android.graphics.Color.parseColor("#34D399") // Yashil
            }

            // Ustunni chizish (yumshoq burchakli)
            canvas.drawRoundRect(barRect, 12f, 12f, paint)
            
            // Zarracha va nur effekti (Top qismida yorug' nuqta)
            val dotRadius = barWidth / 2f
            canvas.drawCircle(left + dotRadius, top, dotRadius, glowPaint)
        }
    }
}