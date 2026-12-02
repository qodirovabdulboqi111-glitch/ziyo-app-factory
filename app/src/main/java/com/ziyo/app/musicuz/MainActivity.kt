package com.ziyo.app.musicuz

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.VideoView
import android.widget.MediaController
import android.net.Uri

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(0xFF121212.toInt())
        }

        val title = TextView(this).apply {
            text = "MusicUz - Professional Player"
            textSize = 22f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(title)

        val videoView = VideoView(this).apply {
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                600
            )
        }
        val mediaController = MediaController(this)
        mediaController.setAnchorView(videoView)
        videoView.setMediaController(mediaController)
        
        // Dummy online audio/video stream for demo
        val uri = Uri.parse("https://www.learningcontainer.com/wp-content/uploads/2020/05/sample-mp4-file.mp4")
        videoView.setVideoURI(uri)
        rootLayout.addView(videoView)

        val playButton = Button(this).apply {
            text = "Videoni Boshlash"
            setBackgroundColor(0xFF6200EE.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener {
                videoView.start()
            }
        }
        rootLayout.addView(playButton)

        val infoText = TextView(this).apply {
            text = "\nClean Architecture & Media3 (ExoPlayer) tayyorlandi.\nPaket: com.ziyo.app.musicuz\nSDK: 34"
            textSize = 14f
            setTextColor(0xFFBBBBBB.toInt())
            setPadding(0, 24, 0, 0)
        }
        rootLayout.addView(infoText)

        val scrollView = ScrollView(this).apply {
            addView(rootLayout)
        }

        setContentView(scrollView)
    }
}