package com.ziyo.app.ziyostreampro

import android.app.AlertDialog
import android.app.DownloadManager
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
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.bumptech.glide.Glide
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var exoPlayer: ExoPlayer? = null

    // UI Elements
    private lateinit var rootLayout: FrameLayout
    private lateinit var playerView: PlayerView
    private lateinit var overlayLayout: LinearLayout
    private lateinit var searchBarLayout: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var micButton: Button
    
    // Overlay Buttons
    private lateinit var btnPrev: Button
    private lateinit var btnPlayPause: Button
    private lateinit var btnNext: Button
    private lateinit var btnMode: Button
    private lateinit var btnShuffle: Button
    private lateinit var btnFavorite: Button
    private lateinit var btnSleep: Button
    private lateinit var btnDownload: Button
    private lateinit var btnPip: Button

    private var isAudioOnlyMode = false
    private var currentSongList = listOf<SongModel>()
    private var currentSongIndex = 0
    private var sleepTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        dbHelper = DatabaseHelper(this)
        
        // Background Service ishga tushirish
        val serviceIntent = Intent(this, PlaybackService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        setupProgrammaticUI()
        setupPlayer()
        loadDefaultTop50("Uzbekistan music hits")
    }

    private fun setupProgrammaticUI() {
        rootLayout = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#121212"))
        }

        // 1. PlayerView
        playerView = PlayerView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            useController = false
        }
        rootLayout.addView(playerView)

        // 2. Qidiruv va  tugmasi (Yuqori panel)
        searchBarLayout = LinearLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 100
                leftMargin = 32
                rightMargin = 32
            }
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#88000000"))
            setPadding(16, 16, 16, 16)
        }

        searchInput = EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            hint = "Qo'shiq yoki artistni qidirish..."
            setHintTextColor(Color.parseColor("#AAAAAA"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
        }
        searchBarLayout.addView(searchInput)

        micButton = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            text = "🎤"
            setBackgroundColor(Color.parseColor("#E91E63"))
            setTextColor(Color.WHITE)
            setOnClickListener { showMicBottomSheet() }
        }
        searchBarLayout.addView(micButton)

        val btnSearchQuery = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            text = "🔍"
            setBackgroundColor(Color.parseColor("#3F51B5"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val query = searchInput.text.toString()
                if (query.isNotEmpty()) loadDefaultTop50(query)
            }
        }
        searchBarLayout.addView(btnSearchQuery)
        rootLayout.addView(searchBarLayout)

        // 3. Overlay Control Panel (Auto-hide 3s)
        overlayLayout = LinearLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
            }
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#AA000000"))
            setPadding(24, 24, 24, 48)
        }

        // Yuqori Overlay tugmalar (, , , , , )
        val topControls = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        btnMode = createOverlayButton("🎬") { toggleAudioVideoMode() }
        btnShuffle = createOverlayButton("🔀") { shufflePlaylist() }
        btnFavorite = createOverlayButton("❤️") { toggleFavorite() }
        btnSleep = createOverlayButton("⏰") { showSleepTimerDialog() }
        btnDownload = createOverlayButton("⬇️") { downloadCurrentSong() }
        btnPip = createOverlayButton("🪟") { enterPipMode() }

        topControls.addView(btnMode)
        topControls.addView(btnShuffle)
        topControls.addView(btnFavorite)
        topControls.addView(btnSleep)
        topControls.addView(btnDownload)
        topControls.addView(btnPip)
        overlayLayout.addView(topControls)

        // Markaziy Overlay tugmalar (, , )
        val centerControls = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 24
            }
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        btnPrev = createOverlayButton("⏮") { playPrevious() }
        btnPlayPause = createOverlayButton("⏯") { togglePlayPause() }
        btnNext = createOverlayButton("⏭") { playNext() }

        centerControls.addView(btnPrev)
        centerControls.addView(btnPlayPause)
        centerControls.addView(btnNext)
        overlayLayout.addView(centerControls)

        rootLayout.addView(overlayLayout)

        // Eklanga bosilganda overlay'ni ko'rsatish/yashirish
        rootLayout.setOnClickListener {
            if (!isAudioOnlyMode) {
                if (overlayLayout.visibility == View.VISIBLE) {
                    overlayLayout.visibility = View.GONE
                    searchBarLayout.visibility = View.GONE
                } else {
                    overlayLayout.visibility = View.VISIBLE
                    searchBarLayout.visibility = View.VISIBLE
                }
            }
        }

        setContentView(rootLayout)
    }

    private fun createOverlayButton(symbol: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(110, 110).apply {
                setMargins(8, 0, 8, 0)
            }
            text = symbol
            textSize = 20f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#44FFFFFF"))
            setOnClickListener { onClick() }
        }
    }

    private fun setupPlayer() {
        exoPlayer = PlaybackService.instance?.exoPlayer ?: ExoPlayer.Builder(this).build()
        playerView.player = exoPlayer

        exoPlayer?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    playNext()
                }
            }
        })
    }

    private fun loadDefaultTop50(query: String) {
        Toast.makeText(this, "Top 50 yuklanmoqda...", Toast.LENGTH_SHORT).show()
        thread {
            val list = StreamEngine.fetchTop50(query)
            runOnUiThread {
                if (list.isNotEmpty()) {
                    currentSongList = list
                    currentSongIndex = 0
                    playSong(currentSongList[0])
                } else {
                    Toast.makeText(this, "Qo'shiqlar topilmadi!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun playSong(song: SongModel) {
        Toast.makeText(this, "Ijro etilmoqda: ${song.title}", Toast.LENGTH_SHORT).show()
        thread {
            val streamUrl = StreamEngine.getAudioStreamUrl(song.videoId)
            runOnUiThread {
                if (streamUrl != null && exoPlayer != null) {
                    val mediaItem = MediaItem.fromUri(streamUrl)
                    exoPlayer?.setMediaItem(mediaItem)
                    exoPlayer?.prepare()
                    exoPlayer?.play()
                    updateFavoriteButtonState(song.videoId)
                } else {
                    Toast.makeText(this, "Oqim topilmadi!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun togglePlayPause() {
        exoPlayer?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    private fun playNext() {
        if (currentSongList.isNotEmpty()) {
            currentSongIndex = (currentSongIndex + 1) % currentSongList.size
            playSong(currentSongList[currentSongIndex])
        }
    }

    private fun playPrevious() {
        if (currentSongList.isNotEmpty()) {
            currentSongIndex = if (currentSongIndex - 1 < 0) currentSongList.size - 1 else currentSongIndex - 1
            playSong(currentSongList[currentSongIndex])
        }
    }

    private fun toggleAudioVideoMode() {
        isAudioOnlyMode = !isAudioOnlyMode
        if (isAudioOnlyMode) {
            btnMode.text = "🎧"
            playerView.visibility = View.GONE
            overlayLayout.visibility = View.VISIBLE
            searchBarLayout.visibility = View.VISIBLE
            Toast.makeText(this, "Klipsiz Audio Rejim (Overlay doimiy ochiq)", Toast.LENGTH_SHORT).show()
        } else {
            btnMode.text = "🎬"
            playerView.visibility = View.VISIBLE
            Toast.makeText(this, "Video Klip Rejimi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shufflePlaylist() {
        if (currentSongList.isNotEmpty()) {
            currentSongList = currentSongList.shuffled()
            currentSongIndex = 0
            playSong(currentSongList[0])
            Toast.makeText(this, "Pleylist aralashtirildi!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleFavorite() {
        if (currentSongList.isNotEmpty()) {
            val song = currentSongList[currentSongIndex]
            if (dbHelper.isFavorite(song.videoId)) {
                dbHelper.removeFavorite(song.videoId)
                btnFavorite.setTextColor(Color.WHITE)
                Toast.makeText(this, "Sevimlilardan o'chirildi", Toast.LENGTH_SHORT).show()
            } else {
                dbHelper.addFavorite(song.videoId, song.title, song.artist, song.duration, song.thumbnailUrl)
                btnFavorite.setTextColor(Color.RED)
                Toast.makeText(this, "Sevimlilarga qo'shildi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateFavoriteButtonState(videoId: String) {
        if (dbHelper.isFavorite(videoId)) {
            btnFavorite.setTextColor(Color.RED)
        } else {
            btnFavorite.setTextColor(Color.WHITE)
        }
    }

    private fun showSleepTimerDialog() {
        val times = arrayOf("15 daqiqa", "30 daqiqa", "45 daqiqa", "60 daqiqa", "O'chirish")
        AlertDialog.Builder(this)
            .setTitle("Uyqu Taymeri")
            .setItems(times) { _, which ->
                val minutes = when (which) {
                    0 -> 15L
                    1 -> 30L
                    2 -> 45L
                    3 -> 60L
                    else -> 0L
                }
                setSleepTimer(minutes)
            }
            .show()
    }

    private fun setSleepTimer(minutes: Long) {
        sleepTimer?.cancel()
        if (minutes > 0) {
            sleepTimer = object : CountDownTimer(minutes * 60 * 1000, 1000) {
                override fun onTick(millisUntilFinished: Long) {}
                override fun onFinish() {
                    exoPlayer?.pause()
                    Toast.makeText(this@MainActivity, "Uyqu taymeri tugadi, pleyer to'xtatildi.", Toast.LENGTH_LONG).show()
                }
            }.start()
            Toast.makeText(this, "$minutes daqiqadan so'ng pleyer to'xtaydi", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Uyqu taymeri o'chirildi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun downloadCurrentSong() {
        if (currentSongList.isNotEmpty()) {
            val song = currentSongList[currentSongIndex]
            thread {
                val streamUrl = StreamEngine.getAudioStreamUrl(song.videoId)
                runOnUiThread {
                    if (streamUrl != null) {
                        val request = DownloadManager.Request(Uri.parse(streamUrl)).apply {
                            setTitle(song.title)
                            setDescription("ZiyoStream Pro orqali yuklanmoqda...")
                            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, "${song.title}.mp4")
                        }
                        val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        dm.enqueue(request)
                        Toast.makeText(this, "Yuklab olish boshlandi...", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Yuklab olish imkonsiz!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun enterPipMode() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            enterPictureInPictureMode(android.app.PictureInPictureParams.Builder().build())
        } else {
            Toast.makeText(this, "PiP rejimi ushbu qurilmada qo'llab-quvvatlanmaydi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showMicBottomSheet() {
        val dialog = android.app.Dialog(this)
        val dialogLayout = LinearLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(32, 32, 32, 32)
        }

        // TabLayout (5 ta Tab)
        val tabLayout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            orientation = LinearLayout.HORIZONTAL
        }

        val tabs = listOf("🇺🇿 O'zbek", "🌍 Xorij", "🇹🇷 Turk", "🇷🇺 Rus", "❤️ Sevimlilar")
        val codes = listOf("uz", "global", "tr", "ru", "favorites")

        for (i in tabs.indices) {
            val tabBtn = Button(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                text = tabs[i]
                textSize = 12f
                setBackgroundColor(Color.parseColor("#333333"))
                setTextColor(Color.WHITE)
                setOnClickListener {
                    loadArtistsAndTop50(codes[i], dialogLayout)
                }
            }
            tabLayout.addView(tabBtn)
        }
        dialogLayout.addView(tabLayout)

        dialog.setContentView(dialogLayout)
        dialog.show()

        // Boshlang'ich O'zbek tabini yuklash
        loadArtistsAndTop50("uz", dialogLayout)
    }

    private fun loadArtistsAndTop50(countryCode: String, container: LinearLayout) {
        // Eski dinamik ro'yxat qismlarini tozalash (agar mavjud bo'lsa)
        if (container.childCount > 1) {
            container.removeViews(1, container.childCount - 1)
        }

        if (countryCode == "favorites") {
            val favs = dbHelper.getFavorites()
            val listView = ListView(this).apply {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, favs.map { "${it.artist} - ${it.title}" })
                setOnItemClickListener { _, _, position, _ ->
                    currentSongList = favs
                    currentSongIndex = position
                    playSong(favs[position])
                }
            }
            container.addView(listView)
            return
        }

        // Xonandalar ro'yxati va CheckBoxlar
        val artists = dbHelper.getArtists(countryCode)
        val artistsLayout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            orientation = LinearLayout.VERTICAL
            setPadding(0, 16, 0, 16)
        }

        val artistsTitle = TextView(this).apply {
            text = "Xonandalar (Belgilang va Aralashtiring):"
            setTextColor(Color.YELLOW)
            textSize = 14f
        }
        artistsLayout.addView(artistsTitle)

        for (artist in artists) {
            val cb = CheckBox(this).apply {
                text = artist.name
                isChecked = artist.isSelected
                setTextColor(Color.WHITE)
                setOnCheckedChangeListener { _, isChecked ->
                    dbHelper.updateArtistSelection(artist.name, isChecked)
                }
            }
            artistsLayout.addView(cb)
        }

        // Yangi xonanda qo'shish tugmasi
        val addArtistBtn = Button(this).apply {
            text = "➕ Yangi xonanda qo'shish"
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val input = EditText(this@MainActivity)
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Yangi xonanda qo'shish")
                    .setView(input)
                    .setPositiveButton("Qo'shish") { _, _ ->
                        val name = input.text.toString()
                        if (name.isNotEmpty()) {
                            dbHelper.addArtist(name, countryCode)
                            Toast.makeText(this@MainActivity, "Qo'shildi!", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .setNegativeButton("Bekor qilish", null)
                    .show()
            }
        }
        artistsLayout.addView(addArtistBtn)
        container.addView(artistsLayout)

        // TOP 50 Xit Qo'shiqlar ro'yxati
        val topLabel = TextView(this).apply {
            text = "🔥 Oxirgi Xit Qo'shiqlar — TOP 50:"
            setTextColor(Color.parseColor("#00E676"))
            textSize = 16f
            setPadding(0, 16, 0, 8)
        }
        container.addView(topLabel)

        val listView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        container.addView(listView)

        thread {
            val query = when(countryCode) {
                "uz" -> "Uzbek pop hits 2024"
                "tr" -> "Turkish pop hits"
                "ru" -> "Russian pop hits"
                else -> "Billboard global top 50"
            }
            val songs = StreamEngine.fetchTop50(query)
            runOnUiThread {
                if (songs.isNotEmpty()) {
                    listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, songs.map { "${it.artist} — ${it.title} (${it.duration})" })
                    listView.setOnItemClickListener { _, _, position, _ ->
                        currentSongList = songs
                        currentSongIndex = position
                        playSong(songs[position])
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        sleepTimer?.cancel()
        super.onDestroy()
    }
}