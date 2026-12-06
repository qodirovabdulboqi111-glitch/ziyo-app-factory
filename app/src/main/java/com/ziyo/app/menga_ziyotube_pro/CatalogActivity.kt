package com.ziyo.app.menga_ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*







import android.widget.*

class CatalogActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var searchInput: EditText
    private lateinit var filtersContainer: LinearLayout
    private lateinit var resultsContainer: LinearLayout
    private lateinit var scrollContainer: ScrollView

    // Top 50 janrlar va Davlatlar bazasi (Mock / NeuralEngine tayyor ma'lumotlar)
    private val countries = listOf("O'zbekiston", "AQSh", "Rossiya", "Janubiy Koreya", "Yaponiya", "Buyuk Britaniya", "Hindiston", "Fransiya", "Braziliya", "Germaniya")
    private val genres = listOf(
        "Pop", "Rock", "Hip-Hop", "Jazz", "Classical", "Electronic", "Ambient", "Blues", "Country", "Disco",
        "Dubstep", "Folk", "Funk", "Grunge", "House", "Indie", "Metal", "New Age", "Opera", "Punk",
        "Reggae", "R&B", "Ska", "Soul", "Techno", "Trance", "Trap", "Trip-Hop", "World", "Afrobeat",
        "Synthwave", "Lo-Fi", "K-Pop", "J-Pop", "Latina", "Gospel", "Soundtrack", "Podcasts", "Comedy", "Gaming",
        "Tech", "News", "Sports", "Vlog", "Education", "Science", "History", "Fitness", "Animation", "Art"
    )

    private val selectedFilters = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)
        
        // Asosiy Layout qurilishi (UiKit standartlarida)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(32, 32, 32, 32)
        }

        // 1. Yuqori panel: Orqaga qaytish tugmasi va Sarlavha
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }

        val titleText = TextView(this).apply {
            text = "ZiyoTube Katalog & Filtr"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(24, 0, 0, 0)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        topBar.addView(backBtn)
        topBar.addView(titleText)
        rootLayout.addView(topBar)

        // 2. Kengaytirilgan qidiruv satri
        searchInput = EditText(this).apply {
            hint = "Videolar, janr yoki davlatlarni qidiring..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(32, 28, 32, 28)
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 32, 0, 16) }
            
            // Qidiruv mantig'i
            addTextChangedListener(object : android.text.TextWatcher {
                override fun afterTextChanged(s: android.text.Editable?) { filterContent(s.toString()) }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }
        rootLayout.addView(searchInput)

        // 3. CheckBox Filtrlar tizimi (Gou studia dizayni)
        val filterScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }

        filtersContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        // Davlatlar va Janrlar uchun Chip/CheckBox larni qo'shish
        (countries + genres).forEach { item ->
            val checkBox = CheckBox(this).apply {
                text = item
                setTextColor(Color.parseColor("#E2E8F0"))
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#38BDF8"))
                setPadding(16, 0, 24, 0)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) selectedFilters.add(item) else selectedFilters.remove(item)
                    filterContent(searchInput.text.toString())
                }
            }
            filtersContainer.addView(checkBox)
        }
        filterScroll.addView(filtersContainer)
        rootLayout.addView(filterScroll)

        // 4. Natijalar ro'yxati (Scrollable)
        scrollContainer = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        resultsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollContainer.addView(resultsContainer)
        rootLayout.addView(scrollContainer)

        setContentView(rootLayout)

        // Boshlang'ich ma'lumotlarni yuklash
        loadInitialData()
    }

    private fun loadInitialData() {
        resultsContainer.removeAllViews()
        val mockItems = NeuralEngine.getTrendingCatalog() // 50 ta boy element
        displayResults(mockItems)
    }

    private fun filterContent(query: String) {
        resultsContainer.removeAllViews()
        val allItems = NeuralEngine.getTrendingCatalog()
        
        val filtered = allItems.filter { item ->
            val matchesQuery = item.contains(query, ignoreCase = true)
            val matchesFilters = selectedFilters.isEmpty() || selectedFilters.any { item.contains(it, ignoreCase = true) }
            matchesQuery && matchesFilters
        }

        displayResults(filtered)
    }

    private fun displayResults(items: List<String>) {
        if (items.isEmpty()) {
            val emptyTxt = TextView(this).apply {
                text = "Hech narsa topilmadi bro :("
                setTextColor(Color.parseColor("#64748B"))
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(0, 64, 0, 0)
            }
            resultsContainer.addView(emptyTxt)
            return
        }

        items.forEach { title ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(Color.parseColor("#1E293B"))
                setPadding(24, 24, 24, 24)
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }

                // Bosganda PlayerActivity ga o'tish
                setOnClickListener {
                    val intent = Intent(this@CatalogActivity, PlayerActivity::class.java).apply {
                        putExtra("VIDEO_TITLE", title)
                    }
                    startActivity(intent)
                }
            }

            val iconBox = TextView(this).apply {
                text = "▶"
                setTextColor(Color.parseColor("#38BDF8"))
                textSize = 18f
                setPadding(0, 0, 24, 0)
            }

            val itemTitle = TextView(this).apply {
                text = title
                setTextColor(Color.WHITE)
                textSize = 16f
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            card.addView(iconBox)
            card.addView(itemTitle)
            resultsContainer.addView(card)
        }
    }
}
```

BUILD_NATIVE: Menga ZiyoTube Pro | Katalog va Filtrlar Ekrani muvaffaqiyatli yakunlandi, bro!