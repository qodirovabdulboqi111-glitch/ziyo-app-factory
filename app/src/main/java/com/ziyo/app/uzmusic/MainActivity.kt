package com.ziyo.app.uzmusic

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.Cursor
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

    private lateinit var rootLayout: LinearLayout
    private lateinit var topBarLayout: LinearLayout
    private lateinit var contentLayout: LinearLayout
    private lateinit var bottomNavLayout: LinearLayout

    // Views for Search / Online Tab
    private lateinit var searchLayout: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var searchBtn: Button
    private lateinit var searchWebView: WebView

    // Views for Player Tab
    private lateinit var playerLayout: LinearLayout
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var playerStatusText: TextView
    private lateinit var playPauseBtn: Button
    private lateinit var stopBtn: Button

    // Views for Downloads Tab
    private lateinit var downloadsLayout: LinearLayout
    private lateinit var downloadsListView: ListView
    private lateinit var downloadsAdapter: ArrayAdapter<String>
    private val downloadFileList = ArrayList<File>()

    private var currentPlayingFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Root Container
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Top App Title Bar
        topBarLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            setPadding(30, 30, 30, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val titleText = TextView(this).apply {
            text = "ZiyoMusic Pro"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        topBarLayout.addView(titleText)
        rootLayout.addView(topBarLayout)

        // Content Dynamic Area (Tabs)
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
        bottomNavLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            setPadding(10, 15, 10, 15)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val tabSearchBtn = createNavButton("Qidiruv")
        val tabPlayerBtn = createNavButton("Pleyer")
        val tabDownloadsBtn = createNavButton("Yuklamalar")

        bottomNavLayout.addView(tabSearchBtn)
        bottomNavLayout.addView(tabPlayerBtn)
        bottomNavLayout.addView(tabDownloadsBtn)
        rootLayout.addView(bottomNavLayout)

        // Initialize Tabs Content
        initSearchTab()
        initPlayerTab()
        initDownloadsTab()

        // Tab Click Listeners
        tabSearchBtn.setOnClickListener { switchTab(0) }
        tabPlayerBtn.setOnClickListener { switchTab(1) }
        tabDownloadsBtn.setOnClickListener { 
            switchTab(2)
            refreshDownloadsList()
        }

        // Default Tab
        switchTab(0)

        setContentView(rootLayout)
    }

    private fun createNavButton(title: String): Button {
        return Button(this).apply {
            text = title
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
    }

    private fun switchTab(index: Int) {
        searchLayout.visibility = if (index == 0) View.VISIBLE else View.GONE
        playerLayout.visibility = if (index == 1) View.VISIBLE else View.GONE
        downloadsLayout.visibility = if (index == 2) View.VISIBLE else View.GONE
    }

    private fun initSearchTab() {
        searchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val subLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        searchInput = EditText(this).apply {
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        searchBtn = Button(this).apply {
            text = "Qidirish"
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val query = searchInput.text.toString().trim()
                if (query.isNotEmpty()) {
                    searchWebView.loadUrl("https://m.youtube.com/results?search_query=" + Uri.encode(query))
                }
            }
        }

        subLayout.addView(searchInput)
        subLayout.addView(searchBtn)
        searchLayout.addView(subLayout)

        searchWebView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            ).apply {
                topMargin = 20
            }
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            loadUrl("https://m.youtube.com")
        }
        searchLayout.addView(searchWebView)

        contentLayout.addView(searchLayout)
    }

    private fun initPlayerTab() {
        playerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 40)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }

        playerStatusText = TextView(this).apply {
            text = "Hozirda hech narsa ijro etilmayapti"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }
        playerLayout.addView(playerStatusText)

        mediaPlayer = MediaPlayer()

        playPauseBtn = Button(this).apply {
            text = "Ijro etish"
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(400, 150)
            setOnClickListener {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.pause()
                    text = "Davom etish"
                } else {
                    mediaPlayer.start()
                    text = "Pauza"
                }
            }
        }
        playerLayout.addView(playPauseBtn)

        stopBtn = Button(this).apply {
            text = "To'xtatish"
            setBackgroundColor(Color.parseColor("#552222"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(400, 150).apply {
                topMargin = 30
            }
            setOnClickListener {
                try {
                    if (mediaPlayer.isPlaying) {
                        mediaPlayer.stop()
                    }
                    mediaPlayer.reset()
                    playerStatusText.text = "To'xtatildi"
                    playPauseBtn.text = "Ijro etish"
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        playerLayout.addView(stopBtn)

        contentLayout.addView(playerLayout)
    }

    private fun initDownloadsTab() {
        downloadsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }

        val headerDownloads = TextView(this).apply {
            text = "Saqlangan treklar (Music/Downloads)"
            setTextColor(Color.GRAY)
            textSize = 14f
            setPadding(0, 0, 0, 20)
        }
        downloadsLayout.addView(headerDownloads)

        downloadsListView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        downloadsAdapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, ArrayList()) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.WHITE)
                view.setBackgroundColor(Color.parseColor("#1A1A1A"))
                return view
            }
        }

        downloadsListView.adapter = downloadsAdapter

        downloadsListView.setOnItemClickListener { _, _, position, _ ->
            if (position < downloadFileList.size) {
                val file = downloadFileList[position]
                playOfflineFile(file)
            }
        }

        downloadsListView.setOnItemLongClickListener { _, _, position, _ ->
            if (position < downloadFileList.size) {
                val file = downloadFileList[position]
                if (file.exists()) {
                    file.delete()
                    Toast.INSTANCE(this, "O'chirildi: ${file.name}", Toast.LENGTH_SHORT).show()
                    refreshDownloadsList()
                }
            }
            true
        }

        downloadsLayout.addView(downloadsListView)
        contentLayout.addView(downloadsLayout)
    }

    private fun refreshDownloadsList() {
        downloadFileList.clear()
        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (musicDir.exists() && musicDir.isDirectory) {
            musicDir.listFiles()?.let {
                for (file in it) {
                    if (file.isFile) {
                        downloadFileList.add(file)
                    }
                }
            }
        }

        val displayList = ArrayList<String>()
        for (file in downloadFileList) {
            val sizeMb = file.length() / (1024 * 1024)
            displayList.add("${file.name}  ($sizeMb MB)")
        }

        downloadsAdapter.clear()
        downloadsAdapter.addAll(displayList)
        downloadsAdapter.notifyDataSetChanged()
    }

    private fun playOfflineFile(file: File) {
        try {
            currentPlayingFile = file
            mediaPlayer.reset()
            mediaPlayer.setDataSource(file.absolutePath)
            mediaPlayer.prepare()
            mediaPlayer.start()

            playerStatusText.text = "Ijro etilmoqda: ${file.name}"
            playPauseBtn.text = "Pauza"
            switchTab(1)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Faylni ochib bo'lmadi", Toast.LENGTH_SHORT).show()
        }
    }

    // Method to trigger download (Can be called from WebView integration if needed)
    fun startDownload(url: String, fileName: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setDescription("ZiyoMusic Pro orqali yuklanmoqda...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, fileName)
            }
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            Toast.makeText(this, "Yuklash boshlandi: $fileName", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Yuklab bo'lmadi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        if (searchLayout.visibility == View.VISIBLE && searchWebView.canGoBack()) {
            searchWebView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.stop()
            }
            mediaPlayer.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
