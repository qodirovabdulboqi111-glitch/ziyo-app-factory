package com.ziyo.app.ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import android.annotation.SuppressLint





import android.graphics.drawable.GradientDrawable



import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue




import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient










import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var webViewContainer: FrameLayout
    private lateinit var webView: WebView
    private lateinit var overlayView: LinearLayout
    private lateinit var overlayTitle: TextView
    private lateinit var searchInput: EditText
    private lateinit var recordsContainer: LinearLayout
    private lateinit var statsCountTv: TextView
    private lateinit var statsCategoryTv: TextView
    private lateinit var btnAudioToggle: Button

    private val handler = Handler(Looper.getMainLooper())
    private val dbExecutor = Executors.newSingleThreadExecutor()
    private var hideOverlayRunnable: Runnable? = null
    private var searchDebounceRunnable: Runnable? = null

    private var currentFilterCategory = "Hammasi"
    private var currentSearchQuery = ""
    private var isAudioOnlyMode = false

    private val countries = arrayOf("O'zbekiston", "Rossiya", "AQSH", "Turkiya", "Koreya", "Hindiston", "Qozog'iston")
    private val selectedCountries = BooleanArray(countries.size) { false }
    private val genres = listOf("Pop", "Rap", "Estrada", "Rok", "Club", "Klassika")

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = AppDatabase(this)
        db.seedIfEmpty()

        setupOnBackPressed()

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val displayMetrics = resources.displayMetrics
        val playerHeight = (displayMetrics.heightPixels * 0.46).toInt()

        webViewContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                playerHeight
            )
            setBackgroundColor(Color.BLACK)
        }

        webView = object : WebView(this) {
            override fun onWindowVisibilityChanged(visibility: Int) {
                if (visibility != View.GONE) {
                    super.onWindowVisibilityChanged(visibility)
                }
            }
            override fun onPause() {}
        }.apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = false
                userAgentString = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            }
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    view?.title?.let { t ->
                        if (t.isNotBlank() && !t.contains("YouTube", ignoreCase = true)) {
                            overlayTitle.text = t
                        }
                    }
                }
            }
        }

        CookieManager.getInstance().let {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        webView.loadUrl("https://youtube.com")

        overlayView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#E60A0E17"))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
            setPadding(dp(16), dp(16), dp(16), dp(16))
            isClickable = true
            isFocusable = true
        }

        overlayTitle = TextView(this).apply {
            text = "ZIYO TUBE PRO - Jonli Ijro"
            setTextColor(Color.WHITE)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
        }

        val overlayBtns = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val btnPrev = createStyledButton("⏮ -10s", "#1F2937") {
            executeSafeJs("try { var v = document.querySelector('video'); if(v) v.currentTime -= 10; } catch(e){}")
            if (!isAudioOnlyMode) scheduleOverlayHide()
        }
        val btnPlayPause = createStyledButton("⏯ Play/Pause", "#E50914") {
            executeSafeJs("try { var v = document.querySelector('video'); if(v){ v.paused ? v.play() : v.pause(); } } catch(e){}")
            if (!isAudioOnlyMode) scheduleOverlayHide()
        }
        val btnNext = createStyledButton("+10s ⏭", "#1F2937") {
            executeSafeJs("try { var v = document.querySelector('video'); if(v) v.currentTime += 10; } catch(e){}")
            if (!isAudioOnlyMode) scheduleOverlayHide()
        }

        overlayBtns.addView(btnPrev)
        overlayBtns.addView(btnPlayPause)
        overlayBtns.addView(btnNext)

        btnAudioToggle = createStyledButton("🎧 Klipsiz Audio Rejim: O'chiq", "#374151") {
            toggleAudioMode()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
        }

        overlayView.addView(overlayTitle)
        overlayView.addView(overlayBtns)
        overlayView.addView(btnAudioToggle)

        webViewContainer.addView(webView)
        webViewContainer.addView(overlayView)
        rootLayout.addView(webViewContainer)

        val contentScrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
            isFillViewport = true
        }

        val contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val statsCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = createCardDrawable("#161F30", "#2D3748", dp(12))
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            weightSum = 2.0f
        }

        statsCountTv = TextView(this).apply {
            text = "Yuklangan: 0 ta"
            setTextColor(Color.parseColor("#60A5FA"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }

        statsCategoryTv = TextView(this).apply {
            text = "Kategoriya: Hammasi"
            setTextColor(Color.parseColor("#34D399"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }

        statsCard.addView(statsCountTv)
        statsCard.addView(statsCategoryTv)
        contentContainer.addView(statsCard)

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            gravity = Gravity.CENTER_VERTICAL
        }

        searchInput = EditText(this).apply {
            hint = "Bazada yoki YouTube'da qidirish..."
            setHintTextColor(Color.parseColor("#6B7280"))
            setTextColor(Color.WHITE)
            textSize = 14f
            background = createCardDrawable("#1F2937", "#374151", dp(8))
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                marginEnd = dp(8)
            }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    searchDebounceRunnable?.let { handler.removeCallbacks(it) }
                    searchDebounceRunnable = Runnable {
                        currentSearchQuery = s?.toString()?.trim() ?: ""
                        refreshListAsync()
                    }
                    handler.postDelayed(searchDebounceRunnable!!, 250)
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }

        val searchBtn = createStyledButton("YouTube 🔍", "#E50914") {
            val q = searchInput.text.toString().trim()
            if (q.isNotEmpty()) {
                playInWebView("https://m.youtube.com/results?search_query=" + URLEncoder.encode(q, "UTF-8"))
            } else {
                Toast.makeText(this, "Izlash uchun so'z kiriting!", Toast.LENGTH_SHORT).show()
            }
        }

        searchRow.addView(searchInput)
        searchRow.addView(searchBtn)
        contentContainer.addView(searchRow)

        val quickActionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            weightSum = 3.0f
        }

        val btnCountriesDialog = createStyledButton("🌍 Davlatlar", "#2563EB") { showCountryMultiChoiceDialog() }.apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1.0f).apply { marginEnd = dp(4) }
        }
        val btnGenresDialog = createStyledButton("🎵 Janrlar", "#7C3AED") { showGenreDialog() }.apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1.0f).apply {
                marginStart = dp(2)
                marginEnd = dp(4)
            }
        }
        val btnFavDialog = createStyledButton("❤️ Tanlangan", "#DB2777") {
            currentFilterCategory = "Sevimlilar"
            statsCategoryTv.text = "Kategoriya: Sevimlilar"
            refreshListAsync()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1.0f).apply { marginStart = dp(2) }
        }

        quickActionRow.addView(btnCountriesDialog)
        quickActionRow.addView(btnGenresDialog)
        quickActionRow.addView(btnFavDialog)
        contentContainer.addView(quickActionRow)

        val categoriesScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
        }

        val categoriesBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val mainCategories = listOf("Hammasi", "O'zbek", "Xorij", "Turk", "Rus", "Sevimlilar")
        for (cat in mainCategories) {
            val chip = TextView(this).apply {
                text = cat
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                background = createCardDrawable("#1F2937", "#4B5563", dp(16))
                setPadding(dp(14), dp(8), dp(14), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(6) }
                setOnClickListener {
                    currentFilterCategory = cat
                    statsCategoryTv.text = "Kategoriya: $cat"
                    refreshListAsync()
                }
            }
            categoriesBar.addView(chip)
        }
        categoriesScroll.addView(categoriesBar)
        contentContainer.addView(categoriesScroll)

        recordsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        contentContainer.addView(recordsContainer)
        contentScrollView.addView(contentContainer)
        rootLayout.addView(contentScrollView)

        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.parseColor("#0F172A"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val btnAddRecord = Button(this).apply {
            text = "➕ Ro'yxatga Yangi Qo'shish"
            setTextColor(Color.WHITE)
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            background = createCardDrawable("#10B981", "#059669", dp(8))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(44)
            )
            setOnClickListener { showAddRecordDialog() }
        }
        bottomBar.addView(btnAddRecord)
        rootLayout.addView(bottomBar)

        setContentView(rootLayout)
        refreshListAsync()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_UP) {
            val viewRect = Rect()
            webViewContainer.getGlobalVisibleRect(viewRect)
            if (viewRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                if (overlayView.visibility == View.GONE) {
                    showOverlayTemporarily()
                } else if (!isAudioOnlyMode) {
                    val overlayRect = Rect()
                    overlayView.getGlobalVisibleRect(overlayRect)
                    if (overlayRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                        val handledByChild = super.dispatchTouchEvent(ev)
                        if (!handledByChild) {
                            toggleOverlay()
                        }
                        return handledByChild
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun toggleAudioMode() {
        isAudioOnlyMode = !isAudioOnlyMode
        if (isAudioOnlyMode) {
            hideOverlayRunnable?.let { handler.removeCallbacks(it) }
            overlayView.visibility = View.VISIBLE
            btnAudioToggle.text = "🎧 Klipsiz Audio Rejim: YONIQ"
            btnAudioToggle.background = createCardDrawable("#059669", "#10B981", dp(6))
            Toast.makeText(this, "Klipsiz Audio rejim yoqildi (Pleyer doim ochiq)", Toast.LENGTH_SHORT).show()
        } else {
            btnAudioToggle.text = "🎧 Klipsiz Audio Rejim: O'chiq"
            btnAudioToggle.background = createCardDrawable("#374151", "#4B5563", dp(6))
            scheduleOverlayHide()
            Toast.makeText(this, "Video rejimi tiklandi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun playInWebView(url: String) {
        val targetUrl = if (url.startsWith("http://") || url.startsWith("https://")) {
            url
        } else {
            "https://m.youtube.com/results?search_query=" + URLEncoder.encode(url, "UTF-8")
        }
        webView.loadUrl(targetUrl)
        overlayTitle.text = "Yuklanmoqda: $url"
        if (!isAudioOnlyMode) {
            showOverlayTemporarily()
        }
    }

    private fun toggleOverlay() {
        if (isAudioOnlyMode) return
        if (overlayView.visibility == View.VISIBLE) {
            overlayView.visibility = View.GONE
            hideOverlayRunnable?.let { handler.removeCallbacks(it) }
        } else {
            showOverlayTemporarily()
        }
    }

    private fun showOverlayTemporarily() {
        overlayView.visibility = View.VISIBLE
        if (!isAudioOnlyMode) {
            scheduleOverlayHide()
        }
    }

    private fun scheduleOverlayHide() {
        if (isAudioOnlyMode) return
        hideOverlayRunnable?.let { handler.removeCallbacks(it) }
        hideOverlayRunnable = Runnable {
            if (!isAudioOnlyMode) {
                overlayView.visibility = View.GONE
            }
        }
        handler.postDelayed(hideOverlayRunnable!!, 3500)
    }

    private fun executeSafeJs(script: String) {
        webView.evaluateJavascript(script, null)
    }

    private fun showCountryMultiChoiceDialog() {
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("🌍 Davlatlar (Bir yoki bir nechta tanlang)")
            .setMultiChoiceItems(countries, selectedCountries) { _: DialogInterface, which: Int, isChecked: Boolean ->
                selectedCountries[which] = isChecked
            }
            .setPositiveButton("Top 50 Izlash") { _: DialogInterface, _: Int ->
                val chosen = mutableListOf<String>()
                for (i in countries.indices) {
                    if (selectedCountries[i]) chosen.add(countries[i])
                }
                if (chosen.isNotEmpty()) {
                    val query = chosen.joinToString(" ") + " Top 50 yangi musiqa"
                    playInWebView(query)
                    Toast.makeText(this, "${chosen.joinToString(", ")} yuklanmoqda...", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Hech bo'lmaganda bitta davlatni tanlang!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Yopish", null)
            .show()
    }

    private fun showGenreDialog() {
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("🎵 Top Janrlar")
            .setItems(genres.toTypedArray()) { _: DialogInterface, which: Int ->
                val genre = genres[which]
                val query = "Top 50 $genre hit songs"
                playInWebView(query)
                Toast.makeText(this, "$genre Top-50 ochilmoqda...", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Yopish", null)
            .show()
    }

    private fun refreshListAsync() {
        dbExecutor.execute {
            val allRecords = db.getAllRecords(currentSearchQuery)
            val filteredList = if (currentFilterCategory == "Hammasi") {
                allRecords
            } else {
                allRecords.filter { it.category.equals(currentFilterCategory, ignoreCase = true) }
            }

            handler.post {
                renderRecordsList(filteredList)
            }
        }
    }

    private fun renderRecordsList(list: List<ZiyoRecord>) {
        recordsContainer.removeAllViews()
        statsCountTv.text = "Yuklangan: ${list.size} ta"

        if (list.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Hech qanday qo'shiq topilmadi.\n'+ Ro'yxatga Yangi Qo'shish' orqali qo'shing!"
                setTextColor(Color.parseColor("#9CA3AF"))
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(dp(20), dp(30), dp(20), dp(30))
            }
            recordsContainer.addView(emptyTv)
            return
        }

        for (record in list) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                background = createCardDrawable("#1E293B", "#334155", dp(10))
                setPadding(dp(12), dp(10), dp(12), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
                gravity = Gravity.CENTER_VERTICAL
            }

            val iconTv = TextView(this).apply {
                text = "▶️"
                textSize = 18f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(10) }
            }

            val infoLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
            }

            val titleTv = TextView(this).apply {
                text = record.title
                setTextColor(Color.WHITE)
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
            }

            val subtitleTv = TextView(this).apply {
                text = "${record.subtitle} • [${record.category}]"
                setTextColor(Color.parseColor("#94A3B8"))
                textSize = 11f
            }

            infoLayout.addView(titleTv)
            infoLayout.addView(subtitleTv)

            val actionsLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val infoBtn = Button(this).apply {
                text = "ℹ️"
                textSize = 12f
                setTextColor(Color.WHITE)
                background = createCardDrawable("#374151", "#4B5563", dp(6))
                layoutParams = LinearLayout.LayoutParams(dp(36), dp(34)).apply { marginEnd = dp(4) }
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(record.title)
                        .setMessage("Muallif / Tavsif: ${record.subtitle}\nKategoriya: ${record.category}\nSana: ${record.dateStr}")
                        .setPositiveButton("IJRO QILISH") { _: DialogInterface, _: Int ->
                            playInWebView("${record.title} ${record.subtitle}")
                        }
                        .setNegativeButton("Yopish", null)
                        .show()
                }
            }

            val delBtn = Button(this).apply {
                text = "🗑"
                textSize = 12f
                setTextColor(Color.parseColor("#EF4444"))
                background = createCardDrawable("#374151", "#4B5563", dp(6))
                layoutParams = LinearLayout.LayoutParams(dp(36), dp(34))
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle("O'chirish")
                        .setMessage("'${record.title}' o'chirilsinmi?")
                        .setPositiveButton("Ha") { _: DialogInterface, _: Int ->
                            dbExecutor.execute {
                                db.deleteRecord(record.id)
                                refreshListAsync()
                            }
                            Toast.makeText(this@MainActivity, "O'chirildi!", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Bekor qilish", null)
                        .show()
                }
            }

            actionsLayout.addView(infoBtn)
            actionsLayout.addView(delBtn)

            card.addView(iconTv)
            card.addView(infoLayout)
            card.addView(actionsLayout)

            card.setOnClickListener {
                playInWebView("${record.title} ${record.subtitle}")
                Toast.makeText(this, "${record.title} boshlanmoqda...", Toast.LENGTH_SHORT).show()
            }

            recordsContainer.addView(card)
        }
    }

    private fun showAddRecordDialog() {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(10))
        }

        val titleInput = EditText(this).apply {
            hint = "Qo'shiq nomi"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }

        val authorInput = EditText(this).apply {
            hint = "Ijrochi / Izoh"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }

        val categorySpinner = Spinner(this).apply {
            val categories = arrayOf("O'zbek", "Xorij", "Turk", "Rus", "Sevimlilar")
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, categories)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }

        dialogLayout.addView(titleInput)
        dialogLayout.addView(authorInput)
        dialogLayout.addView(categorySpinner)

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("➕ Yangi Qo'shish")
            .setView(dialogLayout)
            .setPositiveButton("Saqlash") { _: DialogInterface, _: Int ->
                val title = titleInput.text.toString().trim()
                val author = authorInput.text.toString().trim()
                val cat = categorySpinner.selectedItem.toString()

                if (title.isNotEmpty()) {
                    val dateStr = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                    dbExecutor.execute {
                        db.addRecord(title, author.ifEmpty { "Noma'lum" }, cat, 1.0, dateStr)
                        refreshListAsync()
                    }
                    Toast.makeText(this, "Muvaffaqiyatli saqlandi!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Qo'shiq nomini kiritish majburiy!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun createStyledButton(text: String, hexColor: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            background = createCardDrawable(hexColor, "#FFFFFF", dp(6), 0)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            setOnClickListener { onClick() }
        }
    }

    private fun createCardDrawable(bgColorHex: String, strokeColorHex: String, cornerRadius: Int, strokeWidth: Int = 1): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(bgColorHex))
            setStroke(dp(strokeWidth), Color.parseColor(strokeColorHex))
            this.cornerRadius = cornerRadius.toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    private fun setupOnBackPressed() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onDestroy() {
        hideOverlayRunnable?.let { handler.removeCallbacks(it) }
        searchDebounceRunnable?.let { handler.removeCallbacks(it) }
        dbExecutor.shutdown()
        webView.destroy()
        super.onDestroy()
    }
}