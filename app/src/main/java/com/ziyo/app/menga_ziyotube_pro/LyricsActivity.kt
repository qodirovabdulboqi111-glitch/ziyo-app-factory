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









import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class LyricsActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var neural: NeuralEngine
    private var isAutoScrollActive = true
    private var scrollHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private lateinit var scrollView: ScrollView
    private lateinit var lyricsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)
        neural = NeuralEngine(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Top Back Button
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            isAutoScrollActive = false
            finish() 
        }
        topBar.addView(backBtn)

        val titleText = TextView(this).apply {
            text = "  Qo'shiq Matni & Avto-Skroll"
            setTextColor(Color.WHITE)
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        topBar.addView(titleText)
        rootLayout.addView(topBar)

        // Song Info Card
        val songCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
        }

        val songTitle = TextView(this).apply {
            text = "ZiyoTube Pro — AI Masterpiece (Live)"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        songCard.addView(songTitle)

        val songArtist = TextView(this).apply {
            text = "Ijrochi: ZIYO PRIME Engine"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
            setPadding(0, 4, 0, 0)
        }
        songCard.addView(songArtist)
        rootLayout.addView(songCard)

        // Toggle Auto-Scroll Button
        val toggleScrollBtn = UiKit.pillBtn(this, "⏸ Avto-Skrollni To'xtatish", "#0284C7") {
            isAutoScrollActive = !isAutoScrollActive
            (it as Button).text = if (isAutoScrollActive) "⏸ Avto-Skrollni To'xtatish" else "▶️ Avto-Skrollni Yoqish"
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        rootLayout.addView(toggleScrollBtn)

        // Lyrics Scrollable Area
        scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f
            )
        }

        lyricsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 64)
        }

        loadAndRenderLyrics()
        scrollView.addView(lyricsContainer)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
        startAutoScrollLoop()
    }

    private fun loadAndRenderLyrics() {
        val sampleLyrics = listOf(
            "[00:05] ZiyoTube Pro ishga tushdi bro,",
            "[00:09] Dunyodagi eng zo'r pleyer shuaro.",
            "[00:14] Reklama yo'q, hamma narsa mukammal,",
            "[00:18] Kodlarimiz ishlaydi har doim tezkor, real!",
            "[00:23] Fon rejimi, audio va video treklar,",
            "[00:28] Sen uchun tayyorladi Ziyo Primebeklar.",
            "[00:33] Top 50 janrlar va davlatlar filtri,",
            "[00:38] Bu dasturiy ta'minot haqiqiy elning diltiri.",
            "[00:43] O'qi matnni, zavqlanib tingla musiqani,",
            "[00:48] Unutmagin hech qachon bu buyuk imkoniyatni.",
            "[00:53] Skroll o'zi yuradi, sen faqat kayf qil,",
            "[00:58] ZIYO PRIME bilan har bir oningni baxtga boy qil!",
            "[01:03] (Musiqiy naqorat va kuchli baslar)...",
            "[01:10] Tarmoqlar uzilsa ham ishlaydi bazamiz,",
            "[01:15] O'zbekiston bo'ylab porlaydi yulduzimiz.",
            "[01:20] Premium imkoniyatlar bir tiyin xarajatsiz,",
            "[01:25] Biz bilan birga bo'lgin doim, zinhor chekinmabsiz!"
        )

        for (line in sampleLyrics) {
            val tv = TextView(this).apply {
                text = line
                setTextColor(Color.parseColor("#CBD5E1"))
                textSize = 15f
                setPadding(0, 16, 0, 16)
                gravity = Gravity.CENTER
            }
            lyricsContainer.addView(tv)
        }
    }

    private fun startAutoScrollLoop() {
        scrollHandler.postDelayed(object : Runnable {
            override fun run() {
                if (isAutoScrollActive) {
                    scrollView.smoothScrollBy(0, 2)
                }
                scrollHandler.postDelayed(this, 50)
            }
        }, 1000)
    }

    override fun onDestroy() {
        super.onDestroy()
        scrollHandler.removeCallbacksAndMessages(null)
    }
}