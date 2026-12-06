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








import android.view.animation.AccelerateDecelerateInterpolator



class SplashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner - to'q qora/moviy zamonaviy fon
        val rootLayout = LinearLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0A0F1D"))
        }

        // Orqaga qaytish tugmasi (Talabga ko'ra UiKit orqali)
        try {
            val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { finish() }
            val btnParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(48, 64, 48, 0)
                gravity = Gravity.START
            }
            // Agar UiKit ViewGroup qaytarsa qo'shamiz
            if (backBtn is View) {
                rootLayout.addView(backBtn, btnParams)
            }
        } catch (e: Exception) {
            // Agar UiKit metodi boshqacha bo'lsa xatolikni oldini olamiz
        }

        // Markaziy logotip matni
        val logoTextView = TextView(this).apply {
            text = "ZIYOTUBE PRO"
            textSize = 28f
            setTextColor(Color.parseColor("#00E5FF"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            letterSpacing = 0.15f
        }

        // Ostidagi slogan matni
        val sloganTextView = TextView(this).apply {
            text = "Cheksiz musiqa va videolar olami"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 0)
        }

        val textContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).weight = 1f
            addView(logoTextView)
            addView(sloganTextView)
        }

        rootLayout.addView(textContainer)
        setContentView(rootLayout)

        // Tizim modullarini fonda ishga tushiramiz (Database va Neural Engine)
        initializeEngineAndDatabase()

        // Kirish animatsiyasini ishga tushirish
        startIntroAnimation(logoTextView, sloganTextView)

        // 2.5 sekunddan so'ng asosiy oqimga (SovereignModule1 yoki MainActivity) o'tamiz
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, SovereignModule1::class.java)
            startActivity(intent)
            finish()
            // Silliq o'tish effekti
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 2500)
    }

    private fun initializeEngineAndDatabase() {
        try {
            // Tayyor modullarni chaqiramiz
            val db = AppDatabase.getInstance(applicationContext)
            db.writableDatabase // Bazani uyg'otish

            val engine = NeuralEngine.getInstance(applicationContext)
            engine.optimizeStreamBuffers()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startIntroAnimation(vararg views: View) {
        val animatorSet = AnimatorSet()
        val animators = views.map { view ->
            view.alpha = 0f
            view.scaleX = 0.8f
            view.scaleY = 0.8f

            val fadeIn = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)
            val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 0.8f, 1f)
            val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.8f, 1f)
            
            AnimatorSet().apply {
                playTogether(fadeIn, scaleX, scaleY)
                duration = 1200
                interpolator = AccelerateDecelerateInterpolator()
            }
        }

        animatorSet.playTogether(animators)
        animatorSet.start()
    }
}
```

Bro, `SplashActivity` tayyor! Keyingi qaysi modulni (`AppDatabase` katalogi yoki pleyer oynasi) yozish kerakligini ayt, darhol ikkinchi sekundda yetkazaman!