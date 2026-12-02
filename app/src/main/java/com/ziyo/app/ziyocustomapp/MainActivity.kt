package com.ziyo.app.ziyocustomapp

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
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
    private lateinit var topBar: LinearLayout
    private lateinit var webView: WebView
    private lateinit var mixerLayout: LinearLayout
    private lateinit var memoryLayout: LinearLayout
    private lateinit var bottomNav: LinearLayout
    
    private lateinit var btnSource: Button
    private lateinit var btnMode: Button
    private lateinit var btnTimer: Button
    
    private lateinit var btnEfir: Button
    private lateinit var btnMixer: Button
    private lateinit var btnMemory: Button

    private val sources = arrayOf("https://m.youtube.com", "https://m.soundcloud.com", "https://rutube.ru")
    private var currentSourceIndex = 0
    private var isAudioOnly = false
    private var timerHandler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null
    
    private val singers = mutableListOf("Sherali Jo'rayev", "Ozoda Nursaidova", "Botir Qodirov", "Yulduz Usmonova", "Shohruhxon", "Jaloliddin Ahmadaliyev", "Munisa Rizayeva", "Rayhon", "Shahzoda", "Konsta")
    private val singerCheckBoxes = mutableListOf<CheckBox>()
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 100)
        }

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0A0E17.toInt())
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(0xFF0A0E17.toInt())
            setPadding(10, 10, 10, 10)
        }

        btnSource = createButton("▶️ YT / ☁️ SC / 📺 RT") {
            currentSourceIndex = (currentSourceIndex + 1) % sources.size
            webView.loadUrl(sources[currentSourceIndex])
        }

        btnMode = createButton("🎬 Klip / 🎧 Audio") {
            isAudioOnly = !isAudioOnly
            val lp = webView.layoutParams as LinearLayout.LayoutParams
            lp.height = if (isAudioOnly) 1 else 0
            lp.weight = if (isAudioOnly) 0f else 1f
            webView.layoutParams = lp
        }

        btnTimer = createButton("⏰ 30m Taymer") {
            timerRunnable?.let { timerHandler.removeCallbacks(it) }
            Toast.makeText(this, "30 daqiqalik taymer ishga tushdi", Toast.LENGTH_SHORT).show()
            timerRunnable = Runnable {
                webView.loadUrl("about:blank")
                mediaPlayer?.stop()
                Toast.makeText(this, "Taymer tugadi, ijro to'xtatildi", Toast.LENGTH_SHORT).show()
            }
            timerHandler.postDelayed(timerRunnable!!, 30 * 60 * 1000L)
        }

        topBar.addView(btnSource)
        topBar.addView(btnMode)
        topBar.addView(btnTimer)
        rootLayout.addView(topBar)

        webView = object : WebView(this) {
            override fun onWindowVisibilityChanged(visibility: Int) {
                if (visibility != View.GONE) {
                    super.onWindowVisibilityChanged(visibility)
                }
            }
            override fun onPause() {}
        }.apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.120 Mobile Safari/537.36"
            webViewClient = WebViewClient()
            loadUrl(sources[0])
        }
        rootLayout.addView(webView)

        mixerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0A0E17.toInt())
            visibility = View.GONE
            setPadding(20, 20, 20, 20)
        }
        setupMixerContent()
        rootLayout.addView(mixerLayout)

        memoryLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0A0E17.toInt())
            visibility = View.GONE
            setPadding(20, 20, 20, 20)
        }
        setupMemoryContent()
        rootLayout.addView(memoryLayout)

        bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(0xFF0A0E17.toInt())
            setPadding(10, 10, 10, 10)
        }

        btnEfir = createButton("🌐 Efir") { showTab(0) }
        btnMixer = createButton("🎛️ DJ Mikser") { showTab(1); refreshMemoryList() }
        btnMemory = createButton("💾 Xotira") { showTab(2); refreshMemoryList() }

        bottomNav.addView(btnEfir)
        bottomNav.addView(btnMixer)
        bottomNav.addView(btnMemory)
        rootLayout.addView(bottomNav)

        setContentView(rootLayout)
    }

    private fun createButton(text: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF2979FF.toInt())
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(5, 5, 5, 5)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun showTab(index: Int) {
        webView.visibility = if (index == 0) View.VISIBLE else View.GONE
        mixerLayout.visibility = if (index == 1) View.VISIBLE else View.GONE
        memoryLayout.visibility = if (index == 2) View.VISIBLE else View.GONE
    }

    private fun setupMixerContent() {
        val scrollView = ScrollView(this)
        val container = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        
        singerCheckBoxes.clear()
        for (singer in singers) {
            val cb = CheckBox(this).apply {
                text = singer
                setTextColor(0xFFFFFFFF.toInt())
            }
            singerCheckBoxes.add(cb)
            container.addView(cb)
        }

        val input = EditText(this).apply {
            hint = "Yangi xonanda..."
            setHintTextColor(0xFF888888.toInt())
            setTextColor(0xFFFFFFFF.toInt())
        }
        container.addView(input)

        val addBtn = createButton("➕ Qo'shish") {
            val name = input.text.toString().trim()
            if (name.isNotEmpty()) {
                singers.add(name)
                val cb = CheckBox(this).apply {
                    text = name
                    setTextColor(0xFFFFFFFF.toInt())
                }
                singerCheckBoxes.add(cb)
                container.addView(cb, container.childCount - 2)
                input.setText("")
            }
        }
        container.addView(addBtn)

        val mixBtn = createButton("🔀 Mikser") {
            val selected = singerCheckBoxes.filter { it.isChecked }.map { it.text.toString() }
            if (selected.isNotEmpty()) {
                val query = selected.shuffled().joinToString(" ")
                showTab(0)
                webView.loadUrl("https://m.youtube.com/results?search_query=$query")
            } else {
                Toast.makeText(this, "Kamida bitta tanlang", Toast.LENGTH_SHORT).show()
            }
        }
        container.addView(mixBtn)
        scrollView.addView(container)
        mixerLayout.addView(scrollView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))
    }

    private val memoryContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun setupMemoryContent() {
        val scrollView = ScrollView(this)
        memoryContainer.orientation = LinearLayout.VERTICAL
        scrollView.addView(memoryContainer)
        memoryLayout.addView(scrollView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))
    }

    private fun refreshMemoryList() {
        memoryContainer.removeAllViews()
        val dirs = listOf(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        )
        for (dir in dirs) {
            if (dir.exists()) {
                dir.listFiles { file -> file.extension.lowercase() in listOf("mp3", "mp4") }?.forEach { file ->
                    val btn = Button(this).apply {
                        text = "🎵 ${file.name}"
                        setTextColor(0xFFFFFFFF.toInt())
                        setBackgroundColor(0xFF2979FF.toInt())
                        setOnClickListener {
                            try {
                                mediaPlayer?.release()
                                mediaPlayer = MediaPlayer().apply {
                                    setDataSource(file.absolutePath)
                                    prepare()
                                    start()
                                }
                                Toast.makeText(this@MainActivity, "O'ynalmoqda: ${file.name}", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(this@MainActivity, "Xatolik", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    memoryContainer.addView(btn)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timerRunnable?.let { timerHandler.removeCallbacks(it) }
        mediaPlayer?.release()
    }
}