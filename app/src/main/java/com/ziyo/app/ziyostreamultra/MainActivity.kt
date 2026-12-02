package com.ziyo.app.ziyostreamultra

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Environment
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import java.io.File

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var topControlLayout: LinearLayout
    private lateinit var btnClip: Button
    private lateinit var btnSource: Button
    private lateinit var btnNext: Button
    private lateinit var btnTimer: Button

    private lateinit var contentContainer: FrameLayout
    private lateinit var webView: WebView
    private lateinit var memoryLayout: LinearLayout
    private lateinit var memoryListView: ListView

    private lateinit var bottomNavLayout: LinearLayout
    private lateinit var btnTabStream: Button
    private lateinit var btnTabSingers: Button
    private lateinit var btnTabMemory: Button

    private val sources = arrayOf("https://m.youtube.com", "https://m.soundcloud.com", "https://rutube.ru")
    private var currentSourceIndex = 0
    private var isClipMode = true
    private var currentSingerIndex = 0
    private var countDownTimer: CountDownTimer? = null

    private val defaultSingers = arrayOf(
        "Sherali Jo'rayev", "Ozoda Nursaidova", "Botir Qodirov", "Yulduz Usmonova",
        "Shohruhxon", "Jaloliddin Ahmadaliyev", "Munisa Rizayeva", "Ulug'bek Rahmatullayev",
        "Rayhon", "Shahzoda", "Jasur Umirov", "Konsta"
    )
    private val singerCheckBoxes = mutableListOf<CheckBox>()
    private val offlineTracks = mutableListOf<File>()
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 100)
        }

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        setupTopControls()
        setupContentContainer()
        setupBottomNav()

        rootLayout.addView(topControlLayout)
        rootLayout.addView(contentContainer)
        rootLayout.addView(bottomNavLayout)

        setContentView(rootLayout)

        setupWebView("https://m.youtube.com")
        showStreamTab()
    }

    private fun setupTopControls() {
        topControlLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(10, 10, 10, 10)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        btnClip = Button(this).apply {
            text = "🎬 Klip / 🎧 Klipsiz"
            setBackgroundColor(Color.parseColor("#2979FF"))
            setTextColor(Color.WHITE)
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                isClipMode = !isClipMode
                val params = webView.layoutParams
                if (isClipMode) {
                    params.height = LinearLayout.LayoutParams.MATCH_PARENT
                    text = "🎬 Klip / 🎧 Klipsiz"
                } else {
                    params.height = 1
                    text = "🎧 Audio Rejim"
                }
                webView.layoutParams = params
            }
        }

        btnSource = Button(this).apply {
            text = "▶️ YT / ☁️ SC / 📺 RT"
            setBackgroundColor(Color.parseColor("#FF0000"))
            setTextColor(Color.WHITE)
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                currentSourceIndex = (currentSourceIndex + 1) % sources.size
                setupWebView(sources[currentSourceIndex])
            }
        }

        btnNext = Button(this).apply {
            text = "⏭ Keyingi"
            setBackgroundColor(Color.parseColor("#2979FF"))
            setTextColor(Color.WHITE)
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                if (defaultSingers.isNotEmpty()) {
                    currentSingerIndex = (currentSingerIndex + 1) % defaultSingers.size
                    val singer = defaultSingers[currentSingerIndex]
                    val query = "https://m.youtube.com/results?search_query=$singer"
                    setupWebView(query)
                    Toast.makeText(this@MainActivity, "Navbatdagi: $singer", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnTimer = Button(this).apply {
            text = "⏰ 30m Taymer"
            setBackgroundColor(Color.parseColor("#FF0000"))
            setTextColor(Color.WHITE)
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                countDownTimer?.cancel()
                countDownTimer = object : CountDownTimer(30 * 60 * 1000, 1000) {
                    override fun onTick(millisUntilFinished: Long) {}
                    override fun onFinish() {
                        webView.loadUrl("about:blank")
                        mediaPlayer?.stop()
                        Toast.makeText(this@MainActivity, "Taymer tugadi, ijro to'xtatildi", Toast.LENGTH_LONG).show()
                    }
                }.start()
                Toast.makeText(this@MainActivity, "30 daqiqalik taymer ishga tushdi", Toast.LENGTH_SHORT).show()
            }
        }

        topControlLayout.addView(btnClip)
        topControlLayout.addView(btnSource)
        topControlLayout.addView(btnNext)
        topControlLayout.addView(btnTimer)
    }

    private fun setupContentContainer() {
        contentContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            webViewClient = WebViewClient()
        }

        memoryLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        }

        memoryListView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }
        memoryLayout.addView(memoryListView)

        contentContainer.addView(webView)
        contentContainer.addView(memoryLayout)
    }

    private fun setupBottomNav() {
        bottomNavLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(10, 10, 10, 10)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        btnTabStream = Button(this).apply {
            text = "🌐 Efir"
            setBackgroundColor(Color.parseColor("#2979FF"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { showStreamTab() }
        }

        btnTabSingers = Button(this).apply {
            text = "🎤 Qo'shiqchilar"
            setBackgroundColor(Color.parseColor("#2979FF"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { showSingersTab() }
        }

        btnTabMemory = Button(this).apply {
            text = "💾 Xotira"
            setBackgroundColor(Color.parseColor("#2979FF"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { showMemoryTab() }
        }

        bottomNavLayout.addView(btnTabStream)
        bottomNavLayout.addView(btnTabSingers)
        bottomNavLayout.addView(btnTabMemory)
    }

    private fun setupWebView(url: String) {
        webView.loadUrl(url)
    }

    private fun showStreamTab() {
        webView.visibility = View.VISIBLE
        memoryLayout.visibility = View.GONE
    }

    private fun showSingersTab() {
        webView.visibility = View.GONE
        memoryLayout.visibility = View.VISIBLE
        memoryLayout.removeAllViews()

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
        }

        singerCheckBoxes.clear()
        for (singer in defaultSingers) {
            val cb = CheckBox(this).apply {
                text = singer
                setTextColor(Color.WHITE)
                isChecked = true
            }
            singerCheckBoxes.add(cb)
            layout.addView(cb)
        }

        val input = EditText(this).apply {
            hint = "Yangi qo'shiqchi ismi"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
        }
        layout.addView(input)

        val btnAdd = Button(this).apply {
            text = "Qo'shish"
            setBackgroundColor(Color.parseColor("#2979FF"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val name = input.text.toString()
                if (name.isNotEmpty()) {
                    val cb = CheckBox(this@MainActivity).apply {
                        text = name
                        setTextColor(Color.WHITE)
                        isChecked = true
                    }
                    singerCheckBoxes.add(cb)
                    layout.addView(cb, layout.childCount - 2)
                    input.setText("")
                    Toast.makeText(this@MainActivity, "Qo'shildi", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(btnAdd)

        val btnShuffle = Button(this).apply {
            text = "🔀 Tanlanganlarni aralashtirib ijro qilish"
            setBackgroundColor(Color.parseColor("#FF0000"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val selected = singerCheckBoxes.filter { it.isChecked }.map { it.text.toString() }
                if (selected.isNotEmpty()) {
                    val randomSinger = selected.random()
                    showStreamTab()
                    setupWebView("https://m.youtube.com/results?search_query=$randomSinger")
                    Toast.makeText(this@MainActivity, "Aralashtirildi: $randomSinger", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Hech kim tanlanmagan", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(btnShuffle)

        scrollView.addView(layout)
        memoryLayout.addView(scrollView)
    }

    private fun showMemoryTab() {
        webView.visibility = View.GONE
        memoryLayout.visibility = View.VISIBLE
        memoryLayout.removeAllViews()

        loadOfflineTracks()

        val adapter = object : BaseAdapter() {
            override fun getCount(): Int = offlineTracks.size
            override fun getItem(position: Int): Any = offlineTracks[position]
            override fun getItemId(position: Int): Long = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val tv = TextView(this@MainActivity).apply {
                    text = offlineTracks[position].name
                    setTextColor(Color.WHITE)
                    textSize = 16f
                    setPadding(20, 20, 20, 20)
                }
                return tv
            }
        }

        memoryListView.adapter = adapter
        memoryListView.setOnItemClickListener { _, _, position, _ ->
            val file = offlineTracks[position]
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                start()
            }
            Toast.makeText(this, "Ijro etilmoqda: ${file.name}", Toast.LENGTH_SHORT).show()
        }

        memoryLayout.addView(memoryListView)
    }

    private fun loadOfflineTracks() {
        offlineTracks.clear()
        val dirs = listOf(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        )
        for (dir in dirs) {
            dir?.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".mp3") || file.name.endsWith(".mp4"))) {
                    offlineTracks.add(file)
                }
            }
        }
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        countDownTimer?.cancel()
    }
}