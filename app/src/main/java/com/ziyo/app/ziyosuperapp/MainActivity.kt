package com.ziyo.app.ziyosuperapp

import android.app.AlertDialog
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var feedRecyclerView: RecyclerView
    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    private val httpClient = OkHttpClient()

    private val apiServers = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://inv.nadeko.net",
        "https://vid.puffyan.us"
    )

    private val videoList = mutableListOf<VideoItem>()
    private lateinit var feedAdapter: VideoAdapter

    data class VideoItem(val id: String, val title: String, val artist: String, val thumbnail: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF121212.toInt())
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        // Qidiruv va Katalog paneli
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(20, 20, 20, 20)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(0xFF1E1E1E.toInt())
        }

        val searchInput = EditText(this).apply {
            hint = "🎵 Qo'shiq yoki xonanda qidirish..."
            setHintTextColor(0xFF888888.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 15f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val searchBtn = Button(this).apply {
            text = "🔍"
            setOnClickListener {
                val query = searchInput.text.toString().trim()
                if (query.isNotEmpty()) {
                    searchVideos(query)
                } else {
                    Toast.makeText(this@MainActivity, "Qidiruv so'zini kiriting!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val catalogBtn = Button(this).apply {
            text = "🎤"
            setOnClickListener {
                showCatalogDialog()
            }
        }

        topBar.addView(searchInput)
        topBar.addView(searchBtn)
        topBar.addView(catalogBtn)
        rootLayout.addView(topBar)

        // PlayerView
        playerView = PlayerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 400)
            useController = true
        }
        rootLayout.addView(playerView)

        // Feed RecyclerView
        feedRecyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        feedAdapter = VideoAdapter(videoList) { video -> playVideo(video.id) }
        feedRecyclerView.adapter = feedAdapter
        rootLayout.addView(feedRecyclerView)

        setContentView
}}