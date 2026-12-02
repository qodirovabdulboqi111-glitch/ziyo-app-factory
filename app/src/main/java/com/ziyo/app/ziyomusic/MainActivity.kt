package com.ziyo.app.ziyomusic

import android.app.Activity
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.io.File

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var tabHomeBtn: Button
    private lateinit var tabPlayerBtn: Button
    private lateinit var tabFavBtn: Button
    private lateinit var tabSearchBtn: Button
    private lateinit var tabSettingsBtn: Button

    private lateinit var homeLayout: LinearLayout
    private lateinit var playerLayout: LinearLayout
    private lateinit var favLayout: LinearLayout
    private lateinit var searchLayout: LinearLayout
    private lateinit var settingsLayout: LinearLayout

    private lateinit var songListView: ListView
    private lateinit var favListView: ListView
    private lateinit var searchListView: ListView

    private lateinit var titleTv: TextView
    private lateinit var artistTv: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var playPauseBtn: Button
    private lateinit var nextBtn: Button
    private lateinit var prevBtn: Button

    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var db: SQLiteDatabase

    private data class Song(val id: Int, val title: String, val artist: String, val path: String)
    private val allSongs = mutableListOf<Song>()
    private val favSongs = mutableListOf<Song>()
    private val searchSongs = mutableListOf<Song>()

    private var currentSongIndex = 0
    private var isPlaying = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }

        initDatabase()
        createDummySongsIfEmpty()
        loadSongsFromDb()

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#121212"))
        }

        val contentContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        homeLayout = createHomeLayout()
        playerLayout = createPlayerLayout()
        favLayout = createFavLayout()
        searchLayout = createSearchLayout()
        settingsLayout = createSettingsLayout()

        contentContainer.addView(homeLayout)
        contentContainer.addView(playerLayout)
        contentContainer.addView(favLayout)
        contentContainer.addView(searchLayout)
        contentContainer.addView(settingsLayout)

        val navBar = createBottomNavBar()

        rootLayout.addView(contentContainer)
        rootLayout.addView(navBar)

        setContentView(rootLayout)
        showTab(0)
        updateSongList()
        updateFavList()
    }

    private fun initDatabase() {
        val dbFile = File(filesDir, "ziyomusic.db")
        db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        db.execSQL("CREATE TABLE IF NOT EXISTS songs (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, artist TEXT, path TEXT)")
        db.execSQL("CREATE TABLE IF NOT EXISTS favorites (id INTEGER PRIMARY KEY, title TEXT, artist TEXT, path TEXT)")
    }

    private fun createDummySongsIfEmpty() {
        val cursor = db.rawQuery("SELECT COUNT(*) FROM songs", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()

        if (count == 0) {
            val dummyList = listOf(
                Song(1, "Ziyo Intro", "ZiyoMusic Studio", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
                Song(2, "Milliy Navo", "Ustoza", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
                Song(3, "Kelajak Sari", "Modern Beat", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"),
                Song(4, "Tungi Shahar", "Acoustic Dream", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"),
                Song(5, "Bahor Nafasi", "Folk Band", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3")
            )
            for (song in dummyList) {
                val cv = ContentValues().apply {
                    put("title", song.title)
                    put("artist", song.artist)
                    put("path", song.path)
                }
                db.insert("songs", null, cv)
            }
        }
    }

    private fun loadSongsFromDb() {
        allSongs.clear()
        val cursor = db.rawQuery("SELECT id, title, artist, path FROM songs", null)
        while (cursor.moveToNext()) {
            allSongs.add(Song(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3)))
        }
        cursor.close()

        favSongs.clear()
        val favCursor = db.rawQuery("SELECT id, title, artist, path FROM favorites", null)
        while (favCursor.moveToNext()) {
            favSongs.add(Song(favCursor.getInt(0), favCursor.getString(1), favCursor.getString(2), favCursor.getString(3)))
        }
        favCursor.close()
    }

    private fun createHomeLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            setPadding(24, 24, 24, 24)

            val header = TextView(this@MainActivity).apply {
                text = "ZiyoMusic - Asosiy"
                textSize = 22f
                setTextColor(Color.WHITE)
                setPadding(0, 0, 0, 16)
            }
            addView(header)

            songListView = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
                setOnItemClickListener { _, _, position, _ ->
                    currentSongIndex = position
                    playSong(allSongs[currentSongIndex])
                    showTab(1)
                }
            }
            addView(songListView)
        }
    }

    private fun createPlayerLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            setPadding(40, 40, 40, 40)
            gravity = Gravity.CENTER_HORIZONTAL

            val artBox = TextView(this@MainActivity).apply {
                text = "🎵"
                textSize = 80f
                gravity = Gravity.CENTER
                setPadding(0, 60, 0, 60)
            }
            addView(artBox)

            titleTv = TextView(this@MainActivity).apply {
                text = "Qo'shiq nomi"
                textSize = 20f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            }
            addView(titleTv)

            artistTv = TextView(this@MainActivity).apply {
                text = "Ijrochi"
                textSize = 14f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
                setPadding(0, 10, 0, 40)
            }
            addView(artistTv)

            seekBar = SeekBar(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                        if (fromUser && mediaPlayer != null) {
                            mediaPlayer?.seekTo(progress)
                        }
                    }
                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                })
            }
            addView(seekBar)

            val controlsLayout = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                setPadding(0, 40, 0, 0)
            }

            prevBtn = Button(this@MainActivity).apply {
                text = "⏮"
                setOnClickListener { playPrevious() }
            }
            playPauseBtn = Button(this@MainActivity).apply {
                text = "▶"
                setOnClickListener { togglePlayPause() }
            }
            nextBtn = Button(this@MainActivity).apply {
                text = "⏭"
                setOnClickListener { playNext() }
            }

            val favBtn = Button(this@MainActivity).apply {
                text = "❤"
                setOnClickListener { toggleFavorite() }
            }

            controlsLayout.addView(prevBtn)
            controlsLayout.addView(playPauseBtn)
            controlsLayout.addView(nextBtn)
            controlsLayout.addView(favBtn)

            addView(controlsLayout)
        }
    }

    private fun createFavLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            setPadding(24, 24, 24, 24)

            val header = TextView(this@MainActivity).apply {
                text = "Sevimlilar"
                textSize = 22f
                setTextColor(Color.WHITE)
                setPadding(0, 0, 0, 16)
            }
            addView(header)

            favListView = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
                setOnItemClickListener { _, _, position, _ ->
                    if (favSongs.isNotEmpty()) {
                        val song = favSongs[position]
                        val index = allSongs.indexOfFirst { it.id == song.id }
                        if (index != -1) {
                            currentSongIndex = index
                            playSong(allSongs[currentSongIndex])
                            showTab(1)
                        }
                    }
                }
            }
            addView(favListView)
        }
    }

    private fun createSearchLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            setPadding(24, 24, 24, 24)

            val searchInput = EditText(this@MainActivity).apply {
                hint = "Qo'shiq yoki ijrochi..."
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
            }
            addView(searchInput)

            val searchBtn = Button(this@MainActivity).apply {
                text = "Qidirish"
                setOnClickListener {
                    val query = searchInput.text.toString().lowercase()
                    searchSongs.clear()
                    searchSongs.addAll(allSongs.filter { it.title.lowercase().contains(query) || it.artist.lowercase().contains(query) })
                    val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, searchSongs.map { "${it.title} - ${it.artist}" })
                    searchListView.adapter = adapter
                }
            }
            addView(searchBtn)

            searchListView = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
                setOnItemClickListener { _, _, position, _ ->
                    if (searchSongs.isNotEmpty()) {
                        val song = searchSongs[position]
                        val index = allSongs.indexOfFirst { it.id == song.id }
                        if (index != -1) {
                            currentSongIndex = index
                            playSong(allSongs[currentSongIndex])
                            showTab(1)
                        }
                    }
                }
            }
            addView(searchListView)
        }
    }

    private fun createSettingsLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            setPadding(40, 40, 40, 40)

            val title = TextView(this@MainActivity).apply {
                text = "Sozlamalar"
                textSize = 22f
                setTextColor(Color.WHITE)
                setPadding(0, 0, 0, 30)
            }
            addView(title)

            val info = TextView(this@MainActivity).apply {
                text = "Ilova nomi: ZiyoMusic\nPaket: com.ziyo.app.ziyomusic\nVersiya: 1.0.0\nSDK: 34 (Android 14)"
                textSize = 16f
                setTextColor(Color.LTGRAY)
            }
            addView(info)

            val clearDbBtn = Button(this@MainActivity).apply {
                text = "Bazani tozalash va yangilash"
                setPadding(0, 40, 0, 0)
                setOnClickListener {
                    db.execSQL("DELETE FROM songs")
                    createDummySongsIfEmpty()
                    loadSongsFromDb()
                    updateSongList()
                    updateFavList()
                    Toast.makeText(this@MainActivity, "Baza yangilandi", Toast.LENGTH_SHORT).show()
                }
            }
            addView(clearDbBtn)
        }
    }

    private fun createBottomNavBar(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 140)
            setBackgroundColor(Color.parseColor("#1F1F1F"))

            val btnParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)

            tabHomeBtn = Button(this@MainActivity).apply { text = "🏠"; layoutParams = btnParams; setOnClickListener { showTab(0) } }
            tabPlayerBtn = Button(this@MainActivity).apply { text = "🎵"; layoutParams = btnParams; setOnClickListener { showTab(1) } }
            tabFavBtn = Button(this@MainActivity).apply { text = "❤"; layoutParams = btnParams; setOnClickListener { showTab(2) } }
            tabSearchBtn = Button(this@MainActivity).apply { text = "🔍"; layoutParams = btnParams; setOnClickListener { showTab(3) } }
            tabSettingsBtn = Button(this@MainActivity).apply { text = "⚙"; layoutParams = btnParams; setOnClickListener { showTab(4) } }

            addView(tabHomeBtn)
            addView(tabPlayerBtn)
            addView(tabFavBtn)
            addView(tabSearchBtn)
            addView(tabSettingsBtn)
        }
    }

    private fun showTab(index: Int) {
        homeLayout.visibility = if (index == 0) View.VISIBLE else View.GONE
        playerLayout.visibility = if (index == 1) View.VISIBLE else View.GONE
        favLayout.visibility = if (index == 2) View.VISIBLE else View.GONE
        searchLayout.visibility = if (index == 3) View.VISIBLE else View.GONE
        settingsLayout.visibility = if (index == 4) View.VISIBLE else View.GONE
    }

    private fun updateSongList() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, allSongs.map { "${it.title} - ${it.artist}" })
        songListView.adapter = adapter
    }

    private fun updateFavList() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, favSongs.map { "${it.title} - ${it.artist}" })
        favListView.adapter = adapter
    }

    private fun playSong(song: Song) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(song.path)
                prepareAsync()
                setOnPreparedListener { 
                    start()
                    isPlaying = true
                    playPauseBtn.text = "⏸"
                    seekBar.max = duration
                    updateSeekBar()
                }
                setOnCompletionListener {
                    playNext()
                }
            }
            titleTv.text = song.title
            artistTv.text = song.artist
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun togglePlayPause() {
        if (mediaPlayer == null) {
            if (allSongs.isNotEmpty()) playSong(allSongs[currentSongIndex])
            return
        }
        if (isPlaying) {
            mediaPlayer?.pause()
            isPlaying = false
            playPauseBtn.text = "▶"
        } else {
            mediaPlayer?.start()
            isPlaying = true
            playPauseBtn.text = "⏸"
            updateSeekBar()
        }
    }

    private fun playNext() {
        if (allSongs.isEmpty()) return
        currentSongIndex = (currentSongIndex + 1) % allSongs.size
        playSong(allSongs[currentSongIndex])
    }

    private fun playPrevious() {
        if (allSongs.isEmpty()) return
        currentSongIndex = if (currentSongIndex - 1 < 0) allSongs.size - 1 else currentSongIndex - 1
        playSong(allSongs[currentSongIndex])
    }

    private fun toggleFavorite() {
        if (allSongs.isEmpty()) return
        val song = allSongs[currentSongIndex]
        val exists = favSongs.any { it.id == song.id }
        if (exists) {
            db.delete("favorites", "id = ?", arrayOf(song.id.toString()))
            Toast.makeText(this, "Sevimlilardan o'chirildi", Toast.LENGTH_SHORT).show()
        } else {
            val cv = ContentValues().apply {
                put("id", song.id)
                put("title", song.title)
                put("artist", song.artist)
                put("path", song.path)
            }
            db.insert("favorites", null, cv)
            Toast.makeText(this, "Sevimlilarga qo'shildi", Toast.LENGTH_SHORT).show()
        }
        loadSongsFromDb()
        updateFavList()
    }

    private fun updateSeekBar() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                mediaPlayer?.let {
                    if (isPlaying) {
                        seekBar.progress = it.currentPosition
                        handler.postDelayed(this, 1000)
                    }
                }
            }
        }, 1000)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        db.close()
    }
}