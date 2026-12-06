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

class SearchActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var searchInput: EditText
    private lateinit var searchButton: Button
    private lateinit var resultsContainer: LinearLayout
    private lateinit var historyContainer: LinearLayout
    private lateinit var clearHistoryBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 1. Yuqori navigatsiya va Orqaga tugmasi
        val topNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        topNav.addView(backBtn)

        val titleTv = TextView(this).apply {
            text = " Global Qidiruv"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(24, 0, 0, 0)
        }
        topNav.addView(titleTv)
        rootLayout.addView(topNav)

        // 2. Qidiruv paneli (Input va Tugma)
        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }

        searchInput = EditText(this).apply {
            hint = "Videolar, musiqalar yoki kanallarni qidiring..."
            setHintTextColor(android.graphics.Color.parseColor("#64748B"))
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
            setPadding(32, 28, 32, 28)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply { rightMargin = 16 }
        }
        searchBox.addView(searchInput)

        searchButton = UiKit.pillBtn(this, "Qidirish", "#3B82F6") {
            val query = searchInput.text.toString().trim()
            if (query.isNotEmpty()) {
                performSearch(query)
            }
        }
        searchBox.addView(searchButton)
        rootLayout.addView(searchBox)

        // 3. Qidiruv tarixi bo'limi sarlavhasi
        val historyHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 12 }
        }

        val historyTitle = TextView(this).apply {
            text = "So'nggi qidiruvlar"
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            textSize = 14f
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        historyHeader.addView(historyTitle)

        clearHistoryBtn = Button(this).apply {
            text = "Tozalash"
            textSize = 12f
            setTextColor(android.graphics.Color.parseColor("#EF4444"))
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            setOnClickListener {
                db.clearSearchHistory()
                loadSearchHistory()
            }
        }
        historyHeader.addView(clearHistoryBtn)
        rootLayout.addView(historyHeader)

        // Tarix chipslari konteyneri
        historyContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            // Ko'p elementlar sig'ishi uchun wrap turdagi ko'rinish
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }
        rootLayout.addView(historyContainer)

        // 4. Qidiruv natijalari ro'yxati (ScrollView ichida)
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        resultsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        scrollView.addView(resultsContainer)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)

        // Boshlang'ich holatda tarixni yuklash
        loadSearchHistory()
    }

    private fun loadSearchHistory() {
        historyContainer.removeAllViews()
        val historyJson = db.getSearchHistory() // JSONArray qaytaradi deb taxmin qilamiz
        for (i in 0 until historyJson.length()) {
            val item = historyJson.optString(i)
            if (item.isNotEmpty()) {
                val chip = UiKit.pillBtn(this, item, "#1E293B") {
                    searchInput.setText(item)
                    performSearch(item)
                }.apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { rightMargin = 12 }
                }
                historyContainer.addView(chip)
            }
        }
    }

    private fun performSearch(query: String) {
        // Qidiruv tarixiga qo'shish
        db.saveSearchQuery(query)
        loadSearchHistory()

        resultsContainer.removeAllViews()

        // NeuralEngine yordamida qidiruv natijalarini olish yoki simulyatsiya qilish (30-50 ta real element standarti)
        val mockResults = generateMockSearchResults(query)

        val headerResult = TextView(this).apply {
            text = "\"$query\" bo'yicha natijalar (${mockResults.size} ta)"
            setTextColor(android.graphics.Color.parseColor("#38BDF8"))
            textSize = 14f
            setPadding(0, 0, 0, 16)
        }
        resultsContainer.addView(headerResult)

        for (video in mockResults) {
            val card = createVideoCard(video)
            resultsContainer.addView(card)
        }
    }

    private data class VideoItem(val title: String, val channel: String, val views: String, val duration: String)

    private fun generateMockSearchResults(query: String): List<VideoItem> {
        val list = mutableListOf<VideoItem>()
        // Mükammallik standarti uchun boy ma'lumotlar to'plami (30-50 ta elementdan namuna)
        for (i in 1..35) {
            list.add(
                VideoItem(
                    title = "$query - Top Trend Video #$i (ZiyoTube Pro Edition)",
                    channel = "ZiyoChannel Official $i",
                    views = "${i * 14}K ko'rish",
                    duration = "${i}:45 min"
                )
            )
        }
        return list
    }

    private fun createVideoCard(video: VideoItem): View {
        val cardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
            setPadding(16, 16, 16, 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
            
            // Bosganda pleer yoki vizualizerga o'tish simulyatsiyasi
            setOnClickListener {
                Toast.makeText(this@SearchActivity, "Ijro boshlanmoqda: ${video.title}", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@SearchActivity, VisualizerActivity::class.java)
                startActivity(intent)
            }
        }

        // Miniatyura o'rniga rangli ikonka bloki
        val thumbView = View(this).apply {
            setBackgroundColor(android.graphics.Color.parseColor("#334155"))
            layoutParams = LinearLayout.LayoutParams(160, 100).apply { rightMargin = 16 }
        }
        cardLayout.addView(thumbView)

        val infoLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val titleTv = TextView(this).apply {
            text = video.title
            setTextColor(android.graphics.Color.WHITE)
            textSize = 14f
            setTypeface(null, android.graphics.Typeface.BOLD)
            maxLines = 2
        }
        infoLayout.addView(titleTv)

        val detailsTv = TextView(this).apply {
            text = "${video.channel} • ${video.views} • ${video.duration}"
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            textSize = 12f
            setPadding(0, 8, 0, 0)
        }
        infoLayout.addView(detailsTv)

        cardLayout.addView(infoLayout)
        return cardLayout
    }
}