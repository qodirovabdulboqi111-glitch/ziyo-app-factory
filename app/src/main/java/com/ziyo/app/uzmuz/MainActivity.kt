package com.ziyo.app.uzmuz

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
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
    private lateinit var searchLayout: LinearLayout
    private lateinit var playerLayout: LinearLayout
    private lateinit var downloadsLayout: LinearLayout
    
    private lateinit var searchInput: EditText
    private lateinit var searchButton: Button
    private lateinit var searchListView: ListView
    
    private lateinit var webView: WebView
    private lateinit var downloadsListView: ListView
    
    private lateinit var navSearchBtn: Button
    private lateinit var navPlayerBtn: Button
    private lateinit var navDownloadsBtn: Button

    private lateinit var db: SQLiteDatabase
    private val searchResults = mutableListOf<String>()
    private val downloadItems = mutableListOf<String>()
    private lateinit var searchAdapter: ArrayAdapter<String>
    private lateinit var downloadsAdapter: ArrayAdapter<String>
    
    private var downloadID: Long = 0L
    private var currentDownloadTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = openOrCreateDatabase("ziyomuz.db", Context.MODE_PRIVATE, null)
        db.execSQL("CREATE TABLE IF NOT EXISTS downloads (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, path TEXT, size TEXT);")

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val topBar = TextView(this).apply {
            text = "ZiyoMusic Pro"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
            setBackgroundColor(Color.parseColor("#1F1F1F"))
        }
        rootLayout.addView(topBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        val contentContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(contentContainer)

        searchLayout = createSearchLayout()
        playerLayout = createPlayerLayout()
        downloadsLayout = createDownloadsLayout()

        contentContainer.addView(searchLayout)
        contentContainer.addView(playerLayout)
        contentContainer.addView(downloadsLayout)

        showTab(0)

        val navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1FID"))
            setPadding(10, 10, 10, 10)
        }

        navSearchBtn = createNavButton("Qidiruv") { showTab(0) }
        navPlayerBtn = createNavButton("Pleyer") { showTab(1) }
        navDownloadsBtn = createNavButton("Yuklamalar") { 
            showTab(2)
            loadDownloadsFromDB()
        }

        navBar.addView(navSearchBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        navBar.addView(navPlayerBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        navBar.addView(navDownloadsBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        rootLayout.addView(navBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        setContentView(rootLayout)

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                if (downloadID == id) {
                    Toast.makeText(applicationContext, "Yuklab olindi: $currentDownloadTitle", Toast.LENGTH_SHORT).show()
                    saveDownloadToDB(currentDownloadTitle, "", "Noma'lum MB")
                }
            }
        }
        registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), Context.RECEIVER_EXPORTED)
    }

    private fun createSearchLayout(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
        }

        val topSearchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        searchInput = EditText(this).apply {
            hint = "Qo'shiq yoki ijrochi..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
        }

        searchButton = Button(this).apply {
            text = "Izlash"
            setBackgroundColor(Color.parseColor("#BB86FC"))
            setTextColor(Color.BLACK)
            setOnClickListener {
                performSearch(searchInput.text.toString())
            }
        }

        topSearchRow.addView(searchInput, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        topSearchRow.addView(searchButton, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        layout.addView(topSearchRow)

        searchListView = ListView(this).apply {
            dividerHeight = 1
        }

        searchAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, searchResults)
        searchListView.adapter = searchAdapter

        searchListView.setOnItemClickListener { _, _, position, _ ->
            val track = searchResults[position]
            currentDownloadTitle = track
            startDownload(track)
        }

        layout.addView(searchListView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))
        return layout
    }

    private fun createPlayerLayout(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
        }

        val infoText = TextView(this).apply {
            text = "Onlayn ijro va WebView qidiruv"
            setTextColor(Color.GRAY)
            textSize = 14f
        }
        layout.addView(infoText)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            loadUrl("https://m.youtube.com")
        }

        layout.addView(webView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        return layout
    }

    private fun createDownloadsLayout(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
        }

        val title = TextView(this).apply {
            text = "Saqlangan treklar"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 10)
        }
        layout.addView(title)

        downloadsListView = ListView(this).apply {
            dividerHeight = 1
        }

        downloadsAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, downloadItems)
        downloadsListView.adapter = downloadsAdapter

        downloadsListView.setOnItemClickListener { _, _, position, _ ->
            val item = downloadItems[position]
            Toast.makeText(this, "Ijro etilmoqda: $item", Toast.LENGTH_SHORT).show()
        }

        layout.addView(downloadsListView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))
        return layout
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = title
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.WHITE)
            setOnClickListener { onClick() }
        }
    }

    private fun showTab(index: Int) {
        searchLayout.visibility = if (index == 0) View.VISIBLE else View.GONE
        playerLayout.visibility = if (index == 1) View.VISIBLE else View.GONE
        downloadsLayout.visibility = if (index == 2) View.VISIBLE else View.GONE

        navSearchBtn.setTextColor(if (index == 0) Color.parseColor("#BB86FC") else Color.WHITE)
        navPlayerBtn.setTextColor(if (index == 1) Color.parseColor("#BB86FC") else Color.WHITE)
        navDownloadsBtn.setTextColor(if (index == 2) Color.parseColor("#BB86FC") else Color.WHITE)
    }

    private fun performSearch(query: String) {
        searchResults.clear()
        if (query.isNotEmpty()) {
            searchResults.add("$query - Trek 1 (Yuklab olish uchun bosing)")
            searchResults.add("$query - Klip Remiks 2")
            searchResults.add("$query - Jonli ijro 3")
        } else {
            searchResults.add("Top trek 1")
            searchResults.add("Top trek 2")
        }
        searchAdapter.notifyDataSetChanged()
    }

    private fun startDownload(title: String) {
        try {
            val request = DownloadManager.Request(Uri.parse("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")).apply {
                setTitle(title)
                setDescription("ZiyoMusic Pro orqali yuklanmoqda...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, "$title.mp3")
            }
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadID = dm.enqueue(request)
            Toast.makeText(this, "Yuklash boshlandi: $title", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.`SHORT`).show()
        }
    }

    private fun saveDownloadToDB(title: String, path: String, size: String) {
        db.execSQL("INSERT INTO downloads (title, path, size) VALUES ('$title', '$path', '$size');")
        loadDownloadsFromDB()
    }

    private fun loadDownloadsFromDB() {
        downloadItems.clear()
        val cursor = db.rawQuery("SELECT title, size FROM downloads", null)
        while (cursor.moveToNext()) {
            val t = cursor.getString(0)
            val s = cursor.getString(1)
            downloadItems.add("$t ($s)")
        }
        cursor.close()
        downloadsAdapter.notifyDataSetChanged()
    }

    override fun onDestroy() {
        super.onDestroy()
        db.close()
    }
}