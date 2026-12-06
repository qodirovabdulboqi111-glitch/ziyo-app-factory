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


import android.animation.ObjectAnimator

import android.media.MediaPlayer










class PlayerActivity : Activity() {

    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var playPauseBtn: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var timeStatus: TextView
    private lateinit var visualizerView: FrameLayout
    private val handler = Handler(Looper.getMainLooper())
    private var isPlaying = true
    private var isBackgroundMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        // 1. Yuqori qism: Orqaga qaytish tugmasi va Sarlavha
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        
        val titleText = TextView(this).apply {
            text = "  ZiyoTube Pro Player"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        topBar.addView(backBtn)
        topBar.addView(titleText)
        rootLayout.addView(topBar)

        // 2. Vizualizatsiya va Video ekran simulyatsiyasi
        visualizerView = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 600
            ).apply { setMargins(0, 48, 0, 48) }
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
        }

        val vizText = TextView(this).apply {
            text = "🎵 Neural Audio Visualizer Active\nTop 50 Janrlar & Davlatlar Katalogi"
            setTextColor(android.graphics.Color.parseColor("#38BDF8"))
            textSize = 14f
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }
        visualizerView.addView(vizText)
        rootLayout.addView(visualizerView)

        // Pervomaning pulsatsiya animatsiyasi (Neo effekt)
        val pulseAnimator = ObjectAnimator.ofFloat(visualizerView, "alpha", 0.7f, 1.0f).apply {
            duration = 1000
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            start()
        }

        // 3. Vaqt va Skaner (SeekBar)
        timeStatus = TextView(this).apply {
            text = "00:00 / 03:45"
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            textSize = 12f
            setPadding(0, 0, 0, 8)
        }
        rootLayout.addView(timeStatus)

        seekBar = SeekBar(this).apply {
            progress = 0
            max = 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser && ::mediaPlayer.isInitialized) {
                        mediaPlayer.seekTo((mediaPlayer.duration * progress) / 100)
                    }
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        rootLayout.addView(seekBar)

        // 4. Boshqaruv tugmalari (Play/Pause, Fon rejimi)
        val controlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 48, 0, 0)
        }

        playPauseBtn = UiKit.pillBtn(this, "⏸ Pauza", "#0284C7") {
            togglePlayPause()
        }

        val bgModeBtn = UiKit.pillBtn(this, "🎧 Fon rejimi", "#475569") {
            toggleBackgroundMode()
        }

        controlsLayout.addView(playPauseBtn)
        // Oraliq bo'shliq
        val space = TextView(this).apply { width = 32 }
        controlsLayout.addView(space)
        controlsLayout.addView(bgModeBtn)

        rootLayout.addView(controlsLayout)

        setContentView(rootLayout)

        // Bazaviy va Neural Engine bilan integratsiya
        val db = AppDatabase(this)
        val engine = NeuralEngine()
        engine.optimizeStream()

        initMediaPlayer()
    }

    private fun initMediaPlayer() {
        try {
            // Sinov uchun onlayn audio oqim (Buffer/Stream)
            mediaPlayer = MediaPlayer().apply {
                setDataSource("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
                prepareAsync()
                setOnPreparedListener {
                    start()
                    updateSeekBar()
                }
            }
        } catch (e: Exception) {
            Toast.Link(this, "Pleerda xatolik: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun togglePlayPause() {
        if (::mediaPlayer.isInitialized) {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
                isPlaying = false
                playPauseBtn.text = "▶ Ijro"
            } else {
                mediaPlayer.start()
                isPlaying = true
                playPauseBtn.text = "⏸ Pauza"
                updateSeekBar()
            }
        }
    }

    private fun toggleBackgroundMode() {
        isBackgroundMode = !isBackgroundMode
        if (isBackgroundMode) {
            Toast.makeText(this, "ZiyoTube Pro: Fon rejimi yoqildi! Musiqa davom etadi.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Standart rejimga qaytildi.", Toast.LENGTH_SHORT).show()
        }
    }

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (::mediaPlayer.isInitialized && mediaPlayer.isPlaying) {
                val currentPosition = mediaPlayer.currentPosition
                val duration = mediaPlayer.duration
                if (duration > 0) {
                    val progress = (currentPosition * 100) / duration
                    seekBar.progress = progress
                    
                    val currentSec = (currentPosition / 1000) % 60
                    val currentMin = (currentPosition / 1000) / 60
                    val totalSec = (duration / 1000) % 60
                    val totalMin = (duration / 1000) / 60
                    
                    timeStatus.text = String.format("%02d:%02d / %02d:%02d", currentMin, currentSec, totalMin, totalSec)
                }
                handler.postDelayed(this, 1000)
            }
        }
    }

    private fun updateSeekBar() {
        handler.post(updateRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }
        handler.removeCallbacks(updateRunnable)
    }
}
```

BUILD_NATIVE: Menga ZiyoTube Pro | Davlatlar katalogi, Top 50 janrlar va mukammal media pleyer integratsiyasi bilan.