package com.ziyo.app.avtoyoutube

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var tabLayout: TabLayout
    private lateinit var edtSearch: EditText
    private lateinit var edtNewSinger: EditText
    private lateinit var btnAddSinger: Button
    private lateinit var btnShufflePlay: Button
    private lateinit var rvSingers: RecyclerView
    private lateinit var rvTop50: RecyclerView
    private lateinit var tvSingersHeader: TextView
    private lateinit var tvTop50Header: TextView
    private lateinit var addSingerContainer: LinearLayout

    private var currentCategory = "UZBEK"
    private val selectedSingers = mutableSetOf<String>()
    private var allCategorySingers = listOf<SingerItem>()
    private var displayedSingers = mutableListOf<SingerItem>()
    private var allCategoryTop50 = listOf<TrackItem>()
    private var displayedTop50 = mutableListOf<TrackItem>()

    private lateinit var singersAdapter: SingerAdapter
    private lateinit var top50Adapter: TrackAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(24, 36, 24, 24)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val headerBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 16)
        }

        val btnBack = TextView(this).apply {
            text = "←"
            textSize = 28f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(12, 4, 24, 4)
            setOnClickListener { finish() }
        }

        val tvTitle = TextView(this).apply {
            text = "Katalog & Top 50 Musiqa"
            textSize = 20f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        headerBar.addView(btnBack)
        headerBar.addView(tvTitle)
        rootLayout.addView(headerBar)

        tabLayout = TabLayout(this).apply {
            setBackgroundColor(Color.parseColor("#141C2E"))
            setSelectedTabIndicatorColor(Color.parseColor("#38BDF8"))
            setTabTextColors(Color.parseColor("#94A3B8"), Color.parseColor("#38BDF8"))
            tabMode = TabLayout.MODE_SCROLLABLE
            addTab(newTab().setText("🇺🇿 O'zbek").setTag("UZBEK"))
            addTab(newTab().setText("🌍 Xorij").setTag("WORLD"))
            addTab(newTab().setText("🇹🇷 Turk").setTag("TURK"))
            addTab(newTab().setText("🇷🇺 Rus").setTag("RUS"))
            addTab(newTab().setText("❤️ Sevimlilar").setTag("FAV"))
        }
        rootLayout.addView(tabLayout)

        edtSearch = EditText(this).apply {
            hint = "🔍 Qo'shiqchi yoki taronani qidirish..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#141C2E"))
                cornerRadius = 16f
                setStroke(2, Color.parseColor("#334155"))
            }
            setPadding(24, 18, 24, 18)
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
                bottomMargin = 12
            }
            layoutParams = lp
        }
        rootLayout.addView(edtSearch)

        addSingerContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 4, 0, 12)
        }

        edtNewSinger = EditText(this).apply {
            hint = "Yangi ijrochi nomi..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E293B"))
                cornerRadius = 14f
                setStroke(2, Color.parseColor("#334155"))
            }
            setPadding(20, 16, 20, 16)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        btnAddSinger = Button(this).apply {
            text = "+ Qo'shish"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2563EB"))
                cornerRadius = 14f
            }
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = 12
            }
            layoutParams = lp
            setOnClickListener { handleAddCustomSinger() }
        }
        addSingerContainer.addView(edtNewSinger)
        addSingerContainer.addView(btnAddSinger)
        rootLayout.addView(addSingerContainer)

        btnShufflePlay = Button(this).apply {
            text = "🔀 Tanlanganlarni aralashtirib ijro etish"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                colors = intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#6366F1"))
                orientation = GradientDrawable.Orientation.LEFT_RIGHT
                cornerRadius = 20f
            }
            setPadding(24, 18, 24, 18)
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 14
            }
            layoutParams = lp
            setOnClickListener { handleShufflePlay() }
        }
        rootLayout.addView(btnShufflePlay)

        tvSingersHeader = TextView(this).apply {
            text = "🎤 IJROCHILAR (Bir nechta tanlash mumkin)"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 4, 4, 8)
        }
        rootLayout.addView(tvSingersHeader)

        rvSingers = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@CatalogActivity)
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.1f
            ).apply {
                bottomMargin = 12
            }
            layoutParams = lp
        }
        rootLayout.addView(rvSingers)

        tvTop50Header = TextView(this).apply {
            text = "🔥 OXIRGI XIT QO'SHIQLAR — TOP 50"
            setTextColor(Color.parseColor("#F59E0B"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 4, 4, 8)
        }
        rootLayout.addView(tvTop50Header)

        rvTop50 = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@CatalogActivity)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.1f
            )
        }
        rootLayout.addView(rvTop50)

        setContentView(rootLayout)

        singersAdapter = SingerAdapter(displayedSingers) { name, isChecked ->
            if (isChecked) {
                selectedSingers.add(name)
            } else {
                selectedSingers.remove(name)
            }
        }
        rvSingers.adapter = singersAdapter

        top50Adapter = TrackAdapter(displayedTop50) { track ->
            returnSelectedResult(track.queryUrl, "${track.artist} - ${track.title}")
        }
        rvTop50.adapter = top50Adapter

        setupListeners()
        loadCategoryData("UZBEK")
    }

    private fun setupListeners() {
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentCategory = tab.tag?.toString() ?: "UZBEK"
                edtSearch.text.clear()
                loadCategoryData(currentCategory)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterContent(s.toString().trim())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadCategoryData(category: String) {
        selectedSingers.clear()

        if (category == "FAV") {
            addSingerContainer.visibility = View.GONE
            btnShufflePlay.visibility = View.GONE
            tvSingersHeader.visibility = View.GONE
            rvSingers.visibility = View.GONE
            tvTop50Header.text = "❤️ SEVIMLI QO'SHIQLAR VA SAQLANGANLAR"

            val favs = db.getFavorites()
            allCategoryTop50 = favs
            displayedTop50.clear()
            displayedTop50.addAll(favs)
            top50Adapter.notifyDataSetChanged()
            return
        }

        addSingerContainer.visibility = View.VISIBLE
        btnShufflePlay.visibility = View.VISIBLE
        tvSingersHeader.visibility = View.VISIBLE
        rvSingers.visibility = View.VISIBLE
        tvSingersHeader.text = "🎤 $category IJROCHILARI"
        tvTop50Header.text = "🔥 $category — OXIRGI XIT QO'SHIQLAR (TOP 50)"

        allCategorySingers = db.getSingersByCategory(category)
        displayedSingers.clear()
        displayedSingers.addAll(allCategorySingers)
        singersAdapter.notifyDataSetChanged()

        allCategoryTop50 = db.getTop50ByCategory(category)
        displayedTop50.clear()
        displayedTop50.addAll(allCategoryTop50)
        top50Adapter.notifyDataSetChanged()
    }

    private fun filterContent(query: String) {
        if (query.isEmpty()) {
            displayedSingers.clear()
            displayedSingers.addAll(allCategorySingers)
            singersAdapter.notifyDataSetChanged()

            displayedTop50.clear()
            displayedTop50.addAll(allCategoryTop50)
            top50Adapter.notifyDataSetChanged()
            return
        }

        val filteredSingers = allCategorySingers.filter {
            it.name.contains(query, ignoreCase = true)
        }
        displayedSingers.clear()
        displayedSingers.addAll(filteredSingers)
        singersAdapter.notifyDataSetChanged()

        val filteredTracks = if (currentCategory == "FAV") {
            allCategoryTop50.filter {
                it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
            }
        } else {
            db.searchCatalog(query)
        }
        displayedTop50.clear()
        displayedTop50.addAll(filteredTracks)
        top50Adapter.notifyDataSetChanged()
    }

    private fun handleAddCustomSinger() {
        val name = edtNewSinger.text.toString().trim()
        if (name.isNotEmpty()) {
            db.addCustomSinger(name, currentCategory)
            edtNewSinger.text.clear()
            loadCategoryData(currentCategory)
            Toast.makeText(this, "$name qo'shildi!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleShufflePlay() {
        if (selectedSingers.isEmpty()) {
            Toast.makeText(this, "Iltimos, avval kamida bitta ijrochini belgilang!", Toast.LENGTH_SHORT).show()
            return
        }
        val randomSinger = selectedSingers.shuffled().first()
        val encodedQuery = "${randomSinger.replace(" ", "+")}+eng+saralangan+xit+mp3"
        val queryUrl = "https://m.youtube.com/results?search_query=$encodedQuery"
        returnSelectedResult(queryUrl, randomSinger)
    }

    private fun returnSelectedResult(url: String, title: String) {
        val result = Intent().apply {
            putExtra("selected", url)
            putExtra("title", title)
            putExtra("TARGET_URL", url)
        }
        setResult(Activity.RESULT_OK, result)
        finish()
    }

    inner class SingerAdapter(
        private val items: List<SingerItem>,
        private val onCheckChanged: (String, Boolean) -> Unit
    ) : RecyclerView.Adapter<SingerAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val checkBox: CheckBox = view.findViewById(android.R.id.checkbox)
            val tvName: TextView = view.findViewById(android.R.id.text1)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val container = LinearLayout(parent.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(16, 12, 16, 12)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#141C2E"))
                    cornerRadius = 14f
                    setStroke(1, Color.parseColor("#1E293B"))
                }
                val lp = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 8
                }
                layoutParams = lp
            }

            val cb = CheckBox(parent.context).apply {
                id = android.R.id.checkbox
            }

            val tv = TextView(parent.context).apply {
                id = android.R.id.text1
                setTextColor(Color.WHITE)
                textSize = 15f
                setPadding(16, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            container.addView(cb)
            container.addView(tv)
            return ViewHolder(container)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvName.text = item.name

            holder.checkBox.setOnCheckedChangeListener(null)
            holder.checkBox.isChecked = selectedSingers.contains(item.name)

            holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
                onCheckChanged(item.name, isChecked)
            }

            holder.itemView.setOnClickListener {
                val newCheck = !holder.checkBox.isChecked
                holder.checkBox.isChecked = newCheck
            }
        }

        override fun getItemCount(): Int = items.size
    }

    inner class TrackAdapter(
        private val items: List<TrackItem>,
        private val onClick: (TrackItem) -> Unit
    ) : RecyclerView.Adapter<TrackAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvTrackTitle: TextView = view.findViewById(android.R.id.text1)
            val tvTrackArtist: TextView = view.findViewById(android.R.id.text2)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val container = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 14, 20, 14)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#141C2E"))
                    cornerRadius = 14f
                    setStroke(1, Color.parseColor("#334155"))
                }
                val lp = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 8
                }
                layoutParams = lp
            }

            val tv1 = TextView(parent.context).apply {
                id = android.R.id.text1
                setTextColor(Color.parseColor("#38BDF8"))
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
            }

            val tv2 = TextView(parent.context).apply {
                id = android.R.id.text2
                setTextColor(Color.parseColor("#94A3B8"))
                textSize = 12f
                setPadding(0, 4, 0, 0)
            }

            container.addView(tv1)
            container.addView(tv2)
            return ViewHolder(container)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvTrackTitle.text = "🎵 ${item.title}"
            holder.tvTrackArtist.text = "👤 ${item.artist}"
            holder.itemView.setOnClickListener { onClick(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}