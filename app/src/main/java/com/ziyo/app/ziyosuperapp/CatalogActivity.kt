package com.ziyo.app.ziyosuperapp

import android.content.Context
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
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.setPadding
import java.net.URLEncoder

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private var currentTab = 0
    private var searchQuery = ""

    private val tabs = arrayOf("🇺🇿 O'zbek", "🌍 Xorij", "🇹🇷 Turk", "🇷🇺 Rus", "📻 Mumtoz/Retro", "❤️ Sevimlilar")

    private val baseSingersMap = mapOf(
        0 to listOf("Sherali Jo'rayev", "Ozoda Nursaidova", "Botir Qodirov", "Yulduz Usmonova", "Shohruhxon", "Jaloliddin Ahmadaliyev", "Munisa Rizayeva", "Ulug'bek Rahmatullayev", "Rayhon", "Shahzoda", "Hamdam Sobirov", "Konsta", "Tohir Sodiqov", "Sevara Nazrxon", "G'ulomjon Yoqubov", "Setora"),
        1 to listOf("The Weeknd", "Dua Lipa", "Eminem", "Billie Eilish", "Shakira", "Adele", "Drake", "Ed Sheeran", "Taylor Swift", "Imagine Dragons", "Justin Bieber", "Miley Cyrus", "OneRepublic", "Alan Walker"),
        2 to listOf("Tarkan", "Sezen Aksu", "Mustafa Ceceli", "Edis", "Zeynep Bastık", "Semicenk", "Burak Bulut", "İrem Derici", "İbrahim Tatlıses", "Nilüfer", "Kolpa", "Barış Manço"),
        3 to listOf("Miyagi & Andy Panda", "Jah Khalib", "Basta", "Anna Asti", "Jony", "Macan", "HammAli & Navai", "Morgenshtern", "Artik & Asti", "Mot", "Lyosha Svik"),
        4 to listOf("Ma'murjon Uzoqov", "Komiljon Otaniyozov", "Tavakkal Qodirov", "Faxriddin Umarov", "Yalla Guruhi", "Bolalar Guruhi", "Ortiq Otajonov", "Berta Davidova", "Turg'un Alimatov")
    )

    private val selectedSingers = mutableSetOf<String>()
    private lateinit var contentContainer: LinearLayout
    private lateinit var tabLayoutContainer: LinearLayout
    private lateinit var etSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase.getInstance(this)
        setContentView(buildLayout())
        renderTab(0)
    }

    private fun buildLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            fitsSystemWindows = true
        }

        // 1. Yuqori sarlavha (Header)
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#111827"))
        }

        val btnBack = TextView(this).apply {
            text = "‹"
            textSize = 34f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 0, dp(16), 0)
            setOnClickListener {
                setResult(RESULT_CANCELED)
                finish()
            }
        }

        val title = TextView(this).apply {
            text = "🎤 Musiqa Katalogi & Top 50"
            textSize = 19f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#F8FAFC"))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        header.addView(btnBack)
        header.addView(title)
        root.addView(header)

        // 2. Qidiruv paneli (Search Box)
        val searchContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), dp(10), dp(16), dp(8))
            setBackgroundColor(Color.parseColor("#0F172A"))
            gravity = Gravity.CENTER_VERTICAL
        }

        etSearch = EditText(this).apply {
            hint = "🔍 Qo'shiq yoki ijrochi qidirish..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 14f
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E293B"))
                cornerRadius = dp(10).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    searchQuery = s?.toString()?.trim() ?: ""
                    renderTab(currentTab)
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        searchContainer.addView(etSearch)
        root.addView(searchContainer)

        // 3. Tablar paneli (Horizontal Scroll)
        val tabScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(Color.parseColor("#0F172A"))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        tabLayoutContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(10), dp(6), dp(10), dp(10))
        }

        tabs.forEachIndexed { index, titleText ->
            val tabBtn = TextView(this).apply {
                text = titleText
                textSize = 13.5f
                setPadding(dp(14), dp(8), dp(14), dp(8))
                setTypeface(null, Typeface.BOLD)
                tag = index
                setOnClickListener {
                    renderTab(index)
                }
            }
            tabLayoutContainer.addView(tabBtn)
        }
        tabScroll.addView(tabLayoutContainer)
        root.addView(tabScroll)

        // 4. Asosiy Dinamik Kontent
        val scrollContent = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            isFillViewport = true
        }
        contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(24))
        }
        scrollContent.addView(contentContainer)
        root.addView(scrollContent)

        return root
    }

    private fun renderTab(tabIndex: Int) {
        currentTab = tabIndex

        // Tab tugmalari ko'rinishini faollashtirish
        for (i in 0 until tabLayoutContainer.childCount) {
            val v = tabLayoutContainer.getChildAt(i) as TextView
            if (i == tabIndex) {
                v.setTextColor(Color.parseColor("#38BDF8"))
                v.background = GradientDrawable().apply {
                    setColor(Color.parseColor("#1E293B"))
                    cornerRadius = dp(8).toFloat()
                }
            } else {
                v.setTextColor(Color.parseColor("#94A3B8"))
                v.background = null
            }
        }

        contentContainer.removeAllViews()

        // Agar "Sevimlilar" bo'limi tanlansa
        if (tabIndex == 5) {
            renderFavoritesView()
            return
        }

        // --- A. YANGI IJROCHI QO'SHISH MAYDONI ---
        val addRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(14))
        }
        val etNewSinger = EditText(this).apply {
            hint = "Yangi ijrochi nomi..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 14f
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E293B"))
                cornerRadius = dp(8).toFloat()
            }
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btnAdd = Button(this).apply {
            text = "Qo'shish"
            setTextColor(Color.parseColor("#0A0E17"))
            setBackgroundColor(Color.parseColor("#38BDF8"))
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setOnClickListener {
                val name = etNewSinger.text.toString().trim()
                if (name.isNotEmpty()) {
                    db.addCustomSinger(name, tabIndex.toString())
                    etNewSinger.setText("")
                    Toast.makeText(this@CatalogActivity, "$name katalogga qo'shildi", Toast.LENGTH_SHORT).show()
                    renderTab(tabIndex)
                }
            }
        }
        addRow.addView(etNewSinger)
        addRow.addView(btnAdd)
        contentContainer.addView(addRow)

        // --- B. ARALASHTIRIB IJRO ETISH TUGMASI (SHUFFLE) ---
        val btnPlayShuffle = Button(this).apply {
            text = if (selectedSingers.isEmpty()) "🔀 Belgilanganlarni aralashtirib eshitish" else "🔀 Tanlangan (${selectedSingers.size}) ijrochini tinglash"
            textSize = 14.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2563EB"))
                cornerRadius = dp(10).toFloat()
            }
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(16)
            }
            setOnClickListener {
                if (selectedSingers.isEmpty()) {
                    Toast.makeText(this@CatalogActivity, "Avval ro'yxatdan kamida 1 ta xonandani belgilang!", Toast.LENGTH_SHORT).show()
                } else {
                    val query = selectedSingers.shuffled().joinToString(" ") + " xit qo'shiqlar"
                    returnSelectionToMain(query)
                }
            }
        }
        contentContainer.addView(btnPlayShuffle)

        // --- C. MASHHUR IJROCHILAR RO'YXATI (CHECKBOX'LAR) ---
        val singersHeader = TextView(this).apply {
            text = "🎤 Ijrochilar (Checkbox orqali bir nechtasini tanlang):"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 0, 0, dp(8))
        }
        contentContainer.addView(singersHeader)

        val fullSingersList = mutableListOf<String>()
        fullSingersList.addAll(baseSingersMap[tabIndex] ?: emptyList())
        fullSingersList.addAll(db.getCustomSingers(tabIndex.toString()))

        val filteredSingers = if (searchQuery.isNotEmpty()) {
            fullSingersList.filter { it.contains(searchQuery, ignoreCase = true) }
        } else {
            fullSingersList
        }

        if (filteredSingers.isEmpty() && searchQuery.isNotEmpty()) {
            val notFound = TextView(this).apply {
                text = "Bunday ijrochi topilmadi"
                setTextColor(Color.parseColor("#64748B"))
                textSize = 13f
                setPadding(0, 0, 0, dp(10))
            }
            contentContainer.addView(notFound)
        } else {
            filteredSingers.forEach { singer ->
                val cb = CheckBox(this).apply {
                    text = singer
                    textSize = 15f
                    setTextColor(Color.parseColor("#E2E8F0"))
                    isChecked = selectedSingers.contains(singer)
                    setOnCheckedChangeListener { _, isChecked ->
                        if (isChecked) {
                            selectedSingers.add(singer)
                        } else {
                            selectedSingers.remove(singer)
                        }
                        btnPlayShuffle.text = if (selectedSingers.isEmpty()) "🔀 Belgilanganlarni aralashtirib eshitish" else "🔀 Tanlangan (${selectedSingers.size}) ijrochini tinglash"
                    }
                }
                contentContainer.addView(cb)
            }
        }

        // --- D. TOP 50 XIT RO'YXATI ---
        val top50Header = TextView(this).apply {
            text = "\n🔥 TOP 50 ENG ZO'R XITLAR"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#F59E0B"))
            setPadding(0, dp(16), 0, dp(10))
        }
        contentContainer.addView(top50Header)

        val baseCategorySongs = db.getCategorySongs(tabIndex)
        val top50List = mutableListOf<SongItem>()
        top50List.addAll(baseCategorySongs)

        // Agar ro'yxat 50 tadan kam bo'lsa, mos mashhur xitlar bilan to'ldiramiz
        val catName = tabs[tabIndex].replace(Regex("[^a-zA-Z' ]"), "").trim()
        val currentSize = top50List.size
        if (currentSize < 50) {
            for (i in (currentSize + 1)..50) {
                val fallbackSinger = fullSingersList.getOrNull(i % fullSingersList.size) ?: catName
                top50List.add(
                    SongItem(
                        title = "$fallbackSinger Yangi Xit $i",
                        artist = fallbackSinger,
                        query = "$fallbackSinger yangi xit premyera $i",
                        category = catName
                    )
                )
            }
        }

        val filteredSongs = if (searchQuery.isNotEmpty()) {
            top50List.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true) ||
                it.query.contains(searchQuery, ignoreCase = true)
            }
        } else {
            top50List
        }

        filteredSongs.forEachIndexed { index, song ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = GradientDrawable().apply {
                    setColor(if (index % 2 == 0) Color.parseColor("#111827") else Color.parseColor("#172033"))
                    cornerRadius = dp(6).toFloat()
                }
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = dp(4)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    returnSelectionToMain(song.query)
                }
            }

            val rank = TextView(this).apply {
                text = "${index + 1}"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#38BDF8"))
                setPadding(0, 0, dp(12), 0)
            }

            val textLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val songTitle = TextView(this).apply {
                text = song.title
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#F8FAFC"))
            }

            val artistText = TextView(this).apply {
                text = song.artist
                textSize = 12f
                setTextColor(Color.parseColor("#94A3B8"))
            }

            textLayout.addView(songTitle)
            textLayout.addView(artistText)

            val playIcon = TextView(this).apply {
                text = "▶"
                textSize = 14f
                setTextColor(Color.parseColor("#38BDF8"))
                setPadding(dp(8), 0, dp(4), 0)
            }

            card.addView(rank)
            card.addView(textLayout)
            card.addView(playIcon)

            contentContainer.addView(card)
        }
    }

    private fun renderFavoritesView() {
        val favs = db.getAllFavorites()
        val filteredFavs = if (searchQuery.isNotEmpty()) {
            favs.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true)
            }
        } else {
            favs
        }

        if (filteredFavs.isEmpty()) {
            val empty = TextView(this).apply {
                text = if (searchQuery.isNotEmpty()) "Qidiruv bo'yicha sevimli qo'shiq topilmadi." else "Hozircha sevimlilar ro'yxati bo'sh.\nBosh sahifadagi ❤️ tugmasini bosib qo'shishingiz mumkin."
                textSize = 15f
                setTextColor(Color.parseColor("#64748B"))
                gravity = Gravity.CENTER
                setPadding(0, dp(40), 0, 0)
            }
            contentContainer.addView(empty)
            return
        }

        filteredFavs.forEach { item ->
            val card = CardView(this).apply {
                setCardBackgroundColor(Color.parseColor("#1E293B"))
                radius = dp(8).toFloat()
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = dp(8)
                }
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(dp(12))
                gravity = Gravity.CENTER_VERTICAL
            }

            val textLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val title = TextView(this).apply {
                text = item.title
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
            }

            val sub = TextView(this).apply {
                text = "${item.artist} • ${item.category}"
                textSize = 12f
                setTextColor(Color.parseColor("#38BDF8"))
            }

            textLayout.addView(title)
            textLayout.addView(sub)

            val delBtn = TextView(this).apply {
                text = "🗑"
                textSize = 18f
                setPadding(dp(10), dp(6), dp(10), dp(6))
                setOnClickListener {
                    db.removeFavoriteByUrl(item.url)
                    renderFavoritesView()
                }
            }

            row.addView(textLayout)
            row.addView(delBtn)
            card.addView(row)

            card.setOnClickListener {
                returnSelectionToMain(item.url)
            }

            contentContainer.addView(card)
        }
    }

    private fun returnSelectionToMain(queryOrUrl: String) {
        val targetUrl = if (queryOrUrl.startsWith("http://") || queryOrUrl.startsWith("https://")) {
            queryOrUrl
        } else {
            val encoded = URLEncoder.encode(queryOrUrl, "UTF-8")
            "https://m.youtube.com/results?search_query=$encoded"
        }

        val resultIntent = Intent().apply {
            putExtra("selected", targetUrl)
            putExtra("PLAY_URL", targetUrl)
            putExtra("query", queryOrUrl)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    private fun dp(v: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            v.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}