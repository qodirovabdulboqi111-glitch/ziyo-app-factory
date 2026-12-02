package com.ziyo.app.7777

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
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
    private lateinit var navSearchBtn: Button
    private lateinit var navPlayerBtn: Button
    private lateinit var navDownloadsBtn: Button

    private lateinit var dbHelper: DatabaseHelper
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF121212.toInt())
            layoutParams = ViewGroup.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(contentContainer)

        val navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(0xFF1F1F1F.toInt())
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        navSearchBtn = createNavButton("Qidiruv") { showSearchScreen() }
        navPlayerBtn = createNavButton("Pleyer") { showPlayerScreen() }
        navDownloadsBtn = createNavButton("Yuklamalar") { showDownloadsScreen() }

        navBar.addView(navSearchBtn)
        navBar.addView(navPlayerBtn)
        navBar.addView(navDownloadsBtn)
        rootLayout.addView(navBar)

        setContentView(rootLayout)
        showSearchScreen()
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = title
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0x00000000)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun setActiveNav(selected: Button) {
        navSearchBtn.setTextColor(0xFFAAAAAA.toInt())
        navPlayerBtn.setTextColor(0xFFAAAAAA.toInt())
        navDownloadsBtn.setTextColor(0xFFAAAAAA.toInt())
        selected.setTextColor(0xFF03DAC5.toInt())
    }

    private fun showSearchScreen() {
        setActiveNav(navSearchBtn)
        contentContainer.removeAllViews()

        val searchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(16, 16, 16, 16)
        }

        val input = EditText(this).apply {
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(0xFFAAAAAA.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btn = Button(this).apply {
            text = "Qidirish"
            setBackgroundColor(0xFF03DAC5.toInt())
            setTextColor(0xFF000000.toInt())
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        topBar.addView(input)
        topBar.addView(btn)
        searchLayout.addView(topBar)

        val webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
            loadUrl("https://www.google.com")
        }

        btn.setOnClickListener {
            val query = input.text.toString()
            if (query.isNotEmpty()) {
                webView.loadUrl("https://www.google.com/search?q=$query+mp3+download")
            }
        }

        val downloadTestBtn = Button(this).apply {
            text = "Sinov trekni yuklab olish"
            setBackgroundColor(0xFF333333.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                downloadFile("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", "SoundHelix-Song-1.mp3")
            }
        }

        searchLayout.addView(webView)
        searchLayout.addView(downloadTestBtn)
        contentContainer.addView(searchLayout)
    }

    private fun showPlayerScreen() {
        setActiveNav(navPlayerBtn)
        contentContainer.removeAllViews()

        val playerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val titleTv = TextView(this).apply {
            text = "ZiyoMusic Pro Pleyer"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        playerLayout.addView(titleTv)

        val playBtn = Button(this).apply {
            text = "Online Trekni Tinglash"
            setBackgroundColor(0xFF03DAC5.toInt())
            setTextColor(0xFF000000.toInt())
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                try {
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer().apply {
                        setDataSource("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
                        prepareAsync()
                        setOnPreparedListener { it.start() }
                    }
                    Toast.makeText(this@MainActivity, "Ijro boshlandi", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val stopBtn = Button(this).apply {
            text = "To'xtatish"
            setBackgroundColor(0xFFCF6679.toInt())
            setTextColor(0xFF000000.toInt())
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 16, 0, 0)
            setOnClickListener {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                Toast.makeText(this@MainActivity, "To'xtatildi", Toast.LENGTH_SHORT).show()
            }
        }

        playerLayout.addView(playBtn)
        playerLayout.addView(stopBtn)
        contentContainer.addView(playerLayout)
    }

    private fun showDownloadsScreen() {
        setActiveNav(navDownloadsBtn)
        contentContainer.removeAllViews()

        val downloadsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val listView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        updateDownloadsList(listView)
        downloadsLayout.addView(listView)
        contentContainer.addView(downloadsLayout)
    }

    private fun updateDownloadsList(listView: ListView) {
        val list = dbHelper.getAllDownloads()
        val adapter = DownloadAdapter(this, list, dbHelper) { 
            updateDownloadsList(listView)
        }
        listView.adapter = adapter
    }

    private fun downloadFile(url: String, fileName: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setDescription("ZiyoMusic Pro orqali yuklanmoqda...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, fileName)
            }
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val downloadId = dm.enqueue(request)
            
            val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), fileName)
            dbHelper.insertDownload(fileName, file.absolutePath, "4.2 MB")
            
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

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ziyomusic.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL("CREATE TABLE downloads (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, path TEXT, size TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS downloads")
        onCreate(db)
    }

    fun insertDownload(name: String, path: String, size: String) {
        val db = writableDatabase
        db.execSQL("INSERT INTO downloads (name, path, size) VALUES ('$name', '$path', '$size')")
    }

    fun getAllDownloads(): ArrayList<DownloadItem> {
        val list = ArrayList<DownloadItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT id, name, path, size FROM downloads", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(DownloadItem(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3)))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteDownload(id: Int) {
        val db = writableDatabase
        db.execSQL("DELETE FROM downloads WHERE id = $id")
    }
}

data class DownloadItem(val id: Int, val name: String, val path: String, val size: String)

class DownloadAdapter(private val context: Context, private val items: ArrayList<DownloadItem>, private val dbHelper: DatabaseHelper, private val onDeleted: () -> Unit) : BaseAdapter() {
    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = items[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val item = items[position]
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFF1E1E1E.toInt())
        }

        val textLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val nameTv = TextView(context).apply {
            text = item.name
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
        }

        val sizeTv = TextView(context).apply {
            text = item.size
            setTextColor(0xFFAAAAAA.toInt())
            textSize = 12f
        }

        textLayout.addView(nameTv)
        textLayout.addView(sizeTv)
        layout.addView(textLayout)

        val playBtn = Button(context).apply {
            text = "Ijro"
            setBackgroundColor(0xFF03DAC5.toInt())
            setTextColor(0xFF000000.toInt())
            setOnClickListener {
                try {
                    val mp = MediaPlayer().apply {
                        setDataSource(item.path)
                        prepare()
                        start()
                    }
                    Toast.makeText(context, "Oflayn ijro: ${item.name}", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Fayl topilmadi yoki xato", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val deleteBtn = Button(context).apply {
            text = "O'chirish"
            setBackgroundColor(0xFFCF6679.toInt())
            setTextColor(0xFF000000.toInt())
            setOnClickListener {
                val file = File(item.path)
                if (file.exists()) file.delete()
                dbHelper.deleteDownload(item.id)
                Toast.makeText(context, "O'chirildi", Toast.LENGTH_SHORT).show()
                onDeleted()
            }
        }

        layout.addView(playBtn)
        layout.addView(deleteBtn)
        return layout
    }
}