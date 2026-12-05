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

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private val categories = listOf("O'zbek", "Xorij", "Turk", "Rus", "Sevimlilar")
    private var currentCategory = "O'zbek"

    private lateinit var categoryContainer: LinearLayout
    private lateinit var artistsScrollLayout: HorizontalScrollView
    private lateinit var artistsContainer: LinearLayout
    private lateinit var songsRecyclerView: RecyclerView
    private lateinit var emptyView: TextView

    private val selectedArtists = mutableSetOf<String>()
    private var songsList = mutableListOf<SongItem>()
    private lateinit var adapter: SongsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase.getInstance(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(16, 24, 16, 16)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 16)
        }

        val titleView = TextView(this).apply {
            text = "Katalog & Top 50"
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 22f
            paint.isFakeBoldText = true
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val closeBtn = MaterialButton(this).apply {
            text = "✕"
            textSize = 16f
            setTextColor(Color.parseColor("#94A3B8"))
            setBackgroundColor(Color.parseColor("#131B2E"))
            cornerRadius = 30
            setOnClickListener { finish() }
        }
        headerLayout.addView(titleView)
        headerLayout.addView(closeBtn)
        root.addView(headerLayout)

        val catScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        categoryContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        catScroll.addView(categoryContainer)
        root.addView(catScroll)

        val shuffleBtn = MaterialButton(this).apply {
            text = "🔀 Aralashtirib Ijro Etish"
            setTextColor(Color.parseColor("#0A0E17"))
            setBackgroundColor(Color.parseColor("#38BDF8"))
            textSize = 15f
            paint.isFakeBoldText = true
            cornerRadius = 16
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
            setOnClickListener {
                if (songsList.isNotEmpty()) {
                    val shuffled = songsList.shuffled().first()
                    returnSongResult(shuffled.title, shuffled.artist)
                }
            }
        }
        root.addView(shuffleBtn)

        artistsScrollLayout = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        artistsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        artistsScrollLayout.addView(artistsContainer)
        root.addView(artistsScrollLayout)

        emptyView = TextView(this).apply {
            text = "Qo'shiqlar mavjud emas"
            setTextColor(Color.parseColor("#64748B"))
            textSize = 16f
            gravity = Gravity.CENTER
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        root.addView(emptyView)

        songsRecyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@CatalogActivity)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        adapter = SongsAdapter(
            songs = songsList,
            onItemClick = { song ->
                returnSongResult(song.title, song.artist)
            },
            onFavClick = { song ->
                val newStatus = db.toggleFavorite(song.id)
                song.isFavorite = newStatus
                if (currentCategory == "Sevimlilar" && !newStatus) {
                    loadData()
                } else {
                    adapter.notifyDataSetChanged()
                }
            }
        )
        songsRecyclerView.adapter = adapter
        root.addView(songsRecyclerView)

        setContentView(root)
        renderCategories()
        loadData()
    }

    private fun renderCategories() {
        categoryContainer.removeAllViews()
        categories.forEach { cat ->
            val isSelected = cat == currentCategory
            val btn = MaterialButton(this).apply {
                text = cat
                textSize = 13f
                cornerRadius = 24
                setTextColor(Color.parseColor(if (isSelected) "#0A0E17" else "#94A3B8"))
                setBackgroundColor(Color.parseColor(if (isSelected) "#38BDF8" else "#131B2E"))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = 12 }
                setOnClickListener {
                    currentCategory = cat
                    selectedArtists.clear()
                    renderCategories()
                    loadData()
                }
            }
            categoryContainer.addView(btn)
        }
    }

    private fun loadData() {
        if (currentCategory == "Sevimlilar") {
            artistsScrollLayout.visibility = View.GONE
        } else {
            artistsScrollLayout.visibility = View.VISIBLE
            loadArtists()
        }

        songsList.clear()
        songsList.addAll(db.getSongs(currentCategory, selectedArtists.toList()))
        adapter.notifyDataSetChanged()

        if (songsList.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            songsRecyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            songsRecyclerView.visibility = View.VISIBLE
        }
    }

    private fun loadArtists() {
        artistsContainer.removeAllViews()
        val artists = db.getArtistsByCategory(currentCategory)

        artists.forEach { artist ->
            val cb = CheckBox(this).apply {
                text = artist.name
                setTextColor(Color.parseColor("#E2E8F0"))
                isChecked = selectedArtists.contains(artist.name)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#38BDF8"))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = 16 }
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedArtists.add(artist.name)
                    } else {
                        selectedArtists.remove(artist.name)
                    }
                    songsList.clear()
                    songsList.addAll(db.getSongs(currentCategory, selectedArtists.toList()))
                    adapter.notifyDataSetChanged()
                }
            }
            artistsContainer.addView(cb)
        }
    }

    private fun returnSongResult(title: String, artist: String) {
        val resultIntent = Intent().apply {
            putExtra("selected", "$artist - $title")
        }
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    private class SongsAdapter(
        private val songs: List<SongItem>,
        private val onItemClick: (SongItem) -> Unit,
        private val onFavClick: (SongItem) -> Unit
    ) : RecyclerView.Adapter<SongsAdapter.ViewHolder>() {

        class ViewHolder(val view: View, val titleTv: TextView, val artistTv: TextView, val favBtn: TextView) :
            RecyclerView.ViewHolder(view)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val card = LinearLayout(parent.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(20, 16, 20, 16)
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 10 }
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#131B2E"))
                    cornerRadius = 14f
                }
            }

            val textContainer = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val titleTv = TextView(parent.context).apply {
                textSize = 15f
                paint.isFakeBoldText = true
                setTextColor(Color.parseColor("#F8FAFC"))
            }

            val artistTv = TextView(parent.context).apply {
                textSize = 13f
                setTextColor(Color.parseColor("#94A3B8"))
            }

            textContainer.addView(titleTv)
            textContainer.addView(artistTv)

            val favBtn = TextView(parent.context).apply {
                textSize = 20f
                setPadding(16, 8, 8, 8)
            }

            card.addView(textContainer)
            card.addView(favBtn)

            return ViewHolder(card, titleTv, artistTv, favBtn)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val song = songs[position]
            holder.titleTv.text = "${position + 1}. ${song.title}"
            holder.artistTv.text = song.artist
            holder.favBtn.text = if (song.isFavorite) "❤️" else "🤍"

            holder.view.setOnClickListener { onItemClick(song) }
            holder.favBtn.setOnClickListener { onFavClick(song) }
        }

        override fun getItemCount(): Int = songs.size
    }
}