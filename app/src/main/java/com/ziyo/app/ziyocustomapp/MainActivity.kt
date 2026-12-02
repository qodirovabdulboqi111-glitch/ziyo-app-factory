package com.ziyo.app.ziyocustomapp

import android.Manifest
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var contentContainer: FrameLayout
    private lateinit var navLayout: LinearLayout
    private lateinit var dbHelper: DatabaseHelper

    private lateinit var searchViewLayout: LinearLayout
    private lateinit var playerViewLayout: LinearLayout
    private lateinit var downloadsViewLayout: LinearLayout

    private var mediaPlayer: MediaPlayer? = null
    private var currentPlayingPath: String? = null

    private val STORAGE_PERMISSION_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)
        checkPermissions()

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#121212Name"))
            layoutParams = ViewGroup.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        contentContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(android.graphics.Color.parseColor("#1F1F1F"))
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER
        }

        val btnSearch = createNavButton("Qidiruv") { showFragment(1) }
        val btnPlayer = createNavButton("Pleyer") { showFragment(2) }
        val btnDownloads = createNavButton("Yuklamalar") { showFragment(3) }

        navLayout.addView(btnSearch)
        navLayout.addView(btnPlayer)
        navLayout.addView(btnDownloads)

        searchViewLayout = createSearchFragment()
        playerViewLayout = createPlayerFragment()
        downloadsViewLayout = createDownloadsFragment()

        contentContainer.addView(searchViewLayout)
        contentContainer.addView(playerViewLayout)
        contentContainer.addView(downloadsViewLayout)

        rootLayout.addView(contentContainer)
        rootLayout.addView(navLayout)

        setContentView(rootLayout)
        showFragment(1)
    }

    private fun checkPermissions() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE), STORAGE_PERMISSION_CODE)
            }
        }
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = title
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun showFragment(index: Int) {
        searchViewLayout.visibility = if (index == 1) View.VISIBLE else View.GONE
        playerViewLayout.visibility = if (index == 2) View.VISIBLE else View.GONE
        downloadsViewLayout.visibility = if (index == 3) View.VISIBLE else View.GONE
        if (index == 3) {
            refreshDownloadsList(downloadsViewLayout)
        }
    }

    private fun createSearchFragment(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            visibility = View.GONE
        }

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val input = EditText(this).apply {
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(android.graphics.Color.GRAY)
            setTextColor(android.graphics.Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btnGo = Button(this).apply {
            text = "Izlash"
            setBackgroundColor(android.graphics.Color.parseColor("#BB86FC"))
            setTextColor(android.graphics.Color.BLACK)
        }

        searchBox.addView(input)
        searchBox.addView(btnGo)

        val webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
        }

        btnGo.setOnClickListener {
            val query = input.text.toString()
            if (query.isNotEmpty()) {
                webView.loadUrl("https://www.google.com/search?q="+Uri.encode(query+" mp3 download"))
            }
        }

        webView.loadUrl("https://duckduckgo.com")

        layout.addView(searchBox)
        layout.addView(webView)
        return layout
    }

    private fun createPlayerFragment(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            visibility = View.GONE
        }

        val tvTitle = TextView(this).apply {
            text = "ZiyoMusic Pro Pleyer"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 20f
            gravity = Gravity.CENTER
        }

        val tvStatus = TextView(this).apply {
            text = "Hozirda hech narsa ijro etilmayapti"
            setTextColor(android.graphics.Color.GRAY)
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
        }

        val btnPlayStop = Button(this).apply {
            text = "To'xtatish / Davom etish"
            setBackgroundColor(android.graphics.Color.parseColor("#03DAC6"))
            setTextColor(android.graphics.Color.BLACK)
            setOnClickListener {
                if (mediaPlayer != null) {
                    if (mediaPlayer!!.isPlaying) {
                        mediaPlayer!!.pause()
                        tvStatus.text = "Pauza qilindi"
                    } else {
                        mediaPlayer!!.start()
                        tvStatus.text = "Ijro etilmoqda..."
                    }
                }
            }
        }

        layout.addView(tvTitle)
        layout.addView(tvStatus)
        layout.addView(btnPlayStop)
        return layout
    }

    private fun createDownloadsFragment(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            visibility = View.GONE
        }

        val title = TextView(this).apply {
            text = "Mening yuklamalarim"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 16)
        }

        val listView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        layout.addView(title)
        layout.addView(listView)
        return layout
    }

    private fun refreshDownloadsList(layout: LinearLayout) {
        val listView = layout.getChildAt(1) as ListView
        val list = dbHelper.getAllDownloads()

        val adapter = object : ArrayAdapter<DownloadItem>(this, android.R.layout.simple_list_item_2, android.R.id.text1, list) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val item = getItem(position)
                val t1 = view.findViewById<TextView>(android.R.id.text1)
                val t2 = view.findViewById<TextView>(android.R.id.text2)

                t1.text = item?.name
                t1.setTextColor(android.graphics.Color.WHITE)
                t2.text = "Hajmi: ${item?.size} MB"
                t2.setTextColor(android.graphics.Color.GRAY)
                return view
            }
        }

        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val item = list[position]
            playAudioFile(item.path)
        }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val item = list[position]
            val file = File(item.path)
            if (file.exists()) file.delete()
            dbHelper.deleteDownload(item.id)
            refreshDownloadsList(layout)
            Toast.important("O'chirildi", this)
            true
        }
    }

    private fun playAudioFile(path: String) {
        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer()
            } else {
                mediaPlayer!!.reset()
            }
            mediaPlayer!!.setDataSource(path)
            mediaPlayer!!.prepare()
            mediaPlayer!!.start()
            currentPlayingPath = path
            Toast.makeText(this, "Ijro boshlandi", Toast.LENGTH_SHORT).show()
            showFragment(2)
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

data class DownloadItem(val id: Long, val name: String, val path: String, val size: String)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ziyomusic.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL("CREATE TABLE downloads (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, path TEXT, size TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS downloads")
        onCreate(db)
    }

    fun addDownload(name: String, path: String, size: String) {
        val db = writableDatabase
        db.execSQL("INSERT INTO downloads (name, path, size) VALUES (?, ?, ?)", arrayOf(name, path, size))
    }

    fun getAllDownloads(): ArrayList<DownloadItem> {
        val list = ArrayList<DownloadItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM downloads", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(0)
                val name = cursor.getString(1)
                val path = cursor.getString(2)
                val size = cursor.getString(3)
                list.add(DownloadItem(id, name, path, size))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteDownload(id: Long) {
        val db = writableDatabase
        db.execSQL("DELETE FROM downloads WHERE id = ?", arrayOf(id))
    }
}

fun Toast.Companion.important(msg: String, context: Context) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}