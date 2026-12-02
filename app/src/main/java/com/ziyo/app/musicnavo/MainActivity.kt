package com.ziyo.app.musicnavo

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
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
    private lateinit var contentContainer: LinearLayout
    private lateinit var dbHelper: DatabaseHelper
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dbHelper = DatabaseHelper(this)

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1FID"))
            setPadding(30, 40, 30, 40)
            gravity = Gravity.CENTER_VERTICAL
        }

        val titleText = TextView(this).apply {
            text = "ZiyoMusic Pro"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        headerLayout.addView(titleText)
        rootLayout.addView(headerLayout)

        contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(contentContainer)

        val navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            setPadding(10, 10, 10, 10)
            gravity = Gravity.CENTER
        }

        val btnSearch = createNavButton("Qidiruv") { showSearchTab() }
        val btnPlayer = createNavButton("Pleyer") { showPlayerTab() }
        val btnDownloads = createNavButton("Yuklamalar") { showDownloadsTab() }

        navLayout.addView(btnSearch)
        navLayout.addView(btnPlayer)
        navLayout.addView(btnDownloads)

        rootLayout.addView(navLayout)
        setContentView(rootLayout)

        showSearchTab()
    }

    private fun createNavButton(text: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun showSearchTab() {
        contentContainer.removeAllViews()
        val searchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(20, 20, 20, 20)
        }

        val inputLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val editText = EditText(this).apply {
            hint = "Musiqa yoki klip qidirish..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btnGo = Button(this).apply {
            text = "Izlash"
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.WHITE)
        }

        inputLayout.addView(editText)
        inputLayout.addView(btnGo)
        searchLayout.addView(inputLayout)

        val webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
        }
        searchLayout.addView(webView)

        btnGo.setOnClickListener {
            val query = editText.text.toString()
            if (query.isNotEmpty()) {
                webView.loadUrl("https://m.youtube.com/results?search_query=$query")
            }
        }

        webView.loadUrl("https://m.youtube.com")
        contentContainer.addView(searchLayout)
    }

    private fun showPlayerTab() {
        contentContainer.removeAllViews()
        val playerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(30, 30, 30, 30)
        }

        val infoText = TextView(this).apply {
            text = "Onlayn MediaPlayer"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 20)
        }
        playerLayout.addView(infoText)

        val urlInput = EditText(this).apply {
            hint = "Audio havolasini kiriting (.mp3)"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        playerLayout.addView(urlInput)

        val btnPlay = Button(this).apply {
            text = "Ijro etish"
            setBackgroundColor(Color.parseColor("#1DB954"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(0, 20, 0, 20)
        }
        playerLayout.addView(btnPlay)

        val btnStop = Button(this).apply {
            text = "To'xtatish"
            setBackgroundColor(Color.parseColor("#E50914"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        playerLayout.addView(btnStop)

        val btnDownloadSample = Button(this).apply {
            text = "Namunali trekni yuklab olish"
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(0, 20, 0, 20)
        }
        playerLayout.addView(btnDownloadSample)

        btnPlay.setOnClickListener {
            val url = urlInput.text.toString()
            if (url.isNotEmpty()) {
                try {
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer().apply {
                        setDataSource(url)
                        prepareAsync()
                        setOnPreparedListener { start() }
                    }
                    Toast.makeText(this, "Ijro boshlandi", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnStop.setOnClickListener {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            Toast.makeText(this, "To'xtatildi", Toast.LENGTH_SHORT).show()
        }

        btnDownloadSample.setOnClickListener {
            val sampleUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
            startDownload("SoundHelix-Song-1.mp3", sampleUrl)
        }

        contentContainer.addView(playerLayout)
    }

    private fun showDownloadsTab() {
        contentContainer.removeAllViews()
        val downloadsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(20, 20, 20, 20)
        }

        val title = TextView(this).apply {
            text = "Mening yuklamalarim"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 10)
        }
        downloadsLayout.addView(title)

        val listView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }
        downloadsLayout.addView(listView)

        val downloadsList = dbHelper.getAllDownloads()
        val displayItems = downloadsList.map { "${it[DatabaseHelper.COLUMN_TITLE]} (${it[DatabaseHelper.COLUMN_SIZE]})" }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayItems)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val item = downloadsList[position]
            val path = item[DatabaseHelper.COLUMN_PATH]
            val id = item[DatabaseHelper.COLUMN_ID]

            val dialog = android.app.AlertDialog.Builder(this)
                .setTitle("Amalni tanlang")
                .setItems(arrayOf("Tinglash", "O'chirish")) { _, which ->
                    if (which == 0) {
                        if (path != null) {
                            try {
                                mediaPlayer?.release()
                                mediaPlayer = MediaPlayer.create(this, Uri.parse(path))
                                mediaPlayer?.start()
                                Toast.makeText(this, "Ijro boshlandi", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        if (id != null) {
                            dbHelper.deleteDownload(id)
                            showDownloadsTab()
                            Toast.makeText(this, "O'chirildi", Toast.LENGTH_SHORT).show()
                        }
                    }
                }.create()
            dialog.show()
        }

        contentContainer.addView(downloadsLayout)
    }

    private fun startDownload(fileName: String, fileUrl: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(fileUrl)).apply {
                setTitle(fileName)
                setDescription("ZiyoMusic Pro orqali yuklanmoqda...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, fileName)
            }
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)

            dbHelper.addDownload(fileName, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC).absolutePath + "/$fileName", "4.5 MB")
            Toast.makeText(this, "Yuklab olish boshlandi", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}