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


import android.animation.AnimatorSet
import android.animation.ObjectAnimator









class SplashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner va dizayn (To'q zamonaviy ZiyoTube Pro uslubi)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0F172A")) // Slate 900
            setPadding(32, 32, 32, 32)
        }

        // Orqaga qaytish tugmasi (Talabga ko'ra UiKit orqali)
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        val backParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.START
            setMargins(16, 16, 0, 0)
        }
        rootLayout.addView(backButton, backParams)

        // Markaziy brending qismi uchun konteyner
        val centerContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        // Logotip o'rniga zamonaviy matnli belgi
        val logoTextView = TextView(this).apply {
            text = "▶"
            textSize = 64f
            setTextColor(Color.parseColor("#EF4444")) // YouTube qizili
            gravity = Gravity.CENTER
        }

        // Ilova nomi: ZiyoTube Pro
        val titleTextView = TextView(this).apply {
            text = "ZiyoTube Pro"
            textSize = 32f
            setTextColor(Color.parseColor("#F8FAFC"))
            gravity = Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 24, 0, 8)
        }

        // Slogan / Tavsif
> "Fondagi ijro, Davlatlar va Top 50 Janrlar katalogi"
        val subtitleTextView = TextView(this).apply {
            text = "Mukammal Media Pleyeri • ZIYO PRIME"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            gravity = Gravity.CENTER
        }

        centerContainer.addView(logoTextView)
        centerContainer.addView(titleTextView)
        centerContainer.addView(subtitleTextView)
        rootLayout.addView(centerContainer)

        setContentView(rootLayout)

        // Silliq animatsiyalar to'plami (Fade in va Scale)
        logoTextView.alpha = 0f
        logoTextView.scaleX = 0.5f
        logoTextView.scaleY = 0.5f

        titleTextView.alpha = 0f
        subtitleTextView.alpha = 0f

        val fadeInLogo = ObjectAnimator.ofFloat(logoTextView, "alpha", 0f, 1f).setDuration(800)
        val scaleXLogo = ObjectAnimator.ofFloat(logoTextView, "scaleX", 0.5f, 1f).setDuration(800)
        val scaleYLogo = ObjectAnimator.ofFloat(logoTextView, "scaleY", 0.5f, 1f).setDuration(800)

        val fadeInTitle = ObjectAnimator.ofFloat(titleTextView, "alpha", 0f, 1f).setDuration(600)
        val fadeInSubtitle = ObjectAnimator.ofFloat(subtitleTextView, "alpha", 0f, 1f).setDuration(600)

        val animatorSet = AnimatorSet().apply {
            playTogether(fadeInLogo, scaleXLogo, scaleYLogo)
            play(fadeInTitle).after(400)
            play(fadeInSubtitle).after(600)
        }
        animatorSet.start()

        // Ma'lumotlar bazasi va NeuralEngine tayyorgarligi (Fon rejimida yuklash simulyatsiyasi)
        val db = AppDatabase.getInstance(this)
        NeuralEngine.warmUp(this)

        // 2.5 sekunddan so'ng asosiy ekranga o'tish
        Handler(Looper.getMainLooper()).postDelayed({
            // Keyingi faollikka o'tish (MainActivity ga yo'naltirish)
            // Val intent = Intent(this, MainActivity::class.java)
            // startActivity(intent)
            finish()
        }, 2500)
    }
}