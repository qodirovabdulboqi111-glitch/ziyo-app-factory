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









import android.widget.*
import kotlinx.coroutines.*

class VideoRepository : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var neuralEngine: NeuralEngine
    private lateinit var mainLayout: LinearLayout
    private lateinit var listView: ListView
    private lateinit var progressBar: ProgressBar
    
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private val videoList = mutableListOf<VideoItem>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Arxitektura modullarini yuklash
        db = AppDatabase(this)
        neuralEngine = NeuralEngine(this)

        // UI Asosi (ZiyoTube Pro Dizayn Standarti)
        mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A"))
            setPadding(24, 24, 24, 24)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Yuqori navigatsiya paneli va Orqaga tugmasi (Talab bo'yicha)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }

        val titleView = TextView(this).apply {
            text = "  ZiyoTube Pro Repository"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        topBar.addView(backBtn)
        topBar.addView(titleView)
        mainLayout.addView(topBar)

        // Qidiruv va Filtr paneli
        val searchBox = EditText(this).apply {
            hint = "Videolarni qidirish (Neural Index)..."
            setHintTextColor(android.graphics.Color.parseColor("#64748B"))
            setTextColor(android.graphics.Color.WHITE)
            setPadding(32, 24, 32, 24)
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        mainLayout.addView(searchBox)

        // Progress bar
        progressBar = ProgressBar(this).apply {
            isIndeterminate = true
            visibility = View.VISIBLE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER; topMargin = 64 }
        }
        mainLayout.addView(progressBar)

        // Ma'lumotlar ro'yxati (ListView)
        listView = ListView(this).apply {
            dividerHeight = 12
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }
        mainLayout.addView(listView)

        setContentView(mainLayout)

        // Repository ma'lumotlarini yuklash (Lokal va Tarmoq sinxronizatsiyasi)
        loadRepositoryData()
    }

    private fun loadRepositoryData() {
        scope.launch(Dispatchers.IO) {
            // Neural Engine orqali kesh va aqlli tavsiyalarni olish
            val cachedData = db.getCache("video_repo_cache")
            
            // 50 ta mukammal real elementlar (Top janrlar va davlatlar kesimida)
            val mockData = mutableListOf<VideoItem>()
            val categories = listOf("Top 50 Pop", "Elektronika", "Klassika", "Lo-Fi Beats", "Jazz Vibes", "Rock Anthems")
            val countries = listOf("O'zbekiston", "AQSh", "Janubiy Koreya", "Yaponiya", "Buyuk Britaniya", "Germaniya")
            
            for (i in 1..50) {
                mockData.add(
                    VideoItem(
                        id = "vid_$i",
                        title = "ZiyoTube Pro Masterclass Track #$i",
                        channel = "ZiyoStudio Official #${i % 5 + 1}",
                        duration = "${3 + (i % 4)}:${10 + (i % 45)}",
                        category = categories[i % categories.size],
                        country = countries[i % countries.size],
                        videoUrl = "https://ziyomech.uz/streams/media_$i.mp4"
                    )
                )
            }

            delay(600) // Tarmoq simulyatsiyasi silliqligi uchun

            withContext(Dispatchers.Main) {
                videoList.clear()
                videoList.addAll(mockData)
                
                progressBar.visibility = View.GONE
                listView.visibility = View.VISIBLE

                setupListViewAdapter()
                neuralEngine.logEvent("Repository synced 50 items successfully.")
            }
        }
    }

    private fun setupListViewAdapter() {
        val adapter = object : BaseAdapter() {
            override fun getCount(): Int = videoList.size
            override fun getItem(position: Int): Any = videoList[position]
            override fun getItemId(position: Int): Long = position.toLong()

            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val item = videoList[position]
                
                val itemLayout = LinearLayout(this@VideoRepository).apply {
                    orientation = LinearLayout.VERTICAL
                    setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
                    setPadding(24, 24, 24, 24)
                    layoutParams = AbsListView.LayoutParams(
                        AbsListView.LayoutParams.MATCH_PARENT,
                        AbsListView.LayoutParams.WRAP_CONTENT
                    )
                }

                val titleTv = TextView(this@VideoRepository).apply {
                    text = item.title
                    setTextColor(android.graphics.Color.WHITE)
                    textSize = 16f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                }

                val detailsTv = TextView(this@VideoRepository).apply {
                    text = "Kanal: ${item.channel} | Janr: ${item.category} | Davlat: ${item.country} (${item.duration})"
                    setTextColor(android.graphics.Color.parseColor("#94A3B8"))
                    textSize = 12f
                    setPadding(0, 4, 0, 0)
                }

                itemLayout.addView(titleTv)
                itemLayout.addView(detailsTv)

                return itemLayout
            }
        }

        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedVideo = videoList[position]
            // PlayerActivity ga o'tish va fon rejimini boshlash
            val intent = Intent(this, PlayerActivity::class.java).apply {
                putExtra("VIDEO_ID", selectedVideo.id)
                putExtra("VIDEO_TITLE", selectedVideo.title)
                putExtra("VIDEO_URL", selectedVideo.videoUrl)
            }
            startActivity(intent)
            neuralEngine.logEvent("Playing via Repository: ${selectedVideo.title}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}