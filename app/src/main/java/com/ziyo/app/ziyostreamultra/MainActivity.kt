package com.ziyo.app.ziyostreamultra

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var topControlLayout: LinearLayout
    private lateinit var contentContainer: LinearLayout
    private lateinit var bottomNavLayout: LinearLayout

    private lateinit var btnClipMode: Button
    private lateinit var btnSource: Button
    private lateinit var btnNext: Button
    private lateinit var btnTimer: Button

    private lateinit var btnTabEfir: Button
    private lateinit var btnTabSingers: Button
    private lateinit var btnTabStorage: Button

    private lateinit var webView: WebView
    private lateinit var efirControlsLayout: LinearLayout
    private lateinit var btnBack: Button
    private lateinit var btnRefresh: Button
    private lateinit var btnForward: Button
    private lateinit var audioIndicator: TextView

    private lateinit var singersScrollView: ScrollView
    private lateinit var singersContainer: LinearLayout
    private lateinit var etNewSinger: EditText
    private lateinit var btnAddSinger: Button
    private lateinit var btnShufflePlay: Button
    private val singerCheckBoxes = mutableListOf<CheckBox>()
    private val defaultSingers = listOf(
        "Sherali Jo'rayev", "Ozoda Nursaidova", "Botir Qodirov", "Yulduz Usmonova",
        "Shohruhxon", "Jaloliddin Ahmadaliyev", "Munisa Rizayeva", "Ulug'bek Rahmatullayev",
        "Rayhon", "Shahzoda", "Jasur Umirov", "Konsta"
    )

    private lateinit var storageScrollView: ScrollView
    private lateinit var storageContainer: LinearLayout

    private var currentSourceIndex = 0
    private val sources = arrayOf(
        "https://m.youtube.com",
        "https://m.soundcloud.com",
        "https://rutube.ru"
    )

    private var isClipMode = false
    private var countDownTimer: CountDownTimer? = null
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED &&
                checkSelfPermission(Manifest.permission.READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.READ_MEDIA_AUDIO), 100)
            }
        }

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        setupTopControls()
        setupContentContainer()
        setupBottomNav()

        rootLayout.addView(topControlLayout)
        rootLayout.addView(contentContainer)
        rootLayout.addView(bottomNavLayout)

        setContentView(rootLayout)

        setupWebView()
        setupSingersView()
        setupStorageView()

        showEfirTab()
    }

    private fun setupTopControls() {
        topControlLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(16, 16, 16, 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        btnClipMode = createStyledButton("🎬 Klip", Color.parseColor("#2979FF"))
        btnSource = createStyledButton("▶️ YT", Color.parseColor("#2979FF"))
        btnNext = createStyledButton("⏭ Keyingi", Color.parseColor("#2979FF"))
        btnTimer = createStyledButton("⏰ 30m", Color.parseColor("#FF0000"))

        btnClipMode.setOnClickListener {
            isClipMode = !isClipMode
            if (isClipMode) {
                btnClipMode.text = "🎧 Klipsiz"
                audioIndicator.visibility = View.VISIBLE
                val params = webView.layoutParams
                params.height = 1
                webView.layoutParams = params
                Toast.makeText(this, "Audio rejimga o'tildi", Toast.LENGTH_SHORT).show()
            } else {
                btnClipMode.text = "🎬 Klip"
                audioIndicator.visibility = View.GONE
                val params = webView.layoutParams
                params.height = 0
                params.weight = 1f
                webView.layoutParams = params
                Toast.makeText(this, "Video rejimga qaytildi", Toast.LENGTH_SHORT).show()
            }
        }

        btnSource.setOnClickListener {
            currentSourceIndex = (currentSourceIndex + 1) % sources.size
            when (currentSourceIndex) {
                0 -> btnSource.text = "▶️ YT"
                1 -> btnSource.text = "☁️ SC"
                2 -> btnSource.text = "📺 RT"
            }
            webView.loadUrl(sources[currentSourceIndex])
        }

        btnNext.setOnClickListener {
            if (singerCheckBoxes.isNotEmpty()) {
                val checked = singerCheckBoxes.filter { it.isChecked }
                if (checked.isNotEmpty()) {
                    val randomSinger = checked.random().text.toString()
                    loadSearchOnWeb(randomSinger)
                } else {
                    val randomSinger = singerCheckBoxes.random().text.toString()
                    loadSearchOnWeb(randomSinger)
                }
            }
        }

        btnTimer.setOnClickListener {
            countDownTimer?.cancel()
            countDownTimer = object : CountDownTimer(30 * 60 * 1000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val minutes = millisUntilFinished / 1000 / 60
                    val seconds = (millisUntilFinished / 1000) % 60
                    btnTimer.text = String.format("⏱ %02d:%02d", minutes, seconds)
                }
                override fun onFinish() {
                    btnTimer.text = "⏰ 30m Taymer"
                    finish()
                }
            }.start()
            Toast.makeText(this, "30 daqiqalik taymer ishga tushdi", Toast.LENGTH_SHORT).show()
        }

        topControlLayout.addView(btnClipMode, createButtonParams())
        topControlLayout.addView(btnSource, createButtonParams())
        topControlLayout.addView(btnNext, createButtonParams())
        topControlLayout.addView(btnTimer, createButtonParams())
    }

    private fun setupContentContainer() {
        contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        efirControlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(8, 8, 8, 8)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        btnBack = createStyledButton("⬅️", Color.parseColor("#2979FF"))
        btnRefresh = createStyledButton("🔄", Color.parseColor("#2979FF"))
        btnForward = createStyledButton("➡️", Color.parseColor("#2979FF"))

        btnBack.setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        btnRefresh.setOnClickListener { webView.reload() }
        btnForward.setOnClickListener { if (webView.canGoForward()) webView.goForward() }

        efirControlsLayout.addView(btnBack, createButtonParams())
        efirControlsLayout.addView(btnRefresh, createButtonParams())
        efirControlsLayout.addView(btnForward, createButtonParams())

        audioIndicator = TextView(this).apply {
            text = "🎧 ZiyoStream Ultra Audio Pleyer Ishlamoqda..."
            setTextColor(Color.parseColor("#2979FF"))
            textSize = 18f
            gravity = Gravity.CENTER
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        singersScrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }

        singersContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        singersScrollView.addView(singersContainer)

        storageScrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }

        storageContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        storageScrollView.addView(storageContainer)

        contentContainer.addView(webView)
        contentContainer.addView(audioIndicator)
        contentContainer.addView(efirControlsLayout)
        contentContainer.addView(singersScrollView)
        contentContainer.addView(storageScrollView)
    }

    private fun setupBottomNav() {
        bottomNavLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(16, 16, 16, 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        btnTabEfir = createStyledButton("🌐 Efir", Color.parseColor("#2979FF"))
        btnTabSingers = createStyledButton("🎤 Qo'shiqchilar", Color.parseColor("#2979FF"))
        btnTabStorage = createStyledButton("💾 Xotira", Color.parseColor("#2979FF"))

        btnTabEfir.setOnClickListener { showEfirTab() }
        btnTabSingers.setOnClickListener { showSingersTab() }
        btnTabStorage.setOnClickListener {
            showStorageTab()
            loadOfflineMusic()
        }

        bottomNavLayout.addView(btnTabEfir, createButtonParams())
        bottomNavLayout.addView(btnTabSingers, createButtonParams())
        bottomNavLayout.addView(btnTabStorage, createButtonParams())
    }

    private fun showEfirTab() {
        webView.visibility = View.VISIBLE
        if (isClipMode) audioIndicator.visibility = View.VISIBLE else audioIndicator.visibility = View.GONE
        efirControlsLayout.visibility = View.VISIBLE
        singersScrollView.visibility = View.GONE
        storageScrollView.visibility = View.GONE
    }

    private fun showSingersTab() {
        webView.visibility = View.GONE
        audioIndicator.visibility = View.GONE
        efirControlsLayout.visibility = View.GONE
        singersScrollView.visibility = View.VISIBLE
        storageScrollView.visibility = View.GONE
    }

    private fun showStorageTab() {
        webView.visibility = View.GONE
        audioIndicator.visibility = View.GONE
        efirControlsLayout.visibility = View.GONE
        singersScrollView.visibility = View.GONE
        storageScrollView.visibility = View.VISIBLE
    }

    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            userAgentString = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        }
        webView.webViewClient = WebViewClient()
        webView.loadUrl(sources[currentSourceIndex])
    }

    private fun setupSingersView() {
        etNewSinger = EditText(this).apply {
            hint = "Yangi qo'shiqchi ismi..."
            setHintTextColor(Color.parseColor("#888888"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#121826"))
            setPadding(16, 16, 16, 16)
        }

        btnAddSinger = createStyledButton("➕ Qo'shiqchi qo'shish", Color.parseColor("#2979FF"))
        btnAddSinger.setOnClickListener {
            val name = etNewSinger.text.toString().trim()
            if (name.isNotEmpty()) {
                addSingerCheckbox(name, true)
                etNewSinger.text.clear()
                Toast.makeText(this, "Qo'shildi", Toast.LENGTH_SHORT).show()
            }
        }

        btnShufflePlay = createStyledButton("🔀 Tanlanganlarni aralashtirib ijro qilish", Color.parseColor("#FF0000"))
        btnShufflePlay.setOnClickListener {
            val checked = singerCheckBoxes.filter { it.isChecked }
            if (checked.isNotEmpty()) {
                val randomSinger = checked.random().text.toString()
                showEfirTab()
                loadSearchOnWeb(randomSinger)
                Toast.makeText(this, "Ijro etilmoqda: $randomSinger", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Kamida bitta qo'shiqchini tanlang!", Toast.LENGTH_SHORT).show()
            }
        }

        singersContainer.addView(etNewSinger)
        singersContainer.addView(btnAddSinger)
        singersContainer.addView(btnShufflePlay)

        for (singer in defaultSingers) {
            addSingerCheckbox(singer, false)
        }
    }

    private fun addSingerCheckbox(name: String, isChecked: Boolean) {
        val cb = CheckBox(this).apply {
            text = name
            setTextColor(Color.WHITE)
            this.isChecked = isChecked
            buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#2979FF"))
        }
        singerCheckBoxes.add(cb)
        singersContainer.addView(cb)
    }

    private fun loadSearchOnWebAnimator(query: String) {
        loadSearchOnWeb(query)
    }

    private fun loadSearchOnWeb(query: String) {
        val encoded = android.net.Uri.encode(query)
        when (currentSourceIndex) {
            0 -> webView.loadUrl("https://m.youtube.com/results?search_query=$encoded")
            1 -> webView.loadUrl("https://m.soundcloud.com/search?q=$encoded")
            2 -> webView.loadUrl("https://rutube.ru/search/?query=$encoded")
        }
    }

    private fun setupStorageView() {
        storageContainer.removeAllViews()
        val title = TextView(this).apply {
            text = "Oflayn Music va Download Xotira Fayllari"
            setTextColor(Color.parseColor("#2979FF"))
            textSize = 16f
            setPadding(0, 0, 0, 16)
        }
        storageContainer.addView(title)
    }

    private fun loadOfflineMusic() {
        storageContainer.removeAllViews()
        val title = TextView(this).apply {
            text = "Oflayn Music va Download Xotira Fayllari"
            setTextColor(Color.parseColor("#2979FF"))
            textSize = 16f
            setPadding(0, 0, 0, 16)
        }
        storageContainer.addView(title)

        val audioList = mutableListOf<Pair<String, android.net.Uri>>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.DATA
        )

        val cursor = contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            null
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val dataColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val name = it.getString(titleColumn) ?: "Noma'lum"
                val path = it.getString(dataColumn) ?: ""

                if (path.contains("/Music/") || path.contains("/Download/")) {
                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                    audioList.add(Pair(name, uri))
                }
            }
        }

        if (audioList.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Music yoki Download papkalarida MP3 topilmadi."
                setTextColor(Color.WHITE)
            }
            storageContainer.addView(emptyTv)
        } else {
            for (audio in audioList) {
                val btn = createStyledButton("🎵 ${audio.first}", Color.parseColor("#121826"))
                btn.setOnClickListener {
                    try {
                        mediaPlayer?.stop()
                        mediaPlayer?.release()
                        mediaPlayer = MediaPlayer.create(this, audio.second).apply {
                            start()
                        }
                        Toast.makeText(this, "Oflayn ijro: ${audio.first}", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
                storageContainer.addView(btn, createButtonParams())
            }
        }
    }

    private fun createStyledButton(text: String, bgColor: Int): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setBackgroundColor(bgColor)
            isAllCaps = false
            setPadding(12, 12, 12, 12)
        }
    }

    private fun createButtonParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        ).apply {
            setMargins(4, 4, 4, 4)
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
        countDownTimer?.cancel()
        mediaPlayer?.release()
        webView.destroy()
    }
}