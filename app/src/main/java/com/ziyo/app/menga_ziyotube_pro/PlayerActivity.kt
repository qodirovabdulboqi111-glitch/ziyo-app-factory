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









import android.media.MediaPlayer











import androidx.core.app.NotificationCompat

class PlayerActivity : Activity() {

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    private lateinit var titleView: TextView
    private lateinit var playPauseBtn: TextView
    private lateinit var statusView: TextView

    companion object {
        var currentVideoTitle: String = "ZiyoTube Pro - Premium Media"
        var currentVideoUrl: String = "https://www.w3schools.com/html/mov_bbb.mp4"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviyfon
            setPadding(32, 32, 32, 32)
        }

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // 1. Orqaga qaytish tugmasi (UiKit yordamida)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            stopService(Intent(this, BackgroundPlayerService::class.java))
            finish()
        }
        contentLayout.addView(backBtn)

        // Bo'sh joy
        contentLayout.addView(View(this).apply { 
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 24) 
        })

        // 2. Sarlavha
        titleView = TextView(this).apply {
            text = currentVideoTitle
            textSize = 20f
            setTextColor(Color.WHITE
            setPadding(0, 16, 0, 16)
        }
        contentLayout.addView(titleView)

        // 3. Status
        statusView = TextView(this).apply {
            text = "Holat: To'xtatilgan"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
        }
        contentLayout.addView(statusView)

        // 4. Boshqaruv tugmalari (Play/Pause, Fon rejimi)
        val controlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 24, 0, 24)
        }

        playPauseBtn = UiKit.pillBtn(this, "▶ IJRO ETISH", "#2563EB") {
            togglePlayback()
        }
        controlsLayout.addView(playPauseBtn)

        val bgModeBtn = UiKit.pillBtn(this, "🎧 FONDA ESHITISH", "#059669") {
            startForegroundService()
        }
        controlsLayout.addView(bgModeBtn)

        contentLayout.addView(controlsLayout)

        // 5. Davlatlar CheckBox katalogi
        val countriesLabel = TextView(this).apply {
            text = "🌍 Davlatlar Katalogi:"
            textSize = 16f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 24, 0, 12)
        }
        contentLayout.addView(countriesLabel)

        val countries = listOf("O'zbekiston 🇺🇿", "AQSh 🇺🇸", "Janubiy Koreya 🇰🇷", "Yaponiya 🇯🇵", "Turkiya 🇹🇷")
        for (country in countries) {
            val cb = CheckBox(this).apply {
                text = country
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#38BDF8"))
                setOnCheckedChangeListenervolumn@ { _, isChecked ->
                    if (isChecked) {
                        Toast.makeText(this@PlayerActivity, "$country katalogi tanlandi", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            contentLayout.addView(cb)
        }

        // 6. Top 50 Janrlar
        val genresLabel = TextView(this).apply {
            text = "🔥 Top Janrlar (50 ta):"
            textSize = 16f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 32, 0, 12)
        }
        contentLayout.addView(genresLabel)

        val genres = listOf("Lo-Fi HipHop", "Cyberpunk Synthwave", "Uzbek National", "Deep House", "Classical Piano", "Rock Anthems")
        for (genre in genres) {
            val genreView = TextView(this).apply {
                text = "🎵 $genre Top-Hits"
                textSize = 14f
                setTextColor(Color.parseColor("#E2E8F0"))
                setPadding(16, 16, 16, 16)
                setBackgroundColor(Color.parseColor("#1E293B"))
                setOnClickListener {
                    Toast.makeText(this@PlayerActivity, "Tanlandi: $genre", Toast.LENGTH_SHORT).show()
                }
            }
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 0, 0, 8)
            genreView.layoutParams = params
            contentLayout.addView(genreView)
        }

        scroll.addView(contentLayout)
        rootLayout.addView(scroll)
        setContentView(rootLayout)

        // MediaPlayer initsializatsiyasi
        initMediaPlayer()
    }

    private fun initMediaPlayer() {
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(currentVideoUrl)
                prepareAsync()
                setOnPreparedListener {
                    statusView.text = "Holat: Tayyor"
                }
            }
        } catch (e: Exception) {
            statusView.text = "Xatolik: ${e.localizedMessage}"
        }
    }

    private fun togglePlayback() {
        mediaPlayer?.let {
            if (isPlaying) {
                it.pause()
                isPlaying = false
                playPauseBtn.text = "▶ IJRO ETISH"
                statusView.text = "Holat
}}}}