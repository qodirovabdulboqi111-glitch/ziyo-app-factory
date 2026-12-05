package com.ziyo.app.avtotube
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import android.annotation.SuppressLint







import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient




import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var overlayPanel: LinearLayout
    private val hideHandler = Handler(Looper.getMainLooper())
    private var isAudioOnlyMode = false
    private var isPlaying = true

    private val hideRunnable = Runnable {
        if (!isAudioOnlyMode) {
            overlayPanel.animate().alpha(0f).setDuration(300).withEndAction {
                overlayPanel.visibility = View.GONE
            }.start()
        }
    }

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0A0E17"))
        }

        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        rootLayout.addView(webView)

        overlayPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#CC0A0E17"))
            setPadding(24, 24, 24, 24)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = android.view.Gravity.BOTTOM
            }
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val btnMode = createStyledButton("🎬/🎧 Mode")
        val btnShuffle = createStyledButton("🔀 Aralashtir")
        val btnFav = createStyledButton("❤️ Sevimli")
        
        topRow.addView(btnMode)
        topRow.addView(btnShuffle)
        topRow.addView(btnFav)
        overlayPanel.addView(topRow)

        val middleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 12 }
        }

        val btnTimer = createStyledButton("⏰ Timer")
        val btnSearch = createStyledButton("🔍 Qidiruv")
        val btnCatalog = createStyledButton("🎤 Katalog")
        val btnSettings = createStyledButton("⚙️ Sozlama")

        middleRow.addView(btnTimer)
        middleRow.addView(btnSearch)
        middleRow.addView(btnCatalog)
        middleRow.addView(btnSettings)
        overlayPanel.addView(middleRow)

        val mediaRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
        }

        val btnPrev = createStyledButton("⏮")
        val btnPlayPause = createStyledButton("⏸")
        val btnNext = createStyledButton("⏭")

        mediaRow.addView(btnPrev)
        mediaRow.addView(btnPlayPause)
        mediaRow.addView(btnNext)
        overlayPanel.addView(mediaRow)

        rootLayout.addView(overlayPanel)
        setContentView(rootLayout)

        setupWebView()
        setupListeners(btnMode, btnShuffle, btnFav, btnTimer, btnSearch, btnCatalog, btnSettings, btnPrev, btnPlayPause, btnNext)

        rootLayout.setOnTouchListener { _, _ ->
            if (isAudioOnlyMode) {
                return@setOnTouchListener false
            }
            showOverlayPanel()
            resetHideTimer()
            false
        }

        resetHideTimer()
    }

    private fun createStyledButton(textStr: String): Button {
        return Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = 4
                marginStart = 4
            }
            text = textStr
            setTextColor(Color.WHITE)
            textSize = 12f
            setBackgroundColor(Color.parseColor("#1B263B"))
            setPadding(8, 16, 8, 16)
        }
    }

    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            mediaPlaybackRequiresUserGesture = false
            userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        }
        
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        
        webView.setBackgroundColor(Color.parseColor("#0A0E17"))
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                view?.evaluateJavascript("javascript:(function() { document.body.style.backgroundColor='#0A0E17'; })()", null)
            }
        }
        webView.loadUrl("https://youtube.com")
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        hideHandler.removeCallbacksAndMessages(null)
        webView.destroy()
        super.onDestroy()
    }

    private fun setupListeners(
        btnMode: Button, btnShuffle: Button, btnFav: Button,
        btnTimer: Button, btnSearch: Button, btnCatalog: Button, btnSettings: Button,
        btnPrev: Button, btnPlayPause: Button, btnNext: Button
    ) {
        btnMode.setOnClickListener {
            isAudioOnlyMode = !isAudioOnlyMode
            val modeStr = if (isAudioOnlyMode) "🎧 Audio Klipsiz rejim (Panel doimiy ochiq)" else "🎬 Video rejim (Auto-hide)"
            Toast.makeText(this, modeStr, Toast.LENGTH_SHORT).show()
            if (isAudioOnlyMode) {
                showOverlayPanel()
                hideHandler.removeCallbacks(hideRunnable)
            } else {
                resetHideTimer()
            }
        }

        btnShuffle.setOnClickListener {
            Toast.makeText(this, "🔀 Aralashtirib ijro yoqildi", Toast.LENGTH_SHORT).show()
        }

        btnFav.setOnClickListener {
            Toast.makeText(this, "❤️ Sevimlilarga qo'shildi", Toast.LENGTH_SHORT).show()
        }

        btnTimer.setOnClickListener {
            Toast.makeText(this, "⏰ Uyqu taymer o'rnatildi (30 min)", Toast.LENGTH_SHORT).show()
        }

        btnSearch.setOnClickListener {
            webView.loadUrl("https://www.youtube.com/results?search_query=Tungi+Safir+Music")
        }

        btnCatalog.setOnClickListener {
            try {
                val intent = Intent(this, Class.forName("com.ziyo.app.avtotube.CatalogActivity"))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "CatalogActivity topilmadi!", Toast.LENGTH_SHORT).show()
            }
        }

        btnSettings.setOnClickListener {
            try {
                val intent = Intent(this, Class.forName("com.ziyo.app.avtotube.SettingsActivity"))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "SettingsActivity topilmadi!", Toast.LENGTH_SHORT).show()
            }
        }

        btnPrev.setOnClickListener {
            webView.evaluateJavascript("document.querySelector('.video-stream')?.currentTime = 0;", null)
            Toast.makeText(this, "⏮ Boshidan boshlandi", Toast.LENGTH_SHORT).show()
        }

        btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            val script = if (isPlaying) {
                "document.querySelector('video')?.play();"
            } else {
                "document.querySelector('video')?.pause();"
            }
            webView.evaluateJavascript(script, null)
            btnPlayPause.text = if (isPlaying) "⏸" else "▶"
            Toast.makeText(this, if (isPlaying) "Ijro etilmoqda" else "Pauza", Toast.LENGTH_SHORT).show()
        }

        btnNext.setOnClickListener {
            webView.evaluateJavascript("document.querySelector('.ytp-next-button')?.click();", null)
            Toast.makeText(this, "⏭ Keyingi trek", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showOverlayPanel() {
        overlayPanel.visibility = View.VISIBLE
        overlayPanel.animate().alpha(1f).setDuration(200).start()
    }

    private fun resetHideTimer() {
        if (isAudioOnlyMode) return
        hideHandler.removeCallbacks(hideRunnable)
        hideHandler.postDelayed(hideRunnable, 3500)
    }
}