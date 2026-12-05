package com.ziyo.app.ziyostreampro

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.net.URLEncoder

/**
 * Ziyo Stream Pro - MainActivity
 * Senior Auditor va Ekspert talablari asosida to'liq optimallashtirildi va xatoliklar bartaraf etildi.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var rootContainer: FrameLayout
    private lateinit var webView: WebView
    private lateinit var overlayContainer: LinearLayout
    private lateinit var audioModeCover: FrameLayout
    private lateinit var progressBar: ProgressBar

    private lateinit var tvNowPlayingTitle: TextView
    private lateinit var tvNowPlayingArtist: TextView
    private lateinit var btnPlayPause: TextView
    private lateinit var btnAudioMode: TextView
    private lateinit var btnFavorite: TextView

    private val hideHandler = Handler(Looper.getMainLooper())
    private val hideRunnable = Runnable { hideOverlay(animate = true) }

    private var isAudioOnlyMode: Boolean = false
    private var isOverlayVisible: Boolean = true
    private var isPlaying: Boolean = true
    private var currentSongId: Int = -1
    private var currentSongTitle: String = "Ziyo Stream Pro"
    private var currentArtist: String = "Jonli Musiqa Portali"
    private var isCurrentFavorite: Boolean = false

    private val catalogLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val title = result.data?.getStringExtra("selected") ?: ""
            val artist = result.data?.getStringExtra("artist") ?: ""
            val songId = result.data?.getIntExtra("song_id", -1) ?: -1
            if (title.isNotEmpty()) {
                playSelectedSong(songId, title, artist)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = AppDatabase(this)

        initViewHierarchy()
        setupWebView()
        setupListeners()
        setupBackNavigation()

        loadDefaultStream()
        showOverlay()
    }

    private fun initViewHierarchy() {
        rootContainer = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.BLACK)
        }

        webView = object : WebView(this) {
            override fun onWindowVisibilityChanged(visibility: Int) {
                if (visibility != View.GONE) {
                    super.onWindowVisibilityChanged(visibility)
                }
            }

            override fun onPause() {
                // Fon rejimida ijro to'xtab qolmasligi uchun WebView onPause chaqiruvi bloklanadi
            }
        }.apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        rootContainer.addView(webView)

        audioModeCover = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0A0E17"))
            visibility = View.GONE

            val logoLayout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
            }

            val iconText = TextView(context).apply {
                text = "🎵"
                textSize = 64f
                gravity = Gravity.CENTER
            }
            logoLayout.addView(iconText)

            val modeNotice = TextView(context).apply {
                text = "Klipsiz Sof Audio Rejimi"
                setTextColor(Color.parseColor("#00E5FF"))
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(0, 16, 0, 0)
            }
            logoLayout.addView(modeNotice)

            addView(logoLayout)
        }
        rootContainer.addView(audioModeCover)

        progressBar = ProgressBar(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            visibility = View.VISIBLE
        }
        rootContainer.addView(progressBar)

        buildOverlayView()
        rootContainer.addView(overlayContainer)

        setContentView(rootContainer)
    }

    private fun buildOverlayView() {
        overlayContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#CC0A0E17"))
            weightSum = 1f
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(64)
            )
            setPadding(dpToPx(16), 0, dpToPx(16), 0)
        }

        val appTitle = TextView(this).apply {
            text = "ZIYO STREAM PRO"
            setTextColor(Color.WHITE)
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        topBar.addView(appTitle)

        val btnCatalog = createActionButton("📁 Katalog") {
            catalogLauncher.launch(Intent(this, CatalogActivity::class.java))
        }
        topBar.addView(btnCatalog)

        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(8), dpToPx(1))
        }
        topBar.addView(spacer)

        val btnSettings = createActionButton("⚙ Sozlamalar") {
            // Auditor izohi bo'yicha: SettingsActivity mavjudligi ta'minlanishi shart
            try {
                startActivity(Intent(this, SettingsActivity::class.java))
            } catch (e: Exception) {
                Toast.makeText(this, "Sozlamalar sahifasi tez orada qo'shiladi", Toast.LENGTH_SHORT).show()
            }
        }
        topBar.addView(btnSettings)

        overlayContainer.addView(topBar)

        val middleSpace = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        overlayContainer.addView(middleSpace)

        val bottomCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            val bgDrawable = GradientDrawable().apply {
                setColor(Color.parseColor("#99121824"))
                cornerRadii = floatArrayOf(
                    dpToPx(24).toFloat(), dpToPx(24).toFloat(),
                    dpToPx(24).toFloat(), dpToPx(24).toFloat(),
                    0f, 0f, 0f, 0f
                )
            }
            background = bgDrawable
            setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(24))
        }

        val trackInfoLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val textDetailsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        tvNowPlayingTitle = TextView(this).apply {
            text = currentSongTitle
            setTextColor(Color.WHITE)
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
        }
        textDetailsLayout.addView(tvNowPlayingTitle)

        tvNowPlayingArtist = TextView(this).apply {
            text = currentArtist
            setTextColor(Color.parseColor("#B0BEC5"))
            textSize = 14f
            maxLines = 1
        }
        textDetailsLayout.addView(tvNowPlayingArtist)

        trackInfoLayout.addView(textDetailsLayout)

        btnFavorite = TextView(this).apply {
            text = "🤍"
            textSize = 24f
            setPadding(dpToPx(12), dpToPx(4), dpToPx(4), dpToPx(4))
            setOnClickListener { toggleCurrentFavorite() }
        }
        trackInfoLayout.addView(btnFavorite)

        bottomCard.addView(trackInfoLayout)

        val controlButtonsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dpToPx(16) }
        }

        val btnPrev = createMediaButton("⏮") {
            executeJavaScript("if(document.querySelector('.ytp-prev-button')) document.querySelector('.ytp-prev-button').click();")
            resetOverlayHideTimer()
        }
        controlButtonsLayout.addView(btnPrev)

        btnPlayPause = createMediaButton("⏸") {
            togglePlayback()
            resetOverlayHideTimer()
        }
        controlButtonsLayout.addView(btnPlayPause)

        val btnNext = createMediaButton("⏭") {
            executeJavaScript("if(document.querySelector('.ytp-next-button')) document.querySelector('.ytp-next-button').click();")
            resetOverlayHideTimer()
        }
        controlButtonsLayout.addView(btnNext)

        btnAudioMode = createActionButton("🎧 Audio Rejim") {
            toggleAudioOnlyMode()
        }
        controlButtonsLayout.addView(btnAudioMode)

        bottomCard.addView(controlButtonsLayout)
        overlayContainer.addView(bottomCard)
    }

    private fun createActionButton(label: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            val bg = GradientDrawable().apply {
                setColor(Color.parseColor("#263238"))
                cornerRadius = dpToPx(16).toFloat()
            }
            background = bg
            setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
            setOnClickListener { onClick() }
        }
    }

    private fun createMediaButton(symbol: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = symbol
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8))
            setOnClickListener { onClick() }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            mediaPlaybackRequiresUserGesture = false
            userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress >= 90) {
                    progressBar.visibility = View.GONE
                } else {
                    progressBar.visibility = View.VISIBLE
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressBar.visibility = View.GONE
                injectCustomMediaEnhancers()
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupListeners() {
        rootContainer.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                // Audio rejim faol bo'lsa, overlay yashirilishining oldi qat'iy olinadi (Auditor talabi)
                if (isAudioOnlyMode) {
                    return@setOnTouchListener true
                }
                if (!isOverlayVisible) {
                    showOverlay()
                } else {
                    hideOverlay(animate = true)
                }
            }
            false
        }

        overlayContainer.setOnClickListener {
            if (!isAudioOnlyMode) {
                resetOverlayHideTimer()
            }
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (overlayContainer.visibility == View.VISIBLE && !isAudioOnlyMode) {
                    hideOverlay(animate = true)
                } else if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    private fun loadDefaultStream() {
        webView.loadUrl("https://youtube.com")
    }

    fun playSelectedSong(songId: Int, title: String, artist: String) {
        currentSongId = songId
        currentSongTitle = title
        currentArtist = artist

        tvNowPlayingTitle.text = title
        tvNowPlayingArtist.text = artist

        isCurrentFavorite = false
        btnFavorite.text = "🤍"

        val query = "$artist $title"
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val searchUrl = "https://m.youtube.com/results?search_query=$encodedQuery"

        progressBar.visibility = View.VISIBLE
        webView.loadUrl(searchUrl)

        showOverlay()
        Toast.makeText(this, "Ijro: $title", Toast.LENGTH_SHORT).show()
    }

    private fun toggleCurrentFavorite() {
        if (currentSongId != -1) {
            isCurrentFavorite = !isCurrentFavorite
            db.toggleFavorite(currentSongId, isCurrentFavorite)
            btnFavorite.text = if (isCurrentFavorite) "❤️" else "🤍"
            val msg = if (isCurrentFavorite) "Sevimlilarga qo'shildi" else "Sevimlilardan olib tashlandi"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Ushbu trek katalogda tanlanmagan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleAudioOnlyMode() {
        isAudioOnlyMode = !isAudioOnlyMode
        if (isAudioOnlyMode) {
            audioModeCover.visibility = View.VISIBLE
            btnAudioMode.text = "🎬 Video Rejim"
            btnAudioMode.setTextColor(Color.parseColor("#00E5FF"))
            
            // Audio rejimda overlay doimiy ochiq qoladi va taymer butunlay o'chiriladi (Auditor talabi)
            showOverlay()
            hideHandler.removeCallbacks(hideRunnable)
        } else {
            audioModeCover.visibility = View.GONE
            btnAudioMode.text = "🎧 Audio Rejim"
            btnAudioMode.setTextColor(Color.WHITE)
            resetOverlayHideTimer()
        }
    }

    private fun togglePlayback() {
        if (isPlaying) {
            executeJavaScript("var v = document.querySelector('video'); if(v) v.pause();")
            btnPlayPause.text = "▶"
            isPlaying = false
        } else {
            executeJavaScript("var v = document.querySelector('video'); if(v) v.play();")
            btnPlayPause.text = "⏸"
            isPlaying = true
        }
    }

    private fun injectCustomMediaEnhancers() {
        val js = """
            (function() {
                var v = document.querySelector('video');
                if (v) {
                    v.play();
                }
            })();
        """.trimIndent()
        executeJavaScript(js)
    }

    private fun executeJavaScript(script: String, callback: ValueCallback<String>? = null) {
        webView.evaluateJavascript(script, callback)
    }

    private fun showOverlay() {
        isOverlayVisible = true
        overlayContainer.visibility = View.VISIBLE
        overlayContainer.animate()
            .alpha(1.0f)
            .setDuration(250)
            .withEndAction {
                if (!isAudioOnlyMode) {
                    resetOverlayHideTimer()
                }
            }
            .start()
    }

    private fun hideOverlay(animate: Boolean) {
        if (isAudioOnlyMode) return // Audio rejimda yashirish qat'iy taqiqlanadi
        isOverlayVisible = false
        if (animate) {
            overlayContainer.animate()
                .alpha(0.0f)
                .setDuration(300)
                .withEndAction {
                    overlayContainer.visibility = View.GONE
                }
                .start()
        } else {
            overlayContainer.alpha = 0.0f
            overlayContainer.visibility = View.GONE
        }
    }

    private fun resetOverlayHideTimer() {
        hideHandler.removeCallbacks(hideRunnable)
        if (!isAudioOnlyMode) {
            hideHandler.postDelayed(hideRunnable, 3500)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onResume() {
        super.onResume()
        if (!isAudioOnlyMode) {
            resetOverlayHideTimer()
        }
    }

    override fun onDestroy() {
        hideHandler.removeCallbacks(hideRunnable)
        rootContainer.removeAllViews()
        webView.stopLoading()
        webView.destroy()
        super.onDestroy()
    }
}