package com.ziyo.app.ziyostream_pro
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
import android.util.TypedValue
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var overlayPanel: LinearLayout
    private val hideHandler = Handler(Looper.getMainLooper())
    private var isOverlayVisible = true

    private val hideRunnable = Runnable {
        fadeOutOverlay()
    }

    // 3-BAND: Zamonaviy Activity Result API (Eskirgan onActivityResult o'rniga)
    private val catalogLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val query = result.data?.getStringExtra("SELECTED_QUERY")
            if (!query.isNullOrEmpty()) {
                // Tanlangan qo'shiq yoki kontentni YouTube'da qidirish
                val encodedQuery = URLEncoder.encode(query, "UTF-8")
                webView.loadUrl("https://www.youtube.com/results?search_query=$encodedQuery")
            }
        }
        resetHideTimer()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0A0E17")
        window.navigationBarColor = Color.parseColor("#0A0E17")

        val rootLayout = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0A0E17"))
        }

        // 1. WEBVIEW SETUP (Qora ekran oldi olingan va Media qoidalariga mos)
        webView = object : WebView(this) {
            override fun onWindowVisibilityChanged(visibility: Int) {
                if (visibility != View.GONE) {
                    super.onWindowVisibilityChanged(visibility)
                }
            }
            override fun onPause() {
                // Fon ijrosini to'xtatib qo'ymaslik uchun bo'sh qoldiriladi
            }
        }.apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = false
                userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            }
            
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            loadUrl("https://youtube.com")
        }

        // 4-BAND: Touch conflict yechimi (GestureDetector orqali xavfsiz boshqaruv)
        val gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                showOverlay()
                return false
            }
        })

        webView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false // Veb-sahifaning o'ziga xos touch hodisalarini to'sib qo'ymaslik uchun false qaytariladi
        }

        // 2. AUTO-HIDE OVERLAY PANEL (Tungi Safir #CC0A0E17 dizayni)
        overlayPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#CC0A0E17"))
            setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = android.view.Gravity.TOP
            }
        }

        // 6-BAND: Hardcoded piksellar o'rniga DPI ga moslashuvchi dpToPx yordamchi funksiyasi
        val buttonHeight = dpToPx(44)
        val mediaButtonWidth = dpToPx(56)

        // Teng kenglikdagi 6 ta belgili tugmalar qatori
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 6f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val buttonsSymbols = listOf("🎬", "🔀", "❤️", "⏰", "🔍", "🎤")
        for (symbol in buttonsSymbols) {
            val btn = MaterialButton(this).apply {
                text = symbol
                setTextColor(Color.parseColor("#FFFFFF"))
                setBackgroundColor(Color.parseColor("#1B2236"))
                textSize = 14f
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(0, buttonHeight, 1f).apply {
                    setMargins(dpToPx(4), dpToPx(4), dpToPx(4), dpToPx(4))
                }
                setOnClickListener {
                    resetHideTimer()
                    when (symbol) {
                        "🎤", "🎬", "🔀", "❤️", "🔍" -> {
                            // 1 & 2-BANDLAR: Paket nomlari bir xillashtirildi (com.ziyo.app.ziyostream_pro)
                            val intent = Intent(this@MainActivity, CatalogActivity::class.java)
                            catalogLauncher.launch(intent)
                        }
                        "⚙️", "⏰" -> {
                            val intent = Intent(this@MainActivity, SettingsActivity::class.java)
                            startActivity(intent)
                        }
                        else -> {}
                    }
                }
            }
            topRow.addView(btn)
        }

        // Markazdagi Media boshqaruv tugmalari
        val centerMediaRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER
            setPadding(0, dpToPx(12), 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val mediaControls = listOf("⏮", "⏯", "⏭")
        for (control in mediaControls) {
            val mBtn = MaterialButton(this).apply {
                text = control
                setTextColor(Color.parseColor("#00F0FF"))
                setBackgroundColor(Color.parseColor("#121826"))
                textSize = 18f
                layoutParams = LinearLayout.LayoutParams(mediaButtonWidth, buttonHeight).apply {
                    setMargins(dpToPx(8), 0, dpToPx(8), 0)
                }
                setOnClickListener { 
                    resetHideTimer()
                    when(control) {
                        "⏯" -> webView.evaluateJavascript("document.querySelector('video').paused ? document.querySelector('video').play() : document.querySelector('video').pause();", null)
                        "⏮" -> webView.evaluateJavascript("document.querySelector('video').currentTime -= 10;", null)
                        "⏭" -> webView.evaluateJavascript("document.querySelector('video').currentTime += 10;", null)
                    }
                }
            }
            centerMediaRow.addView(mBtn)
        }

        overlayPanel.addView(topRow)
        overlayPanel.addView(centerMediaRow)

        rootLayout.addView(webView)
        rootLayout.addView(overlayPanel)

        setContentView(rootLayout)

        startHideTimer()
    }

    private fun startHideTimer() {
        hideHandler.removeCallbacks(hideRunnable)
        hideHandler.postDelayed(hideRunnable, 3500) // 3.5 soniyadan keyin yashirish
    }

    private fun resetHideTimer() {
        showOverlay()
        startHideTimer()
    }

    private fun showOverlay() {
        if (!isOverlayVisible) {
            overlayPanel.animate().alpha(1f).setDuration(200).start()
            overlayPanel.visibility = View.VISIBLE
            isOverlayVisible = true
        }
        startHideTimer()
    }

    private fun fadeOutOverlay() {
        overlayPanel.animate().alpha(0f).setDuration(400).withEndAction {
            overlayPanel.visibility = View.GONE
        }.start()
        isOverlayVisible = false
    }

    // 6-BAND uchun yordamchi funksiya: DP ni Px ga to'g'ri o'girish
    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    // 5-BAND: Memory Leak oldini olish uchun Handler xotiradan tozalanadi
    override fun onDestroy() {
        super.onDestroy()
        hideHandler.removeCallbacksAndMessages(null)
        webView.destroy()
    }
}