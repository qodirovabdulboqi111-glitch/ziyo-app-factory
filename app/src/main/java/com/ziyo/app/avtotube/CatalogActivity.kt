package com.ziyo.app.avtotube
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var tabLayout: TabLayout
    private lateinit var editSearch: EditText
    private lateinit var artistContainer: LinearLayout
    private lateinit var recyclerTracks: RecyclerView
    private lateinit var btnShufflePlay: Button
    private lateinit var btnTop50: Button

    private var currentCategory = "O'zbek"
    private var searchQuery = ""
    private val selectedArtists = mutableSetOf<String>()
    private var allTracks = listOf<TrackItem>()
    private lateinit var trackAdapter: TrackAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(android.graphics.Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        tabLayout = TabLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setTabTextColors(android.graphics.Color.GRAY, android.graphics.Color.WHITE)
            setSelectedTabIndicatorColor(android.graphics.Color.parseColor("#FFD700"))
        }
        rootLayout.addView(tabLayout)

        editSearch = EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
            hint = "Qidiruv (Musiqa yoki xonanda)..."
            setHintTextColor(android.graphics.Color.LTGRAY)
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundColor(android.graphics.Color.parseColor("#1A2238"))
            setPadding(24, 24, 24, 24)
        }
        rootLayout.addView(editSearch)

        val horizontalScroll = android.widget.HorizontalScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
        }

        artistContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        horizontalScroll.addView(artistContainer)
        rootLayout.addView(horizontalScroll)

        val buttonLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
        }

        btnShufflePlay = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            text = "🔀 Aralashtirib"
            setBackgroundColor(android.graphics.Color.parseColor("#1B263B"))
            setTextColor(android.graphics.Color.WHITE)
        }
        buttonLayout.addView(btnShufflePlay)

        btnTop50 = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = 8 }
            text = "🔥 Top 50"
            setBackgroundColor(android.graphics.Color.parseColor("#1B263B"))
            setTextColor(android.graphics.Color.WHITE)
        }
        buttonLayout.addView(btnTop50)
        rootLayout.addView(buttonLayout)

        recyclerTracks = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply { topMargin = 16 }
            layoutManager = LinearLayoutManager(this@CatalogActivity)
        }
        rootLayout.addView(recyclerTracks)

        setContentView(rootLayout)

        db = AppDatabase(this)
        
        trackAdapter = TrackAdapter(mutableListOf()) { track ->
            returnSelectedTrack(track)
        }
        recyclerTracks.adapter = trackAdapter

        setupTabs()
        setupArtists()
        setupSearch()
        setupButtons()

        loadTracks()
    }

    private fun loadTracks() {
        allTracks = db.getAllTracks()
        filterAndDisplayTracks()
    }

    private fun filterAndDisplayTracks() {
        val filtered = allTracks.filter { track ->
            val matchesCategory = when (currentCategory) {
                "Sevimlilar" -> track.isFavorite
                else -> track.category.equals(currentCategory, ignoreCase = true)
            }
            val matchesArtist = selectedArtists.isEmpty() || selectedArtists.any { track.artist.contains(it, ignoreCase = true) }
            val matchesSearch = searchQuery.isEmpty() || track.title.contains(searchQuery, ignoreCase = true) || track.artist.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesArtist && matchesSearch
        }
        trackAdapter.updateList(filtered)
    }

    private fun setupTabs() {
        val categories = listOf("O'zbek", "Xorij", "Turk", "Rus", "Sevimlilar")
        categories.forEach { cat ->
            tabLayout.addTab(tabLayout.newTab().setText(cat))
        }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentCategory = tab?.text.toString()
                loadTracks()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupArtists() {
        val artists = listOf(
            "Botir Zokirov", "Rayhon", "Tarkan", "Sezen Aksu", 
            "Instasamka", "Eminem", "D Billions", "Yulduz Usmonova"
        )
        selectedArtists.addAll(artists)

        artists.forEach { artist ->
            val checkBox = CheckBox(this).apply {
                text = artist
                isChecked = true
                setTextColor(android.graphics.Color.WHITE)
                setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
                    if (isChecked) {
                        selectedArtists.add(artist)
                    } else {
                        selectedArtists.remove(artist)
                    }
                    filterAndDisplayTracks()
                }
            }
            artistContainer.addView(checkBox)
        }
    }

    private fun setupSearch() {
        editSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                filterAndDisplayTracks()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupButtons() {
        btnShufflePlay.setOnClickListener {
            if (allTracks.isNotEmpty()) {
                val randomTrack = allTracks.random()
                returnSelectedTrack(randomTrack)
            } else {
                Toast.makeText(this, "Treklar mavjud emas", Toast.LENGTH_SHORT).show()
            }
        }

        btnTop50.setOnClickListener {
            val topTracks = allTracks.take(50)
            if (topTracks.isNotEmpty()) {
                trackAdapter.updateList(topTracks)
            } else {
                Toast.makeText(this, "Treklar mavjud emas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun returnSelectedTrack(track: TrackItem) {
        val intent = Intent().apply {
            putExtra("track_title", track.title)
            putExtra("track_artist", track.artist)
            putExtra("track_url", track.url)
        }
        setResult(RESULT_OK, intent)
        finish()
    }
}