package com.ziyo.app.navotube

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    lateinit var dbHelper: DatabaseHelper
    lateinit var videoContainer: LinearLayout
    lateinit var watchContainer: LinearLayout
    lateinit var historyContainer: LinearLayout
    lateinit var uploadContainer: LinearLayout

    lateinit var videoListLayout: LinearLayout
    lateinit var historyListLayout: LinearLayout

    lateinit var webViewContainer: FrameLayout
    lateinit var currentVideoTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        dbHelper = DatabaseHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#121212"))
        }

        // Top Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#212121"))
            setPadding(20, 20, 20, 20)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val titleText = TextView(this).apply {
            text = "NavoTube"
            setTextColor(Color.RED)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        topBar.addView(titleText)
        rootLayout.addView(topBar)

        // Content Containers
        val contentLayout = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        videoContainer = createScreenContainer()
        watchContainer = createScreenContainer()
        historyContainer = createScreenContainer()
        uploadContainer = createScreenContainer()

        // 1. Home Screen
        val homeScroll = ScrollView(this)
        val homeLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
        }
        val homeTitle = TextView(this).apply {
            text = "Tavsiya etilgan videolar"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 20)
        }
        homeLayout.addView(homeTitle)
        videoListLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        homeLayout.addView(videoListLayout)
        homeScroll.addView(homeLayout)
        videoContainer.addView(homeScroll)

        // 2. Watch Screen
        val watchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
        }
        val backButton = Button(this).apply {
            text = "< Orqaga"
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.WHITE)
            setOnClickListener { showScreen(videoContainer) }
        }
        watchLayout.addView(backButton)

        webViewContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                600
            )
            setPadding(0, 20, 0, 20)
        }
        watchLayout.addView(webViewContainer)

        currentVideoTitle = TextView(this).apply {
            text = "Video Sarlavhasi"
            setTextColor(Color.WHITE)
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        watchLayout.addView(currentVideoTitle)
        watchContainer.addView(watchLayout)

        // 3. History Screen
        val historyScroll = ScrollView(this)
        val historyLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
        }
        val historyTitle = TextView(this).apply {
            text = "Tarix"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 20)
        }
        historyLayout.addView(historyTitle)
        historyListLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        historyLayout.addView(historyListLayout)
        historyScroll.addView(historyLayout)
        historyContainer.addView(historyScroll)

        // 4. Upload Screen
        val uploadLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            gravity = Gravity.CENTER
        }
        val uploadTitle = TextView(this).apply {
            text = "Video Yuklash"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 0, 0, 40)
        }
        val editTitle = EditText(this).apply {
            hint = "Video sarlavhasi"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#333333"))
            setPadding(30, 30, 30, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 30)
            }
        }
        val editUrl = EditText(this).apply {
            hint = "YouTube Video ID (masalan: dQw4w9WgXcQ)"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#333333"))
            setPadding(30, 30, 30, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 40)
            }
        }
        val submitBtn = Button(this).apply {
            text = "Yuklash"
            setBackgroundColor(Color.RED)
            setTextColor(Color.WHITE)
            setOnClickListener {
                val t = editTitle.text.toString()
                val u = editUrl.text.toString()
                if (t.isNotEmpty() && u.isNotEmpty()) {
                    dbHelper.addVideo(t, u)
                    editTitle.setText("")
                    editUrl.setText("")
                    loadVideos()
                    showScreen(videoContainer)
                    Toast.makeText(this@MainActivity, "Video yuklandi!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Maydonlarni to'ldiring", Toast.LENGTH_SHORT).show()
                }
            }
        }
        uploadLayout.addView(uploadTitle)
        uploadLayout.addView(editTitle)
        uploadLayout.addView(editUrl)
        uploadLayout.addView(submitBtn)
        uploadContainer.addView(uploadLayout)

        contentLayout.addView(videoContainer)
        contentLayout.addView(watchContainer)
        contentLayout.addView(historyContainer)
        contentLayout.addView(uploadContainer)
        rootLayout.addView(contentLayout)

        // Bottom Navigation
        val bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#212121"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val btnHome = createNavButton("Asosiy") { showScreen(videoContainer); loadVideos() }
        val btnHistory = createNavButton("Tarix") { showScreen(historyContainer); loadHistory() }
        val btnUpload = createNavButton("Yuklash") { showScreen(uploadContainer) }

        bottomNav.addView(btnHome)
        bottomNav.addView(btnHistory)
        bottomNav.addView(btnUpload)
        rootLayout.addView(bottomNav)

        setContentView(rootLayout)

        // Init database with sample data if empty
        if (dbHelper.getAllVideos().isEmpty()) {
            dbHelper.addVideo("Android Kotlin Tutorial", "jNQXAC9IVRw")
            dbHelper.addVideo("Jetpack Compose Basics", "W9uXbM_hE4Q")
            dbHelper.addVideo("Build YouTube Clone", "1tLkvAja3_s")
        }

        showScreen(videoContainer)
        loadVideos()
    }

    private fun createScreenContainer(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = title
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun showScreen(screen: View) {
        videoContainer.visibility = View.GONE
        watchContainer.visibility = View.GONE
        historyContainer.visibility = View.GONE
        uploadContainer.visibility = View.GONE
        screen.visibility = View.VISIBLE
    }

    private fun loadVideos() {
        videoListLayout.removeAllViews()
        val videos = dbHelper.getAllVideos()
        for (video in videos) {
            val card = createVideoCard(video.second, video.third) { 
                openVideo(video.second, video.third)
                dbHelper.addHistory(video.second, video.third)
            }
            videoListLayout.addView(card)
        }
    }

    private fun loadHistory() {
        historyListLayout.removeAllViews()
        val history = dbHelper.getHistory()
        for (item in history) {
            val card = createVideoCard(item.second, item.third) {
                openVideo(item.second, item.third)
            }
            historyListLayout.addView(card)
        }
    }

    private fun createVideoCard(title: String, url: String, onClick: () -> Unit): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(20, 20, 20, 20)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 20)
            }
            setOnClickListener { onClick() }

            val tvTitle = TextView(this@MainActivity).apply {
                text = title
                setTextColor(Color.WHITE)
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            val tvUrl = TextView(this@MainActivity).apply {
                text = "YouTube ID: $url"
                setTextColor(Color.GRAY)
                textSize = 12f
                setPadding(0, 10, 0, 0)
            }
            addView(tvTitle)
            addView(tvUrl)
        }
    }

    private fun openVideo(title: String, videoId: String) {
        showScreen(watchContainer)
        currentVideoTitle.text = title
        webViewContainer.removeAllViews()
        
        val webView = android.webkit.WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            settings.javaScriptEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            loadData(
                "<html><body style='margin:0;background:black;'><iframe width='100%' height='100%' src='https://www.youtube.com/embed/$videoId' frameborder='0' allowfullscreen></iframe></body></html>",
                "text/html",
                "utf-8"
            )
        }
        webViewContainer.addView(webView)
    }

    class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "navotube.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE videos (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, url TEXT)")
            db.execSQL("CREATE TABLE history (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, url TEXT)")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS videos")
            db.execSQL("DROP TABLE IF EXISTS history")
            onCreate(db)
        }

        fun addVideo(title: String, url: String) {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("title", title)
                put("url", url)
            }
            db.insert("videos", null, values)
        }

        fun getAllVideos(): List<Triple<Int, String, String>> {
            val list = mutableListOf<Triple<Int, String, String>>()
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT * FROM videos ORDER BY id DESC", null)
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(0)
                    val title = cursor.getString(1)
                    val url = cursor.getString(2)
                    list.add(Triple(id, title, url))
                } while (cursor.moveToNext())
            }
            cursor.close()
            return list
        }

        fun addHistory(title: String, url: String) {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("title", title)
                put("url", url)
            }
            db.insert("history", null, values)
        }

        fun getHistory(): List<Triple<Int, String, String>> {
            val list = mutableListOf<Triple<Int, String, String>>()
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT * FROM history ORDER BY id DESC", null)
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(0)
                    val title = cursor.getString(1)
                    val url = cursor.getString(2)
                    list.add(Triple(id, title, url))
                } while (cursor.moveToNext())
            }
            cursor.close()
            return list
        }
    }
}