package com.ziyo.app.uzmuz

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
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

    private lateinit var db: SQLiteDatabase
    private lateinit var rootLayout: LinearLayout
    private lateinit var contentLayout: LinearLayout
    
    // Views for Tabs
    private lateinit var searchLayout: LinearLayout
    private lateinit var playerLayout: LinearLayout
    private lateinit var downloadsLayout: LinearLayout

    // Search & WebView
    private lateinit var searchInput: EditText
    private lateinit var webView: WebView
    
    // Player
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var playerStatusText: TextView
    private lateinit var playPauseBtn: Button
    
    // Downloads
    private lateinit var downloadsListView: ListView
    private lateinit var downloadsAdapter: ArrayAdapter<String>
    private val downloadList = ArrayList<String>()
    private val downloadPathList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize SQLite Database
        val dbFile = File(filesDir, "uzmuz.db")
        db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        db.execSQL("CREATE TABLE IF NOT EXISTS downloads (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, path TEXT, size TEXT);")

        // Root Container (#121212 Dark Theme)
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Content Area (Dynamic Views)
        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(contentLayout)

        // Bottom Navigation Bar
        val navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                140
            )
        }

        val btnSearch = createNavButton("Qidiruv") { showTab(0) }
        val btnPlayer = createNavButton("Pleyer") { showTab(1) }
        val btnDownloads = createNavButton("Yuklamalar") { showTab(2) }

        navBar.addView(btnSearch)
        navBar.addView(btnPlayer)
        navBar.addView(btnDownloads)
        rootLayout.addView(navBar)

        // Build Tabs
        initSearchTab()
        initPlayerTab()
        initDownloadsTab()

        setContentView(rootLayout)
        showTab(0)

        // Register Download Complete Receiver
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        registerReceiver(downloadReceiver, filter)
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = title
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun showTab(index: Int) {
        searchLayout.visibility = if (index == 0) View.VISIBLE else View.GONE
        playerLayout.visibility = if (index == 1) View.VISIBLE else View.GONE
        downloadsLayout.visibility = if (index == 2) View.VISIBLE else View.GONE
        if (index == 2) loadDownloadsFromDB()
    }

    private fun initSearchTab() {
        searchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(20, 20, 20, 20)
        }

        searchInput = EditText(this).apply {
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 120)
        }

        val searchBtn = Button(this).apply {
            text = "Qidirish"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#BB86FC"))
            setOnClickListener {
                val query = searchInput.text.toString()
                if (query.isNotEmpty()) {
                    webView.loadUrl("https://m.youtube.com/results?search_query=$query")
                }
            }
        }

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
        }

        val downloadDirectBtn = Button(this).apply {
            text = "Yuklab olish (Joriy havoladan)"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#03DAC6"))
            setOnClickListener {
                val url = webView.url
                if (url != null) {
                    startDownload(url, "ZiyoMusic_${System.currentTimeMillis()}.mp3")
                }
            }
        }

        searchLayout.addView(searchInput)
        searchLayout.addView(searchBtn)
        searchLayout.addView(webView)
        searchLayout.addView(downloadDirectBtn)
        contentLayout.addView(searchLayout)
    }

    private fun initPlayerTab() {
        playerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            visibility = View.GONE
            setPadding(30, 30, 30, 30)
        }

        playerStatusText = TextView(this).apply {
            text = "Pleyer bo'sh"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
        }

        playPauseBtn = Button(this).apply {
            text = "Ijro etish"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#BB86FC"))
            setOnClickListener {
                if (::mediaPlayer.isInitialized) {
                    if (mediaPlayer.isPlaying) {
                        mediaPlayer.pause()
                        text = "Davom ettirish"
                    } else {
                        mediaPlayer.start()
                        text "Pauza"
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Avval trek tanlang!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        playerLayout.addView(playerStatusText)
        playerLayout.addView(playPauseBtn)
        contentLayout.addView(playerLayout)
    }

    private fun initDownloadsTab() {
        downloadsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            visibility = View.GONE
            setPadding(20, 20, 20, 20)
        }

        val title = TextView(this).apply {
            text = "Mening yuklamalarim"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 0, 0, 20)
        }

        downloadsListView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        downloadsAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, downloadList)
        downloadsListView.adapter = downloadsAdapter

        downloadsListView.setOnItemClickListener { _, _, position, _ ->
            val path = downloadPathList[position]
            playLocalFile(path, downloadList[position])
        }

        downloadsLayout.addView(title)
        downloadsLayout.addView(downloadsListView)
        contentLayout.addView(downloadsLayout)
    }

    private fun startDownload(url: String, fileName: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setDescription("ZiyoMusic Pro orqali yuklanmoqda...")
                setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, fileName)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
            }
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(this, "Yuklab olish boshlandi: $fileName", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private val downloadReceiver = object : BroadcastReceiver() {
        onReceive(context: Context?, intent: Intent?) {
            Toast.makeText(context, "Yuklab olish yakunlandi!", Toast.LENGTH_SHORT).show()
            loadDownloadsFromDB()
        }
    }

    private fun loadDownloadsFromDB() {
        downloadList.clear()
        downloadPathList.clear()

        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (musicDir.exists() && musicDir.isDirectory) {
            musicDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    val sizeMb = String.format("%.2f MB", file.length().toDouble() / (1024 * 1024))
                    downloadList.add("${file.name} ($sizeMb)")
                    downloadPathList.add(file.absolutePath)
                    
                    // Save to SQLite if not exists
                    db.execSQL("INSERT OR IGNORE INTO downloads (name, path, size) VALUES ('${file.name}', '${file.absolutePath}', '$sizeMb');")
                }
            }
        }
        downloadsAdapter.notifyDataSetChanged()
    }

    private fun playLocalFile(path: String, title: String) {
        try {
            if (::mediaPlayer.isInitialized) {
                mediaPlayer.release()
            }
            mediaPlayer = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
            playerStatusText.text = "Ijro etilmoqda: $title"
            playPauseBtn.text = "Pauza"
            showTab(1) // Switch to Player Tab
        } catch (e: Exception) {
            Toast.makeText(this, "Faylni ochib bo'lmadi: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }
        unregisterReceiver(downloadReceiver)
        db.close()
    }
}