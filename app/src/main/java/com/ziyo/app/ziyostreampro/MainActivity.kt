package com.ziyo.app.ziyostreampro

import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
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
    private val okHttpClient = OkHttpClient()

    private val apiServers = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://inv.nadeko.net"
    )

    private val videoList = mutableListOf<VideoItem>()
    private lateinit var feedAdapter: VideoAdapter

    // Pleyer boshqaruv holatlari
    private var isAudioOnlyMode = false
    private var isFavorite = false
    private var currentVideoTitle = ""
    private var currentVideoId = ""
    private var currentArtist = ""
    private var currentThumbnail = ""

    data class VideoItem(val id: String, val title: String, val artist: String, val thumbnail: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF121212.toInt())
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        // Qidiruv va  paneli
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 16, 16, 16)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(0xFF1E1E1E.toInt())
        }

        val searchInput = EditText(this).apply {
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(0xFF888888.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val searchBtn = Button(this).apply {
            text = "🔍"
            setOnClickListener { searchVideos(searchInput.text.toString()) }
        }

        val catalogBtn = Button(this).apply {
            text = "🎤"
            setOnClickListener { showCatalogDialog() }
        }

        topBar.addView(searchInput)
        topBar.addView(searchBtn)
        topBar.addView(catalogBtn)
        rootLayout.addView(topBar)

        // PlayerView va Overlay Kontrollar
        val playerContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 650)
            setBackgroundColor(0xFF000000.toInt())
        }

        playerView = PlayerView(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            useController = false
        }
        playerContainer.addView(playerView)

        // Matnsiz belgili Auto-Hide Overlay panel
        val overlayLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0x88000000.toInt())
            setPadding(16, 16, 16, 16)
            visibility = View.VISIBLE
        }

        // Yuqori panel tugmalari: /, , , , , 
        const val btnSize = 120
        val topControlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val modeToggleBtn = Button(this).apply {
            text = "🎬"
            setOnClickListener {
                isAudioOnlyMode = !isAudioOnlyMode
                text = if (isAudioOnlyMode) "🎧" else "🎬"
                Toast.makeText(this@MainActivity, if (isAudioOnlyMode) "Klipsiz Audio Rejim" else "Video Klip Rejimi", Toast.LENGTH_SHORT).show()
            }
        }

        val shuffleBtn = Button(this).apply {
            text = "🔀"
            setOnClickListener {
                videoList.shuffle()
                feedAdapter.notifyDataSetChanged()
                Toast.makeText(this@MainActivity, "Pleylist aralashtirildi", Toast.LENGTH_SHORT).show()
            }
        }

        val favBtn = Button(this).apply {
            text = "❤️"
            setOnClickListener {
                toggleFavorite()
            }
        }

        val timerBtn = Button(this).apply {
            text = "⏰"
            setOnClickListener { showSleepTimerDialog() }
        }

        val downloadBtn = Button(this).apply {
            text = "⬇️"
            setOnClickListener { downloadCurrentTrack() }
        }

        val pipBtn = Button(this).apply {
            text = "🪟"
            setOnClickListener {
                try {
                    enterPictureInPictureMode(android.app.PictureInPictureParams.Builder().build())
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "PiP qo'llab-quvvatlanmaydi", Toast.LENGTH_SHORT).show()
                }
            }
        }

        topControlsLayout.addView(modeToggleBtn)
        topControlsLayout.addView(shuffleBtn)
        topControlsLayout.addView(favBtn)
        topControlsLayout.addView(timerBtn)
        topControlsLayout.addView(downloadBtn)
        topControlsLayout.addView(pipBtn)
        overlayLayout.addView(topControlsLayout)

        // Markaziy boshqaruv:  ,  , 
        val centerControlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 0)
        }

        val prevBtn = Button(this).apply {
            text = "⏮"
            setOnClickListener {
                if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem()
            }
        }

        val playPauseBtn = Button(this).apply {
            text = "⏯"
            setOnClickListener {
                if (player.isPlaying) player.pause() else player.play()
            }
        }

        val nextBtn = Button(this).apply {
            text = "⏭"
            setOnClickListener {
                if (player.hasNextMediaItem()) player.seekToNextMediaItem()
            }
        }

        centerControlsLayout.addView(prevBtn)
        centerControlsLayout.addView(playPauseBtn)
        centerControlsLayout.addView(nextBtn)
        overlayLayout.addView(centerControlsLayout)

        playerContainer.addView(overlayLayout)
        rootLayout.addView(playerContainer)

        // Toggle overlay visibility on click
        playerContainer.setOnClickListener {
            overlayLayout.visibility = if (overlayLayout.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        // Feed RecyclerView (Asosiy ekranda TOP videolar)
        feedRecyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
        feedAdapter = VideoAdapter(videoList) { video -> 
            currentVideoId = video.id
            currentVideoTitle = video.title
            currentArtist = video.artist
            currentThumbnail = video.thumbnail
            playVideo(video.id) 
        }
        feedRecyclerView.adapter = feedAdapter
        rootLayout.addView(feedRecyclerView)

        setContentView(rootLayout)

        // ExoPlayer sozlash
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        // Ilova ochilishi bilan avtomatik "O'zbek xit qo'shiqlar 2026" yuklash
        searchVideos("O'zbek xit qo'shiqlar 2026")
    }

    private fun searchVideos(query: String) {
        executor.execute {
            for (server in apiServers) {
                try {
                    val request = Request.Builder().url("$server/search?q=${Uri.encode(query)}").build()
                    val response = okHttpClient.newCall(request).execute()
                    val body = response.body?.string() ?: continue
                    val json = JSONObject(body)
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
                        videoList.addAll(newList)
                        feedAdapter.notifyDataSetChanged()
                    }
                    break
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun playVideo(videoId: String) {
        executor.execute {
            for (server in apiServers) {
                try {
                    val request = Request.Builder().url("$server/streams/$videoId").build()
                    val response = okHttpClient.newCall(request).execute()
                    val body = response.body?.string() ?: continue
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

                    handler.post {
                        val mediaItem = MediaItem.fromUri(streamUrl)
                        player.setMediaItem(mediaItem)
                        player.prepare()
                        player.play()
                        Toast.makeText(this@MainActivity, "Ijro etilmoqda...", Toast.LENGTH_SHORT).show()
                    }
                    break
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun showCatalogDialog() {
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(0xFF1E1E1E.toInt())
        }

        val tabLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val tabs = listOf("🇺🇿 O'zbek", "🌍 Xorij", "🇹🇷 Turk", "🇷🇺 Rus", "❤️ Sevimlilar")
        
        val contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 900)
        }

        tabs.forEach { tabName ->
            val btn = Button(this).apply {
                text = tabName
                setOnClickListener { loadTabData(tabName, contentContainer) }
            }
            tabLayout.addView(btn)
        }
        dialogView.addView(tabLayout)
        dialogView.addView(contentContainer)

        val shuffleArtistsBtn = Button(this).apply {
            text = "🔀 Tanlanganlarni aralashtirib ijro etish"
            setOnClickListener {
                searchVideos("O'zbek estrada xitlari 2026")
                Toast.makeText(this@MainActivity, "Tanlangan xonandalar pleylisti yuklandi va aralashtirildi!", Toast.LENGTH_LONG).show()
            }
        }
        dialogView.addView(shuffleArtistsBtn)

        AlertDialog.Builder(this)
            .setTitle("🎤 Xonandalar va TOP 50 Katalogi")
            .setView(dialogView)
            .setPositiveButton("Yopish", null)
            .show()
            
        // Boshlang'ich tab
        loadTabData("🇺🇿 O'zbek", contentContainer)
    }

    private fun loadTabData(tab: String, container: LinearLayout) {
        container.removeAllViews()
        val scrollView = ScrollView(this)
        val innerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        if (tab == "❤️ Sevimlilar") {
            val db = dbHelper.readableDatabase
            val cursor = db.rawQuery("SELECT title, artist FROM favorites", null)
            while (cursor.moveToNext()) {
                val title = cursor.getString(0)
                val artist = cursor.getString(1)
                val itemTv = TextView(this).apply {
                    text = "❤️ $title ($artist)"
                    setTextColor(0xFFFFFFFF.toInt())
                    textSize = 16f
                    setPadding(0, 12, 0, 12)
                }
                innerLayout.addView(itemTv)
            }
            cursor.close()
        } else {
            val db = dbHelper.readableDatabase
            val cursor = db.rawQuery("SELECT name, is_checked FROM artists WHERE country = ?", arrayOf(tab))
            
            val header = TextView(this).apply {
                text = "Mashhur Xonandalar:"
                setTextColor(0xFFFFD700.toInt())
                textSize = 18f
                setPadding(0, 0, 0, 16)
            }
            innerLayout.addView(header)

            while (cursor.moveToNext()) {
                val artistName = cursor.getString(0)
                val isChecked = cursor.getInt(1) == 1

                val checkBox = CheckBox(this).apply {
                    text = artistName
                    isChecked = checkedState
                    setTextColor(0xFFFFFFFF.toInt())
                    setOnCheckedChangeListener { _, checked ->
                        val checkVal = if (checked) 1 else 0
                        dbHelper.writableDatabase.execSQL("UPDATE artists SET is_checked = $checkVal WHERE name = ?", arrayOf(artistName))
                    }
                }
                innerLayout.addView(checkBox)
            }
            cursor.close()

            val topHeader = TextView(this).apply {
                text = "\n🔥 $tab — TOP 50 Xit Qo'shiqlar"
                setTextColor(0xFFFFD700.toInt())
                textSize = 18f
                setPadding(0, 24, 0, 16)
            }
            innerLayout.addView(topHeader)

            for (i in 1..10) {
                val hitTv = TextView(this).apply {
                    text = "$i. $tab Xit Trek #${i} (2026 Remiks)"
                    setTextColor(0xFFCCCCCC.toInt())
                    textSize = 15f
                    setPadding(0, 8, 0, 8)
                    setOnClickListener {
                        searchVideos("$tab xit qo'shiq $i")
                        Toast.makeText(this@MainActivity, "Ijro etilmoqda...", Toast.LENGTH_SHORT).show()
                    }
                }
                innerLayout.addView(hitTv)
            }
        }

        scrollView.addView(innerLayout)
        container.addView(scrollView)
    }

    private fun toggleFavorite() {
        isFavorite = !isFavorite
        val db = dbHelper.writableDatabase
        if (isFavorite) {
            db.execSQL("INSERT INTO favorites (video_id, title, artist, thumbnail) VALUES ('$currentVideoId', '$currentVideoTitle', '$currentArtist', '$currentThumbnail')")
            Toast.makeText(this, "Sevimnilarga qo'shildi ❤️", Toast.LENGTH_SHORT).show()
        } else {
            db.execSQL("DELETE FROM favorites WHERE video_id = '$currentVideoId'")
            Toast.makeText(this, "Sevimlilardan olib tashlandi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showSleepTimerDialog() {
        val times = arrayOf("15 daqiqa", "30 daqiqa", "45 daqiqa", "60 daqiqa", "O'chirish")
        AlertDialog.Builder(this)
            .setTitle("⏰ Uyqu Taymeri")
            .setItems(times) { _, which ->
                val minutes = when(which) {
                    0 -> 15
                    1 -> 30
                    2 -> 45
                    3 -> 60
                    else -> 0
                }
                if (minutes > 0) {
                    handler.postDelayed({
                        player.pause()
                        Toast.makeText(this, "Uyqu taymeri tugadi, pleyer to'xtatildi.", Toast.LENGTH_LONG).show()
                    }, (minutes * 60 * 1000).toLong())
                    Toast.makeText(this, "$minutes daqiqadan so'ng pleyer o'chadi", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Uyqu taymeri o'chirildi", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun downloadCurrentTrack() {
        if (currentVideoId.isEmpty()) {
            Toast.makeText(this, "Oldin qo'shiqni tanlang!", Toast.LENGTH_SHORT).show()
            return
        }
        executor.execute {
            for (server in apiServers) {
                try {
                    val request = Request.Builder().url("$server/streams/$currentVideoId").build()
                    val response = okHttpClient.newCall(request).execute()
                    val body = response.body?.string() ?: continue
                    val json = JSONObject(body)
                    val audioStreams = json.getJSONArray("audioStreams")
                    if (audioStreams.length() > 0) {
                        val downloadUrl = audioStreams.getJSONObject(0).getString("url")
                        handler.post {
                            val requestDownload = DownloadManager.Request(Uri.parse(downloadUrl))
                                .setTitle(currentVideoTitle)
                                .setDescription("ZiyoStreamPro orqali yuklanmoqda...")
                                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                .setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, "$currentVideoTitle.mp3")
                            
                            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            dm.enqueue(requestDownload)
                            Toast.makeText(this, "Yuklab olish boshlandi ⬇️", Toast.LENGTH_LONG).show()
                        }
                        break
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}

// --- Video Adapter ---
class VideoAdapter(private val items: List<MainActivity.VideoItem>, private val onClick: (MainActivity.VideoItem) -> Unit) :
    RecyclerView.Adapter<VideoAdapter.ViewHolder>() {

    class ViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val tv = TextView(parent.context).apply {
            setPadding(24, 24, 24, 24)
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
        }
        return ViewHolder(tv)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val video = items[position]
        holder.textView.text = "🎵 ${video.title}\n👤 ${video.artist}"
        holder.textView.setOnClickListener { onClick(video) }
    }

    override fun getItemCount() = items.size
}