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
import android.widget.*
import java.io.File
import java.net.URL

class MainActivity : Activity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var mainLayout: LinearLayout
    private lateinit var navLayout: LinearLayout
    private lateinit var contentLayout: LinearLayout
    
    // Tabs
    private lateinit var homeLayout: LinearLayout
    private lateinit var searchLayout: LinearLayout
    private lateinit var libraryLayout: LinearLayout
    
    // Player Bar
    private lateinit var playerBar: LinearLayout
    private lateinit var playerTitle: TextView
    private lateinit var playPauseBtn: Button
    
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrack: String = ""

    class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "uzmusic.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE songs (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, artist TEXT, url TEXT)")
            db.execSQL("INSERT INTO songs (title, artist, url) VALUES ('Navro\'z Nomasi', 'Milliy Estrada', 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3')")
            db.execSQL("INSERT INTO songs (title, artist, url) VALUES ('Samarqand Oqshomi', 'Ona Zamin', 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3')")
            db.execSQL("INSERT INTO songs (title, artist, url) VALUES ('Toshkent Kechalari', 'Yoshlar', 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3')")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS songs")
            onCreate(db)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)

        mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Header
        val header = TextView(this).apply {
            text = "uzmusic"
            textSize = 22f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(30, 40, 30, 20)
        }
        mainLayout.addView(header)

        // Content Area
        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        mainLayout.addView(contentLayout)

        setupHomeTab()
        setupSearchTab()
        setupLibraryTab()

        // Player Bar
        playerBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#282828"))
            setPadding(20, 20, 20, 20)
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
        }

        playerTitle = TextView(this).apply {
            text = "Tanlanmagan"
            setTextColor(Color.WHITE)
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        playerBar.addView(playerTitle)

        playPauseBtn = Button(this).apply {
            text = "Pauza"
            setBackgroundColor(Color.parseColor("#1DB954"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                mediaPlayer?.let {
                    if (it.isPlaying) {
                        it.pause()
                        text = "O'ynat"
                    } else {
                        it.start()
                        text = "Pauza"
                    }
                }
            }
        }
        playerBar.addView(playPauseBtn)
        mainLayout.addView(playerBar)

        // Bottom Navigation
        navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#181818"))
            setPadding(10, 20, 10, 20)
            gravity = Gravity.CENTER
        }

        val btnHome = createNavButton("Asosiy") { showTab(homeLayout) }
        val btnSearch = createNavButton("Qidiruv") { showTab(searchLayout) }
        val btnLibrary = createNavButton("Kutubxona") { showTab(libraryLayout) }

        navLayout.addView(btnHome)
        navLayout.addView(btnSearch)
        navLayout.addView(btnLibrary)
        mainLayout.addView(navLayout)

        setContentView(mainLayout)
        showTab(homeLayout)
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = title
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.WHITE)
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun setupHomeTab() {
        homeLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 20, 30, 20)
            val title = TextView(context).apply {
                text = "Tavsiya etilgan"
                textSize = 18f
                setTextColor(Color.WHITE)
                setPadding(0, 0, 0, 20)
            }
            addView(title)
            
            val listView = ListView(context).apply {
                setBackgroundColor(Color.parseColor("#121212"))
            }
            val songs = getSongsFromDb("")
            val adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, songs.map { it["title"] })
            listView.adapter = adapter
            listView.setOnItemClickListener { _, _, position, _ ->
                playSong(songs[position]["title"]!!, songs[position]["url"]!!)
            }
            addView(listView)
        }
        contentLayout.addView(homeLayout)
    }

    private fun setupSearchTab() {
        searchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 20, 30, 20)
            visibility = View.GONE

            val searchInput = EditText(context).apply {
                hint = "Musiqa yoki ijrochi..."
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#333333"))
                setPadding(20, 20, 20, 20)
            }
            addView(searchInput)

            val listView = ListView(context)
            addView(listView)

            searchInput.addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val songs = getSongsFromDb(s.toString())
                    val adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, songs.map { it["title"] })
                    listView.adapter = adapter
                    listView.setOnItemClickListener { _, _, position, _ ->
                        playSong(songs[position]["title"]!!, songs[position]["url"]!!)
                    }
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        contentLayout.addView(searchLayout)
    }

    private fun setupLibraryTab() {
        libraryLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 20, 30, 20)
            visibility = View.GONE

            val title = TextView(context).apply {
                text = "Sevimli Treklar"
                textSize = 18f
                setTextColor(Color.WHITE)
                setPadding(0, 0, 0, 20)
            }
            addView(title)

            val listView = ListView(context)
            val songs = getSongsFromDb("")
            val adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, songs.map { it["title"] })
            listView.adapter = adapter
            addView(listView)
        }
        contentLayout.addView(libraryLayout)
    }

    private fun showTab(tab: LinearLayout) {
        homeLayout.visibility = View.GONE
        searchLayout.visibility = View.GONE
        libraryLayout.visibility = View.GONE
        tab.visibility = View.VISIBLE
    }

    private fun getSongsFromDb(query: String): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val db = dbHelper.readableDatabase
        val cursor = if (query.isEmpty()) {
            db.rawQuery("SELECT title, artist, url FROM songs", null)
        } else {
            db.rawQuery("SELECT title, artist, url FROM songs WHERE title LIKE ? OR artist LIKE ?", arrayOf("%$query%", "%$query%"))
        }
        while (cursor.moveToNext()) {
            list.add(mapOf("title" to cursor.getString(0), "artist" to cursor.getString(1), "url" to cursor.getString(2)))
        }
        cursor.close()
        return list
    }

    private fun playSong(title: String, url: String) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(url)
                prepareAsync()
                setOnPreparedListener { 
                    it.start()
                    playerBar.visibility = View.VISIBLE
                    playerTitle.text = title
                    playPauseBtn.text = "Pauza"
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik yuz berdi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}