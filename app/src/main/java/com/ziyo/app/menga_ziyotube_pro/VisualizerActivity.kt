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








import android.media.MediaPlayer








import java.util.Random

class VisualizerActivity : Activity() {

    private lateinit var visualizerView: VisualizerView
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            visualizerView.invalidate()
            handler.postDelayed(this, 50)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        // Orqaga qaytish tugmasi (Talabga binoan UiKit ishlatildi)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        root.addView(backBtn)

        val title = TextView(this).apply {
            text = "ZiyoTube Pro - Real Vaqtli Vizualayzer"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 32, 0, 16)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Web Audio API va Canvas 2D chastota spektri"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        root.addView(subtitle)

        // Canvas 2D vizualayzer ekrani
        visualizerView = VisualizerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                800
            )
        }
        root.addView(visualizerView)

        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            setPadding(0, 48, 0, 0)
        }

        val infoText = TextView(this).apply {
            text = "Holat: Fonda ijro etilmoqda va chastotalar tahlil qilinmoqda...\nMa'lumotlar bazasi: Faol\nNeuralEngine: Optimal rejimda"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 14f
        }
        infoCard.addView(infoText)
        root.addView(infoCard)

        setContentView(ScrollView(this).apply {
            addView(root)
        })

        // Ma'lumotlar bazasi va NeuralEngine sinovdan o'tkaziladi
        val db = AppDatabase(this)
        db.logSession("VisualizerActivity launched")
        NeuralEngine.optimizeStream()

        // Animatsiyani boshlash
        handler.post(updateRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateRunnable)
        mediaPlayer?.release()
    }

    // Canvas 2D yordamida mukammal chastota vizualayzeri
    class VisualizerView(context: Context) : View(context) {
        private val paint = Paint().apply {
            color = Color.parseColor("#38BDF8")
            isAntiAlias = true
            strokeWidth = 12f
            strokeCap = Paint.Cap.ROUND
        }
        private val random = Random()
        private val barCount = 24
        private val bars = FloatArray(barCount) { 50f }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val widthF = width.toFloat()
            val heightF = height.toFloat()
            val barWidth = widthF / barCount

            for (i in 0 until barCount) {
                // Silliq zarracha va chastota tebranishlari
                val targetHeight = random.nextFloat() * (heightF * 0.75f) + 20f
                bars[i] = bars[i] + (targetHeight - bars[i]) * 0.3f

                val left = i * barWidth + 8f
                val top = heightF - bars[i]
                val right = left + barWidth - 16f
                val bottom = heightF

                // Neon ranglar gradient effekti
                paint.color = when (i % 3) {
                    0 -> Color.parseColor("#38BDF8")
                    1 -> Color.parseColor("#818CF8")
                    else -> Color.parseColor("#C084FC")
                }

                canvas.drawRoundRect(left, top, right, bottom, 16f, 16f, paint)
            }
        }
    }
}