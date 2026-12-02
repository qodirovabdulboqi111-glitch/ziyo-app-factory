package com.ziyo.app.ilovamusic

import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var tabHomeBtn: Button
    private lateinit var tabFavoritesBtn: Button
    private lateinit var tabSearchBtn: Button
    
    private lateinit var homeContainer: LinearLayout
    private lateinit var favoritesContainer: LinearLayout
    private lateinit var searchContainer: LinearLayout
    
    private lateinit var musicListView: ListView
    private lateinit var favoritesListView: ListView
    private lateinit var searchListView: ListView
    
    private lateinit var searchInput: EditText
    private lateinit var searchBtn: Button
    
    private lateinit var playerLayout: LinearLayout
    private lateinit var playerTitle: TextView
    private lateinit var playPauseBtn: Button
    private lateinit var stopBtn: Button
    private lateinit var favToggleBtn: Button
    
    private var mediaPlayer: MediaPlayer? = null
    private var currentSong: Song? = null
    private var isPlaying = false
    
    
    data class Song(val id: Int, val title: String, val artist: String, val url: String)
    
    private val allSongs = listOf(
        Song(1, "Acoustic Breeze", "Bensound", "https://www.bensound.com/bensound-music/bensound-acousticbreeze.mp3"),
        Song(2, "Creative Minds", "Bensound", "https://www.bensound.com/bensound-music/bensound-creativeminds.mp3"),
        Song(3, "A New Beginning", "Bensound", "https://www.bensound.com/bensound-music/bensound-anewbeginning.mp3"),
        Song(4, "Ukulele", "Bensound", "https://www.bensound.com/bensound-music/bensound-ukulele.mp3"),
        Song(5, "Sunny", "Bensound", "https://www.bensound.com/bensound-music/bensound-sunny.mp3")
    )

    class MusicDbHelper(activity: Activity) {
        private val db: SQLiteDatabase = activity.openOrCreateDatabase("ilovamusic.db", MODE_PRIVATE, null)
        
        init {
            db.execSQL("CREATE TABLE IF NOT EXISTS favorites (id INTEGER PRIMARY KEY, title TEXT, artist TEXT, url TEXT)")
        }
        
        fun addFavorite(song: Song) {
            val values = ContentValues().apply {
                put("id", song.id)
                put("title", song.title)
                put("artist", song.artist)
                put("url", song.url)
            }
            db.insertWithOnConflict("favorites", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        }
        
        fun removeFavorite(songId: Int) {
            db.delete("favorites", "id = ?", arrayOf(songId.toString()))
        }
        
        fun isFavorite(songId: Int): Boolean {
            val cursor = db.rawQuery("SELECT * FROM favorites WHERE id = ?", arrayOf(songId.toString()))
            val exists = cursor.moveToFirst()
            cursor.close()
            return exists
        }
        
        fun getFavorites(): List<Song> {
            val list = mutableListOf<Song>()
            val cursor = db.rawQuery("SELECT id, title, artist, url FROM favorites", null)
            while (cursor.moveToNext()) {
                list.add(Song(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3)))
            }
            cursor.close()
            return list
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = MusicDbHelper(this)
        
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
        }
        
        setupHeader()
        setupNavigation()
        setupContainers()
        setupPlayerBar()
        
        setContentView(rootLayout)
        
        loadSongsToListView(musicListView, allSongs)
        loadFavorites()
    }

    private fun setupHeader() {
        val header = TextView(this).apply {
            text = "ilovamusic"
            textSize = 22f
            setTextColor(Color.WHITE
            setPadding(30, 40, 30, 20)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        rootLayout.addView(header)
    }

    private fun setupNavigation() {
        val navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(20, 10, 20, 10)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
        }
        
        val btnParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(5, 0, 5, 0)
        }
        
        tabHomeBtn = Button(this).apply {
            text = "Bosh sahifa"
            setBackgroundColor(Color.parseColor("#BB86FC"))
            setTextColor(Color.BLACK)
            layoutParams = btnParams
            setOnClickListener { switchTab(0) }
        }
        
        tabFavoritesBtn = Button(this).apply {
            text = "Sevimli"
            setBackgroundColor(Color.parseColor("#2D2D2D"))
            setTextColor(Color.WHITE)
            layoutParams = btnParams
            setOnClickListener { switchTab(1) }
        }
        
        tabSearchBtn = Button(this).apply {
            text = "Qidiruv"
            setBackgroundColor(Color.parseColor("#2D2D2D"))
            setTextColor(Color.WHITE)
            layoutParams = btnParams
            setOnClickListener { switchTab(2) }
        }
        
        navLayout.addView(tabHomeBtn)
        navLayout.addView(tabFavoritesBtn)
        navLayout.addView(tabSearchBtn)
        rootLayout.addView(navLayout)
    }

    private fun setupContainers() {
        val contentParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        
        homeContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = contentParams
            visibility = View.VISIBLE
            musicListView = ListView(this@MainActivity)
            addView(musicListView)
        }
        
        favoritesContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = contentParams
            visibility = View.GONE
            favoritesListView = ListView(this@MainActivity)
            addView(favoritesListView)
        }
        
        searchContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = contentParams
            visibility = View.GONE
            
            val searchBar = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(20, 20, 20, 10)
                searchInput = EditText(this@MainActivity).apply {
                    hint = "Musiqa qidirish..."
                    setHintTextColor(Color.GRAY)
                    setTextColor(Color.WHITE
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }
                searchBtn = Button(this@MainActivity).apply {
                    text = "Izlash"
                    setOnClickListener { performSearch() }
                }
                addView(searchInput)
                addView(searchBtn)
            }
            addView(searchBar)
            
            searchListView = ListView(this@MainActivity)
            addView(searchListView)
        }
        
        rootLayout.addView(homeContainer)
        rootLayout.addView(favoritesContainer)
        rootLayout.addView(searchContainer)
    }

    private fun setupPlayerBar() {
        playerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            setPadding(20, 20, 20, 20)
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
        }
        
        playerTitle = TextView(this).apply {
            text = "Tanlanmagan"
            setTextColor(Color.WHITE)
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        
        favToggleBtn = Button(this).apply {
            text = "♡"
            textSize = 18f
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.WHITE)
            setOnClickListener { toggleCurrentFavorite() }
        }
        
        playPauseBtn = Button(this).apply {
            text = "▶"
            setBackgroundColor(Color.parseColor("#BB86FC"))
            setTextColor(Color.BLACK)
            setOnClickListener { togglePlayPause() }
        }
        
        stopBtn = Button(this).apply {
            text = "⏹"
            setBackgroundColor(Color.parseColor("#CF6679"))
            setTextColor(Color.WHITE)
            setOnClickListener { stopMusic() }
        }
        
        playerLayout.addView(playerTitle)
        playerLayout.addView(favToggleBtn)
        playerLayout.addView(playPauseBtn)
        playerLayout.addView(stopBtn)
        
        rootLayout.addView(playerLayout)
    }

    private fun switchTab(index: Int) {
        homeContainer.visibility = if (index == 0) View.VISIBLE else View.GONE
        favoritesContainer.visibility = if (index == 1) View.VISIBLE else View.GONE
        searchContainer.visibility = if (index == 2) View.VISIBLE else View.GONE
        
        tabHomeBtn.setBackgroundColor(Color.parseColor(if (index == 0) "#BB86FC" else "#2D2D2D"))
        tabHomeBtn.setTextColor(if (index == 0) Color.BLACK else Color.WHITE)
        
        tabFavoritesBtn.setBackgroundColor(Color.parseColor(if (index == 1) "#BB86FC" else "#2D2D2D"))
        tabFavoritesBtn.setTextColor(if (index == 1) Color.BLACK else Color.WHITE)
        
        tabSearchBtn.setBackgroundColor(Color.parseColor(if (index == 2) "#BB86FC" else "#2D2D2D"))
        tabSearchBtn.setTextColor(if (index == 2) Color.BLACK else Color.WHITE)
        
        if (index == 1) {
            loadFavorites()
        }
    }

    private fun loadSongsToListView(listView: ListView, songs: List<Song>) {
        val adapter = object : ArrayAdapter<Song>(this, android.R.layout.simple_list_item_2, android.R.id.text1, songs) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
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
        listView.setOnItemClickListener { _, _, pos, _ ->
            playSong(songs[pos])
        }
    }

    private fun playSong(song: Song) {
        currentSong = song
        playerLayout.visibility = View.VISIBLE
        playerTitle.text = "${song.title} - ${song.artist}"
        updateFavButtonState()
        
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(song.url)
            prepareAsync()
            setOnPreparedListener {
                start()
                isPlaying = true
                playPauseBtn.text = "⏸"
            }
            setOnCompletionListener {
                isPlaying = false
                playPauseBtn.text = "▶"
            }
        }
    }

    private fun togglePlayPause() {
        mediaPlayer?.let {
            if (isPlaying) {
                it.pause()
                isPlaying = false
                playPauseBtn.text = "▶"
            } else {
                it.start()
                isPlaying = true
                playPauseBtn.text = "⏸"
            }
        }
    }

    private fun stopMusic() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false
        playerLayout.visibility = View.GONE
    }

    private fun toggleCurrentFavorite() {
        currentSong?.let {
            if (dbHelper.isFavorite(it.id)) {
                dbHelper.removeFavorite(it.id)
                Toast.makeText(this, "Sevimlilardan o'chirildi", Toast.LENGTH_SHORT).show()
            } else {
                dbHelper.addFavorite(it)
                Toast.makeText(this, "Sevimlilarga qo'shildi", Toast.LENGTH_SHORT).show()
            }
            updateFavButtonState()
            loadFavorites()
        }
    }

    private fun updateFavButtonState() {
        currentSong?.let {
            if (dbHelper.isFavorite(it.id)) {
                favToggleBtn.text = "♥"
                favToggleBtn.setTextColor(Color.parseColor("#BB86FC"))
            } else {
                favToggleBtn.text = "♡"
                favToggleBtn.setTextColor(Color.WHITE)
            }
        }
    }

    private fun loadFavorites() {
        val favs = dbHelper.getFavorites()
        loadSongsToListView(favoritesListView, favs)
    }

    private fun performSearch() {
        val query = searchInput.text.toString().trim().lowercase()
        val results = allSongs.filter {
            it.title.lowercase().contains(query) || it.artist.lowercase().contains(query)
        }
        loadSongsToListView(searchListView, results)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}))