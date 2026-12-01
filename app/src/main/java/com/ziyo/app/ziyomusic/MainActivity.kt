package com.ziyo.app.ziyomusic

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.File

class MainActivity : Activity() {

    private lateinit var layoutMain: LinearLayout
    private lateinit var tvTitle: TextView
    private lateinit var videoView: VideoView
    private lateinit var btnPlay: Button
    private lateinit var btnBackground: Button
    private lateinit var btnDownload: Button
    private lateinit var lvVideos: ListView
    private lateinit var bottomNav: LinearLayout
    
    private var mediaPlayer: MediaPlayer? = null
    private val videoList = arrayOf(
        "ZiyoMusic Intro - Pro Version",
        "Android SDK 34 Tutorial",
        "Clean Architecture in Kotlin",
        "Background Play Demo",
        "Material Design 3 UI"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        layoutMain = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
        }

        // Top Title
        tvTitle = TextView(this).apply {
            text = "Janatube (ZiyoMusic Pro)"
            textSize = 20f
            setTextColor(Color.WHITE
            setPadding(30, 30, 30, 30)
            gravity = Gravity.CENTER
        }
        layoutMain.addView(tvTitle)

        // Video View simulation
        videoView = VideoView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                500
            )
            setBackgroundColor(Color.BLACK)
        }
        layoutMain.addView(videoView)

        // Action Buttons
        val btnLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 10)
        }

        btnPlay = Button(this).apply {
            text = "Tomosha qilish"
            setOnClickListener { 
                Toast.makeText(this@MainActivity, "Onlayn ijro etilmoqda...", Toast.LENGTH_SHORT).show()
            }
        }

        btnBackground = Button(this).apply {
            text = "Fon rejimi"
            setOnClickListener {
                Toast.makeText(this@MainActivity, "Fon rejimi faollashdi (Background Play)", Toast.LENGTH_SHORT).show()
            }
        }

        btnDownload = Button(this).apply {
            text = "Yuklab olish"
            setOnClickListener {
                Toast.makeText(this@MainActivity, "WorkManager: Yuklash boshlandi...", Toast.LENGTH_SHORT).show()
            }
        }

        btnLayout.addView(btnPlay)
        btnLayout.addView(btnBackground)
        btnLayout.addView(btnDownload)
        layoutMain.addView(btnLayout)

        // Video List (Room cache simulated)
        lvVideos = ListView(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, videoList)
            setOnItemClickListener { _, _, position, _ ->
                tvTitle.text = videoList[position]
                Toast.makeText(this@MainActivity, "Tanlandi: ${videoList[position]}", Toast.LENGTH_SHORT).show()
            }
        }
        layoutMain.addView(lvVideos)

        // Bottom Navigation
        bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            gravity = Gravity.CENTER
            setPadding(10, 20, 10, 20)
        }

        val navHome = Button(this).apply { text = "Asosiy"; setOnClickListener { Toast.makeText(this@MainActivity, "Asosiy sahifa", Toast.LENGTH_SHORT).show() } }
        val navSubs = Button(this).apply { text = "Obunalar"; setOnClickListener { Toast.makeText(this@MainActivity, "Obunalar", Toast.LENGTH_SHORT).show() } }
        val navDown = Button(this).apply { text = "Yuklamalar"; setOnClickListener { Toast.makeText(this@MainActivity, "Yuklamalar", Toast.LENGTH_SHORT).show() } }
        val navProf = Button(this).apply { text = "Profil"; setOnClickListener { Toast.makeText(this@MainActivity, "Foydalanuvchi profili", Toast.LENGTH_SHORT).show() } }

        bottomNav.addView(navHome)
        bottomNav.addView(navSubs)
        bottomNav.addView(navDown)
        bottomNav.addView(navProf)

        layoutMain.addView(bottomNav)

        setContentView(layoutMain)
    }
}