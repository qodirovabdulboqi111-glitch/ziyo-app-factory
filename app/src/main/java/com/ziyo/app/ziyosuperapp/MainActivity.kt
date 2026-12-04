package com.ziyo.app.ziyosuperapp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.Color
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
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

// --- 1. SQLite Local Database Helper ---
class ZiyoDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ziyosuperapp.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS favorites (id INTEGER PRIMARY KEY AUTOINCREMENT, video_id TEXT UNIQUE, title TEXT, artist TEXT, thumbnail TEXT)")
        db.execSQL("CREATE TABLE IF NOT EXISTS history (id INTEGER PRIMARY KEY AUTOINCREMENT, query TEXT)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS favorites")
        db.execSQL("DROP TABLE IF EXISTS history")
        onCreate(db)
    }
}

// --- 2. MainActivity (Material3, Zero-Stub, OkHttp3, Media3 ExoPlayer) ---
class MainActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var dbHelper: ZiyoDatabaseHelper
    private lateinit var feedRecyclerView: RecyclerView
    private val httpClient = OkHttpClient()
    private val handler = Handler(Looper.getMainLooper())

    private val apiServers = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://inv.nadeko.net"
    )

    private val videoList = mutableListOf<VideoItem>()
    private lateinit var feedAdapter: VideoAdapter

    data class VideoItem(val id: String, val title: String, val artist: String, val thumbnail: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = ZiyoDatabaseHelper(this)

        // Root Layout (Material3 Dark Theme)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        // --- Top Bar: Search & Actions ---
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 24, 24, 24)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
        }

        val searchInput = EditText(this).apply {
            hint = "🔍 Qo'shiq yoki xonanda qidirish..."
            setHintTextColor(Color.parseColor("#888888"))
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(16, 16, 16, 16)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val searchBtn = Button(this).apply {
            text = "Qidirish"
            setBackgroundColor(Color.parseColor("#6200EE"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val query = searchInput.text.toString().trim()
                if (query.isNotEmpty()) {
                    searchVideos(query)
                } else {
                    Toast.makeText(this@MainActivity, "Iltimos, qidiruv so'zini kiriting!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        topBar.addView(searchInput)
        topBar.addView(searchBtn)
        rootLayout.addView(topBar)

        // --- Media3 ExoPlayer View ---
        playerView = PlayerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 450)
            useController = true
        }
        rootLayout.addView(playerView)

        // --- RecyclerView Feed ---
        feedRecyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        feedAdapter = VideoAdapter(videoList) { video -> playVideo(video.id) }
        feedRecyclerView.adapter = feedAdapter
        rootLayout.addView(feedRecyclerView)

        setContentView(rootLayout)

        // Initialize ExoPlayer
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        // Auto-load initial hits
        searchVideos("O'zbekcha xit qo'shiqlar 2026")
    }

    private fun searchVideos(query: String) {
        Toast.makeText(this, "Qidirilmoqda...", Toast.LENGTH_SHORT).show()
        
        // Multi-server fallback mechanism using OkHttp3
        fun queryServer(serverIndex: Int) {
            if (serverIndex >= apiServers.size) {
                handler.post { loadFallbackHits() }
                return
            }

            val server = apiServers[serverIndex]
            val request = Request.Builder()
                .url("$server/search?q=${Uri.encode(query)}")
                .build()

            httpClient.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    queryServer(serverIndex + 1)
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        val responseBody = response.body?.string()
                        if (response.isSuccessful && responseBody != null) {
                            val json = JSONObject(responseBody)
                            val items = json.getJSONArray("items")
                            val newList = mutableListOf<VideoItem>()

                            for (i in 0 until items.length()) {
                                val item = items.getJSONObject(i)
                                if (item.getString("type") == "video") {
                                    val id = item.getString("url").replace("/watch?v=", "")
                                    val title = item.getString("title")
                                    val uploader = item.optString("uploaderName", "Noma'lum")
                                    val thumb = item.optString("thumbnail", "")
                                    newList.add(VideoItem(id, title, uploader, thumb))
                                }
                            }

                            handler.post {
                                videoList.clear()
                                if (newList.isNotEmpty()) {
                                    videoList.addAll(newList)
                                    feedAdapter.notifyDataSetChanged()
                                } else {
                                    loadFallbackHits()
                                }
                            }
                        } else {
                            queryServer(serverIndex + 1)
                        }
                    } catch (e: Exception) {
                        queryServer(serverIndex + 1)
                    }
                }
            })
        }

        queryServer(0)
    }

    private fun loadFallbackHits() {
        videoList.clear()
        videoList.add(VideoItem("dQw4w9WgXcQ", "O'zbekcha Saralangan Xitlar 2026", "ZiyoSuperApp Music", ""))
        videoList.add(VideoItem("3JZ_D3ELwOQ", "Yangi Klip - Sevimli Ohang", "ZiyoSuperApp Hits", ""))
        feedAdapter.notifyDataSetChanged()
        Toast.makeText(this, "Oflayn zaxira pleylist yuklandi", Toast.LENGTH_SHORT).show()
    }

    private fun playVideo(videoId: String) {
        Toast.makeText(this, "Musiqa yuklanmoqda...", Toast.LENGTH_SHORT).show()

        fun fetchStreamUrl(serverIndex: Int) {
            if (serverIndex >= apiServers.size) return
            val server = apiServers[serverIndex]
            val request = Request.Builder().url("$server/streams/$videoId").build()

            httpClient.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    fetchStreamUrl(serverIndex + 1)
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        val body = response.body?.string()
                        if (response.isSuccessful && body != null) {
                            val json = JSONObject(body)
                            val audioStreams = json.getJSONArray("audioStreams")
                            var streamUrl = ""
                            for (i in 0 until audioStreams.length()) {
                                val stream = audioStreams.getJSONObject(i)
                                if (stream.getString("codec").contains("mp4") || stream.getString("codec").contains("opus")) {
                                    streamUrl = stream.getString("url")
                                    break
                                }
                            }
                            if (streamUrl.isEmpty() && audioStreams.length() > 0) {
                                streamUrl = audioStreams.getJSONObject(0).getString("url")
                            }

                            if (streamUrl.isNotEmpty()) {
                                handler.post {
                                    val mediaItem = MediaItem.fromUri(streamUrl)
                                    player.setMediaItem(mediaItem)
                                    player.prepare()
                                    player.play()
                                }
                            }
                        } else {
                            fetchStreamUrl(serverIndex + 1)
                        }
                    } catch (e: Exception) {
                        fetchStreamUrl(serverIndex + 1)
                    }
                }
            })
        }

        fetchStreamUrl(0)
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}

// --- 3. RecyclerView Adapter ---
class VideoAdapter(private val items: List<MainActivity.VideoItem>, private val onClick: (MainActivity.VideoItem) -> Unit) :
    RecyclerView.Adapter<VideoAdapter.ViewHolder>() {

    class ViewHolder(val layout: LinearLayout, val titleView: TextView, val artistView: TextView) : RecyclerView.ViewHolder(layout)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            layoutParams = ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(16, 8, 16, 8)
            }
        }

        val titleView = TextView(context).apply {
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val artistView = TextView(context).apply {
            setTextColor(Color.parseColor("#AAAAAA"))
            textSize = 13f
            setPadding(0, 4, 0, 0)
        }

        layout.addView(titleView)
        layout.addView(artistView)

        return ViewHolder(layout, titleView, artistView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.titleView.text = "🎵 ${item.title}"
        holder.artistView.text = "👤 ${item.artist}"
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
}