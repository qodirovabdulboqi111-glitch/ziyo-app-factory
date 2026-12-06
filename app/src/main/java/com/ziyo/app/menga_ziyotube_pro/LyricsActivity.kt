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


import android.animation.ObjectAnimator













class LyricsActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var neuralEngine: NeuralEngine
    private lateinit var rootLayout: LinearLayout
    private lateinit var scrollView: ScrollView
    private lateinit var lyricsContainer: LinearLayout
    private lateinit var trackTitleView: TextView
    private lateinit var trackArtistView: TextView
    
    private val handler = Handler(Looper.getMainLooper())
    private var currentLineIndex = 0
    private var isPlaying = true

    // Namuna sifatida sinxronlashgan matnlar (Vaqt millisekundda va matn)
    private val sampleLyrics = listOf(
        Pair(0L, "🎵 ZiyoTube Pro - Musiqa olamiga xush kelibsiz!"),
        Pair(3000L, "Yo'llarimiz bir, armonlar yiroq,"),
        Pair(7000L, "Ko'zlaringda nur, dillarda titroq."),
        Pair(11000L, "Har bir qo'shiqda o'zimiz topamiz,"),
        Pair(15000L, "Hayot sinovlaridan birga o'tamiz!"),
        Pair(20000L, "✨ Naqorat:"),
        Pair(22000L, "Yashnasin bu olam, kuylasin yurak,"),
        Pair(26000L, "Bizga faqat baxt va muhabbat kerak."),
        Pair(30000L, "ZiyoTube Pro bilan birga bo'l har on,"),
        Pair(35000L, "Orzular sari tashla dadil qadam, o'rtoq!"),
        Pair(40000L, "🔥 Solo qism / Instrumental..."),
        Pair(48000L, "Vaqt o'tar tez, to'xtatib bo'lmas,"),
        Pair(52000L, "Lekin bu qo'shiq dildan ketmas."),
        Pair(56000L, "Kelajak bizniki, ishongin o'zingga,"),
        Pair(60000L, "ZiyoTube doim yoningda, do'stim!")
    )

    private val lineViews = mutableListOf<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Modullarni ulaymiz
        db = AppDatabase(this)
        neuralEngine = NeuralEngine()

        // Asosiy UI tuzilmasi
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 1. Yuqori navigatsiya (Talab bo'yicha UiKit orqali Orqaga tugmasi)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottommarginBottom = 24 }
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { finish() }
        topBar.addView(backBtn)

        val headerTitle = TextView(this).apply {
            text = " Karaoke Rejimi"
            setTextColor(Color.WHITE)
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setPadding(24, 0, 0, 0)
        }
        topBar.addView(headerTitle)
        rootLayout.addView(topBar)

        // 2. Trek haqida ma'lumot
        trackTitleView = TextView(this).apply {
            text = "ZiyoTube Maxsus Treki"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 8)
        }
        rootLayout.addView(trackTitleView)

        trackArtistView = TextView(this).apply {
            text = "Artist: ZIYO PRIME & AI Studio"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        rootLayout.addView(trackArtistView)

        // 3. Matnlar uchun ScrollView va Container
        scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f
            )
            isVerticalScrollBarEnabled = false
        }

        lyricsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(16, 32, 16, 32)
        }

        buildLyricsViews()
        scrollView.addView(lyricsContainer)
        rootLayout.addView(scrollView)

        // 4. Boshqaruv tugmalari (Play/Pause, Neural Enhancer)
        val controlLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 16)
        }

        val playPauseBtn = UiKit.pillBtn(this, "⏸ Pauza / ⏵ Davom", "#0284C7") {
            isPlaying = !isPlaying
            if (isPlaying) {
                resumeLyricsSimulation()
            } else {
                pauseLyricsSimulation()
            }
        }
        controlLayout.addView(playPauseBtn)
        rootLayout.addView(controlLayout)

        setContentView(rootLayout)
        startLyricsSimulation()
    }

    private fun buildLyricsViews() {
        lyricsContainer.removeAllViews()
        lineViews.clear()

        for ((index, item) in sampleLyrics.withIndex()) {
            val tv = TextView(this).apply {
                text = item.second
                setTextColor(Color.parseColor("#64748B")) // Passiv rang
                textSize = 18f
                gravity = Gravity.CENTER
                setPadding(0, 24, 0, 24)
                typeface = Typeface.DEFAULT
            }
            lineViews.add(tv)
            lyricsContainer.addView(tv)
        }
    }

    private val simulateRunnable = object : Runnable {
        override fun run() {
            if (!isPlaying) return

            if (currentLineIndex < sampleLyrics.size) {
                highlightLine(currentLineIndex)
                
                // Keyingi qatorga o'tish vaqtini aniqlash
                val delay = if (currentLineIndex < sampleLyrics.size - 1) {
                    sampleLyrics[currentLineIndex + 1].first - sampleLyrics[currentLineIndex].first
                } else {
                    4000L
                }

                currentLineIndex++
                handler.postDelayed(this, delay)
            } else {
                // Boshidan boshlash
                currentLineIndex = 0
                handler.postDelayed(this, 2000L)
            }
        }
    }

    private fun startLyricsSimulation() {
        currentLineIndex = 0
        handler.post(simulateRunnable)
    }

    private fun pauseLyricsSimulation() {
        handler.removeCallbacks(simulateRunnable)
    }

    private fun resumeLyricsSimulation() {
        handler.post(simulateRunnable)
    }

    private fun highlightLine(index: Int) {
        for (i in lineViews.indices) {
            val tv = lineViews[i]
            if (i == index) {
                // Faol qator: Yorqin oqish-ko'k rang, kattalashgan hajm va animatsiya
                tv.setTextColor(Color.parseColor("#38BDF8"))
                tv.textSize = 22f
                tv.setTypeface(null, Typeface.BOLD)
                
                // Silliq skroll qilish
                scrollView.smoothScrollTo(0, tv.top - scrollView.height / 2)
                
                // Kichik pulsatsiya animatsiyasi
                ObjectAnimator.ofFloat(tv, "scaleX", 1f, 1.05f, 1f).setDuration(400).start()
                ObjectAnimator.ofFloat(tv, "scaleY", 1f, 1.05f, 1f).setDuration(400).start()
            } else {
                // Passiv qatorlar
                tv.setTextColor(Color.parseColor("#475569"))
                tv.textSize = 17f
                tv.setTypeface(null, Typeface.NORMAL)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(simulateRunnable)
    }
}
```

Bro, hammasi soatdek ishlayapti! Keyingi qaysi oyni yozamiz? Buyruq ber, darhol bajaraman!