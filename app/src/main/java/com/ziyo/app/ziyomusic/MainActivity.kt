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
import android.widget.*
import java.io.IOException

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var tabHomeBtn: Button
    private lateinit var tabSearchBtn: Button
    private lateinit var tabFavBtn: Button

    private lateinit var homeLayout: LinearLayout
    private lateinit var searchLayout: LinearLayout
    private lateinit var favLayout: LinearLayout

    private lateinit var listViewHome: ListView
    private lateinit var listViewSearch: ListView
    private lateinit var listViewFav: ListView
    private lateinit var searchInput: EditText

    private lateinit var playerLayout: LinearLayout
    private lateinit var playerTitle: TextView
    private lateinit var playPauseBtn: Button
    private lateinit var seekBar: SeekBar

    private var mediaPlayer: MediaPlayer? = null
    private var db: SQLiteDatabase? = null
    private val handler = Handler(Looper.getMainLooper())

    data class Song(val id: Int, val title: String, val artist: String, val url: String)

    private val allSongs = listOf(
        Song(1, "Ziyo Navo", "Milliy", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
        Song(2, "Bahor Oqshomi", "Estrada", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
        Song(3, "Yurak Sadosi", "Mumtoz", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"),
        Song(4, "Toshkent Oqshomi", "Zamonaviy", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"),
        Song(5, "Samarqand Yulduzlari", "Folk", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3")
    )

    private var currentPlayingSong: Song? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }

        initDatabase()

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val titleHeader = TextView(this).apply {
            text = "ZiyoMusic"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
            setBackgroundColor(Color.parseColor("#1F1F1F"))
        }
        rootLayout.addView(titleHeader, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        val contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(contentContainer)

        homeLayout = createTabPage()
        searchLayout = createSearchPage()
        favLayout = createFavPage()

        contentContainer.addView(homeLayout)
        contentContainer.addView(searchLayout)
        contentContainer.addView(favLayout)

        playerLayout = createPlayerBar()
        rootLayout.addView(playerLayout)

        val bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            setPadding(10, 10, 10, 10)
        }
        rootLayout.addView(bottomNav, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        tabHomeBtn = createNavButton("Bosh sahifa") { switchTab(0) }
        tabSearchBtn = createNavButton("Qidiruv") { switchTab(1) }
        tabFavBtn = createNavButton("Sevimli") { switchTab(2) }

        bottomNav.addView(tabHomeBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bottomNav.addView(tabSearchBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bottomNav.addView(tabFavBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        setContentView(rootLayout)

        setupAdapters()
        switchTab(0)
    }

    private fun initDatabase() {
        val dbFile = getDatabasePath("ziyomusic.db").apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }
        db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        db?.execSQL("CREATE TABLE IF NOT EXISTS favorites (id INTEGER PRIMARY KEY)")
    }

    private fun createTabPage(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            val tv = TextView(this@MainActivity).apply {
                text = "Tavsiya etilgan musiqalar"
                setTextColor(Color.WHITE)
                textSize = 18f
                setPadding(0, 0, 0, 10)
            }
            addView(tv)
            listViewHome = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            }
            addView(listViewHome)
        }
    }

    private fun createSearchPage(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            visibility = View.GONE

            searchInput = EditText(this@MainActivity).apply {
                hint = "Musiqa izlash..."
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#2C2C2C"))
                setPadding(20, 20, 20, 20)
            }
            addView(searchInput)

            val searchBtn = Button(this@MainActivity).apply {
                text = "Qidirish"
                setBackgroundColor(Color.parseColor("#1DB954"))
                setTextColor(Color.WHITE)
                setOnClickListener { performSearch(searchInput.text.toString()) }
            }
            addView(searchBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 15, 0, 15) })

            listViewSearch = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            }
            addView(listViewSearch)
        }
    }

    private fun createFavPage(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            visibility = View.GONE

            val tv = TextView(this@MainActivity).apply {
                text = "Sevimli треклар"
                setTextColor(Color.WHITE)
                textSize = 18f
                setPadding(0, 0, 0, 10)
            }
            addView(tv)
            listViewFav = ListView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            }
            addView(listViewFav)
        }
    }

    private fun createPlayerBar(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#282828"))
            setPadding(20, 15, 20, 15)
            visibility = View.GONE

            playerTitle = TextView(this@MainActivity).apply {
                text = "Tanlanmagan"
                setTextColor(Color.WHITE)
                textSize = 16f
            }
            addView(playerTitle)

            seekBar = SeekBar(this@MainActivity).apply {
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                        if (fromUser) mediaPlayer?.seekTo(progress)
                    }
                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                })
            }
            addView(seekBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

            val controls = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            playPauseBtn = Button(this@MainActivity).apply {
                text = "⏸"
                setBackgroundColor(Color.TRANSPARENT)
                setTextColor(Color.WHITE)
                textSize = 20f
                setOnClickListener { togglePlayPause() }
            }
            controls.addView(playPauseBtn)

            val favControlBtn = Button(this@MainActivity).apply {
                text = "❤️"
                setBackgroundColor(Color.TRANSPARENT)
                setTextColor(Color.WHITE)
                textSize = 20f
                setOnClickListener { currentPlayingSong?.let { toggleFavorite(it.id); refreshFavList() } }
            }
            controls.addView(favControlBtn)

            addView(controls)
        }
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = title
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.WHITE)
            setOnClickListener { onClick() }
        }
    }

    private fun switchTab(index: Int) {
        homeLayout.visibility = if (index == 0) View.VISIBLE else View.GONE
        searchLayout.visibility = if (index == 1) View.VISIBLE else View.GONE
        favLayout.visibility = if (index == 2) View.VISIBLE else View.GONE

        tabHomeBtn.setTextColor(if (index == 0) Color.parseColor("#1DB954") else Color.WHITE)
        tabSearchBtn.setTextColor(if (index == 1) Color.parseColor("#1DB954") else Color.WHITE)
        tabFavBtn.setTextColor(if (index == 2) Color.parseColor("#1DB954") else Color.WHITE)

        if (index == 2) refreshFavList()
    }

    private fun setupAdapters() {
        updateSongListView(listViewHome, allSongs)
        listViewHome.setOnItemClickListener { _, _, position, _ -> playSong(allSongs[position]) }

        listViewSearch.setOnItemClickListener { _, _, position, _ ->
            val query = searchInput.text.toString()
            val filtered = allSongs.filter { it.title.contains(query, true) || it.artist.contains(query, true) }
            playSong(filtered[position])
        }

        listViewFav.setOnItemClickListener { _, _, _, _ ->
            // Fav list click implementation if needed
        }
    }

    private fun updateSongListView(listView: ListView, songs: List<Song>) {
        val adapter = object : ArrayAdapter<Song>(this, android.R.layout.simple_list_item_2, android.R.id.text1, songs) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val song = getItem(position)
                val t1 = view.findViewById<TextView>(android.R.id.text1)
                val t2 = view.findViewById<TextView>(android.R.id.text2)
                t1.text = song?.title
                t1.setTextColor(Color.WHITE)
                t2.text = song?.artist
                t2.setTextColor(Color.GRAY)
                view.setBackgroundColor(Color.parseColor("#121212"))
                return view
            }
        }
        listView.adapter = adapter
    }

    private fun performSearch(query: String) {
        val filtered = allSongs.filter { it.title.contains(query, true) || it.artist.contains(query, true) }
        updateSongListView(listViewSearch, filtered)
    }

    private fun refreshFavList() {
        val favIds = mutableSetOf<Int>()
        val cursor = db?.rawQuery("SELECT id FROM favorites", null)
        cursor?.use {
            while (it.moveToNext()) {
                favIds.add(it.getInt(0))
            }
        }
        val favSongs = allSongs.filter { favIds.contains(it.id) }
        updateSongListView(listViewFav, favSongs)
        listViewFav.setOnItemClickListener { _, _, position, _ -> playSong(favSongs[position]) }
    }

    private fun toggleFavorite(songId: Int) {
        val cursor = db?.rawQuery("SELECT id FROM favorites WHERE id = ?", arrayOf(songId.toString()))
        if (cursor != null && cursor.moveToFirst()) {
            db?.execSQL("DELETE FROM favorites WHERE id = ?", arrayOf(songId))
            cursor.close()
            Toast.makeText(this, "Sevimlilardan o'chirildi", Toast.LENGTH_SHORT).show()
        } else {
            cursor?.close()
            val values = ContentValues().apply { put("id", songId) }
            db?.insert("favorites", null, values)
            Toast.makeText(this, "Sevimlilarga qo'shildi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun playSong(song: Song) {
        currentPlayingSong = song
        playerLayout.visibility = View.VISIBLE
        playerTitle.text = "${song.title} - ${song.artist}"

        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(song.url)
            prepareAsync()
            setOnPreparedListener {
                start()
                playPauseBtn.text = "⏸"
                seekBar.max = duration
                startSeekBarUpdate()
            }
            setOnCompletionListener {
                playPauseBtn.text = "▶"
            }
        }
    }

    private fun togglePlayPause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                playPauseBtn.text = "▶"
            } else {
                it.start()
                playPauseBtn.text = "⏸"
            }
        }
    }

    private fun startSeekBarUpdate() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                mediaPlayer?.let {
                    if (it.isPlaying) {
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
        db?.close()
    }
}