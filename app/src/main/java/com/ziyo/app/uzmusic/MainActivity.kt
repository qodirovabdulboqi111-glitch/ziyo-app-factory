package com.ziyo.app.uzmusic

import android.app.Activity
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var contentLayout: LinearLayout
    private lateinit var playerLayout: LinearLayout
    
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrackTitle: TextView? = null
    private var playPauseButton: Button? = null
    private var currentPlayingId: Int = -1

    private val tracks = listOf(
        Track(1, "Sarvinoz", "O'zbek Milliy", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
        Track(2, "Bahor", "Estrada", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
        Track(3, "Yomg'ir", "Pop", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Header
        val header = TextView(this).apply {
            text = "UzMusic"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 40)
            setBackgroundColor(Color.parseColor("#1F1F1F"))
        }
        rootLayout.addView(header, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        // Content Area (Tabs)
        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 30, 30, 30)
        }
        val contentParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        rootLayout.addView(contentLayout, contentParams)

        // Mini Player Bar
        playerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#282828"))
            setPadding(20, 20, 20, 20)
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
        }
        
        currentTrackTitle = TextView(this).apply {
            text = "Pleyer bo'sh"
            setTextColor(Color.WHITE)
            textSize = 14f
        }
        val playerParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        playerLayout.addView(currentTrackTitle, playerParams)

        playPauseButton = Button(this).apply {
            text = "⏸"
            setOnClickListener { togglePlayPause() }
        }
        playerLayout.addView(playPauseButton, LinearLayout.LayoutParams(120, 100))

        rootLayout.addView(playerLayout, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        // Bottom Navigation
        val navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1F1F1F"))
            setPadding(10, 10, 10, 10)
        }
        
        val btnHome = Button(this).apply {
            text = "Asosiy"
            setOnClickListener { showHomeTab() }
        }
        val btnSearch = Button(this).apply {
            text = "Qidiruv"
            setOnClickListener { showSearchTab() }
        }
        val btnFavorites = Button(this).apply {
            text = "Sevimlilar"
            setOnClickListener { showFavoritesTab() }
        }

        val navParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        navBar.addView(btnHome, navParams)
        navBar.addView(btnSearch, navParams)
        navBar.addView(btnFavorites, navParams)

        rootLayout.addView(navBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        setContentView(rootLayout)
        showHomeTab()
    }

    private fun showHomeTab() {
        contentLayout.removeAllViews()
        val title = TextView(this).apply {
            text = "Tavsiya etilgan qo'shiqlar"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 20)
        }
        contentLayout.addView(title)

        val listView = ListView(this)
        val adapter = TrackAdapter(this, tracks) {
            track -> playTrack(track)
        }
        listView.adapter = adapter
        contentLayout.addView(listView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))
    }

    private fun showSearchTab() {
        contentLayout.removeAllViews()
        
        val searchInput = EditText(this).apply {
            hint = "Qo'shiq yoki artist..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
        }
        contentLayout.addView(searchInput)

        val searchResultsList = ListView(this)
        contentLayout.addView(searchResultsList, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))

        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                val filtered = tracks.filter { it.title.lowercase().contains(query) || it.artist.lowercase().contains(query) }
                val adapter = TrackAdapter(this@MainActivity, filtered) { track -> playTrack(track) }
                searchResultsList.adapter = adapter
            }
        })
    }

    private fun showFavoritesTab() {
        contentLayout.removeAllViews()
        val title = TextView(this).apply {
            text = "Sevimli qo'shiqlar"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 20)
        }
        contentLayout.addView(title)

        val favIds = dbHelper.getFavorites()
        val favTracks = tracks.filter { favIds.contains(it.id) }

        val listView = ListView(this)
        val adapter = TrackAdapter(this, favTracks) { track -> playTrack(track) }
        listView.adapter = adapter
        contentLayout.addView(listView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))
    }

    private fun playTrack(track: Track) {
        currentPlayingId = track.id
        currentTrackTitle?.text = "${track.title} - ${track.artist}"
        playerLayout.visibility = View.VISIBLE

        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(track.url)
            prepareAsync()
            setOnPreparedListener { start() }
        }
        playPauseButton?.text = "⏸"
    }

    private fun togglePlayPause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                playPauseButton?.text = "▶"
            } else {
                it.start()
                playPauseButton?.text = "⏸"
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }

    data class Track(val id: Int, val title: String, val artist: String, val url: String)

    class TrackAdapter(val context: Context, val list: List<Track>, val onPlayClick: (Track) -> Unit) : BaseAdapter() {
        override fun getCount(): Int = list.size
        override fun getItem(position: Int): Any = list[position]
        override fun getItemId(position: Int): Long = list[position].id.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val item = list[position]
            val layout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(10, 20, 10, 20)
                gravity = Gravity.CENTER_VERTICAL
            }

            val textLayout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
            }
            val tvTitle = TextView(context).apply {
                text = item.title
                setTextColor(Color.WHITE)
                textSize = 16f
            }
            val tvArtist = TextView(context).apply {
                text = item.artist
                setTextColor(Color.GRAY)
                textSize = 12f
            }
            textLayout.addView(tvTitle)
            textLayout.addView(tvArtist)

            val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            layout.addView(textLayout, params)

            val btnPlay = Button(context).apply {
                text = "▶"
                setOnClickListener { onPlayClick(item) }
            }
            layout.addView(btnPlay, LinearLayout.LayoutParams(100, 90))

            val dbHelper = DatabaseHelper(context)
            val isFav = dbHelper.getFavorites().contains(item.id)
            val btnFav = Button(context).apply {
                text = if (isFav) "♥" else "♡"
                setOnClickListener {
                    if (dbHelper.getFavorites().contains(item.id)) {
                        dbHelper.removeFavorite(item.id)
                        text = "♡"
                    } else {
                        dbHelper.addFavorite(item.id)
                        text = "♥"
                    }
                }
            }
            layout.addView(btnFav, LinearLayout.LayoutParams(100, 90))

            return layout
        }
    }

    class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "uzmusic.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase?) {
            db?.execSQL("CREATE TABLE favorites (id INTEGER PRIMARY KEY)")
        }
        override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
            db?.execSQL("DROP TABLE IF EXISTS favorites")
            onCreate(db)
        }

        fun addFavorite(id: Int) {
            val db = writableDatabase
            db.execSQL("INSERT OR IGNORE INTO favorites (id) VALUES ($id)")
            db.close()
        }

        fun removeFavorite(id: Int) {
            val db = writableDatabase
            db.execSQL("DELETE FROM favorites WHERE id = $id")
            db.close()
        }

        fun getFavorites(): List<Int> {
            val list = mutableListOf<Int>()
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT id FROM favorites", null)
            while (cursor.moveToNext()) {
                list.add(cursor.getInt(0))
            }
            cursor.close()
            db.close()
            return list
        }
    }
}