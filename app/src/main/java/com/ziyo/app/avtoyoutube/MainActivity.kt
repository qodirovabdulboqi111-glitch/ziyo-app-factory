package com.ziyo.app.avtoyoutube

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible

class MainActivity : AppCompatActivity() {

    private lateinit var rootContainer: FrameLayout
    private lateinit var webView: WebView
    private lateinit var overlayControls: FrameLayout
    private lateinit var audioOnlyCurtain: FrameLayout
    private lateinit var tvNowPlaying: TextView
    private lateinit var btnFavToggle: Button
    private lateinit var btnAudioToggle: Button
    private lateinit var btnPlayPause: TextView
    private lateinit var db: AppDatabase

    private val hideHandler = Handler(Looper.getMainLooper())
    private var isAudioOnlyMode = false
    private var isPlaying = false
    private var sleepTimer: CountDownTimer? = null
    private var sleepTimerSecondsRemaining: Long = 0L

    // 1. Yashirish harakati
    private val hideControlsRunnable = Runnable {
        if (!isAudioOnlyMode && overlayControls.isVisible) {
            overlayControls.animate()
                .alpha(0f)
                .setDuration(350)
                .withEndAction { overlayControls.visibility = View.GONE }
                .start()
        }
    }

    private val catalogLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val url = result.data?.getStringExtra("TARGET_URL")
                ?: result.data?.getStringExtra("selected")
            if (!url.isNullOrEmpty()) {
                webView.loadUrl(url)
                val title = result.data?.getStringExtra("title") ?: "Musiqa ijro etilmoqda"
                updateNowPlaying(title)
            }
        }
    }

    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        applySettingsPreferences()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)

        rootContainer = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0A0E17"))
        }

        // 2. Fon ijrosi uchun maxsus WebView (Window yo'qolsa ham to'xtamaydi)
        webView = object : WebView(this) {
            override fun onWindowVisibilityChanged(visibility: Int) {
                if (visibility != View.GONE) {
                    super.onWindowVisibilityChanged(visibility)
                }
            }
            override fun onPause() {
                // Fon rejimida ijro davom etishi uchun WebView to'xtatilmaydi
            }
        }

        // WebView sozlamalari
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            mediaPlaybackRequiresUserGesture = false
            userAgentString = "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        }

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        // JS -> Kotlin ko'prigi: Play/Pause holati va video o'zgarishini kuzatish
        webView.addJavascriptInterface(MediaJsBridge(), "AndroidMediaBridge")

        webView.webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
                super.onReceivedTitle(view, title)
                val currentUrl = view?.url ?: ""
                if (currentUrl.contains("watch?v=")) {
                    title?.let { updateMediaState(it, currentUrl) }
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                injectOptimizedCssAndJs()
                val currentUrl = url ?: ""
                if (currentUrl.contains("watch?v=")) {
                    val currentTitle = view?.title ?: "YouTube Trek"
                    updateMediaState(currentTitle, currentUrl)
                }
            }

            // YouTube SPA da sahifa qayta yuklanmasdan URL o'zgarganini tutish
            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                super.doUpdateVisitedHistory(view, url, isReload)
                url?.let {
                    if (it.contains("watch?v=")) {
                        val currentTitle = view?.title ?: "YouTube Trek"
                        updateMediaState(currentTitle, it)
                    }
                    updateFavoriteButtonState(it)
                }
                injectOptimizedCssAndJs()
            }
        }

        webView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        rootContainer.addView(webView)

        setupAudioOnlyCurtain()
        setupOverlayControls()

        setContentView(rootContainer)

        // SDK 34 ga mos zamonaviy OnBackPressedCallback
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isAudioOnlyMode) {
                    toggleAudioOnlyMode()
                } else if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        webView.loadUrl("https://m.youtube.com")
        scheduleAutoHide()
    }

    /**
     * 1-tuzatish: WebView teginishlarni yutib yubormasligi uchun
     * hodisalarni Activity darajasida ushlash.
     */
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) {
            if (!overlayControls.isVisible) {
                showControlsOverlay()
            } else {
                scheduleAutoHide()
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun setupAudioOnlyCurtain() {
        audioOnlyCurtain = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0A0E17"))
            visibility = View.GONE
        }

        val curtainCenterLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }

        val tvVinylIcon = TextView(this).apply {
            text = "📻"
            textSize = 64f
            gravity = Gravity.CENTER
        }

        val tvCurtainStatus = TextView(this).apply {
            text = "Klipsiz Audio Rejim Faol\nBatareya va trafik tejalmoqda"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 16f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 16, 0, 0)
        }

        curtainCenterLayout.addView(tvVinylIcon)
        curtainCenterLayout.addView(tvCurtainStatus)
        audioOnlyCurtain.addView(curtainCenterLayout)
        rootContainer.addView(audioOnlyCurtain)
    }

    private fun setupOverlayControls() {
        overlayControls = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#CC0A0E17"))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Tepadagi asboblar paneli
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 7f
            setPadding(12, 36, 12, 12)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
        }

        btnAudioToggle = createBarButton("🎬") {
            toggleAudioOnlyMode()
        }

        // 3-tuzatish: Haqiqiy Shuffle (YouTube'dagi navbatdagi/tavsiya etilgan tasodifiy trekni bosish)
        val btnShuffle = createBarButton("🔀") {
            val shuffleJs = """
                var vids = document.querySelectorAll('ytm-compact-video-renderer a, ytm-video-with-context-renderer a, a[href*="watch?v="]');
                if (vids.length > 0) {
                    var randomIndex = Math.floor(Math.random() * Math.min(vids.length, 10));
                    vids[randomIndex].click();
                } else {
                    var nextBtn = document.querySelector('.ytp-next-button');
                    if (nextBtn) nextBtn.click();
                }
            """.trimIndent()
            executePlayerJs(shuffleJs)
            Toast.makeText(this, "Aralashtirib boshqa trekka o'tildi", Toast.LENGTH_SHORT).show()
            scheduleAutoHide()
        }

        btnFavToggle = createBarButton("🤍") {
            val title = webView.title ?: "YouTube Trek"
            val url = webView.url ?: "https://m.youtube.com"
            val isFav = db.toggleFavorite(title, url, "YouTube")
            btnFavToggle.text = if (isFav) "❤️" else "🤍"
            Toast.makeText(
                this,
                if (isFav) "❤️ Sevimlilarga saqlandi!" else "❌ Sevimlilardan o'chirildi!",
                Toast.LENGTH_SHORT
            ).show()
            scheduleAutoHide()
        }

        val btnTimer = createBarButton("⏰") {
            showSleepTimerMenu()
            scheduleAutoHide()
        }

        val btnSearch = createBarButton("🔍") {
            showDirectSearchDialog()
            scheduleAutoHide()
        }

        val btnCatalog = createBarButton("🎤") {
            val intent = Intent(this, CatalogActivity::class.java)
            catalogLauncher.launch(intent)
            scheduleAutoHide()
        }

        val btnSettings = createBarButton("⚙️") {
            val intent = Intent(this, SettingsActivity::class.java)
            settingsLauncher.launch(intent)
            scheduleAutoHide()
        }

        topBar.addView(btnAudioToggle)
        topBar.addView(btnShuffle)
        topBar.addView(btnFavToggle)
        topBar.addView(btnTimer)
        topBar.addView(btnSearch)
        topBar.addView(btnCatalog)
        topBar.addView(btnSettings)
        overlayControls.addView(topBar)

        // Markaziy ijro boshqaruv tugmalari:  / 
        val centerControls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }

        val btnRewind = TextView(this).apply {
            text = "⏮"
            textSize = 42f
            setTextColor(Color.WHITE)
            setPadding(36, 16, 36, 16)
            setOnClickListener {
                executePlayerJs("const v = document.querySelector('video'); if(v) v.currentTime -= 10;")
                scheduleAutoHide()
            }
        }

        // 4-tuzatish: Play/Pause holati to'g'ri sinxronlanadigan tugma
        btnPlayPause = TextView(this).apply {
            text = "▶️"
            textSize = 56f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(40, 16, 40, 16)
            setOnClickListener {
                executePlayerJs("const v = document.querySelector('video'); if(v) { if (v.paused) v.play(); else v.pause(); }")
                scheduleAutoHide()
            }
        }

        val btnForward = TextView(this).apply {
            text = "⏭"
            textSize = 42f
            setTextColor(Color.WHITE)
            setPadding(36, 16, 36, 16)
            setOnClickListener {
                executePlayerJs("const v = document.querySelector('video'); if(v) v.currentTime += 10;")
                scheduleAutoHide()
            }
        }

        centerControls.addView(btnRewind)
        centerControls.addView(btnPlayPause)
        centerControls.addView(btnForward)
        overlayControls.addView(centerControls)

        // Pastki ma'lumot paneli
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 16, 24, 32)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            )
        }

        tvNowPlaying = TextView(this).apply {
            text = "Avto YouTube Streaming faol"
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 14f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 2
        }

        val tvBrandInfo = TextView(this).apply {
            text = "💎 Ziyo Auto-Player | Tungi Safir | Uzluksiz Audio"
            setTextColor(Color.parseColor("#64748B"))
            textSize = 11f
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 0)
        }

        bottomBar.addView(tvNowPlaying)
        bottomBar.addView(tvBrandInfo)
        overlayControls.addView(bottomBar)

        rootContainer.addView(overlayControls)
    }

    private fun createBarButton(icon: String, onClick: (Button) -> Unit): Button {
        return Button(this).apply {
            text = icon
            textSize = 19f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(0, 12, 0, 12)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick(this) }
        }
    }

    // 9-tuzatish: DOM orqali xavfsiz va xatosiz Audio-Only rejim
    private fun toggleAudioOnlyMode() {
        isAudioOnlyMode = !isAudioOnlyMode
        if (isAudioOnlyMode) {
            btnAudioToggle.text = "🎧"
            audioOnlyCurtain.visibility = View.VISIBLE
            overlayControls.visibility = View.VISIBLE
            overlayControls.alpha = 1f
            hideHandler.removeCallbacks(hideControlsRunnable)
            executePlayerJs("const v = document.querySelector('video'); if(v) { v.style.visibility = 'hidden'; }")
            Toast.makeText(this, "Klipsiz Audio rejim yoqildi (Tejamkorlik)", Toast.LENGTH_SHORT).show()
        } else {
            btnAudioToggle.text = "🎬"
            audioOnlyCurtain.visibility = View.GONE
            executePlayerJs("const v = document.querySelector('video'); if(v) { v.style.visibility = 'visible'; }")
            scheduleAutoHide()
            Toast.makeText(this, "Video rejimi tiklandi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showControlsOverlay() {
        overlayControls.visibility = View.VISIBLE
        overlayControls.animate().alpha(1f).setDuration(250).start()
        scheduleAutoHide()
    }

    private fun scheduleAutoHide() {
        if (!isAudioOnlyMode) {
            hideHandler.removeCallbacks(hideControlsRunnable)
            hideHandler.postDelayed(hideControlsRunnable, 3500)
        }
    }

    // 6-tuzatish: Faqat haqiqiy videolarni bazaga yozish va sarlavhani yangilash
    private fun updateMediaState(title: String, url: String) {
        if (url.contains("watch?v=")) {
            val cleanTitle = title.replace("- YouTube", "").trim()
            updateNowPlaying(cleanTitle)
            db.addHistory(cleanTitle, url)
            updateFavoriteButtonState(url)
        }
    }

    private fun updateNowPlaying(title: String) {
        tvNowPlaying.text = "🎵 $title"
    }

    private fun updateFavoriteButtonState(url: String) {
        val isFav = db.isFavorite(url)
        btnFavToggle.text = if (isFav) "❤️" else "🤍"
    }

    private fun executePlayerJs(script: String) {
        webView.evaluateJavascript(
            "(function() { try { $script } catch(e){} })();",
            null
        )
    }

    // 5-tuzatish: Memory Leak (qayta-qayta interval qo'yilishini) bartaraf etish
    private fun injectOptimizedCssAndJs() {
        val cssRules = """
            header, .ad-container, .ytm-promoted-sparkles-web-renderer,
            .video-ads, .ytp-ad-module, ytd-banner-promo-renderer,
            .player-ads, .masthead-ad-control { display: none !important; opacity: 0 !important; }
            body { background-color: #0A0E17 !important; }
        """.trimIndent().replace("\n", " ")

        val js = """
            var adStyle = document.getElementById('ad-shield-style');
            if (!adStyle) {
                adStyle = document.createElement('style');
                adStyle.id = 'ad-shield-style';
                adStyle.type = 'text/css';
                adStyle.innerHTML = '$cssRules';
                document.head.appendChild(adStyle);
            }

            // Interval faqat 1 marotaba o'rnatiladi
            if (!window.__adShieldActive) {
                window.__adShieldActive = true;
                setInterval(function() {
                    var skipBtn = document.querySelector('.ytp-ad-skip-button, .ytp-ad-skip-button-modern, .ytp-skip-ad-button');
                    if (skipBtn) { skipBtn.click(); }
                    var closeAd = document.querySelector('.ytp-ad-overlay-close-button');
                    if (closeAd) { closeAd.click(); }
                }, 1000);
            }

            // Video hodisalarini Kotlin AndroidMediaBridge ga ulash
            var videoElem = document.querySelector('video');
            if (videoElem && !videoElem.__bridgeAttached) {
                videoElem.__bridgeAttached = true;
                videoElem.addEventListener('play', function() {
                    if (window.AndroidMediaBridge) window.AndroidMediaBridge.onPlaybackStateChanged(true);
                });
                videoElem.addEventListener('pause', function() {
                    if (window.AndroidMediaBridge) window.AndroidMediaBridge.onPlaybackStateChanged(false);
                });
            }
        """.trimIndent()
        executePlayerJs(js)
    }

    private fun showSleepTimerMenu() {
        val popup = PopupMenu(this, overlayControls, Gravity.CENTER)
        popup.menu.add("⏱ 15 daqiqa")
        popup.menu.add("⏱ 30 daqiqa")
        popup.menu.add("⏱ 60 daqiqa")
        if (sleepTimer != null) {
            val mins = (sleepTimerSecondsRemaining / 60) + 1
            popup.menu.add("❌ Taymerni bekor qilish (${mins} daqiqa qoldi)")
        }

        popup.setOnMenuItemClickListener { item ->
            sleepTimer?.cancel()
            when {
                item.title?.contains("15") == true -> startSleepCountdown(15 * 60 * 1000L)
                item.title?.contains("30") == true -> startSleepCountdown(30 * 60 * 1000L)
                item.title?.contains("60") == true -> startSleepCountdown(60 * 60 * 1000L)
                item.title?.contains("bekor") == true -> {
                    sleepTimer = null
                    sleepTimerSecondsRemaining = 0L
                    Toast.makeText(this, "Uyqu taymeri o'chirildi", Toast.LENGTH_SHORT).show()
                }
            }
            true
        }
        popup.show()
    }

    private fun startSleepCountdown(millis: Long) {
        sleepTimer?.cancel()
        sleepTimerSecondsRemaining = millis / 1000
        sleepTimer = object : CountDownTimer(millis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                sleepTimerSecondsRemaining = millisUntilFinished / 1000
            }

            override fun onFinish() {
                executePlayerJs("const v = document.querySelector('video'); if(v) v.pause();")
                sleepTimer = null
                sleepTimerSecondsRemaining = 0L
                Toast.makeText(this@MainActivity, "⏰ Uyqu taymeri yakunlandi: Ijro to'xtatildi", Toast.LENGTH_LONG).show()
            }
        }.start()
        val minutes = millis / (60 * 1000)
        Toast.makeText(this, "Uyqu taymeri yoqildi: $minutes daqiqa", Toast.LENGTH_SHORT).show()
    }

    // 8-tuzatish: Zamonaviy androidx.appcompat.app.AlertDialog
    private fun showDirectSearchDialog() {
        val edtQuery = EditText(this).apply {
            hint = "Ijrochi yoki qo'shiq nomini yozing..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#141C2E"))
                cornerRadius = 14f
                setStroke(2, Color.parseColor("#334155"))
            }
            setPadding(24, 20, 24, 20)
        }

        val container = FrameLayout(this).apply {
            setPadding(36, 20, 36, 12)
            addView(edtQuery)
        }

        AlertDialog.Builder(this)
            .setTitle("🔍 Tezkor Musiqa Qidiruvi")
            .setView(container)
            .setPositiveButton("Qidirish") { _, _ ->
                val q = edtQuery.text.toString().trim()
                if (q.isNotEmpty()) {
                    val encoded = q.replace(" ", "+")
                    webView.loadUrl("https://m.youtube.com/results?search_query=$encoded")
                    updateNowPlaying(q)
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun applySettingsPreferences() {
        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)
        val isAdShieldActive = prefs.getBoolean("ad_shield", true)
        if (isAdShieldActive) {
            injectOptimizedCssAndJs()
        }
    }

    override fun onResume() {
        super.onResume()
        applySettingsPreferences()
    }

    override fun onDestroy() {
        sleepTimer?.cancel()
        hideHandler.removeCallbacks(hideControlsRunnable)
        webView.removeJavascriptInterface("AndroidMediaBridge")
        db.close()
        super.onDestroy()
    }

    /**
     * JavaScript orqali video holatini tinglovchi ko'prik klass
     */
    inner class MediaJsBridge {
        @JavascriptInterface
        fun onPlaybackStateChanged(playing: Boolean) {
            runOnUiThread {
                isPlaying = playing
                btnPlayPause.text = if (playing) "⏸" else "▶️"
            }
        }
    }
}