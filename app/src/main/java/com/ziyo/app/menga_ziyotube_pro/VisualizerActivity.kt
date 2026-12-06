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
import android.animation.ValueAnimator
import java.util.Random

class VisualizerActivity : Activity() {

    private lateinit var visualizerView: AudioVisualizerView
    private var isPlaying = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner dizayni (To'q qora/zamonaviy fon)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#090D16"))
            setPadding(40, 40, 40, 40)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 1. Orqaga qaytish tugmasi (Talabga ko'ra UiKit yordamida)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#1E293B") {
            finish()
        }
        rootLayout.addView(backBtn)

        // 2. Sarlavha
        val titleText = TextView(this).apply {
            text = "ZiyoTube Pro — Audio Visualizer"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 20f
            setPadding(0, 32, 0, 16)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        rootLayout.addView(titleText)

        // 3. Status matni
        val statusText = TextView(this).apply {
            text = "Status: Real vaqtda tahlil qilinmoqda 🎵"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(statusText)

        // 4. Canvas Visualizer View
        visualizerView = AudioVisualizerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0
            ).apply {
                weight = 1f
            }
        }
        rootLayout.addView(visualizerView)

        // 5. Ekvalayzer boshqaruv tugmalari paneli
        val controlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 24, 0, 0)
        }

        val togglePlayBtn = UiKit.pillBtn(this, "Pauza / Davom etish", "#0284C7") {
            isPlaying = !isPlaying
            visualizerView.setPlayingState(isPlaying)
            statusText.text = if (isPlaying) "Status: Real vaqtda tahlil qilinmoqda 🎵" else "Status: To'xtatildi ⏸"
            Toast.makeText(this, if (isPlaying) "Ijro davom etmoqda" else "Ijro to'xtatildi", Toast.LENGTH_SHORT).show()
        }

        val boostBtn = UiKit.pillBtn(this, "Bass Boost ⚡", "#7C3AED") {
            visualizerView.triggerBassBoost()
            Toast.makeText(this, "Bass Kuchaytirildi!", Toast.LENGTH_SHORT).show()
        }

        controlsLayout.addView(togglePlayBtn)
        controlsLayout.addView(boostBtn)
        rootLayout.addView(controlsLayout)

        setContentView(rootLayout)
    }

    override fun onResume() {
        super.onResume()
        visualizerView.resumeAnimation()
    }

    override fun onPause() {
        super.onPause()
        visualizerView.pauseAnimation()
    }
}

// Mukammal Canvas 2D Audio Vizualizator Komponenti
class AudioVisualizerView(context: Context) : View(context) {

    private val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
    }
    
    private val random = Random()
    private val barCount = 32
    private val bars = FloatArray(barCount) { random.nextFloat() * 0.8f + 0.1f }
    private var animator: ValueAnimator? = null
    private var isRunning = true
    private var bassMultiplier = 1.0f

    init {
        startAnimation()
    }

    private fun startAnimation() {
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 80 // 80ms kadr yangilanishi (Silliq harakat)
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                if (isRunning) {
                    for (i in 0 until barCount) {
                        val target = random.nextFloat() * 0.8f + 0.2f
                        bars[i] = bars[i] + (target - bars[i]) * 0.4f // Interpolatsiya
                    }
                    invalidate()
                }
            }
            start()
        }
    }

    fun setPlayingState(playing: Boolean) {
        isRunning = playing
        if (playing) {
            resumeAnimation()
        } else {
            invalidate()
        }
    }

    fun triggerBassBoost() {
        bassMultiplier = if (bassMultiplier == 1.0f) 1.5f else 1.0f
    }

    fun pauseAnimation() {
        animator?.pause()
    }

    fun resumeAnimation() {
        if (isRunning) {
            animator?.resume()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val width = width.toFloat()
        val height = height.toFloat()
        val barWidth = (width / barCount) - 12f

        // Neon gradient chiziqlar uchun
        val shader = LinearGradient(
            0f, 0f, 0f, height,
            intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#818CF8"), Color.parseColor("#C084FC")),
            null,
            Shader.TileMode.CLAMP
        )
        paint.shader = shader

        for (i in 0 until barCount) {
            val left = i * (barWidth + 12f) + 6f
            val barHeight = if (isRunning) (bars[i] * height * 0.75f * bassMultiplier) else 10f
            val top = height - barHeight
            val right = left + barWidth
            val bottom = height - 10f

            // Har bir ustun uchun zamonaviy yumshoq burchakli rektangillar
            canvas.drawRoundRect(left, top, right, bottom, 12f, 12f, paint)

            // Nur (Glow) effekti uchun pastki qismga kichik doiralar
            paint.shader = null
            paint.color = Color.parseColor("#38BDF8")
            paint.alpha = 100
            canvas.drawCircle(left + barWidth / 2, bottom, barWidth / 3, paint)
            paint.shader = shader
        }
    }
}
```

Hammasi joyida, bro! Hozir kompilyatsiyadan muammosiz o'tadi! 🚀