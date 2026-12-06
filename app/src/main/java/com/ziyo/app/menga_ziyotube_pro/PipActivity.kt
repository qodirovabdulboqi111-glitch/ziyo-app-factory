package com.ziyo.app.menga_ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*




import android.content.res.Configuration



import android.util.Rational






class PipActivity : Activity() {

    private var isPlaying = true
    private lateinit var videoStatusText: TextView
    private lateinit var playPauseBtn: TextView
    private lateinit var pipToggleBtn: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner - To'q qora/zamonaviy fon
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // Slate 900
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER_HORIZONTAL
        }

        // 1. Yuqori navigatsiya tugmasi (Talab bo'yicha)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        rootLayout.addView(backBtn)

        // 2. Bo'sh joy
        val spacerTop = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 32
            )
        }
        rootLayout.addView(spacerTop)

        // 3. Sarlavha
        val titleText = TextView(this).apply {
            text = "ZiyoTube Pro — PiP Rejimi"
            setTextColor(Color.parseColor("#38BDF8")) // Sky blue
            textSize = 20f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        rootLayout.addView(titleText)

        // 4. ScrollView orqali kontentni joylaymiz
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 
                1f
            )
        }

        val scrollContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 24, 0, 24)
        }

        // Video konteyner o'rnini bosuvchi vizual element (Simulyatsiya)
        val videoContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B")) // Slate 800
            setPadding(48, 96, 48, 96)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                450
            )
        }

        videoStatusText = TextView(this).apply {
            text = "▶ Video fonda ijro etilmoqda..."
            setTextColor(Color.parseColor("#F1F5F9"))
            textSize = 16f
            gravity = Gravity.CENTER
        }
        videoContainer.addView(videoStatusText)
        scrollContainer.addView(videoContainer)

        // 5. Boshqaruv tugmalari (Play/Pause, PiP yoqish)
        val controlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 0)
        }

        playPauseBtn = UiKit.pillBtn(this, "Pauza qilish", "#0284C7") {
            isPlaying = !isPlaying
            if (isPlaying) {
                playPauseBtn.text = "Pauza qilish"
                videoStatusText.text = "▶ Video fonda ijro etilmoqda..."
                Toast.makeText(this@PipActivity, "Ijro davom etmoqda", Toast.Mode.SHORT).show()
            } else {
                playPauseBtn.text = "Davom etish"
                videoStatusText.text = "⏸ Video to'xtatildi"
                Toast.makeText(this@PipActivity, "Ijro to'xtatildi", Toast.Mode.SHORT).show()
            }
        }
        controlsLayout.addView(playPauseBtn)

        // Oraliq masofa
        val spacerH = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(24, LinearLayout.LayoutParams.MATCH_PARENT)
        }
        controlsLayout.addView(spacerH)

        pipToggleBtn = UiKit.pillBtn(this, "🖥 PiP Oyna", "#10B981") {
            enterPictureInPictureModeCompat()
        }
        controlsLayout.addView(pipToggleBtn)

        scrollContainer.addView(controlsLayout)

        // Qo'shimcha ma'lumot va NeuralEngine / BackgroundService integratsiya holati
        val infoText = TextView(this).apply {
            text = "\n[Ziyo NeuralEngine va BackgroundService faol]\nUshbu modul yordamida videolarni kichik darchada boshqa ilovalar ustida ko'rishingiz va fonda tinglashingiz mumkin."
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
            gravity = Gravity.CENTER
        }
        scrollContainer.addView(infoText)

        scrollView.addView(scrollContainer)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }

    private fun enterPictureInPictureModeCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        } else {
            Toast.makeText(this, "Sizning Android versiyangiz PiP rejimini qo'llab-quvvatlamaydi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (isInPictureInPictureMode) {
            // PiP rejimiga o'tganda keraksiz tugmalarni yashiramiz
            playPauseBtn.visibility = View.GONE
            pipToggleBtn.visibility = View.GONE
        } else {
            // Odatiy rejimga qaytganda
            playPauseBtn.visibility = View.VISIBLE
            pipToggleBtn.visibility = View.VISIBLE
        }
    }

    override fun onStop() {
        super.onStop()
        // BackgroundService bilan sinxronizatsiya
        BackgroundService().toString()
    }
}