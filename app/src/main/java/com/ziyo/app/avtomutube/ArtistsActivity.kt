package com.ziyo.app.avtomutube

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class ArtistsActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private val selectedArtists = mutableSetOf<String>()

    private val uzbekArtists = mutableListOf(
        "Sherali Jo'rayev", "Ozoda Nursaidova", "Botir Qodirov", "Yulduz Usmonova",
        "Shohruhxon", "Jaloliddin Ahmadaliyev", "Munisa Rizayeva", "Ulug'bek Rahmatullayev",
        "Rayhon", "Shahzoda", "Hamdam Sobirov", "Konsta"
    )

    private val foreignArtists = mutableListOf("The Weeknd", "Dua Lipa", "Eminem", "Billie Eilish", "Shakira", "Adele")
    private val turkishArtists = mutableListOf("Tarkan", "Sezen Aksu", "Mustafa Ceceli", "Edis", "Zeynep Bastık", "Semicenk")
    private val russianArtists = mutableListOf("Miyagi", "Jah Khalib", "Basta", "Anna Asti", "Jony", "Macan")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF121212.toInt())
            setPadding(24, 24, 24, 24)
        }

        // Header Title
        val title = TextView(this).apply {
            text = "🎤 Qo'shiqchilar va Top 50"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        root.addView(title)

        // Categories Tabs
        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            setPadding(0, 16, 0, 16)
        }

        val cats = listOf("🇺🇿 O'zbek", "🌍 Xorij", "🇹🇷 Turk", "🇷🇺 Rus", "❤️ Sevimlilar")
        val containerContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        cats.forEachIndexed { index, cat ->
            val chip = Chip(this).apply {
                text = cat
                isCheckable = true
                isChecked = (index == 0)
                setChipBackgroundColorResource(android.R.color.darker_gray)
                setTextColor(0xFFFFFFFF.toInt())
            }
            chipGroup.addView(chip)
        }
        root.addView(chipGroup)

        val scrollView = ScrollView(this).apply {
            addView(containerContent)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        root.addView(scrollView)

        // Render Uz by default
        renderCategoryContent(containerContent, "🇺🇿 O'zbek")

        chipGroup.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            chip?.let {
                renderCategoryContent(containerContent, it.text.toString())
            }
        }

        // Shuffle play selected button
        val shuffleBtn = MaterialButton(this).apply {
            text = "🔀 Tanlanganlarni aralashtirib ijro etish"
            setBackgroundColor(0xFF6200EE.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener {
                if (selectedArtists.isNotEmpty()) {
                    val combinedQuery = selectedArtists.joinToString(" ") + " xit qo'shiqlar"
                    setResult(RESULT_OK, android.content.Intent().putExtra("PLAY_QUERY", combinedQuery))
                    finish()
                } else {
                    Toast.makeText(this@ArtistsActivity, "Kamida bitta xonandani tanlang!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        root.addView(shuffleBtn)

        setContentView(root)
    }

    private fun renderCategoryContent(container: LinearLayout, category: String) {
        container.removeAllViews()

        if (category == "❤️ Sevimlilar") {
            val favs = db.getAllFavorites()
            if (favs.isEmpty()) {
                val tv = TextView(this).apply {
                    text = "Hozircha sevimlilar yo'q."
                    setTextColor(0xFF888888.toInt())
                    setPadding(16, 16, 16, 16)
                }
                container.addView(tv)
            } else {
                favs.forEach { fav ->
                    val btn = MaterialButton(this).apply {
                        text = "▶ ${fav.title}"
                        setBackgroundColor(0xFF2D2D2D.toInt())
                        setTextColor(0xFFFFFFFF.toInt())
                        textAlignment = TextView.TEXT_ALIGNMENT_VIEW_START
                        setOnClickListener {
                            setResult(RESULT_OK, android.content.Intent().putExtra("PLAY_QUERY", fav.queryUrl))
                            finish()
                        }
                    }
                    container.addView(btn)
                }
            }
            return
        }

        val list = when (category) {
            "🇺🇿 O'zbek" -> uzbekArtists
            "🌍 Xorij" -> foreignArtists
            "🇹🇷 Turk" -> turkishArtists
            "🇷🇺 Rus" -> russianArtists
            else -> uzbekArtists
        }

        // Add custom artist row
        val addLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 8, 0, 16)
        }
        val input = EditText(this).apply {
            hint = "Yangi qo'shiqchi ismi..."
            setHintTextColor(0xFF888888.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val addBtn = MaterialButton(this).apply {
            text = "Qo'shish"
            setOnClickListener {
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    list.add(name)
                    renderCategoryContent(container, category)
                }
            }
        }
        addLayout.addView(input)
        addLayout.addView(addBtn)
        container.addView(addLayout)

        // Checkboxes for artists
        val artistLabel = TextView(this).apply {
            text = "Xonandalar:"
            setTextColor(0xFFBBBBBB.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        container.addView(artistLabel)

        list.forEach { artist ->
            val cb = CheckBox(this).apply {
                text = artist
                setTextColor(0xFFFFFFFF.toInt())
                isChecked = selectedArtists.contains(artist)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) selectedArtists.add(artist) else selectedArtists.remove(artist)
                }
            }
            container.addView(cb)
        }

        // Top 50 Header
        val top50Header = TextView(this).apply {
            text = "\n🔥 OXIRGI XIT QO'SHIQLAR — TOP 50 ($category)"
            setTextColor(0xFFFF5722.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
            textSize = 16f
        }
        container.addView(top50Header)

        for (i in 1..10) {
            val songName = "$category Hit Qo'shiq #$i"
            val itemBtn = MaterialButton(this).apply {
                text = "▶ $songName"
                setBackgroundColor(0xFF1E1E1E.toInt())
                setTextColor(0xFFFFFFFF.toInt())
                textAlignment = TextView.TEXT_ALIGNMENT_VIEW_START
                setOnClickListener {
                    setResult(RESULT_OK, android.content.Intent().putExtra("PLAY_QUERY", "$category $songName 2026"))
                    finish()
                }
            }
            container.addView(itemBtn)
        }
    }
}