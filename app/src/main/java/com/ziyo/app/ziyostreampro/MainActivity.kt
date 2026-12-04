package com.ziyo.app.ziyostreampro

import android.app.DownloadManager
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var playerView: PlayerView
    private lateinit var overlayLayout: FrameLayout
    private lateinit var searchInput: EditText
    private lateinit var btnMic: TextView
    private lateinit var top50RecyclerView: RecyclerView

    // Overlay Tugmalar
    private lateinit var btnPrev: ImageButton
    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnMode: ImageButton
    private lateinit var btnShuffle: ImageButton
    private lateinit var btnFavorite: ImageButton
    private lateinit var btnTimer: ImageButton
    private lateinit var btnDownload: ImageButton
    private lateinit var btnPip: ImageButton

    private var isVideoMode = true
    private var currentVideoId = ""
    private var currentTitle = ""
    private var currentArtist = ""
    private var currentThumbnail = ""
    private var currentDuration = ""
    private var currentCountry = "UZ"

    private val executor = Executors.newSingleThreadExecutor()
    private var hideHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val hideRunnable = Runnable { hideOverlay() }

    private var currentPlaylist: List<Map<String, String>> = emptyList()
    private var currentIndex = 0
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dbHelper = DatabaseHelper(this)
        startService(Intent(this, PlaybackService::class.java))

        buildUI()
        setupListeners()
        loadTopTracks("UZ")
    }

    private fun buildUI() {
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Qidiruv va Mic Paneli
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 24, 24, 16)
            gravity = Gravity.CENTER_VERTICAL
        }

        searchInput = EditText(this).apply {
            hint = "Qo'shiq yoki xonanda qidirish..."
            setHintTextColor(Color.parseColor("#888888"))
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(32, 24, 32, 24)
            background = ContextCompat.getDrawable(context, android.R.drawable.editbox_background_normal)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        btnMic = TextView(this).apply {
            text = "🎤"
            textSize = 24f
            setPadding(24, 0, 0, 0)
            gravity = Gravity.CENTER
            setOnClickListener { showBottomSheet() }
        }

        topBar.addView(searchInput)
        topBar.addView(btnMic)
        rootLayout.addView(topBar)

        // Pleyer konteyneri
        val playerContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (resources.displayMetrics.widthPixels * 9 / 16)
            )
            setBackgroundColor(Color.BLACK)
        }

        playerView = PlayerView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            useController = false
        }
        playerContainer.addView(playerView)

        // Overlay qatlami
        overlayLayout = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#99000000"))
            setOnClickListener { toggleOverlayVisibility() }
        }

        // Markaziy tugmalar (  )
        val centerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }

        btnPrev = createOverlayButton("⏮")
        btnPlayPause = createOverlayButton("⏯")
        btnNext = createOverlayButton("⏭")

        centerLayout.addView(btnPrev)
        centerLayout.addView(btnPlayPause)
        centerLayout.addView(btnNext)
        overlayLayout.addView(centerLayout)

        // Yuqori panel tugmalari (     )
        val topOverlay = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(16, 16, 16, 16)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
        }

        btnMode = createSmallOverlayButton("🎬")
        btnShuffle = createSmallOverlayButton("🔀")
        btnFavorite = createSmallOverlayButton("❤️")
        btnTimer = createSmallOverlayButton("⏰")
        btnDownload = createSmallOverlayButton("⬇️")
        btnPip = createSmallOverlayButton("🪟")

        topOverlay.addView(btnMode)
        topOverlay.addView(btnShuffle)
        topOverlay.addView(btnFavorite)
        topOverlay.addView(btnTimer)
        topOverlay.addView(btnDownload)
        topOverlay.addView(btnPip)
        overlayLayout.addView(topOverlay)

        playerContainer.addView(overlayLayout)
        rootLayout.addView(playerContainer)

        // TOP 50 / Natijalar ro'yxati
        top50RecyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(context)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(top50RecyclerView)

        setContentView(rootLayout)
    }

    private fun createOverlayButton(symbol: String): ImageButton {
        return ImageButton(this).apply {
            setImageDrawable(null)
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(24, 24, 24, 24)
            // Simvol sifatida ko'rsatish uchun TextView o'rniga ImageButton ishlatamiz, oddiy ko'rinish
        }
    }

    private fun createSmallOverlayButton(symbol: String): ImageButton {
        return ImageButton(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(12, 12, 12, 12)
        }
    }

    private fun setupListeners() {
        searchInput.setOnEditorActionListener { _, _, _ ->
            val query = searchInput.text.toString()
            if (query.isNotEmpty()) {
                executor.execute {
                    val results = StreamEngine.searchVideos(query)
                    runOnUiThread { updateRecyclerView(results) }
                }
            }
            true
        }

        btnPlayPause.setOnClickListener {
            PlaybackService.instance?.exoPlayer?.let { player ->
                if (player.isPlaying) player.pause() else player.play()
            }
            resetHideTimer()
        }

        btnNext.setOnClickListener {
            if (currentPlaylist.isNotEmpty()) {
                currentIndex = (currentIndex + 1) % currentPlaylist.size
                playTrack(currentPlaylist[currentIndex])
            }
        }

        btnPrev.setOnClickListener {
            if (currentPlaylist.isNotEmpty()) {
                currentIndex = if (currentIndex - 1 < 0) currentPlaylist.size - 1 else currentIndex - 1
                playTrack(currentPlaylist[currentIndex])
            }
        }

        btnMode.setOnClickListener {
            isVideoMode = !isVideoMode
            btnMode.tag = if (isVideoMode) "🎬" else "🎧"
            playerView.visibility = if (isVideoMode) View.VISIBLE else View.GONE
            Toast.makeText(this, if (isVideoMode) "Klip rejimi" else "Klipsiz Audio rejim", Toast.LENGTH_SHORT).show()
        }

        btnShuffle.setOnClickListener {
            currentPlaylist = currentPlaylist.shuffled()
            Toast.makeText(this, "Aralashtirildi", Toast.LENGTH_SHORT).show()
        }

        btnFavorite.setOnClickListener {
            if (currentVideoId.isNotEmpty()) {
                if (dbHelper.isFavorite(currentVideoId)) {
                    dbHelper.removeFavorite(currentVideoId)
                    Toast.makeText(this, "Sevimlilardan o'chirildi", Toast.LENGTH_SHORT).show()
                } else {
                    dbHelper.addFavorite(currentVideoId, currentTitle, currentArtist, currentDuration, currentThumbnail)
                    Toast.makeText(this, "Sevimlilarga qo'shildi", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnTimer.setOnClickListener {
            showTimerDialog()
        }

        btnDownload.setOnClickListener {
            if (currentVideoId.isNotEmpty()) {
                executor.execute {
                    val streamUrl = StreamEngine.getStreamUrl(currentVideoId)
                    if (streamUrl != null) {
                        runOnUiThread { downloadMedia(streamUrl, currentTitle) }
                    }
                }
            }
        }

        btnPip.setOnClickListener {
            if (isVideoMode) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    enterPictureInPictureMode(PictureInPictureParams.Builder().build())
                }
            } else {
                Toast.makeText(this, "PiP faqat klip rejimida ishlaydi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleOverlayVisibility() {
        if (overlayLayout.alpha > 0f) {
            hideOverlay()
        } else {
            showOverlay()
        }
    }

    private fun showOverlay() {
        overlayLayout.animate().alpha(1f).duration = 200
        overlayLayout.visibility = View.VISIBLE
        resetHideTimer()
    }

    private fun hideOverlay() {
        if (isVideoMode) {
            overlayLayout.animate().alpha(0f).duration = 200
        }
    }

    private fun resetHideTimer() {
        hideHandler.removeCallbacks(hideRunnable)
        if (isVideoMode) {
            hideHandler.postDelayed(hideRunnable, 3000)
        }
    }

    private fun loadTopTracks(country: String) {
        currentCountry = country
        executor.execute {
            val tracks = StreamEngine.getTopTracks(country)
            currentPlaylist = tracks
            runOnUiThread { updateRecyclerView(tracks) }
        }
    }

    private fun updateRecyclerView(tracks: List<Map<String, String>>) {
        currentPlaylist = tracks
        top50RecyclerView.adapter = TrackAdapter(tracks) { track, index ->
            currentIndex = index
            playTrack(track)
        }
    }

    private fun playTrack(track: Map<String, String>) {
        currentVideoId = track["video_id"] ?: return
        currentTitle = track["title"] ?: ""
        currentArtist = track["artist"] ?: ""
        currentThumbnail = track["thumbnail_url"] ?: ""
        currentDuration = track["duration"] ?: ""

        executor.execute {
            val streamUrl = StreamEngine.getStreamUrl(currentVideoId)
            if (streamUrl != null) {
                runOnUiThread {
                    val player = PlaybackService.instance?.exoPlayer
                    player?.let {
                        it.setMediaItem(MediaItem.fromUri(Uri.parse(streamUrl)))
                        it.prepare()
                        it.play()
                        playerView.player = it
                    }
                }
            }
        }
    }

    private fun showBottomSheet() {
        val dialog = android.app.Dialog(this)
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        // Tablar
        val tabsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val tabs = listOf("🇺🇿 O'zbek", "🌍 Xorij", "🇹🇷 Turk", "🇷🇺 Rus", "❤️ Sevimlilar")
        tabs.forEach { tabText ->
            val btnTab = Button(this).apply {
                text = tabText
                textSize = 12f
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener {
                    when (tabText) {
                        "🇺🇿 O'zbek" -> loadTopTracks("UZ")
                        "🌍 Xorij" -> loadTopTracks("EN")
                        "🇹🇷 Turk" -> loadTopTracks("TR")
                        "🇷🇺 Rus" -> loadTopTracks("RU")
                        "❤️ Sevimlilar" -> {
                            val favs = dbHelper.getFavorites()
                            updateRecyclerView(favs)
                        }
                    }
                    dialog.dismiss()
                }
            }
            tabsLayout.addView(btnTab)
        }
        dialogView.addView(tabsLayout)

        dialog.setContentView(dialogView)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.attributes?.gravity = Gravity.BOTTOM
        dialog.show()
    }

    private fun showTimerDialog() {
        val times = arrayOf("15 daqiqa", "30 daqiqa", "45 daqiqa", "60 daqiqa", "O'chirish")
        android.app.AlertDialog.Builder(this)
            .setTitle("Uyqu taymeri")
            .setItems(times) { _, which ->
                countDownTimer?.cancel()
                val millis = when (which) {
                    0 -> 15 * 60 * 1000L
                    1 -> 30 * 60 * 1000L
                    2 -> 45 * 60 * 1000L
                    3 -> 60 * 60 * 1000L
                    else -> 0L
                }
                if (millis > 0) {
                    countDownTimer = object : CountDownTimer(millis, 1000) {
                        override fun onTick(millisUntilFinished: Long) {}
                        override fun onFinish() {
                            PlaybackService.instance?.exoPlayer?.pause()
                            finish()
                        }
                    }.start()
                    Toast.makeText(this, "Taymer o'rnatildi", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Taymer o'chirildi", Toast.LENGTH_SHORT).show()
                }
            }.show()
    }

    private fun downloadMedia(url: String, title: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(title)
                .setDescription("ZiyoStream orqali yuklanmoqda...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, "$title.mp3")
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(this, "Yuklab olish boshlandi", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

class TrackAdapter(
    private val tracks: List<Map<String, String>>,
    private val onClick: (Map<String, String>, Int) -> Unit
) : RecyclerView.Adapter<TrackAdapter.ViewHolder>() {

    class ViewHolder(val layout: LinearLayout, val titleView: TextView, val artistView: TextView) : RecyclerView.ViewHolder(layout)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 16, 24, 16)
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val textLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val titleView = TextView(context).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            maxLines = 1
        }

        val artistView = TextView(context).apply {
            setTextColor(Color.parseColor("#AAAAAA"))
            textSize = 13f
        }

        textLayout.addView(titleView)
        textLayout.addView(artistView)
        layout.addView(textLayout)

        return ViewHolder(layout, titleView, artistView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val track = tracks[position]
        holder.titleView.text = track["title"]
        holder.artistView.text = track["artist"]
        holder.layout.setOnClickListener { onClick(track, position) }
    }

    override fun getItemCount(): Int = tracks.size
}