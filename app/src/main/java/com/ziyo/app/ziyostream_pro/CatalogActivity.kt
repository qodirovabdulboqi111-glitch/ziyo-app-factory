package com.ziyo.app.ziyostream_pro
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

    private lateinit var database: AppDatabase
    private lateinit var tabLayout: TabLayout
    private lateinit var searchEditText: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SongAdapter

    private val categories = listOf("O'zbek", "Xorij", "Turk", "Rus", "Sevimlilar")
    private var currentCategory = "O'zbek"
    private var allSongsList: List<Song> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0A0E17")
        window.navigationBarColor = Color.parseColor("#0A0E17")

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        tabLayout = TabLayout(this).apply {
            setBackgroundColor(Color.parseColor("#121826"))
            setTabTextColors(Color.parseColor("#8E99AF"), Color.parseColor("#00F0FF"))
            setSelectedTabIndicatorColor(Color.parseColor("#00F0FF"))
            tabMode = TabLayout.MODE_SCROLLABLE
        }

        searchEditText = EditText(this).apply {
            hint = "🔍 Top 50 ro'yxatidan qidirish..."
            setHintTextColor(Color.parseColor("#8E99AF"))
            setTextColor(Color.parseColor("#FFFFFF"))
            setBackgroundColor(Color.parseColor("#1B2236"))
            setPadding(32, 24, 32, 24)
            textSize = 14f
        }

        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(context)
            setPadding(0, 16, 0, 16)
            clipToPadding = false
        }

        rootLayout.addView(
            tabLayout,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        rootLayout.addView(
            searchEditText,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(24, 24, 24, 12)
            }
        )
        rootLayout.addView(
            recyclerView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(rootLayout)

        database = AppDatabase(this)

        categories.forEach { cat ->
            tabLayout.addTab(tabLayout.newTab().setText(cat))
        }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentCategory = tab?.text.toString()
                searchEditText.text.clear()
                loadSongs(currentCategory)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterSongs(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadSongs(currentCategory)
    }

    private fun loadSongs(category: String) {
        val rawSongs = if (category == "Sevimlilar") {
            database.getFavoriteSongs()
        } else {
            database.getSongsByCategory(category)
        }
        
        allSongsList = rawSongs.take(50)
        adapter = SongAdapter(allSongsList, 
            onFavClick = { song, isFav ->
                database.updateFavorite(song.id, isFav)
            },
            onItemClick = { song ->
                val resultIntent = Intent().apply {
                    putExtra("selected", song.title)
                    putExtra("artist", song.artist)
                    putExtra("id", song.id)
                }
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        )
        recyclerView.adapter = adapter
    }

    private fun filterSongs(query: String) {
        val filtered = if (query.isEmpty()) {
            allSongsList
        } else {
            allSongsList.filter {
                it.title.contains(query, ignoreCase = true) || 
                it.artist.contains(query, ignoreCase = true)
            }
        }
        adapter.updateData(filtered)
    }

    inner class SongAdapter(
        private var songs: List<Song>,
        private val onFavClick: (Song, Boolean) -> Unit,
        private val onItemClick: (Song) -> Unit
    ) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

        inner class SongViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val titleView: TextView = view.findViewById(101)
            val artistView: TextView = view.findViewById(102)
            val favCheckbox: CheckBox = view.findViewById(103)
            val container: LinearLayout = view.findViewById(104)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
            val layout = LinearLayout(parent.context).apply {
                id = 104
                orientation = LinearLayout.HORIZONTAL
                setPadding(32, 24, 32, 24)
                setBackgroundColor(Color.parseColor("#121826"))
                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(24, 6, 24, 6)
                }
            }

            val textLayout = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tView = TextView(parent.context).apply {
                id = 101
                textSize = 16f
                setTextColor(Color.parseColor("#FFFFFF"))
            }

            val aView = TextView(parent.context).apply {
                id = 102
                textSize = 12f
                setTextColor(Color.parseColor("#8E99AF"))
            }

            textLayout.addView(tView)
            textLayout.addView(aView)

            val cb = CheckBox(parent.context).apply {
                id = 103
                setButtonTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#00F0FF")))
            }

            layout.addView(textLayout)
            layout.addView(cb)

            return SongViewHolder(layout)
        }

        override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
            val song = songs[position]
            holder.titleView.text = "${position + 1}. ${song.title}"
            holder.artistView.text = song.artist
            
            holder.favCheckbox.setOnCheckedChangeListener(null)
            holder.favCheckbox.isChecked = song.isFavorite

            holder.favCheckbox.setOnCheckedChangeListener { _, isChecked ->
                song.isFavorite = isChecked
                onFavClick(song, isChecked)
            }

            holder.container.setOnClickListener {
                onItemClick(song)
            }
        }

        override fun getItemCount() = songs.size

        fun updateData(newSongs: List<Song>) {
            songs = newSongs
            notifyDataSetChanged()
        }
    }
}