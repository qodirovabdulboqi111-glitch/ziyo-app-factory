package com.ziyo.app.uzmusic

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
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var contentLayout: LinearLayout
    private lateinit var navBar: LinearLayout

    // Tabs
    private lateinit var searchViewContainer: LinearLayout
    private lateinit var playerViewContainer: LinearLayout
    private lateinit var downloadsViewContainer: LinearLayout

    // Search & WebView
    private lateinit var searchInput: EditText
    private lateinit var searchButton: Button
    private lateinit var webView: WebView
    
    // Player
    private lateinit var videoView: VideoView
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var playerStatusText: TextView
    private lateinit var btnPlayStop: Button

    // Downloads
    private lateinit var downloadsListView: ListView
    private lateinit var downloadsAdapter: ArrayAdapter<String>
    private lateinit var downloadFilesList: ArrayList<File>

    private var currentPlayingFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ROOT LAYOUT
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundColor(Color.parseColor("#121212"))
        }

        // CONTENT LAYOUT
        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        // CREATE VIEWS
        createSearchView()
        createPlayerView()
        createDownloadsView()

        contentLayout.addView(searchViewContainer)
        contentLayout.addView(playerViewContainer)
        contentLayout.addView(downloadsViewContainer)

        showTab(0)

        // NAVIGATION BAR
        navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 140)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            gravity = Gravity.CENTER
        }

        val btnTabSearch = createNavButton("Qidiruv") { showTab(0) }
        val btnTabPlayer = createNavButton("Pleyer") { showTab(1) }
        val btnTabDownloads = createNavButton("Yuklamalar") {
            showTab(2)
            refreshDownloadsList()
        }

        navBar.addView(btnTabSearch)
        navBar.addView(btnTabPlayer)
        navBar.addView(btnTabDownloads)

        rootLayout.addView(contentLayout)
        rootLayout.addView(navBar)

        setContentView(rootLayout)
        loadDownloadsData()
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
        searchViewContainer.visibility = if (index == 0) View.VISIBLE else View.GONE
        playerViewContainer.visibility = if (index == 1) View.VISIBLE else View.GONE
        downloadsViewContainer.visibility = if (index == 2) View.VISIBLE else View.GONE
    }

    // 1. QIDIRUV VA WEBVIEW
    private fun createSearchView() {
        searchViewContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(20, 20, 20, 20)
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        searchInput = EditText(this).apply {
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        searchButton = Button(this).apply {
            text = "Qidir"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#333333"))
            setOnClickListener {
                val query = searchInput.text.toString().trim()
                if (query.isNotEmpty()) {
                    val url = "https://m.youtube.com/results?search_query=" + Uri.encode(query)
                    webView.loadUrl(url)
                } else {
                    Toast.makeText(this@MainActivity, "Matn kiriting", Toast.LENGTH_SHORT).show()
                }
            }
        }

        topRow.addView(searchInput)
        topRow.addView(searchButton)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
        }

        searchViewContainer.addView(topRow)
        searchViewContainer.addView(webView)
        webView.loadUrl("https://m.youtube.com")
    }

    // 2. PLEYER REJIMI
    private fun createPlayerView() {
        playerViewContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
            visibility = View.GONE
        }

        videoView = VideoView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 600)
        }

        playerStatusText = TextView(this).apply {
            text = "Hozir hech narsa ijro etilmayapti"
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
        }

        btnPlayStop = Button(this).apply {
            text = "To'xtatib turish / Davom etish"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#333333"))
            setOnClickListener {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.pause()
                    if (videoView.isPlaying) videoView.pause()
                    playerStatusText.text = "Pauza qilindi"
                } else {
                    mediaPlayer.start()
                    playerStatusText.text = "Ijro etilmoqda..."
                }
            }
        }

        playerViewContainer.addView(videoView)
        playerViewContainer.addView(playerStatusText)
        playerViewContainer.addView(btnPlayStop)

        mediaPlayer = MediaPlayer()
    }

    // 3. MENING YUKLAMALARIM
    private fun createDownloadsView() {
        downloadsViewContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(20, 20, 20, 20)
            visibility = View.GONE
        }

        val title = TextView(this).apply {
            text = "Mening yuklamalarim"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 0, 0, 20)
        }

        downloadsListView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }

        downloadsViewContainer.addView(title)
        downloadsViewContainer.addView(downloadsListView)

        downloadFilesList = ArrayList()
        downloadsAdapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, ArrayList()) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val tv = view.findViewById<TextView>(android.R.id.text1)
                tv.setTextColor(Color.WHITE)
                return view
            }
        }
        downloadsListView.adapter = downloadsAdapter

        downloadsListView.setOnItemClickListener { _, _, position, _ ->
            if (position < downloadFilesList.size) {
                val file = downloadFilesList[position]
                playOfflineFile(file)
            }
        }

        downloadsListView.setOnItemLongClickListener { _, _, position, _ ->
            if (position < downloadFilesList.size) {
                val file = downloadFilesList[position]
                if (file.exists()) {
                    file.delete()
                    Toast.makeText(this, "O'chirildi: ${file.name}", Toast.LENGTH_SHORT).show()
                    refreshDownloadsList()
                }
            }
            true
        }
    }

    private fun loadDownloadsData() {
        downloadFilesList.clear()
        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (musicDir.exists() && musicDir.isDirectory) {
            val files = musicDir.listFiles()
            if (files != null) {
                for (file in files) {
                    if (file.isFile) {
                        downloadFilesList.add(file)
                    }
                }
            }
        }
    }

    private fun refreshDownloadsList() {
        loadDownloadsData()
        val displayList = ArrayList<String>()
        for (file in downloadFilesList) {
            val sizeMb = file.length() / (1024 * 1024)
            displayList.add("${file.name} (${sizeMb} MB)")
        }
        downloadsAdapter.clear()
        downloadsAdapter.addAll(displayList)
        downloadsAdapter.notifyDataSetChanged()
    }

    private fun playOfflineFile(file: File) {
        currentPlayingFile = file
        showTab(1) // Pleyer tabiga o'tish
        try {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(file.absolutePath)
            mediaPlayer.prepare()
            mediaPlayer.start()
            playerStatusText.text = "Ijro etilmoqda: ${file.name}"
        } catch (e: Exception) {
            Toast.makeText(this, "Faylni ochishda xatolik", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }
    }
}