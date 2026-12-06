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










import android.widget.*

class ChannelActivity : Activity() {

    private var isSubscribed = false
    private val subCount = 1_420_000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(0, 0, 0, 0)
        }

        // 1. Yuqori navigatsiya paneli va Orqaga tugmasi
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 48, 32, 24)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }

        val titleText = TextView(this).apply {
            text = "Kanal Profili"
            setTextColor(Color.WHITE)
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setPadding(32, 0, 0, 0)
        }

        topBar.addView(backBtn)
        topBar.addView(titleText)
        root.addView(topBar)

        // Asosiy kontent uchun ScrollView
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 64)
        }

        // 2. Kanal Banner va Avatar qismi
        val bannerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#3B82F6"))
            setPadding(32, 64, 32, 48)
            gravity = Gravity.CENTER
        }

        val avatarView = TextView(this).apply {
            text = "ZP"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#1E293B"))
            // Dumaloq ko'rinish uchun fon
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(160, 160)
        }

        val channelName = TextView(this).apply {
            text = "ZIYO PRIME Official"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 24, 0, 8)
            gravity = Gravity.CENTER
        }

        val subsText = TextView(this).apply {
            text = "Obunachilar: ${formatCount(subCount)}"
            textSize = 14f
            setTextColor(Color.parseColor("#E2E8F0"))
            gravity = Gravity.CENTER
        }

        bannerLayout.addView(avatarView)
        bannerLayout.addView(channelName)
        bannerLayout.addView(subsText)
        contentLayout.addView(bannerLayout)

        // 3. Obuna bo'lish tugmasi
        val subscribeBtn = Button(this).apply {
            text = "Obuna bo'lish"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#EF4444"))
            setTypeface(null, Typeface.BOLD)
            setPadding(32, 24, 32, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 32, 0, 32)
            }
            setOnClickListener {
                isSubscribed = !isSubscribed
                if (isSubscribed) {
                    text = "Obuna bo'lingan ✓"
                    setBackgroundColor(Color.parseColor("#334155"))
                    Toast.makeText(this@ChannelActivity, "Kanalga obuna bo'ldingiz!", Toast.LENGTH_SHORT).show()
                } else {
                    text = "Obuna bo'lish"
                    setBackgroundColor(Color.parseColor("#EF4444"))
                    Toast.makeText(this@ChannelActivity, "Obuna bekor qilindi", Toast.LENGTH_SHORT).show()
                }
            }
        }
}}