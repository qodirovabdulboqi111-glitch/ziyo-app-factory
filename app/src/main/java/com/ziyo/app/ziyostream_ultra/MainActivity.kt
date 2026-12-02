package com.ziyo.app.ziyostream_ultra

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var topBarLayout: LinearLayout
    private lateinit var contentLayout: LinearLayout
    private lateinit var bottomNavLayout: LinearLayout

    private lateinit var btnClipToggle: Button
    private lateinit var btnSourceToggle: Button
    private lateinit var btnNext: Button
    private lateinit var btnTimer: Button

    private lateinit var webView: WebView
    private lateinit var efirControlsLayout: LinearLayout
    private lateinit var btnBack: Button
    private lateinit var btnRefresh: Button
    private lateinit var btnForward: Button

    private lateinit var singersLayout: LinearLayout
    private lateinit var singersListView: ListView
    private lateinit var etNewSinger: EditText
    private lateinit var btnAddSinger: Button
    private lateinit var btnShufflePlay: Button

    private lateinit var memoryLayout: LinearLayout
    private lateinit var memoryListView: ListView

    private lateinit var btnNavEfir: Button
    private lateinit var btnNavSingers: Button
    private lateinit var btnNavMemory: Button

    private var currentSourceIndex = 0
    private val sources = arrayOf("https://m.youtube.com", "https://m.soundcloud.com", "https://rutube.ru")
    private var isClipMode = true
    private var countDownTimer: CountDownTimer? = null

    private val defaultSingers = arrayOf(
        "Sherali Jo'rayev", "Ozoda Nursaidova", "Botir Qodirov", "Yulduz Usmonova",
        "Shohruhxon", "Jaloliddin Ahmadaliyev", "Munisa Rizayeva", "Ulug'bek Rahmatullayev",
        "Rayhon", "Shahzoda", "Jasur Umirov", "Konsta"
    )
    private val singerList = ArrayList<String>()
    private val singerCheckBoxes = ArrayList<CheckBox>()
    private var currentSingerIndex = 0

    private var mediaPlayer: MediaPlayer? = null
    private val offlineSongs = ArrayList<Pair<String, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        topBarLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(10, 10, 10, 10)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        btnClipToggle = createStyledButton("🎬 Klip")
        btnSourceToggle = createStyledButton("▶️ YT")
        btnNext = createStyledButton("⏭ Keyingi")
        btnTimer = createStyledButton("⏰ 30m Taymer")

        topBarLayout.addView(btnClipToggle)
        topBarLayout.addView(btnSourceToggle)
        topBarLayout.addView(btnNext)
        topBarLayout.addView(btnTimer)
        rootLayout.addView(topBarLayout)

        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        rootLayout.addView(contentLayout)

        setupEfirSection()
        setupSingersSection()
        setupMemorySection()

        bottomNavLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        btnNavEfir = createStyledButton("🌐 Efir")
        btnNavSingers = createStyledButton("🎤 Xonandalar")
        btnNavMemory = createStyledButton("💾 Xotira")

        bottomNavLayout.addView(btnNavEfir)
        bottomNavLayout.addView(btnNavSingers)
        bottomNavLayout.addView(btnNavMemory)
        rootLayout.addView(bottomNavLayout)

        setContentView(rootLayout)

        setupListeners()
        showEfirSection()
    }

    private fun createStyledButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2979FF"))
            setPadding(15, 15, 15, 15)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(4, 4, 4, 4)
            }
        }
    }

    private fun setupEfirSection() {
        efirLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            webViewClient = WebViewClient()
            loadUrl(sources[currentSourceIndex])
        }

        efirControlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(10, 5, 10, 5)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        btnBack = createStyledButton("⬅️")
        btnRefresh = createStyledButton("🔄")
        btnForward = createStyledButton("➡️")
        btnForward.setBackgroundColor(Color.parseColor("#FF0000"))

        efirControlsLayout.addView(btnBack)
        efirControlsLayout.addView(btnRefresh)
        efirControlsLayout.addView(btnForward)

        efirLayout.addView(webView)
        efirLayout.addView(efirControlsLayout)
        contentLayout.addView(efirLayout)
    }

    private lateinit var efirLayout: LinearLayout

    private fun setupSingersSection() {
        singersLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            visibility = View.GONE
        }

        val topLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        etNewSinger = EditText(this).apply {
            hint = "Yangi qo'shiqchi..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        btnAddSinger = createStyledButton("Qo'shish")
        btnAddSinger.setBackgroundColor(Color.parseColor("#FF0000"))
        topLayout.addView(etNewSinger)
        topLayout.addView(btnAddSinger)

        btnShufflePlay = createStyledButton("🔀 Tanlanganlarni aralashtirib ijro qilish")
        btnShufflePlay.setBackgroundColor(Color.parseColor("#FF0000"))

        singersListView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        singerList.addAll(defaultSingers)
        updateSingersListView()

        singersLayout.addView(topLayout)
        singersLayout.addView(btnShufflePlay)
        singersLayout.addView(singersListView)
        contentLayout.addView(singersLayout)
    }

    private fun updateSingersListView() {
        singerCheckBoxes.clear()
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_multiple_choice, singerList) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.WHITE)
                return view
            }
        }
        singersListView.adapter = adapter
        singersListView.choiceMode = ListView.CHOICE_MODE_MULTIPLE
        for (i in singerList.indices) {
            singersListView.setItemChecked(i, true)
        }
    }

    private fun setupMemorySection() {
        memoryLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            visibility = View.GONE
        }

        memoryListView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }

        loadOfflineMedia()

        memoryListView.setOnItemClickListener { _, _, position, _ ->
            val song = offlineSongs[position]
            playOfflineMusic(song.second)
        }

        memoryLayout.addView(memoryListView)
        contentLayout.addView(memoryLayout)
    }

    private fun loadOfflineMedia() {
        offlineSongs.clear()
        val uri: Uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.DATA)
        val cursor: Cursor? = contentResolver.query(uri, projection, null, null, null)
        cursor?.use {
            val titleCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val dataCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            while (it.moveToNext()) {
                val title = it.getString(titleCol)
                val path = it.getString(dataCol)
                offlineSongs.add(Pair(title, path))
            }
        }

        val songTitles = offlineSongs.map { it.first }
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, songTitles) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.WHITE)
                return view
            }
        }
        memoryListView.adapter = adapter
    }

    private fun playOfflineMusic(path: String) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupListeners() {
        btnClipToggle.setOnClickListener {
            isClipMode = !isClipMode
            if (isClipMode) {
                btnClipToggle.text = "🎬 Klip"
                webView.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            } else {
                btnClipToggle.text = "🎧 Klipsiz"
                webView.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1)
            }
            webView.requestLayout()
        }

        btnSourceToggle.setOnClickListener {
            currentSourceIndex = (currentSourceIndex + 1) % sources.size
            when (currentSourceIndex) {
                0 -> btnSourceToggle.text = "▶️ YT"
                1 -> btnSourceToggle.text = "☁️ SC"
                2 -> btnSourceToggle.text = "📺 RT"
            }
            webView.loadUrl(sources[currentSourceIndex])
        }

        btnNext.setOnClickListener {
            if (singerList.isNotEmpty()) {
                currentSingerIndex = (currentSingerIndex + 1) % singerList.size
                val singer = singerList[currentSingerIndex]
                val queryUrl = "${sources[currentSourceIndex]}/search?q=${Uri.encode(singer)}"
                webView.loadUrl(queryUrl)
                showEfirSection()
            }
        }

        btnTimer.setOnClickListener {
            countDownTimer?.cancel()
            countDownTimer = object : CountDownTimer(30 * 60 * 1000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val minutes = millisUntilFinished / 1000 / 60
                    val seconds = (millisUntilFinished / 1000) % 60
                    btnTimer.text = "⏰ $minutes:$seconds"
                }

                override fun onFinish() {
                    btnTimer.text = "⏰ 30m Taymer"
                    webView.loadUrl("about:blank")
                    mediaPlayer?.stop()
                }
            }.start()
        }

        btnBack.setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        btnRefresh.setOnClickListener { webView.reload() }
        btnForward.setOnClickListener { if (webView.canGoForward()) webView.goForward() }

        btnNavEfir.setOnClickListener { showEfirSection() }
        btnNavSingers.setOnClickListener { showSingersSection() }
        btnNavMemory.setOnClickListener { showMemorySection() }

        btnAddSinger.setOnClickListener {
            val newSinger = etNewSinger.text.toString().trim()
            if (newSinger.isNotEmpty()) {
                singerList.add(newSinger)
                etNewSinger.setText("")
                updateSingersListView()
            }
        }

        btnShufflePlay.setOnClickListener {
            val selectedSingers = ArrayList<String>()
            for (i in 0 until singersListView.count) {
                if (singersListView.isItemChecked(i)) {
                    selectedSingers.add(singerList[i])
                }
            }
            if (selectedSingers.isNotEmpty()) {
                val randomSinger = selectedSingers.random()
                val queryUrl = "${sources[currentSourceIndex]}/search?q=${Uri.encode(randomSinger)}"
                webView.loadUrl(queryUrl)
                showEfirSection()
            }
        }
    }

    private fun showEfirSection() {
        efirLayout.visibility = View.VISIBLE
        singersLayout.visibility = View.GONE
        memoryLayout.visibility = View.GONE
        btnNavEfir.setBackgroundColor(Color.parseColor("#FF0000"))
        btnNavSingers.setBackgroundColor(Color.parseColor("#2979FF"))
        btnNavMemory.setBackgroundColor(Color.parseColor("#2979FF"))
    }

    private fun showSingersSection() {
        efirLayout.visibility = View.GONE
        singersLayout.visibility = View.VISIBLE
        memoryLayout.visibility = View.GONE
        btnNavEfir.setBackgroundColor(Color.parseColor("#2979FF"))
        btnNavSingers.setBackgroundColor(Color.parseColor("#FF0000"))
        btnNavMemory.setBackgroundColor(Color.parseColor("#2979FF"))
    }

    private fun showMemorySection() {
        efirLayout.visibility = View.GONE
        singersLayout.visibility = View.GONE
        memoryLayout.visibility = View.VISIBLE
        btnNavEfir.setBackgroundColor(Color.parseColor("#2979FF"))
        btnNavSingers.setBackgroundColor(Color.parseColor("#2979FF"))
        btnNavMemory.setBackgroundColor(Color.parseColor("#FF0000"))
        loadOfflineMedia()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        mediaPlayer?.release()
        webView.destroy()
    }
}