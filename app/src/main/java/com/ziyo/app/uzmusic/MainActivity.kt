package com.ziyo.app.uzmusic

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import java.io.File

class MainActivity : Activity() {

    // Layouts & Views
    private lateinit var rootLayout: LinearLayout
    private lateinit var navLayout: LinearLayout
    
    // Tabs
    private lateinit var tabSearch: Button
    private lateinit var tabPlayer: Button
    private lateinit var tabDownloads: Button

    // Containers
    private lateinit var containerSearch: LinearLayout
    private lateinit var containerPlayer: LinearLayout
    private lateinit var containerDownloads: LinearLayout

    // Search & Filter UI
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var lvArtists: ListView
    private lateinit var btnApplyFilter: Button
    private lateinit var btnClearFilter: Button
    private lateinit var lvSearchResults: ListView

    // Player UI
    private lateinit var switchMode: ToggleButton
    private lateinit var webView: WebView
    private lateinit var videoView: VideoView
    private lateinit var btnPlayPause: Button
    private lateinit var tvNowPlaying: TextView

    // Downloads UI
    private lateinit var lvDownloads: ListView

    // State
    private var mediaPlayer: MediaPlayer? = null
    private val selectedArtists = mutableSetOf<String>()
    private val searchList = mutableListOf<String>()
    private val downloadList = mutableListOf<FileModel>()
    private lateinit.let
    private lateinit var db: SQLiteDatabase

    // Mock data for artists
    private val allArtists = listOf(
        "Ziyoda", "Shahzoda", "Rayhon", "Sardor Mamasoliyev", 
        "Ulug'bek Rahmatullayev", "Nilufar Usmonova", "Botir Qodirov", 
        "Jaloliddin Ahmadaliyev", "Ozoda Nursaidova", "Mansur Tashmatov"
    )

    data class FileModel(val name: String, val sizeMb: String, val file: File)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize DB
        val dbFile = getDatabasePath("ziyomusic.db")
        db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        db.execSQL("CREATE TABLE IF NOT EXISTS downloads (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, path TEXT)")

        setupUI()
        setupListeners()
        switchTab(0)
        loadDownloads()
    }

    private fun setupUI() {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Content Area
        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(contentLayout)

        // 1. SEARCH CONTAINER
        containerSearch = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(16, 16, 16, 16)
            
            val searchBar = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                etSearch = EditText(this@MainActivity).apply {
                    hint = "Qo'shiq yoki klip qidirish..."
                    setHintTextColor(Color.GRAY)
                    setTextColor(Color.WHITE)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                btnSearch = Button(this@MainActivity).apply {
                    text = "Qidirish"
                    setBackgroundColor(Color.parseColor("#333333"))
                    setTextColor(Color.WHITE)
                }
                addView(etSearch)
                addView(btnSearch)
            }
            addView(searchBar)

            val filterLabel = TextView(this@MainActivity).apply {
                text = "Qo'shiqchilar tanlovi (Shuffle uchun):"
                setTextColor(Color.LTGRAY)
                setPadding(0, 10, 0, 5)
            }
            addView(filterLabel)

            lvArtists = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 250)
                setBackgroundColor(Color.parseColor("#1E1E1E"))
            }
            val artistAdapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_multiple_choice, allArtists)
            lvArtists.adapter = artistAdapter
            lvArtists.choiceMode = ListView.CHOICE_MODE_MULTIPLE
            lvArtists.setOnItemClickListener { _, _, position, _ ->
                val artist = allArtists[position]
                if (lvArtists.isItemChecked(position)) {
                    selectedArtists.add(artist)
                } else {
                    selectedArtists.remove(artist)
                }
            }
            addView(lvArtists)

            val filterButtons = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                btnApplyFilter = Button(this@MainActivity).apply {
                    text = "Tanlash"
                    setBackgroundColor(Color.parseColor("#03DAC5"))
                    setTextColor(Color.BLACK)
                }
                btnClearFilter = Button(this@MainActivity).apply {
                    text = "Bekor qilish"
                    setBackgroundColor(Color.parseColor("#CF6679"))
                    setTextColor(Color.WHITE)
                }
                addView(btnApplyFilter)
                addView(btnClearFilter)
            }
            addView(filterButtons)

            lvSearchResults = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            }
            addView(lvSearchResults)
        }
        contentLayout.addView(containerSearch)

        // 2. PLAYER CONTAINER
        containerPlayer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(16, 16, 16, 16)
            visibility = View.GONE

            switchMode = ToggleButton(this@MainActivity).apply {
                textOn = "Rejim: Klip bilan"
                textOff = "Rejim: Klipsiz (Audio)"
                isChecked = false
                setBackgroundColor(Color.parseColor("#333333"))
                setTextColor(Color.WHITE)
            }
            addView(switchMode)

            tvNowPlaying = TextView(this@MainActivity).apply {
                text = "Hozir ijroda: Hech narsa tanlanmagan"
                setTextColor(Color.WHITE)
                textSize = 16f
                setPadding(0, 20, 0, 20)
            }
            addView(tvNowPlaying)

            webView = WebView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                visibility = View.GONE
            }
            addView(webView)

            videoView = VideoView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
                visibility = View.GONE
            }
            addView(videoView)

            btnPlayPause = Button(this@MainActivity).apply {
                text = "To'xtatib turish / Davom etish"
                setBackgroundColor(Color.parseColor("#03DAC5"))
                setTextColor(Color.BLACK)
            }
            addView(btnPlayPause)
        }
        contentLayout.addView(containerPlayer)

        // 3. DOWNLOADS CONTAINER
        containerDownloads = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(16, 16, 16, 16)
            visibility = View.GONE

            val titleDownloads = TextView(this@MainActivity).apply {
                text = "Mening yuklamalarim"
                setTextColor(Color.WHITE)
                textSize = 18f
                setPadding(0, 0, 0, 10)
            }
            addView(titleDownloads)

            lvDownloads = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            }
            addView(lvDownloads)
        }
        contentLayout.addView(containerDownloads)

        // Bottom Navigation
        navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 120)
        }

        tabSearch = createNavButton("Qidiruv")
        tabPlayer = createNavButton("Pleyer")
        tabDownloads = createNavButton("Yuklamalar")

        navLayout.addView(tabSearch)
        navLayout.addView(tabPlayer)
        navLayout.addView(tabDownloads)
        rootLayout.addView(navLayout)

        setContentView(rootLayout)
    }

    private fun createNavButton(title: String): Button {
        return Button(this).apply {
            text = title
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        }
    }

    private fun setupListeners() {
        tabSearch.setOnClickListener { switchTab(0) }
        tabPlayer.setOnClickListener { switchTab(1) }
        tabDownloads.setOnClickListener { switchTab(2) }

        btnSearch.setOnClickListener {
            val query = etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                performSearch(query)
            }
        }

        btnApplyFilter.setOnClickListener {
            Toast.makeText(this, "Tanlanganlar qo'shildi: ${selectedArtists.size} ta san'atkor", Toast.LENGTH_SHORT).show()
            generateShufflePlaylist()
        }

        btnClearFilter.setOnClickListener {
            selectedArtists.clear()
            for (i in 0 until lvArtists.count) {
                lvArtists.setItemChecked(i, false)
            }
            Toast.makeText(this, "Tanlov bekor qilindi", Toast.LENGTH_SHORT).show()
            searchList.clear()
            updateSearchResults()
        }

        switchMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                webView.visibility = View.VISIBLE
                videoView.visibility = View.GONE
                Toast.makeText(this, "Klip rejimi yoqildi", Toast.LENGTH_SHORT).show()
            } else {
                webView.visibility = View.GONE
                videoView.visibility = View.VISIBLE
                Toast.makeText(this, "Klipsiz (Audio) rejimi yoqildi", Toast.LENGTH_SHORT).show()
            }
        }

        btnPlayPause.setOnClickListener {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            } else {
                mediaPlayer?.start()
            }
        }
    }

    private fun switchTab(index: Int) {
        containerSearch.visibility = if (index == 0) View.VISIBLE else View.GONE
        containerPlayer.visibility = if (index == 1) View.VISIBLE else View.GONE
        containerDownloads.visibility = if (index == 2) View.VISIBLE else View.GONE

        tabSearch.setTextColor(if (index == 0) Color.parseColor("#03DAC5") else Color.WHITE)
        tabPlayer.setTextColor(if (index == 1) Color.parseColor("#03DAC5") else Color.WHITE)
        tabDownloads.setTextColor(if (index == 2) Color.parseColor("#03DAC5") else Color.WHITE)
        
        if (index == 2) {
            loadDownloads()
        }
    }

    private fun performSearch(query: String) {
        searchList.clear()
        val baseList = if (selectedArtists.isNotEmpty()) {
            selectedArtists.flatMap { artist -> listOf("$artist - Track 1 ($query)", "$artist - Track 2 ($query)") }
        } else {
            listOf("Ziyoda - $query", "Shahzoda - $query", "Rayhon - $query", "Sardor - $query")
        }
        searchList.addAll(baseList)
        updateSearchResults()
    }

    private fun generateShufflePlaylist() {
        if (selectedArtists.isEmpty()) {
            Toast.makeText(this, "Avval qo'shiqchilarni tanlang!", Toast.LENGTH_SHORT).show()
            return
        }
        val generated = selectedArtists.flatMap { artist ->
            listOf("$artist - Hit Mix 1", "$artist - Remix 2", "$artist - Acoustic")
        }.shuffled()
        searchList.clear()
        searchList.addAll(generated)
        updateSearchResults()
        Toast.makeText(this, "Tanlanganlar bo'yicha aralash (Shuffle) pleylist tuzildi!", Toast.LENGTH_SHORT).show()
    }

    private fun updateSearchResults() {
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_2, android.R.id.text1, searchList) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val text1 = view.findViewById<TextView>(android.R.id.text1)
                val item = searchList[position]
                text1.text = item
                text1.setTextColor(Color.WHITE)

                view.setOnClickListener {
                    playOnlineTrack(item)
                }
                return view
            }
        }
        lvSearchResults.adapter = adapter
    }

    private fun playOnlineTrack(title: String) {
        tvNowPlaying.text = "Hozir ijroda: $title"
        switchTab(1) // Switch to Player
        
        // WebView orqali qidiruv/ijro
        webView.loadUrl("https://www.google.com/search?q=${Uri.encode(title + " audio clip")}")
        
        // MediaPlayer mock audio stream
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
                prepareAsync()
                setOnPreparedListener { start() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadDownloads() {
        downloadList.clear()
        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (musicDir.exists() && musicDir.isDirectory) {
            musicDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    val sizeMb = String.format("%.2f MB", file.length().toDouble() / (1024 * 1024))
                    downloadList.add(FileModel(file.name, sizeMb, file))
                }
            }
        }
        
        val adapter = object : ArrayAdapter<FileModel>(this, android.R.layout.simple_list_item_2, android.R.id.text1, downloadList) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val text1 = view.findViewById<TextView>(android.R.id.text1)
                val text2 = view.findViewById<TextView>(android.R.id.text2)
                val item = downloadList[position]
                text1.text = item.name
                text1.setTextColor(Color.WHITE)
                text2.text = "Hajmi: ${item.sizeMb}"
                text2.setTextColor(Color.GRAY)

                view.setOnClickListener {
                    playOfflineFile(item.file)
                }
                return view
            }
        }
        lvDownloads.adapter = adapter
    }

    private fun playOfflineFile(file: File) {
        tvNowPlaying.text = "Offline ijroda: ${file.name}"
        switchTab(1)
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(this, Uri.fromFile(file))
            mediaPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        db.close()
    }
}