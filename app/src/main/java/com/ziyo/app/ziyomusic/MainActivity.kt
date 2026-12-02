package com.ziyo.app.ziyomusic

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import android.content.ContentValues
import android.media.MediaPlayer
import android.net.Uri

class MainActivity : Activity() {

    private lateinit var dbHelper: MusicDatabaseHelper
    private lateinit var rootLayout: LinearLayout
    private lateinit var playerLayout: LinearLayout
    private lateinit var homeLayout: LinearLayout
    private lateinit var favoritesLayout: LinearLayout
    private lateinit var searchLayout: LinearLayout
    private lateinit var profileLayout: LinearLayout

    private lateinit var homeList: ListView
    private lateinit var favList: ListView
    private lateinit var searchList: ListView

    private lateinit var songTitleView: TextView
    private lateinit var playPauseBtn: Button
    private lateinit var mediaPlayer: MediaPlayer

    private var currentPlayingId: Int = -1
    private var isPlaying: Boolean = false
    private var currentTab: Int = 0 // 0: Home, 1: Fav, 2: Search, 3: Profile

    data class Song(val id: Int, val title: String, val artist: String, val url: String, var isFav: Int)

    class MusicDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ziyomusic.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE songs (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, artist TEXT, url TEXT, isFav INTEGER)")
            // Boshlang'ich qo'shiqlar
            val sampleSongs = listOf(
                arrayOf("Ziyo Intro", "Ziyo Studio", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", 0),
                arrayOf(
                    "Milliy Navo",
                    "San'atkor",
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                    1
                ),
                arrayOf(
                    "Bahor Nafasi",
                    "Musiqa 34",
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                    0
                ),
                arrayOf(
                    "Tungi Shahar",
                    "DJ Ziyo",
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                    0
                )
            )
            for (s in sampleSongs) {
                val cv = ContentValues().apply {
                    put("title", s[0] as String)
                    put("artist", s[1] as String)
                    put("url", s[2] as String)
                    put("isFav", s[3] as Int)
                }
                db.insert("songs", null, cv)
            }
        }

        override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {
            db.execSQL("DROP TABLE IF EXISTS songs")
            onCreate(db)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        Thread.setDefaultUncaughtExceptionHandler { _, e -> android.os.Handler(android.os.Looper.getMainLooper()).post { setContentView(android.widget.ScrollView(this).apply { addView(android.widget.TextView(this@MainActivity).apply { text = "Xato: " + android.util.Log.getStackTraceString(e); setPadding(32,32,32,32) }) }) } }
        dbHelper = MusicDatabaseHelper(this)
        mediaPlayer = MediaPlayer()

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        setupHeader()
        setupContentArea()
        setupPlayerBar()
        setupBottomNav()

        setContentView(rootLayout)
        switchTab(0)
        loadSongs()
    }

    private fun setupHeader() {
        val header = TextView(this).apply {
            text = "ZiyoMusic (SDK 34)"
            setTextColor(Color.parseColor("#1DB954"))
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setPadding(32, 32, 32, 16)
        }
        rootLayout.addView(header)
    }

    private fun setupContentArea() {
        val contentParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        )

        // Home Layout
        homeLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = contentParams
            homeList = ListView(this@MainActivity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            addView(homeList)
        }

        // Favorites Layout
        favoritesLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = contentParams
            visibility = View.GONE
            favList = ListView(this@MainActivity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            addView(favList)
        }

        // Search Layout
        searchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = contentParams
            visibility = View.GONE
            val searchInput = EditText(this@MainActivity).apply {
                hint = "Qo'shiq yoki artist qidirish..."
                setHintTextColor(Color.parseColor("#888888"))
                setTextColor(Color.WHITE)
                setPadding(24, 24, 24, 24)
            }
            searchList = ListView(this@MainActivity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            searchInput.addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    filterSongs(s.toString())
                }

                override fun afterTextChanged(s: android.text.Editable?) {}
            })
            addView(searchInput)
            addView(searchList)
        }

        // Profile Layout
        profileLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = contentParams
            visibility = View.GONE
            setPadding(32, 32, 32, 32)
            val profileText = TextView(this@MainActivity).apply {
                text = "Profil: Ziyo Foydalanuvchisi\nStatus: Premium Listener\nIlova versiyasi: 1.0.0"
                setTextColor(Color.WHITE)
                textSize = 18f
            }
            addView(profileText)
        }

        rootLayout.addView(homeLayout)
        rootLayout.addView(favoritesLayout)
        rootLayout.addView(searchLayout)
        rootLayout.addView(profileLayout)
    }

    private fun setupPlayerBar() {
        playerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#282828"))
            setPadding(24, 16, 24, 16)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        songTitleView = TextView(this).apply {
            text = "Qo'shiq tanlanmagan"
            setTextColor(Color.WHITE)
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        playPauseBtn = Button(this).apply {
            text = "▶"
            setBackgroundColor(Color.parseColor("#1DB954"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                togglePlayPause()
            }
        }

        playerLayout.addView(songTitleView)
        playerLayout.addView(playPauseBtn)
        rootLayout.addView(playerLayout)
    }

    private fun setupBottomNav() {
        val navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#000000"))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val tabs = arrayOf("Bosh sahifa", "Sevimlilar", "Qidiruv", "Profil")
        for (i in tabs.indices) {
            val btn = Button(this).apply {
                text = tabs[i]
                setBackgroundColor(Color.TRANSPARENT)
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { switchTab(i) }
            }
            navLayout.addView(btn)
        }
        rootLayout.addView(navLayout)
    }

    private fun switchTab(tabIndex: Int) {
        currentTab = tabIndex
        homeLayout.visibility = if (tabIndex == 0) View.VISIBLE else View.GONE
        favoritesLayout.visibility = if (tabIndex == 1) View.VISIBLE else View.GONE
        searchLayout.visibility = if (tabIndex == 2) View.VISIBLE else View.GONE
        profileLayout.visibility = if (tabIndex == 3) View.VISIBLE else View.GONE

        if (tabIndex == 1) loadFavorites()
    }

    private fun getAllSongs(): List<Song> {
        val list = mutableListOf<Song>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT id, title, artist, url, isFav FROM songs", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Song(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    private fun loadSongs() {
        val songs = getAllSongs()
        val adapter = SongAdapter(this, songs)
        homeList.adapter = adapter
        homeList.setOnItemClickListener { _, _, position, _ ->
            playSong(songs[position])
        }
    }

    private fun loadFavorites() {
        val songs = getAllSongs().filter { it.isFav == 1 }
        val adapter = SongAdapter(this, songs)
        favList.adapter = adapter
        favList.setOnItemClickListener { _, _, position, _ ->
            playSong(songs[position])
        }
    }

    private fun filterSongs(query: String) {
        val songs = getAllSongs().filter {
            it.title.contains(query, true) || it.artist.contains(query, true)
        }
        val adapter = SongAdapter(this, songs)
        searchList.adapter = adapter
        searchList.setOnItemClickListener { _, _, position, _ ->
            playSong(songs[position])
        }
    }

    private fun playSong(song: Song) {
        currentPlayingId = song.id
        songTitleView.text = "${song.title} - ${song.artist}"
        try {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(this, Uri.parse(song.url))
            mediaPlayer.prepareAsync()
            mediaPlayer.setOnPreparedListener {
                mediaPlayer.start()
                isPlaying = true
                playPauseBtn.text = "⏸"
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun togglePlayPause() {
        if (currentPlayingId == -1) {
            Toast.makeText(this, "Avval qo'shiq tanlang", Toast.LENGTH_SHORT).show()
            return
        }
        if (isPlaying) {
            mediaPlayer.pause()
            isPlaying = false
            playPauseBtn.text = "▶"
        } else {
            mediaPlayer.start()
            isPlaying = true
            playPauseBtn.text = "⏸"
        }
    }

    inner class SongAdapter(context: Context, private val songs: List<Song>) :
        ArrayAdapter<Song>(context, 0, songs) {
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val song = getItem(position)!!
            val layout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(24, 24, 24, 24)
                setBackgroundColor(Color.parseColor("#121212"))
            }

            val infoLayout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val titleView = TextView(context).apply {
                text = song.title
                setTextColor(Color.WHITE)
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
            }

            val artistView = TextView(context).apply {
                text = song.artist
                setTextColor(Color.parseColor("#B3B3B3"))
                textSize = 14f
            }

            infoLayout.addView(titleView)
            infoLayout.addView(artistView)

            val favBtn = Button(context).apply {
                text = if (song.isFav == 1) "♥" else "♡"
                setTextColor(if (song.isFav == 1) Color.RED else Color.WHITE)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener {
                    toggleFavorite(song)
                }
            }

            layout.addView(infoLayout)
            layout.addView(favBtn)
            return layout
        }
    }

    private fun toggleFavorite(song: Song) {
        val newFav = if (song.isFav == 1) 0 else 1
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("isFav", newFav)
        }
        db.update("songs", cv, "id = ?", arrayOf(song.id.toString()))
        
        // Qayta yuklash
        loadSongs()
        if (currentTab == 1) loadFavorites()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer.release()
        dbHelper.close()
    }
}