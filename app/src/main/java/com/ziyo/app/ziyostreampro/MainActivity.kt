```kotlin
package com.ziyo.app.ziyostreampro

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.launch
import android.os.CountDownTimer

class MainActivity : AppCompatActivity() {
    private lateinit var playerView: PlayerView
    private lateinit var engine: StreamEngine
    private lateinit var db: DatabaseHelper
    private var player: ExoPlayer? = null
    private var isAudioOnly = false
    private var sleepTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        engine = StreamEngine()
        db = DatabaseHelper(this)
        
        player = ExoPlayer.Builder(this).build()

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        
        playerView = PlayerView(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -1)
            useController = false
            this.player = player
        }
        root.addView(playerView)

        val overlay = createOverlay()
        root.addView(overlay)

        setContentView(root)
        
        playVideo("dQw4w9WgXcQ")
    }

    private fun createOverlay(): FrameLayout {
        val overlay = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -1)
            visibility = View.GONE
        }

        val centerBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        
        val btnPrev = Button(this).apply { text = "⏮" }
        val btnPlay = Button(this).apply { 
            text = "⏯" 
            setOnClickListener {
                if (player?.isPlaying == true) player?.pause() else player?.play()
            }
        }
        val btnNext = Button(this).apply { text = "⏭" }
        
        centerBox.addView(btnPrev); centerBox.addView(btnPlay); centerBox.addView(btnNext)
        overlay.addView(centerBox, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(20, 20, 20, 20)
        }
        
        val btnMode = Button(this).apply { text = "🎬" }
        btnMode.setOnClickListener { 
            isAudioOnly = !isAudioOnly
            btnMode.text = if(isAudioOnly) "🎧" else "🎬"
            playerView.visibility = if(isAudioOnly) View.INVISIBLE else View.VISIBLE
        }

        val btnTimer = Button(this).apply { text = "⏰" }
        btnTimer.setOnClickListener { startSleepTimer(30) }

        val btnMic = Button(this).apply { text = "🎤" }
        btnMic.setOnClickListener { showArtistModal() }

        topBar.addView(btnMode); topBar.addView(btnTimer); topBar.addView(btnMic)
        overlay.addView(topBar, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))

        playerView.setOnClickListener {
            overlay.visibility = View.VISIBLE
            overlay.postDelayed({ overlay.visibility = View.GONE }, 3000)
        }

        return overlay
    }

    private fun playVideo(id: String) {
        lifecycleScope.launch {
            val url = engine.getStreamUrl(id)
            url?.let {
                val mediaItem = MediaItem.fromUri(it)
                player?.setMediaItem(mediaItem)
                player?.prepare()
                player?.play()
            }
        }
    }

    private fun startSleepTimer(minutes: Int) {
        sleepTimer?.cancel()
        sleepTimer = object : CountDownTimer(minutes * 60 * 1000L, 1000) {
            override fun onTick(p0: Long) {}
            override fun onFinish() { player?.pause() }
        }.start()
        Toast.makeText(this, "Uyqu taymeri $minutes daqiqaga yoqildi", Toast.LENGTH_SHORT).show()
    }

    private fun showArtistModal() {
        Toast.makeText(this, "TOP 50 va Xonandalar yuklanmoqda...", Toast.LENGTH_SHORT).show()
    }

    override fun onUserLeaveHint() {
        if (!isAudioOnly) enterPictureInPictureMode()
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        sleepTimer?.cancel()
    }
}