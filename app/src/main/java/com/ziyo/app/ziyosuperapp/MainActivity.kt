package com.ziyo.app.ziyosuperapp

import android.app.AlertDialog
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)

        player = ExoPlayer.Builder(this).build()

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
            player = this@MainActivity.player
        }
        rootLayout.addView(playerView)

        // Feed RecyclerView
        feedRecyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        feedAdapter = VideoAdapter(videoList) { video: VideoItem -> playVideo(video.id) }
        feedRecyclerView.adapter = feedAdapter
        rootLayout.addView(feedRecyclerView)

        setContentView(rootLayout)
        searchVideos("Uzbek music")
    }

    private fun searchVideos(query: String) {
        executor.execute {
            for (server in apiServers) {
                try {
                    val request = Request.Builder().url("$server/search?q=${Uri.encode(query)}&filter=videos").build()
                    val response = httpClient.newCall(request).execute()
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: continue
                        val json = JSONObject(body)
                        val items = json.optJSONArray("items") ?: continue
                        
                        val newList = mutableListOf<VideoItem>()
                        for (i in 0 until items.length()) {
                            val item = items.getJSONObject(i)
                            val url = item.optString("url")
                            val videoId = if (url.contains("watch?v=")) url.substringAfter("watch?v=") else url.substringAfterLast("/")
                            val title = item.optString("title")
                            val uploader = item.optString("uploaderName")
                            val thumbnail = item.optString("thumbnail")
                            if (videoId.isNotEmpty()) {
                                newList.add(VideoItem(videoId, title, uploader, thumbnail))
                            }
                        }

                        handler.post {
                            videoList.clear()
                            videoList.addAll(newList)
                            feedAdapter.notifyDataSetChanged()
                        }
                        return@execute
                    }
                } catch (_: Exception) {
                }
            }
            handler.post {
                Toast.makeText(this, "Internet tarmog'ida xatolik yuz berdi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun playVideo(videoId: String) {
        executor.execute {
            for (server in apiServers) {
                try {
                    val request = Request.Builder().url("$server/streams/$videoId").build()
                    val response = httpClient.newCall(request).execute()
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: continue
                        val json = JSONObject(body)
                        val audioStreams = json.optJSONArray("audioStreams")
                        if (audioStreams != null && audioStreams.length() > 0) {
                            val streamUrl = audioStreams.getJSONObject(0).optString("url")
                            if (streamUrl.isNotEmpty()) {
                                handler.post {
                                    player.setMediaItem(MediaItem.fromUri(streamUrl))
                                    player.prepare()
                                    player.play()
                                }
                                return@execute
                            }
                        }
                    }
                } catch (_: Exception) {
                }
            }
            handler.post {
                Toast.makeText(this, "Videoni ijro etib bo'lmadi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCatalogDialog() {
        val artists = arrayOf("Rayhon", "Sogdiana", "Ziyoda", "Shahzoda", "Ulug'bek Rahmatullayev")
        AlertDialog.Builder(this)
            .setTitle("Xonandalar katalogi")
            .setItems(artists) { _, which ->
                searchVideos(artists[which])
            }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
        executor.shutdown()
    }
}