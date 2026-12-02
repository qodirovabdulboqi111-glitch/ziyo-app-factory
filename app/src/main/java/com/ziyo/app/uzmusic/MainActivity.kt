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
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import java.io.File

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var searchLayout: LinearLayout
    private lateinit var playerLayout: LinearLayout
    private lateinit var downloadsLayout: LinearLayout

    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var webViewSearch: WebView

    private lateinit var videoView: VideoView
    private lateinit var btnPlayPause: Button
    private lateinit var tvNowPlaying: TextView

    private lateinit var lvDownloads: ListView
    private lateinit var downloadsAdapter: ArrayAdapter<String>
    private val downloadFilesList = ArrayList<File>()
    private val downloadFileNames = ArrayList<String>()

    private var mediaPlayer: MediaPlayer? = null
    private var currentPlayingFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        setupSearchTab()
        setupPlayerTab()
        setupDownloadsTab()
        setupBottomNavigation()

        setContentView(rootLayout)
        showTab(0)
        refreshDownloadsList()

        registerReceiver(
            downloadReceiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        )
    }

    private fun setupSearchTab() {
        searchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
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

        etSearch = EditText(this).apply {
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(Color.parseColor("#888888"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        btnSearch = Button(this).apply {
            text = "Qidirish"
            setBackgroundColor(Color.parseColor("#BB86FC"))
            setTextColor(Color.BLACK)
            setOnClickListener {
                val query = etSearch.text.toString().trim()
                if (query.isNotEmpty()) {
                    val url = "https://m.youtube.com/results?search_query=" + Uri.encode(query)
                    webViewSearch.loadUrl(url)
                }
            }
        }

        topRow.addView(etSearch)
        topRow.addView(btnSearch)
        searchLayout.addView(topRow)

        webViewSearch = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
        }
        searchLayout.addView(webViewSearch)

        val btnDownloadCurrent = Button(this).apply {
            text = "Joriy sahifani/treklarni yuklab olish (Audio)"
            setBackgroundColor(Color.parseColor("#03DAC6"))
            setTextColor(Color.BLACK)
            setOnClickListener {
                val sampleUrl = webViewSearch.url ?: "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
                startDownload(sampleUrl, "ZiyoMusic_${System.currentTimeMillis()}.mp3")
            }
        }
        searchLayout.addView(btnDownloadCurrent)

        rootLayout.addView(searchLayout)
    }

    private fun setupPlayerTab() {
        playerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            gravity = Gravity.CENTER
            setPadding(16, 16, 16, 16)
            visibility = View.GONE
        }

        tvNowPlaying = TextView(this).apply {
            text = "Hozir hech narsa ijro etilmayapti"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        playerLayout.addView(tvNowPlaying)

        videoView = VideoView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                600
            )
        }
        playerLayout.addView(videoView)

        btnPlayPause = Button(this).apply {
            text = "Ijro etish / To'xtatish"
            setBackgroundColor(Color.parseColor("#BB86FC"))
            setTextColor(Color.BLACK)
            setOnClickListener {
                if (mediaPlayer != null) {
                    if (mediaPlayer!!.isPlaying) {
                        mediaPlayer!!.pause()
                        btnPlayPause.text = "Davom ettirish"
                    } else {
                        mediaPlayer!!.start()
                        btnPlayPause.text = "Pauza"
                    }
                } else if (videoView.isPlaying) {
                    videoView.pause()
                    btnPlayPause.text = "Davom ettirish"
                } else {
                    Toast.makeText(this@MainActivity, "Avval yuklamalardan trek tanlang", Toast.LENGTH_SHORT).show()
                }
            }
        }
        playerLayout.addView(btnPlayPause)

        rootLayout.addView(playerLayout)
    }

    private fun setupDownloadsTab() {
        downloadsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setPadding(16, 16, 16, 16)
            visibility = View.GONE
        }

        val title = TextView(this).apply {
            text = "Mening yuklamalarim"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 0, 0, 16)
        }
        downloadsLayout.addView(title)

        lvDownloads = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setOnItemClickListener { _, _, position, _ ->
                val file = downloadFilesList[position]
                playLocalFile(file)
            }
        }

        downloadsAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, downloadFileNames)
        lvDownloads.adapter = downloadsAdapter
        downloadsLayout.addView(lvDownloads)

        val btnRefresh = Button(this).apply {
            text = "Yangilash"
            setBackgroundColor(Color.parseColor("#03DAC6"))
            setTextColor(Color.BLACK)
            setOnClickListener {
                refreshDownloadsList()
            }
        }
        downloadsLayout.addView(btnRefresh)

        rootLayout.addView(downloadsLayout)
    }

    private fun setupBottomNavigation() {
        val navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val btnTabSearch = createNavButton("Qidiruv") { showTab(0) }
        val btnTabPlayer = createNavButton("Pleyer") { showTab(1) }
        val btnTabDownloads = createNavButton("Yuklamalar") { showTab(2) }

        navLayout.addView(btnTabSearch)
        navLayout.addView(btnTabPlayer)
        navLayout.addView(btnTabDownloads)

        rootLayout.addView(navLayout)
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = title
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
            setOnClickListener { onClick() }
        }
    }

    private fun showTab(index: Int) {
        searchLayout.visibility = if (index == 0) View.VISIBLE else View.GONE
        playerLayout.visibility = if (index == 1) View.VISIBLE else View.GONE
        downloadsLayout.visibility = if (index == 2) View.VISIBLE else View.GONE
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
            Toast.makeText(this, "Yuklab olish boshlandi: $fileName", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun refreshDownloadsList() {
        downloadFilesList.clear()
        downloadFileNames.clear()

        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (musicDir.exists() && musicDir.isDirectory) {
            musicDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    val sizeMb = file.length() / (1024 * 1024)
                    downloadFilesList.add(file)
                    downloadFileNames.add("${file.name} ($sizeMb MB)")
                }
            }
        }
        if (::downloadsAdapter.isInitialized) {
            downloadsAdapter.notifyDataSetChanged()
        }
    }

    private fun playLocalFile(file: File) {
        currentPlayingFile = file
        tvNowPlaying.text = "Ijro etilmoqda: ${file.name}"
        showTab(1)

        try {
            if (file.name.endsWith(".mp4") || file.name.endsWith(".3gp")) {
                mediaPlayer?.release()
                mediaPlayer = null
                videoView.setVideoPath(file.absolutePath)
                videoView.start()
            } else {
                videoView.stopPlayback()
                mediaPlayer?.release()
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(file.absolutePath)
                    prepare()
                    start()
                }
            }
            btnPlayPause.text = "Pauza"
        } catch (e: Exception) {
            Toast.makeText(this, "Ijro etib bo'lmadi: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshDownloadsList()
            Toast.makeText(context, "Yuklab olish yakunlandi!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(downloadReceiver)
        } catch (e: Exception) {}
        mediaPlayer?.release()
    }
}