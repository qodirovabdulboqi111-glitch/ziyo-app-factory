package com.ziyo.app.ziyosuperapp

import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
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
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var feedRecyclerView: RecyclerView
    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    private val videoList = mutableListOf<StreamEngine.MediaInfo>()
    private lateinit var feedAdapter: VideoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        // Top Search & Catalog Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(20, 20, 20, 20)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
        }

        val searchInput = EditText(this).apply {
            hint = "🎵 Qo'shiq yoki ijrochi..."
            setHintTextColor(Color.parseColor("#888888"))
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(16, 16, 16, 16)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val searchBtn = Button(this).apply {
            text = "🔍"
            setOnClickListener {
                val q = searchInput.text.toString().trim()
                if (q.isNotEmpty()) loadFeed(q)
            }
        }

        val catalogBtn = Button(this).apply {
            text = "🎤"
            setOnClickListener { showCatalogDialog() }
        }

        topBar.addView(searchInput)
        topBar.addView(searchBtn)
        topBar.addView(catalogBtn)
        rootLayout.addView(topBar)

        // PlayerView
        playerView = PlayerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 450)
            useController = true
        }
        rootLayout.addView(playerView)

        // RecyclerView Feed
        feedRecyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
        feedAdapter = VideoAdapter(videoList) { media -> playMedia(media) }
        feedRecyclerView.adapter = feedAdapter
        rootLayout.addView(feedRecyclerView)

        setContentView(rootLayout)

        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        // Initial Load
        loadFeed("O'zbekcha xit qo'shiqlar 2026")
    }

    private fun loadFeed(query: String) {
        Toast.makeText(this, "Yuklanmoqda...", Toast.LENGTH_SHORT).show()
        executor.execute {
            val results = StreamEngine.searchAndResolve(query)
            handler.post {
                videoList.clear()
                videoList.addAll(results)
                feedAdapter.notifyDataSetChanged()
                if (results.isEmpty()) {
                    Toast.makeText(this, "Topilmadi, oflayn rejim", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun playMedia(media: StreamEngine.MediaInfo) {
        Toast.makeText(this, "Ijro etilmoqda: ${media.title}", Toast.LENGTH_SHORT).show()
        val mediaItem = MediaItem.fromUri(media.streamUrl)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }

    private fun showCatalogDialog() {
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
        }

        val tabs = listOf("🇺🇿 O'zbek", "🌍 Xorij", "🇹🇷 Turk", "🇷🇺 Rus", "❤️ Sevimlilar")
        val tabLayout = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

        tabs.forEach { tab ->
            val btn = Button(this).apply {
                text = tab
                setOnClickListener { loadFeed("$tab xitlari 2026") }
            }
            tabLayout.addView(btn)
        }
        dialogView.addView(tabLayout)

        AlertDialog.Builder(this)
            .setTitle("🎤 Xonandalar va TOP 50")
            .setView(dialogView)
            .setPositiveButton("Yopish", null)
            .show()
    }

    override fun onDestroy() {
        player.release()
        executor.shutdown()
        super.onDestroy()
    }
}