package com.ziyo.app.avtomutube

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.exoplayer.ExoPlayer
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var overlayLayout: LinearLayout
    private lateinit var topBarLayout: LinearLayout
    private lateinit var centerBarLayout: LinearLayout
    private lateinit var btnMode: MaterialButton
    private lateinit var btnShuffle: MaterialButton
    private lateinit var btnFavorite: MaterialButton
    private lateinit var btnTimer: MaterialButton
    private lateinit var btnSearch: MaterialButton
    private lateinit var btnMic: MaterialButton

    private lateinit var btnPrev: MaterialButton
    private lateinit var btnPlayPause: MaterialButton
    private lateinit var btnNext: MaterialButton

    private var exoPlayer: ExoPlayer? = null
    private var db: AppDatabase? = null
    private var isAudioOnlyMode = false
    private var currentQuery = "O'zbek xit qo'shiqlar 2026"
    private val handler = Handler(Looper.getMainLooper())
    private var hideOverlayRunnable = Runnable { hideOverlay() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)

        // Start background service to prevent audio cutoff
        startService(Intent(this, BackgroundPlayerService::class.java))
        exoPlayer = StreamEngine.createPlayer(this)
        BackgroundPlayerService.exoPlayerInstance = exoPlayer

        val root = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // WebView for YouTube Mobile
        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            webViewClient = WebViewClient()
            loadUrl("https://m.youtube.com/results?search_query=O'zbek+xit+qo'shiqlar+2026")
        }
        root.addView(webView)

        // Overlay Layout
        overlayLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0x99000000.toInt()) // Semi-transparent
            setPadding(32, 32, 32, 32)
            gravity = android.view.Gravity.CENTER
        }

        // Top Bar inside Overlay
        topBarLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        btnMode = createIconButton("🎬") { toggleMode() }
        btnShuffle = createIconButton("🔀") { playRandomSong() }
        btnFavorite = createIconButton("❤️") { toggleFavorite() }
        btnTimer = createIconButton("⏰") { showTimerDialog() }
        btnSearch = createIconButton("🔍") { showSearchDialog() }
        btnMic = createIconButton("🎤") {
            val intent = Intent(this@MainActivity, ArtistsActivity::class.java)
            startActivityForResult(intent, 1001)
        }

        topBarLayout.addView(btnMode)
        topBarLayout.addView(btnShuffle)
        topBarLayout.addView(btnFavorite)
        topBarLayout.addView(btnTimer)
        topBarLayout.addView(btnSearch)
        topBarLayout.addView(btnMic)
        overlayLayout.addView(topBarLayout)

        // Spacer
        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        overlayLayout.addView(spacer)

        // Center Bar inside Overlay (Playback controls)
        centerBarLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        btnPrev = createIconButton("⏮") { playPrevious() }
        btnPlayPause = createIconButton("⏯") { togglePlayPause() }
        btnNext = createIconButton("⏭") { playNext() }

        centerBarLayout.addView(btnPrev)
        centerBarLayout.addView(btnPlayPause)
        centerBarLayout.addView(btnNext)
        overlayLayout.addView(centerBarLayout)

        root.addView(overlayLayout)
        setContentView(root)

        // WebView touch listener to show overlay
        webView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                showOverlay()
                scheduleHideOverlay()
            }
            false
        }

        scheduleHideOverlay()
        playStream(currentQuery)
    }

    private fun createIconButton(symbol: String, onClick: () -> Unit): MaterialButton {
        return MaterialButton(this).apply {
            text = symbol
            textSize = 20f
            setBackgroundColor(0x55FFFFFF.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(110, 110).apply {
                setMargins(8, 0, 8, 0)
            }
            setOnClickListener {
                onClick()
                if (!isAudioOnlyMode) scheduleHideOverlay()
            }
        }
    }

    private fun showOverlay() {
        overlayLayout.visibility = View.VISIBLE
    }

    private fun hideOverlay() {
        if (!isAudioOnlyMode) {
            overlayLayout.visibility = View.GONE
        }
    }

    private fun scheduleHideOverlay() {
        handler.removeCallbacks(hideOverlayRunnable)
        if (!isAudioOnlyMode) {
            handler.postDelayed(hideOverlayRunnable, 3000)
        }
    }

    private fun toggleMode() {
        isAudioOnlyMode = !isAudioOnlyMode
        if (isAudioOnlyMode) {
            btnMode.text = "🎧"
            overlayLayout.visibility = View.VISIBLE
            handler.removeCallbacks(hideOverlayRunnable)
            Toast.makeText(this, "Klipsiz Audio Rejim (Doimiy ochiq)", Toast.LENGTH_SHORT).show()
        } else {
            btnMode.text = "🎬"
            Toast.makeText(this, "Klip Rejimi (Auto-hide yoqildi)", Toast.LENGTH_SHORT).show()
            scheduleHideOverlay()
        }
    }

    private fun playStream(query: String) {
        currentQuery = query
        CoroutineScope(Dispatchers.Main).launch {
            Toast.makeText(this@MainActivity, "Yuklanmoqda: $query", Toast.LENGTH_SHORT).show()
            val streamUrl = withContext(Dispatchers.IO) {
                StreamEngine.resolveYouTubeAudioUrl(query)
            }
            if (streamUrl != null) {
                val mediaItem = androidx.media3.common.MediaItem.fromUri(streamUrl)
                exoPlayer?.setMediaItem(mediaItem)
                exoPlayer?.prepare()
                exoPlayer?.playWhenReady = true
            } else {
                Toast.makeText(this@MainActivity, "Oqim topilmadi, WebView orqali ochilmoqda", Toast.LENGTH_SHORT).show()
                webView.loadUrl("https://m.youtube.com/results?search_query=" + java.net.URLEncoder.encode(query, "UTF-8"))
            }
        }
    }

    private fun togglePlayPause() {
        exoPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                btnPlayPause.text = "▶"
            } else {
                it.play()
                btnPlayPause.text = "⏸"
            }
        }
    }

    private fun playPrevious() {
        playStream("O'zbek retro xit qo'shiqlar")
    }

    private fun playNext() {
        playStream("O'zbek zamonaviy xit 2026")
    }

    private fun playRandomSong() {
        val randomList = listOf("Konsta xitlar", "Hamdam Sobirov", "Sherali Jo'rayev", "The Weeknd remix")
        playStream(randomList.random())
    }

    private fun toggleFavorite() {
        val url = webView.url ?: currentQuery
        if (db?.isFavorite(url) == true) {
            db?.removeFavorite(url)
            btnFavorite.setTextColor(0xFFFFFFFF.toInt())
            Toast.makeText(this, "Sevimlilardan o'chirildi", Toast.LENGTH_SHORT).show()
        } else {
            db?.addFavorite(currentQuery, url, "General")
            btnFavorite.setTextColor(0xFFFF0000.toInt())
            Toast.makeText(this, "Sevimlilarga qo'shildi!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showTimerDialog() {
        val times = arrayOf("15 daqiqa", "30 daqiqa", "60 daqiqa", "O'chirish")
        AlertDialog.Builder(this)
            .setTitle("⏰ Uyqu taymeri")
            .setItems(times) { _, which ->
                val mins = when (which) {
                    0 -> 15L
                    1 -> 30L
                    2 -> 60L
                    else -> 0L
                }
                if (mins > 0) {
                    handler.postDelayed({
                        exoPlayer?.stop()
                        finish()
                    }, mins * 60 * 1000)
                    Toast.makeText(this, "$mins daqiqadan so'ng o'chadi", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Taymer o'chirildi", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun showSearchDialog() {
        val input = EditText(this).apply {
            hint = "Qo'shiq yoki ijrochi..."
            setTextColor(0xFF000000.toInt())
        }
        AlertDialog.Builder(this)
            .setTitle("🔍 Tezkor qidiruv")
            .setView(input)
            .setPositiveButton("Qidirish") { _, _ ->
                val q = input.text.toString()
                if (q.isNotEmpty()) {
                    playStream(q)
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            data?.getStringExtra("PLAY_QUERY")?.let { query ->
                playStream(query)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // Keep playing in background on focus loss
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(hideOverlayRunnable)
    }
}