package com.ziyo.app.5555

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.Cursor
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
    private lateinit var navBar: LinearLayout

    private lateinit var viewSearch: View
    private lateinit var viewPlayer: View
    private lateinit var viewDownloads: View

    private var mediaPlayer: MediaPlayer? = null
    private var downloadManager: DownloadManager? = null

    private lateinit var downloadsListView: ListView
    private val downloadList = ArrayList<HashMap<String, String>>()
    private lateinit var downloadsAdapter: SimpleAdapter

    private val PERMISSION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

        checkAndRequestPermissions()

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF121212.toInt())
            layoutParams = ViewGroup.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        contentContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(contentContainer)

        navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(0xFF1F1F1F.toInt())
            layoutParams = LinearLayout.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(60)
            )
        }
        rootLayout.addView(navBar)

        viewSearch = createSearchView()
        viewPlayer = createPlayerView()
        viewDownloads = createDownloadsView()

        contentContainer.addView(viewSearch)
        contentContainer.addView(viewPlayer)
        contentContainer.addView(viewDownloads)

        setupNavBar()
        showView(0)

        setContentView(rootLayout)
    }

    private fun checkAndRequestPermissions() {
        val list = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.READ_MEDIA_AUDIO)
            list.add(Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            list.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            list.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        if (list.isNotEmpty() && ContextCompat.checkSelfPermission(this, list[0]) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, list.toTypedArray(), PERMISSION_REQUEST_CODE)
        }
    }

    private fun createSearchView(): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))
            visibility = View.GONE
        }

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val input = EditText(this).apply {
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(0xFF888888.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btnSearch = Button(this).apply {
            text = "Qidirish"
            setBackgroundColor(0xFF333333.toInt())
            setTextColor(0xFFFFFFFF.toInt())
        }

        searchBox.addView(input)
        searchBox.addView(btnSearch)
        layout.addView(searchBox)

        val webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply { topMargin = dpToPx(10) }
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
        }

        btnSearch.setOnClickListener {
            val query = input.text.toString().trim()
            if (query.isNotEmpty()) {
                webView.loadUrl("https://m.youtube.com/results?search_query=" + Uri.encode(query))
            }
        }

        webView.loadUrl("https://m.youtube.com")
        layout.addView(webView)

        val btnDownloadDemo = Button(this).apply {
            text = "Sinov trekini yuklab olish"
            setBackgroundColor(0xFFBB86FC.toInt())
            setTextColor(0xFF000000.toInt())
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dpToPx(10)
            }
        }

        btnDownloadDemo.setOnClickListener {
            startDownload("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", "SoundHelix-Song-1.mp3")
        }
        layout.addView(btnDownloadDemo)

        return layout
    }

    private fun createPlayerView(): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(24), dpToPx(24), dpToPx(24), dpToPx(24))
            visibility = View.GONE
        }

        val title = TextView(this).apply {
            text = "ZiyoMusic Pleyer"
            textSize = 22f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        layout.addView(title)

        val subtitle = TextView(this).apply {
            text = "Onlayn va Oflayn ijro"
            textSize = 14f
            setTextColor(0xFF888888.toInt())
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dpToPx(40)
            }
        }
        layout.addView(subtitle)

        val btnPlay = Button(this).apply {
            text = "Ijro etish (Sinov Audio)"
            setBackgroundColor(0xFF03DAC6.toInt())
            setTextColor(0xFF000000.toInt())
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(50)).apply {
                bottomMargin = dpToPx(16)
            }
            setOnClickListener {
                try {
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer().apply {
                        setDataSource("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
                        prepare()
                        start()
                    }
                    Toast.makeText(this@MainActivity, "Ijro boshlandi", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Xatolik: " + e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(btnPlay)

        val btnStop = Button(this).apply {
            text = "To'xtatish"
            setBackgroundColor(0xFFCF6679.toInt())
            setTextColor(0xFF000000.toInt())
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(50))
            setOnClickListener {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                Toast.makeText(this@MainActivity, "To'xtatildi", Toast.LENGTH_SHORT).show()
            }
        }
        layout.addView(btnStop)

        return layout
    }

    private fun createDownloadsView(): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))
            visibility = View.GONE
        }

        val title = TextView(this).apply {
            text = "Mening yuklamalarim"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dpToPx(10)
            }
        }
        layout.addView(title)

        downloadsListView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        downloadsAdapter = SimpleAdapter()
            this,
            downloadList,
            android.R.layout.simple_list_item_2,
            arrayOf("name", "size"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        downloadsListView.adapter = downloadsAdapter

        downloadsListView.setOnItemClickListener { _, _, position, _ ->
            val filePath = downloadList[position]["path"]
            if (filePath != null) {
                try {
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer().apply {
                        setDataSource(filePath)
                        prepare()
                        start()
                    }
                    Toast.makeText(this, "Oflayn ijro boshlandi", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Faylni ochib bo'lmadi", Toast.LENGTH_SHORT).show()
                }
            }
        }

        downloadsListView.setOnItemLongClickListener { _, _, position, _ ->
            val filePath = downloadList[position]["path"]
            if (filePath != null) {
                val file = File(filePath)
                if (file.exists()) {
                    file.delete()
                    Toast.makeText(this, "O'chirildi", Toast.LENGTH_SHORT).show()
                    loadDownloads()
                }
            }
            true
        }

        layout.addView(downloadsListView)

        val btnRefresh = Button(this).apply {
            text = "Yangilash"
            setBackgroundColor(0xFF333333.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dpToPx(10)
            }
            setOnClickListener { loadDownloads() }
        }
        layout.addView(btnRefresh)

        loadDownloads()
        return layout
    }

    private fun loadDownloads() {
        downloadList.clear()
        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (musicDir.exists() && musicDir.isDirectory) {
            val files = musicDir.listFiles()
            if (files != null) {
                for (file in files) {
                    if (file.isFile) {
                        val map = HashMap<String, String>()
                        map["name"] = file.name
                        val sizeMb = String.format("%.2f MB", file.length() / (1024.0 * 1024.0))
                        map["size"] = sizeMb
                        map["path"] = file.absolutePath
                        downloadList.add(map)
                    }
                }
            }
        }
        downloadsAdapter.notifyDataSetChanged()
    }

    private fun startDownload(url: String, fileName: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setDescription("ZiyoMusic Pro orqali yuklanmoqda...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, fileName)
                allowScanningByMediaScanner()
            }
            downloadManager?.enqueue(request)
            Toast.makeText(this, "Yuklash boshlandi...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: " + e.message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupNavBar() {
        val titles = arrayOf("Qidiruv", "Pleyer", "Yuklamalar")
        for (i in titles.indices) {
            val btn = Button(this).apply {
                text = titles[i]
                setBackgroundColor(0, 0)
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                setOnClickListener { showView(i) }
            }
            navBar.addView(btn)
        }
    }

    private fun showView(index: Int) {
        viewSearch.visibility = if (index == 0) View.VISIBLE else View.GONE
        viewPlayer.visibility = if (index == 1) View.VISIBLE else View.GONE
        viewDownloads.visibility = if (index == 2) View.VISIBLE else View.GONE
        if (index == 2) {
            loadDownloads()
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}