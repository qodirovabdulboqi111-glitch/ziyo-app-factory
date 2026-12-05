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
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recyclerView: RecyclerView
    private lateinit var tabLayout: TabLayout
    private lateinit var searchEditText: EditText
    private lateinit var emptyTextView: TextView
    private lateinit var adapter: SongCatalogAdapter

    private var currentCategory: String = AppDatabase.CAT_UZB
    private var allCategorySongs: MutableList<SongItem> = mutableListOf()
    private var displayedSongs: MutableList<SongItem> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.setBackgroundColor(Color.parseColor("#0A0E17"))

        db = AppDatabase(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 1. Sarlavha Paneli (Header Toolbar)
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(12))
            setBackgroundColor(Color.parseColor("#121826"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val backButton = TextView(this).apply {
            text = "←"
            textSize = 24f
            setTextColor(Color.parseColor("#00FF66"))
            setPadding(0, 0, dpToPx(16), 0)
            setOnClickListener {
                setResult(Activity.RESULT_CANCELED)
                finish()
            }
        }
        headerLayout.addView(backButton)

        val titleView = TextView(this).apply {
            text = "ZiyoStream Musiqa Katalogi"
            textSize = 18f
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        headerLayout.addView(titleView)

        val countBadge = TextView(this).apply {
            text = "Top 50"
            textSize = 12f
            setTextColor(Color.BLACK)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#00FF66"))
                cornerRadius = dpToPx(12).toFloat()
            }
        }
        headerLayout.addView(countBadge)
        rootLayout.addView(headerLayout)

        // 2. Qidiruv Satri (Search Bar)
        val searchContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dpToPx(16), dpToPx(10), dpToPx(16), dpToPx(6))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        searchEditText = EditText(this).apply {
            hint = "🔍 Qo'shiq yoki ijrochini qidirish..."
            setHintTextColor(Color.parseColor("#6B7280"))
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(dpToPx(16), dpToPx(10), dpToPx(16), dpToPx(10))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#161F30"))
                cornerRadius = dpToPx(10).toFloat()
                setStroke(dpToPx(1), Color.parseColor("#233047"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        searchContainer.addView(searchEditText)
        rootLayout.addView(searchContainer)

        // 3. Bo'lim Tablari (Tabs)
        tabLayout = TabLayout(this).apply {
            tabMode = TabLayout.MODE_SCROLLABLE
            setBackgroundColor(Color.parseColor("#121826"))
            setTabTextColors(Color.parseColor("#9CA3AF"), Color.parseColor("#00FF66"))
            setSelectedTabIndicatorColor(Color.parseColor("#00FF66"))
            setSelectedTabIndicatorHeight(dpToPx(3))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            addTab(newTab().setText(AppDatabase.CAT_UZB))
            addTab(newTab().setText(AppDatabase.CAT_FOREIGN))
            addTab(newTab().setText(AppDatabase.CAT_TURK))
            addTab(newTab().setText(AppDatabase.CAT_RUS))
            addTab(newTab().setText(AppDatabase.CAT_FAV))
            addTab(newTab().setText(AppDatabase.CAT_HISTORY))
        }
        rootLayout.addView(tabLayout)

        // 4. Boshqaruv Tugmalari (Shuffle)
        val actionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8))
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val shuffleBtn = MaterialButton(this).apply {
            text = "🔀 Aralashtirib tinglash"
            textSize = 13f
            setBackgroundColor(Color.parseColor("#00FF66"))
            setTextColor(Color.parseColor("#0A0E17"))
            cornerRadius = dpToPx(8)
            setPadding(dpToPx(14), dpToPx(8), dpToPx(14), dpToPx(8))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                if (displayedSongs.isNotEmpty()) {
                    displayedSongs.shuffle()
                    adapter.notifyDataSetChanged()
                    Toast.makeText(this@CatalogActivity, "Treklar aralashtirildi!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        actionBar.addView(shuffleBtn)
        rootLayout.addView(actionBar)

        // 5. Asosiy Ro'yxat Qismi (RecyclerView va Empty View)
        val contentFrame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@CatalogActivity)
            setHasFixedSize(true)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        contentFrame.addView(recyclerView)

        emptyTextView = TextView(this).apply {
            text = "Hech qanday trek topilmadi"
            setTextColor(Color.parseColor("#6B7280"))
            textSize = 16f
            gravity = Gravity.CENTER
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }
        contentFrame.addView(emptyTextView)

        rootLayout.addView(contentFrame)
        setContentView(rootLayout)

        setupAdapter()
        setupListeners()
        loadSongsForCategory(currentCategory)
    }

    private fun setupAdapter() {
        adapter = SongCatalogAdapter(
            songs = displayedSongs,
            onSongSelected = { song ->
                db.addToHistory(song.id, song.title, song.artist)
                val resultIntent = Intent().apply {
                    putExtra("selected", "${song.artist} - ${song.title}")
                    putExtra("song_title", song.title)
                    putExtra("song_artist", song.artist)
                    putExtra("song_id", song.id)
                    putExtra("song_category", song.category)
                }
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            },
            onFavoriteToggled = { song, isFav ->
                db.updateFavorite(song.id, isFav)
                if (currentCategory == AppDatabase.CAT_FAV && !isFav) {
                    loadSongsForCategory(currentCategory)
                }
            }
        )
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        val categories = listOf(
            AppDatabase.CAT_UZB,
            AppDatabase.CAT_FOREIGN,
            AppDatabase.CAT_TURK,
            AppDatabase.CAT_RUS,
            AppDatabase.CAT_FAV,
            AppDatabase.CAT_HISTORY
        )

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (tab.position in categories.indices) {
                    currentCategory = categories[tab.position]
                    searchEditText.text?.clear()
                    loadSongsForCategory(currentCategory)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {
                if (tab != null && tab.position in categories.indices) {
                    loadSongsForCategory(categories[tab.position])
                }
            }
        })

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterSongs(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadSongsForCategory(category: String) {
        allCategorySongs.clear()
        allCategorySongs.addAll(db.getSongsByCategory(category))
        filterSongs(searchEditText.text?.toString() ?: "")
    }

    private fun filterSongs(query: String) {
        val trimmed = query.trim().lowercase()
        displayedSongs.clear()
        if (trimmed.isEmpty()) {
            displayedSongs.addAll(allCategorySongs)
        } else {
            for (song in allCategorySongs) {
                if (song.title.lowercase().contains(trimmed) || song.artist.lowercase().contains(trimmed)) {
                    displayedSongs.add(song)
                }
            }
        }
        adapter.notifyDataSetChanged()
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (displayedSongs.isEmpty()) {
            emptyTextView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyTextView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    class SongCatalogAdapter(
        private val songs: List<SongItem>,
        private val onSongSelected: (SongItem) -> Unit,
        private val onFavoriteToggled: (SongItem, Boolean) -> Unit
    ) : RecyclerView.Adapter<SongCatalogAdapter.SongViewHolder>() {

        class SongViewHolder(
            val rootView: LinearLayout,
            val indexTv: TextView,
            val titleTv: TextView,
            val artistTv: TextView,
            val favCheckBox: CheckBox
        ) : RecyclerView.ViewHolder(rootView)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
            val context = parent.context
            val density = context.resources.displayMetrics.density
            fun dp(value: Int): Int = (value * density).toInt()

            val rowLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(10), dp(16), dp(10))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#121826"))
                    cornerRadius = dp(8).toFloat()
                }
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(dp(12), dp(4), dp(12), dp(4))
                }
            }

            val indexView = TextView(context).apply {
                textSize = 14f
                setTextColor(Color.parseColor("#00FF66"))
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(0, 0, dp(12), 0)
                layoutParams = LinearLayout.LayoutParams(dp(36), LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            rowLayout.addView(indexView)

            val textContainer = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val titleView = TextView(context).apply {
                textSize = 15f
                setTextColor(Color.WHITE)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            textContainer.addView(titleView)

            val artistView = TextView(context).apply {
                textSize = 13f
                setTextColor(Color.parseColor("#9CA3AF"))
                setPadding(0, dp(2), 0, 0)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            textContainer.addView(artistView)

            rowLayout.addView(textContainer)

            val checkBox = CheckBox(context).apply {
                buttonTintList = ColorStateList(
                    arrayOf(
                        intArrayOf(android.R.attr.state_checked),
                        intArrayOf(-android.R.attr.state_checked)
                    ),
                    intArrayOf(
                        Color.parseColor("#00FF66"),
                        Color.parseColor("#6B7280")
                    )
                )
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            rowLayout.addView(checkBox)

            return SongViewHolder(rowLayout, indexView, titleView, artistView, checkBox)
        }

        override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
            val song = songs[position]

            holder.indexTv.text = (position + 1).toString()
            holder.titleTv.text = song.title
            holder.artistTv.text = song.artist

            holder.favCheckBox.setOnCheckedChangeListener(null)
            holder.favCheckBox.isChecked = song.isFavorite

            holder.favCheckBox.setOnCheckedChangeListener { _, isChecked ->
                song.isFavorite = isChecked
                onFavoriteToggled(song, isChecked)
            }

            holder.rootView.setOnClickListener {
                onSongSelected(song)
            }
        }

        override fun getItemCount(): Int = songs.size
    }
}