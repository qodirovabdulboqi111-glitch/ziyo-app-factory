package com.ziyo.app.ziyostreampro

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    
    private val categoryButtons = mutableMapOf<String, Button>()
    private val categoryCheckboxes = mutableMapOf<String, CheckBox>()
    
    private var currentCategory = "O'zbek"
    private var isTop50Only = false
    private var searchQuery = ""
    
    private lateinit var songAdapter: SongAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val rootLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(16, 16, 16, 16)
        }

        searchEditText = EditText(this).apply {
            hint = "Qidirish (Noutbuk, Artist...)"
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        rootLayout.addView(searchEditText)

        val categoriesLayout = android.widget.HorizontalScrollView(this).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8; bottomMargin = 8 }
        }
        
        val categoriesContainer = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
        }
        
        val categories = listOf("O'zbek", "Xorij", "Turk", "Rus", "Sevimlilar", "Tarix")
        for (cat in categories) {
            val btn = Button(this).apply {
                text = cat
                setOnClickListener {
                    currentCategory = cat
                    updateButtonStyles()
                    loadAndFilterSongs()
                }
            }
            categoryButtons[cat] = btn
            categoriesContainer.addView(btn)
        }
        categoriesLayout.addView(categoriesContainer)
        rootLayout.addView(categoriesLayout)

        val filterLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val top50CheckBox = CheckBox(this).apply {
            text = "Top 50 ro'yxati"
            setOnCheckedChangeListener { _, isChecked ->
                isTop50Only = isChecked
                loadAndFilterSongs()
            }
        }
        filterLayout.addView(top50CheckBox)
        rootLayout.addView(filterLayout)

        recyclerView = RecyclerView(this).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply { topMargin = 8 }
            layoutManager = LinearLayoutManager(this@CatalogActivity)
        }
        rootLayout.addView(recyclerView)

        setContentView(rootLayout)

        db = AppDatabase(this)

        songAdapter = SongAdapter(emptyList(), { song ->
            db.addToHistory(song.id)
            val intent = Intent().apply {
                putExtra("selected", song.title)
                putExtra("song_id", song.id)
                putExtra("artist", song.artist)
            }
            setResult(RESULT_OK, intent)
            finish()
        }, { song ->
            db.toggleFavorite(song.id, !song.isFavorite)
            loadAndFilterSongs()
        })
        
        recyclerView.adapter = songAdapter

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before, count) {
                searchQuery = s?.toString()?.trim() ?: ""
                loadAndFilterSongs()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        updateButtonStyles()
        loadAndFilterSongs()
    }

    private fun updateButtonStyles() {
        categoryButtons.forEach { (cat, btn) ->
            if (cat == currentCategory) {
                btn.alpha = 1.0f
                btn.setTypeface(null, android.graphics.Typeface.BOLD)
            } else {
                btn.alpha = 0.7f
                btn.setTypeface(null, android.graphics.Typeface.NORMAL)
            }
        }
    }

    private fun loadAndFilterSongs() {
        var songs = db.getSongsByCategory(currentCategory)

        if (searchQuery.isNotEmpty()) {
            songs = songs.filter { 
                it.title.contains(searchQuery, ignoreCase = true) || 
                it.artist.contains(searchQuery, ignoreCase = true) 
            }
        }

        if (isTop50Only) {
            songs = songs.take(50)
        }

        songAdapter.updateData(songs)
    }

    private class SongAdapter(
        private var songs: List<Song>,
        private val onSongClick: (Song) -> Unit,
        private val onFavoriteClick: (Song) -> Unit
    ) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

        class SongViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val titleTextView: TextView = view.findViewById(101)
            val artistTextView: TextView = view.findViewById(102)
            val favButton: Button = view.findViewById(103)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
            val layout = android.widget.LinearLayout(parent.context).apply {
                orientation = android.widget.LinearLayout.HORIZONTAL
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 4, 0, 4) }
                setPadding(16, 16, 16, 16)
                setBackgroundColor(android.graphics.Color.parseColor("#F5F5F5"))
            }

            val textLayout = android.widget.LinearLayout(parent.context).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                layoutParams = android.widget.LinearLayout.LayoutParams(
                    0,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val titleTv = TextView(parent.context).apply {
                id = 101
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(android.graphics.Color.BLACK)
            }
            textLayout.addView(titleTv)

            val artistTv = TextView(parent.context).apply {
                id = 102
                textSize = 14f
                setTextColor(android.graphics.Color.DARKGRAY)
            }
            textLayout.addView(artistTv)
            layout.addView(textLayout)

            val favBtn = Button(parent.context).apply {
                id = 103
                layoutParams = android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                )
                text = "★"
            }
            layout.addView(favBtn)

            return SongViewHolder(layout)
        }

        override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
            val song = songs[position]
            holder.titleTextView.text = song.title
            holder.artistTextView.text = song.artist
            holder.favButton.text = if (song.isFavorite) "❤️" else "🤍"

            holder.itemView.setOnClickListener { onSongClick(song) }
            holder.favButton.setOnClickListener { onFavoriteClick(song) }
        }

        override fun getItemCount(): Int = songs.size

        fun updateData(newSongs: List<Song>) {
            songs = newSongs
            notifyDataSetChanged()
        }
    }
}