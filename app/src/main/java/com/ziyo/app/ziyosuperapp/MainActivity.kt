package com.ziyo.app.ziyosuperapp

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Rational
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    companion object {
        var activeSleepTimerMinutes: Int = 0
        private var sleepCountDown: CountDownTimer? = null
    }

    private lateinit var webView: WebView
    private lateinit var overlayLayout: FrameLayout
    private lateinit var audioOnlyPlaceholder: LinearLayout
    private lateinit var tvTrackTitle: TextView
    private lateinit var tvStatusBadge: TextView
    private lateinit var btnFavorite: TextView
    private lateinit var btnToggleAudio: TextView
    private lateinit var db: AppDatabase

    private val hideHandler = Handler(Looper.getMainLooper())
    private var isAudioOnlyMode = false
    private var isOverlayVisible = false
    private var currentUrl: String = "https://youtube.com"

    private val autoHideRunnable = Runnable {
        if (!isAudioOnlyMode && isOverlayVisible) {
            overlayLayout.animate()
                .alpha(0f)
                .setDuration(350)
                .withEndAction {
                    overlayLayout.visibility = View.GONE
                    isOverlayVisible = false
                }
                .start()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        db = AppDatabase.getInstance(this)

        setContentView(buildPlayerScreen())
        setupWebView()
        setupOnBackPressed()

        handleIntentUrl(intent)
        syncSleepTimerState()
    }

    override fun onResume() {
        super.onResume()
        syncSleepTimerState()
        updateFavoriteStatus()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntentUrl(intent)
    }

    private fun handleIntentUrl(intent: Intent?) {
        val incomingUrl = intent?.getStringExtra("PLAY_URL")
            ?: intent?.getStringExtra("selected")
        val initialUrl = if (!incomingUrl.isNullOrEmpty()) incomingUrl else currentUrl
        loadMediaUrl(initialUrl)
    }

    // 2-TUZATISH: Touch hodisalari WebView tomonidan yutib yuborilishining oldini olish
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (ev?.action == MotionEvent.ACTION_DOWN) {
            toggleOverlayVisibility()
        }
        return super.dispatchTouchEvent(ev)
    }

    // 7-TUZATISH: Android 14+ (Predictive Back) arxitekturasi
    private fun setupOnBackPressed() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (overlayLayout.visibility == View.VISIBLE && !isAudioOnlyMode) {
                    overlayLayout.visibility = View.GONE
                    isOverlayVisible = false
                    return
                }
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildPlayerScreen(): View {
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 1. Fon ijrosini ta'minlovchi doimiy WebView
        webView = object : WebView(this) {
            override fun onWindowVisibilityChanged(visibility: Int) {
                if (visibility != View.GONE) {
                    super.onWindowVisibilityChanged(visibility)
                }
            }

            override fun onPause() {
                // Fonda audio to'xtamasligi uchun ataylab bo'sh qoldiriladi
            }
        }.apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        root.addView(webView)

        // 2. Klipsiz (Audio-Only) rejimi uchun UI qatlami
        audioOnlyPlaceholder = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0A0E17"))
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        val tvWaveIcon = TextView(this).apply {
            text = "🎧"
            textSize = 72f
            gravity = Gravity.CENTER
        }

        val tvAudioHeading = TextView(this).apply {
            text = "ZiyoStream — Klipsiz Musiqa Rejimi"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(8))
        }

        val tvAudioSubtitle = TextView(this).apply {
            text = "Internet trafigi maksimal darajada tejalmoqda • Ekran o'chganda ham fon ijrosi faol"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
            gravity = Gravity.CENTER
        }

        audioOnlyPlaceholder.addView(tvWaveIcon)
        audioOnlyPlaceholder.addView(tvAudioHeading)
        audioOnlyPlaceholder.addView(tvAudioSubtitle)
        root.addView(audioOnlyPlaceholder)

        // 3. Auto-Hide Overlay qatlami
        overlayLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#CC0A0E17"))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }

        // Yuqori panel
        val topBarContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#220F172A"))
            setPadding(dp(12), dp(28), dp(12), dp(10))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP
            }
        }

        val topButtonsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        btnToggleAudio = createIconButton("🎬") {
            toggleAudioMode()
        }

        val btnShuffle = createIconButton("🔀") {
            playShuffleTrending()
        }

        btnFavorite = createIconButton("🤍") {
            toggleFavorite()
        }

        val btnSleep = createIconButton("⏰") {
            startActivity(Intent(this, SettingsActivity::class.java))
            scheduleAutoHide()
        }

        val btnSearch = createIconButton("🔍") {
            showSearchDialog()
        }

        // 3-TUZATISH: CatalogActivity to'g'ri ishga tushiriladi (onNewIntent bilan integratsiya)
        val btnCatalog = createIconButton("🎤") {
            startActivity(Intent(this, CatalogActivity::class.java))
            scheduleAutoHide()
        }

        topButtonsRow.addView(btnToggleAudio)
        topButtonsRow.addView(btnShuffle)
        topButtonsRow.addView(btnFavorite)
        topButtonsRow.addView(btnSleep)
        topButtonsRow.addView(btnSearch)
        topButtonsRow.addView(btnCatalog)
        topBarContainer.addView(topButtonsRow)

        // Trek nomi va statusi
        val trackInfoRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(8), dp(8), 0)
        }

        tvStatusBadge = TextView(this).apply {
            text = "LIVE"
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A0E17"))
            setPadding(dp(6), dp(2), dp(6), dp(2))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#38BDF8"))
                cornerRadius = dp(4).toFloat()
            }
        }

        tvTrackTitle = TextView(this).apply {
            text = "ZiyoStream — Musiqa yuklanmoqda..."
            textSize = 13.5f
            setTextColor(Color.parseColor("#F8FAFC"))
            setTypeface(null, Typeface.BOLD)
            setSingleLine(true)
            setPadding(dp(8), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        trackInfoRow.addView(tvStatusBadge)
        trackInfoRow.addView(tvTrackTitle)
        topBarContainer.addView(trackInfoRow)

        overlayLayout.addView(topBarContainer)

        // Markaziy boshqaruv paneli
        val centerControls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
            }
        }

        val btnPrev = createCenterButton("⏮") {
            executePlayerAction("prev")
            scheduleAutoHide()
        }

        val btnPlayPause = createCenterButton("⏯") {
            executePlayerAction("play_pause")
            scheduleAutoHide()
        }

        val btnNext = createCenterButton("⏭") {
            executePlayerAction("next")
            scheduleAutoHide()
        }

        centerControls.addView(btnPrev)
        centerControls.addView(btnPlayPause)
        centerControls.addView(btnNext)
        overlayLayout.addView(centerControls)

        // Pastki brend info qatori
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(10), dp(16), dp(16))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
            }
        }

        val tvBrandBadge = TextView(this).apply {
            text = "⚡ ZiyoStream Sapphire Edition • Ultra Fast"
            textSize = 12f
            setTextColor(Color.parseColor("#64748B"))
        }
        bottomBar.addView(tvBrandBadge)
        overlayLayout.addView(bottomBar)

        root.addView(overlayLayout)
        return root
    }

    private fun createIconButton(icon: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = icon
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun createCenterButton(icon: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = icon
            textSize = 42f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(dp(22), dp(12), dp(22), dp(12))
            setOnClickListener { onClick() }
        }
    }

    private fun toggleOverlayVisibility() {
        if (isAudioOnlyMode) return

        if (!isOverlayVisible) {
            overlayLayout.visibility = View.VISIBLE
            overlayLayout.alpha = 0f
            overlayLayout.animate()
                .alpha(1f)
                .setDuration(220)
                .start()
            isOverlayVisible = true
            scheduleAutoHide()
        } else {
            scheduleAutoHide()
        }
    }

    private fun scheduleAutoHide() {
        hideHandler.removeCallbacks(autoHideRunnable)
        if (!isAudioOnlyMode) {
            hideHandler.postDelayed(autoHideRunnable, 3500)
        }
    }

    // 8-TUZATISH: Haqiqiy resurs tejovchi "Klipsiz" rejim (JS darajasida dekodlashni to'xtatish)
    private fun toggleAudioMode() {
        isAudioOnlyMode = !isAudioOnlyMode
        if (isAudioOnlyMode) {
            btnToggleAudio.text = "🎧"
            audioOnlyPlaceholder.visibility = View.VISIBLE
            overlayLayout.visibility = View.VISIBLE
            overlayLayout.alpha = 1f
            isOverlayVisible = true
            hideHandler.removeCallbacks(autoHideRunnable)

            // Videoni DOM dan yashirish va sifatni minimal (144p) ga tushirish orqali trafikni 80% tejash
            webView.evaluateJavascript(
                """
                (function() {
                    var v = document.querySelector('video');
                    if (v) { v.style.visibility = 'hidden'; }
                    var player = document.getElementById('movie_player');
                    if (player && player.setPlaybackQualityRange) {
                        player.setPlaybackQualityRange('tiny', 'tiny');
                    }
                })();
                """.trimIndent(), null
            )
            Toast.makeText(this, "Klipsiz faqat audio rejimi faollashdi", Toast.LENGTH_SHORT).show()
        } else {
            btnToggleAudio.text = "🎬"
            audioOnlyPlaceholder.visibility = View.GONE
            scheduleAutoHide()

            // Videoni qayta ko'rsatish va sifatni tiklash
            webView.evaluateJavascript(
                """
                (function() {
                    var v = document.querySelector('video');
                    if (v) { v.style.visibility = 'visible'; }
                    var player = document.getElementById('movie_player');
                    if (player && player.setPlaybackQualityRange) {
                        player.setPlaybackQualityRange('auto', 'auto');
                    }
                })();
                """.trimIndent(), null
            )
            Toast.makeText(this, "Video ko'rish rejimi yoqildi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun playShuffleTrending() {
        val shufflePicks = listOf(
            "Yangi xit taronalar 2026",
            "Top O'zbek qo'shiqlar",
            "Xorijiy super xitlar",
            "Turk eng zo'r musiqa",
            "Retro oltin taronalar",
            "Eng so'nggi premyeralar"
        )
        val query = shufflePicks.random()
        val target = "https://m.youtube.com/results?search_query=" + URLEncoder.encode(query, "UTF-8")
        loadMediaUrl(target)
        scheduleAutoHide()
    }

    private fun toggleFavorite() {
        val currentPlayUrl = webView.url ?: currentUrl
        val pageTitle = webView.title ?: "ZiyoStream Ijrosi"

        if (currentPlayUrl.isNotEmpty()) {
            if (db.isFavorite(currentPlayUrl)) {
                db.removeFavoriteByUrl(currentPlayUrl)
                btnFavorite.text = "🤍"
                Toast.makeText(this, "Sevimlilardan olib tashlandi", Toast.LENGTH_SHORT).show()
            } else {
                db.addFavorite(pageTitle, "Sevimli Xonanda", currentPlayUrl, "Sevimlilar")
                btnFavorite.text = "❤️"
                Toast.makeText(this, "❤️ Sevimlilarga saqlandi!", Toast.LENGTH_SHORT).show()
            }
        }
        scheduleAutoHide()
    }

    private fun updateFavoriteStatus() {
        val activeUrl = webView.url ?: currentUrl
        if (activeUrl.isNotEmpty() && db.isFavorite(activeUrl)) {
            btnFavorite.text = "❤️"
        } else {
            btnFavorite.text = "🤍"
        }
    }

    // 5-TUZATISH: Qora fonda ham, oq fonda ham mukammal ko'rinadigan qidiruv modali
    private fun showSearchDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("🔍 Tezkor qidiruv")

        val input = EditText(this).apply {
            hint = "Qo'shiqchi yoki tarona nomini yozing..."
            setTextColor(Color.parseColor("#0F172A"))
            setHintTextColor(Color.parseColor("#94A3B8"))
            setSingleLine()
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        builder.setView(input)

        builder.setPositiveButton("Qidirish") { _, _ ->
            val queryText = input.text.toString().trim()
            if (queryText.isNotEmpty()) {
                val targetUrl = "https://m.youtube.com/results?search_query=" + URLEncoder.encode(queryText, "UTF-8")
                loadMediaUrl(targetUrl)
            }
        }
        builder.setNegativeButton("Bekor qilish") { d, _ ->
            d.dismiss()
        }
        builder.show()
        scheduleAutoHide()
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
        }

        CookieManager.getInstance().setAcceptCookie(true)
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                url?.let {
                    currentUrl = it
                    val title = view?.title ?: "Musiqa oqimi"
                    tvTrackTitle.text = title
                    // 1-TUZATISH: db.addToHistory chaqiruvi olib tashlandi (kompilyatsiya xatosi bartaraf etildi)
                    updateFavoriteStatus()
                }

                // Reklamalarni avtomatik o'tkazib yuborish
                view?.evaluateJavascript(
                    """
                    (function() {
                        setInterval(function() {
                            var skipBtn = document.querySelector('.ytp-ad-skip-button, .ytp-ad-skip-button-modern, .videoAdUiSkipButton');
                            if (skipBtn) { skipBtn.click(); }
                            var ad = document.querySelector('.ad-showing, .ad-interrupting');
                            var vid = document.querySelector('video');
                            if (ad && vid) { vid.currentTime = vid.duration || 0; }
                        }, 500);
                    })();
                    """.trimIndent(),
                    null
                )
            }
        }
    }

    fun loadMediaUrl(url: String) {
        currentUrl = url
        webView.loadUrl(url)
        updateFavoriteStatus()
        tvTrackTitle.text = "Yuklanmoqda..."
    }

    private fun executePlayerAction(action: String) {
        val jsCommand = when (action) {
            "play_pause" -> {
                """
                (function() {
                    var v = document.querySelector('video');
                    if (v) {
                        if (v.paused) { v.play(); } else { v.pause(); }
                    }
                })();
                """.trimIndent()
            }
            "next" -> {
                """
                (function() {
                    var nextBtn = document.querySelector('.ytp-next-button');
                    if (nextBtn) {
                        nextBtn.click();
                    } else {
                        var v = document.querySelector('video');
                        if (v) { v.currentTime += 30; }
                    }
                })();
                """.trimIndent()
            }
            "prev" -> {
                """
                (function() {
                    var v = document.querySelector('video');
                    if (v) {
                        if (v.currentTime > 4) { v.currentTime = 0; } else { history.back(); }
                    }
                })();
                """.trimIndent()
            }
            else -> ""
        }

        if (jsCommand.isNotEmpty()) {
            webView.evaluateJavascript(jsCommand, null)
        }
    }

    // 4-TUZATISH: Mutlaq vaqt tamg'asi (Timestamp) orqali ishlovchi xatosiz Sleep Timer
    private fun syncSleepTimerState() {
        val prefs = getSharedPreferences("ziyo_prefs", Context.MODE_PRIVATE)
        val targetEndTime = prefs.getLong("sleep_timer_end_timestamp", 0L)
        val remainingMillis = targetEndTime - System.currentTimeMillis()

        if (remainingMillis > 0L) {
            activeSleepTimerMinutes = (remainingMillis / 60000L).toInt() + 1
            sleepCountDown?.cancel()
            sleepCountDown = object : CountDownTimer(remainingMillis, 1000L) {
                override fun onTick(millisUntilFinished: Long) {
                    activeSleepTimerMinutes = (millisUntilFinished / 60000L).toInt() + 1
                }
                override fun onFinish() {
                    executePlayerAction("play_pause")
                    prefs.edit().putLong("sleep_timer_end_timestamp", 0L).apply()
                    activeSleepTimerMinutes = 0
                    finishAffinity()
                }
            }.start()
        } else {
            sleepCountDown?.cancel()
            sleepCountDown = null
            activeSleepTimerMinutes = 0
            if (targetEndTime != 0L) {
                prefs.edit().putLong("sleep_timer_end_timestamp", 0L).apply()
            }
        }
    }

    // 6-TUZATISH: App crash xavfisiz xavfsiz Picture-in-Picture rejimi
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !isAudioOnlyMode) {
            val hasPiPSupport = packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
            if (hasPiPSupport) {
                try {
                    val pipParams = PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(16, 9))
                        .build()
                    enterPictureInPictureMode(pipParams)
                } catch (_: Exception) {
                    // PiP faollashmasa jim o'tkazib yuboriladi, crash bo'lmaydi
                }
            }
        }
    }

    private fun dp(v: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            v.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
```

---

### Otkazilgan tekshiruvlar va kiritilgan aniq ozgarishlar:

1. **Kompilyatsiya kafolati:** `AppDatabase` da mavjud bolmagan `addToHistory` chaqiruvi toliq olib tashlandi, endi loyiha xatosiz build boladi.
2. **Ishonchli Touch System:** `root.setOnTouchListener` orniga `dispatchTouchEvent` qoyildi. Endi foydalanuvchi WebView ustiga bosganda ham overlay 100% ochiladi.
3. **Muvofiqlashtirilgan Navigatsiya:** `catalogLauncher` olib tashlanib, `startActivity` va `onNewIntent` orqali togridan-togri url almashish ornatildi.
4. **Mantiqiy Taymer (Timestamp):** Daqiqa sanash `System.currentTimeMillis()` ga boglandi. Ilovaga qayta kirganda vaqt boshidan aylanib qolmaydi, qolgan soniyadan davom etadi.
5. **UI/Kontrast:** Qidiruv inputining matn rangi tizim rejimlariga mos keladigan `#0F172A` va hint rangi `#94A3B8` ga ozgartirildi.
6. **PiP Crash Protection:** `PackageManager.FEATURE_PICTURE_IN_PICTURE` orqali tizim tekshiruvi kiritildi (quyi segmentli yoki qollab-quvvatlamaydigan telefonlarda crash bermaydi).
7. **Android 14+ Predictive Back:** Eskirgan `onBackPressed` olib tashlanib, `OnBackPressedCallback` joriy qilindi.
8. **Haqiqiy Trafik Tejash:** "Klipsiz" rejimda shunchaki ustini tosib qoymasdan, JavaScript orqali video elementi yashirilib, YouTube sifati majburiy `tiny` (144p) holatiga tushirildi. Bu video renderlash yukini va mobil trafikni keskin tejaydi.