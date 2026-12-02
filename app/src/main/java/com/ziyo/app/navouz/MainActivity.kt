package com.ziyo.app.navouz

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
    private lateinit var contentLayout: FrameLayout
    private lateinit var navBar: LinearLayout

    private lateinit var searchViewContainer: LinearLayout
    private lateinit var playerViewContainer: LinearLayout
    private lateinit var downloadsViewContainer: LinearLayout

    private lateinit var webView: WebView
    private lateinit var searchInput: EditText
    private lateinit var searchBtn: Button

    private lateinit var videoView: VideoView
    private lateinit var audioPlayer: MediaPlayer
    private lateinit var playPauseBtn: Button
    private lateinit var playerTitle: TextView

    private lateinit var downloadsListView: ListView
    private lateinit var downloadsAdapter: ArrayAdapter<String>
    private val downloadFilesList = ArrayList<File>()
    private val downloadNamesList = ArrayList<String>()

    private var currentPlayingFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#121212"))
        }

        contentLayout = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        searchViewContainer = createSearchView()
        playerViewContainer = createPlayerView()
        downloadsViewContainer = createDownloadsView()

        contentLayout.addView(searchViewContainer)
        contentLayout.addView(playerViewContainer)
        contentLayout.addView(downloadsViewContainer)

        showTab(0)

        navBar = createNavigationBar()

        rootLayout.addView(contentLayout)
        rootLayout.addView(navBar)

        setContentView(rootLayout)
        loadLocalDownloads()
    }

    private fun createSearchView(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(16, 16, 16, 16)
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        searchInput = EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
        }

        searchBtn = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            text = "Qidirish"
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.WHITE)
        }

        topRow.addView(searchInput)
        topRow.addView(searchBtn)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
        }

        val downloadDirectBtn = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            text = "Namunaviy MP3 Yuklab Olish"
            setBackgroundColor(Color.parseColor("#1DB954"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                startDownload(
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                    "SoundHelix-Song-1.mp3"
                )
            }
        }

        searchBtn.setOnClickListener {
            val query = searchInput.text.toString().trim()
            if (query.isNotEmpty()) {
                webView.loadUrl("https://m.youtube.com/results?search_query=$query")
            }
        }

        webView.loadUrl("https://m.youtube.com")

        layout.addView(topRow)
        layout.addView(webView)
        layout.addView(downloadDirectBtn)

        return layout
    }

    private fun createPlayerView(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(16, 16, 16, 16)
            gravity = Gravity.CENTER
        }

        playerTitle = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            text = "Hozirda hech narsa ijro etilmayapti"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 16)
        }

        videoView = VideoView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                400
            )
        }

        playPauseBtn = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            text = "Ijro / To'xtat"
            setBackgroundColor(Color.parseColor("#1DB954"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                if (audioPlayer.isPlaying) {
                    audioPlayer.pause()
                } else {
                    audioPlayer.start()
                }
            }
        }

        audioPlayer = MediaPlayer()

        layout.addView(playerTitle)
        layout.addView(videoView)
        layout.addView(playPauseBtn)

        return layout
    }

    private fun createDownloadsView(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(16, 16, 16, 16)
        }

        val title = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            text = "Mening yuklamalarim"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 0, 0, 16)
        }

        downloadsListView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        downloadsAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, downloadNamesList)
        downloadsListView.adapter = downloadsAdapter

        downloadsListView.setOnItemClickListener { _, _, position, _ ->
            val file = downloadFilesList[position]
            playLocalFile(file)
        }

        downloadsListView.setOnItemLongClickListener { _, _, position, _ ->
            val file = downloadFilesList[position]
            if (file.exists()) {
                file.delete()
                Toast.نات(this, "O'chirildi: ${file.name}", Toast.LENGTH_SHORT).show()
                loadLocalDownloads()
            }
            true
        }

        layout.addView(title)
        layout.addView(downloadsListView)

        return layout
    }

    private fun createNavigationBar(): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                120
            )
            setBackgroundColor(Color.parseColor("#1f1f1f"))
        }

        val btnSearch = createNavButton("Qidiruv") { showTab(0) }
        val btnPlayer = createNavButton("Pleyer") { showTab(1) }
        val btnDownloads = createNavButton("Yuklamalar") { showTab(2) }

        nav.addView(btnSearch)
        nav.addView(btnPlayer)
        nav.addView(btnDownloads)

        return nav
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            text = title
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { onClick() }
        }
    }

    private fun showTab(index: Int) {
        searchViewContainer.visibility = if (index == 0) View.VISIBLE else View.GONE
        playerViewContainer.visibility = if (index == 1) View.VISIBLE else View.GONE
        downloadsViewContainer.visibility = if (index == 2) View.VISIBLE else View.GONE
    }

    private fun startDownload(url: String, fileName: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setDescription("ZiyoMusic Pro orqali yuklanmoqda...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, fileName)
            }
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            Toast.makeText(this, "Yuklab olish boshlandi...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadLocalDownloads() {
        downloadFilesList.clear()
        downloadNamesList.clear()

        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (musicDir.exists() && musicDir.isDirectory) {
            musicDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    val sizeMb = file.length() / (1024 * 1024)
                    downloadFilesList.add(file)
                    downloadNamesList.add("${file.name} ($sizeMb MB)")
                }
            }
        }
        if (::downloadsAdapter.isInitialized) {
            downloadsAdapter.notifyDataSetChanged()
        }
    }

    private fun playLocalFile(file: File) {
        currentPlayingFile = file
        playerTitle.text = "Ijro etilmoqda: ${file.name}"
        showTab(1)

        try {
            if (audioPlayer.isPlaying) {
                audioPlayer.stop()
            }
            audioPlayer.reset()
            audioPlayer.setDataSource(file.absolutePath)
            audioPlayer.prepare()
            audioPlayer.start()
        } catch (e: Exception) {
            Toast.makeText(this, "Faylni ochib bo'lmadi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::audioPlayer.isInitialized) {
            audioPlayer.release()
        }
    }
}
