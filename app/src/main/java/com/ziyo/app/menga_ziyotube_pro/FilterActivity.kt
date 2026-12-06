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









import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class FilterActivity : Activity() {

    private lateinit var db: AppDatabase
    private val selectedGenres = mutableSetOf<String>()
    private val selectedCountries = mutableSetOf<String>()

    private val genres = listOf(
        "Pop", "Rock", "Hip-Hop", "Jazz", "Classical", "Electronic", "Ambient", "R&B", 
        "Indie", "Metal", "Blues", "Soul", "Reggae", "Country", "Folk", "Disco", 
        "Techno", "House", "Trance", "Dubstep", "Synthwave", "Lo-Fi", "Funk", "Gospel", 
        "Ska", "Punk", "Alternative", "Latin", "Afrobeat", "K-Pop", "J-Pop", "Soundtrack", 
        "Opera", "New Age", "World", "Dance", "Hardcore", "Ambient", "Chillout", "Trip-Hop", 
        "Grime", "Trap", "Drill", "Synth-Pop", "Post-Rock", "Progressive", "Acoustic", "Bluegrass", "Celtic", "Arabic"
    )

    private val countries = listOf(
        "O'zbekiston", "AQSh", "Buyuk Britaniya", "Janubiy Koreya", "Yaponiya", 
        "Frantsiya", "Germaniya", "Braziliya", "Hindiston", "Turkiya", 
        "Rossiya", "Italiya", "Ispaniya", "Kanada", "Avstraliya", 
        "Meksika", "Argentina", "Shvetsiya", "Norvegiya", "Niderlandiya"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)

        // Saved state yuklash
        loadSavedFilters()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // Slate 900
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Top bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            saveFilters()
            finish()
        }
        topBar.addView(backBtn)

        val title = TextView(this).apply {
            text = "  ZiyoTube Filtrlar"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        topBar.addView(title)
        root.addView(topBar)

        // Scrollable content
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f
            )
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        // Janrlar Seksiyasi
        container.addView(createSectionTitle("Top 50 Janrlar"))
        val genresGrid = createChipGroupForGenres()
        container.addView(genresGrid)

        // Davlatlar Seksiyasi
        container.addView(createSectionTitle("Davlatlar Katalogi"))
        val countriesGrid = createChipGroupForCountries()
        container.addView(countriesGrid)

        scrollView.addView(container)
        root.addView(scrollView)

        // Saqlash / Qo'llash tugmasi
        val applyBtn = UiKit.pillBtn(this, "Filtrni Saqlash va Qo'llash", "#2563EB") {
            saveFilters()
            NeuralEngine.logAction(this, "Filters applied: genres=${selectedGenres.size}, countries=${selectedCountries.size}")
            Toast.makeText(this, "Mukammal saqlandi, bro!", Toast.LENGTH_SHORT).show()
            
            // CatalogActivity ga qaytish
            val intent = Intent(this, CatalogActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
        }
        root.addView(applyBtn)

        setContentView(root)
    }

    private fun createSectionTitle(textStr: String): TextView {
        return TextView(this).apply {
            text = textStr
            setTextColor(Color.parseColor("#38BDF8")) // Sky blue
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 24, 0, 12)
        }
    }

    private fun createChipGroupForGenres(): LinearLayout {
        val outerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        var currentRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }

        var currentWidth = 0
        val screenWidth = resources.displayMetrics.widthPixels - 64

        for (genre in genres) {
            val checkBox = CheckBox(this).apply {
                text = genre
                setTextColor(Color.parseColor("#E2E8F0"))
                isChecked = selectedGenres.contains(genre)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#38BDF8"))
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) selectedGenres.add(genre) else selectedGenres.remove(genre)
                }
                setPadding(8, 8, 16, 8)
            }

            // Oddiy o'lchash simulyatsiyasi, agar qator to'lsа yangisiga o'tamiz
            currentWidth += 250 // taxminiy piksellar
            if (currentWidth > screenWidth) {
                outerLayout.addView(currentRow)
                currentRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 8 }
                }
                currentWidth = 250
            }
            currentRow.addView(checkBox)
        }
        outerLayout.addView(currentRow)
        return outerLayout
    }

    private fun createChipGroupForCountries(): LinearLayout {
        val outerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        var currentRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }

        var currentWidth = 0
        val screenWidth = resources.displayMetrics.widthPixels - 64

        for (country in countries) {
            val checkBox = CheckBox(this).apply {
                text = country
                setTextColor(Color.parseColor("#E2E8F0"))
                isChecked = selectedCountries.contains(country)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#10B981"))
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) selectedCountries.add(country) else selectedCountries.remove(country)
                }
                setPadding(8, 8, 16, 8)
            }

            currentWidth += 300
            if (currentWidth > screenWidth) {
                outerLayout.addView(currentRow)
                currentRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 8 }
                }
                currentWidth = 300
            }
            currentRow.addView(checkBox)
        }
        outerLayout.addView(currentRow)
        return outerLayout
    }

    private fun loadSavedFilters() {
        val jsonStr = db.getPreference("saved_filters", "")
        if (jsonStr.isNotEmpty()) {
            try {
                val obj = JSONObject(jsonStr)
                val gArray = obj.getJSONArray("genres")
                for (i in 0 until gArray.length()) {
                    selectedGenres.add(gArray.getString(i))
                }
                val cArray = obj.getJSONArray("countries")
                for (i in 0 until cArray.length()) {
                    selectedCountries.add(cArray.getString(i))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun saveFilters() {
        try {
            val obj = JSONObject()
            val gArray = JSONArray(selectedGenres.toList())
            val cArray = JSONArray(selectedCountries.toList())
            obj.put("genres", gArray)
            obj.put("countries", cArray)
            db.savePreference("saved_filters", obj.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onBackPressed() {
        saveFilters()
        super.onBackPressed()
    }
}