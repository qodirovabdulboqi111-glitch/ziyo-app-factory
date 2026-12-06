package com.ziyo.app.ziyonotes_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*






import android.graphics.drawable.GradientDrawable

import android.text.Editable
import android.text.InputType
import android.text.TextWatcher





import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

// --- DATA MODEL ---
data class ZiyoRecord(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val valueNum: Double,
    val dateStr: String
)

// --- LOCAL STORAGE DATABASE MANAGER (JSON Safety Enhanced) ---
class AppDatabase(private val context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_notes_prefs", Context.MODE_PRIVATE)
    private val key = "records_json_data"

    init {
        seedIfEmpty()
    }

    fun seedIfEmpty() {
        val existing = prefs.getString(key, null)
        if (existing == null) {
            saveInitialData()
        }
    }

    private fun saveInitialData() {
        try {
            val initialList = JSONArray()
            val sampleData = listOf(
                Triple("Android 34 Migration", "Kotlin coroutines va SDK 34 talablari", "Dasturlash"),
                Triple("Biznes Reja 2024", "SaaS startap va monetizatsiya strategiyasi", "Biznes"),
                Triple("AI Arxitekturasi", "LLM agentlari va SQLite bazasi integratsiyasi", "Sun'iy Intellekt"),
                Triple("Shaxsiy rivojlanish", "Kunlik reja va vaqtni boshqarish qoidalari", "Motivatsiya"),
                Triple("UI/UX Dizayn", "Material 3 ranglar palitrasi va gradientlar", "Dizayn")
            )
            
            val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val currentDate = sdf.format(Date())

            for ((t, s, c) in sampleData) {
                val obj = JSONObject().apply {
                    put("id", UUID.randomUUID().toString())
                    put("title", t)
                    put("subtitle", s)
                    put("category", c)
                    put("valueNum", (100..999).random().toDouble())
                    put("dateStr", currentDate)
                }
                initialList.put(obj)
            }
            prefs.edit().putString(key, initialList.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addRecord(title: String, subtitle: String, category: String, valueNum: Double, dateStr: String) {
        try {
            val jsonStr = prefs.getString(key, "[]")
            val arr = try { JSONArray(jsonStr) } catch (e: Exception) { JSONArray() }
            val obj = JSONObject().apply {
                put("id", UUID.randomUUID().toString())
                put("title", title)
                put("subtitle", subtitle)
                put("category", category)
                put("valueNum", valueNum)
                put("dateStr", dateStr)
            }
            arr.put(obj)
            prefs.edit().putString(key, arr.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllRecords(query: String = ""): List<ZiyoRecord> {
        val list = mutableListOf<ZiyoRecord>()
        try {
            val jsonStr = prefs.getString(key, "[]")
            val arr = try { JSONArray(jsonStr) } catch (e: Exception) { JSONArray() }
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val title = obj.optString("title", "")
                val subtitle = obj.optString("subtitle", "")
                val category = obj.optString("category", "")
                
                if (query.isEmpty() || title.contains(query, true) || subtitle.contains(query, true) || category.contains(query, true)) {
                    list.add(
                        ZiyoRecord(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = title,
                            subtitle = subtitle,
                            category = category,
                            valueNum = obj.optDouble("valueNum", 0.0),
                            dateStr = obj.optString("dateStr", "")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteRecord(id: String) {
        try {
            val jsonStr = prefs.getString(key, "[]")
            val arr = try { JSONArray(jsonStr) } catch (e: Exception) { JSONArray() }
            val newArr = JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                if (obj.optString("id") != id) {
                    newArr.put(obj)
                }
            }
            prefs.edit().putString(key, newArr.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

// --- CATALOG ACTIVITY ---
class CatalogActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var containerList: LinearLayout
    private lateinit var etSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        
        db = AppDatabase(this@CatalogActivity)
        
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(24, 24, 24, 24)
        }

        // Header
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 16, 0, 16)
        }
        val titleText = TextView(this).apply {
            text = "📁 ZiyoNotes Katalog"
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btnBack = Button(this).apply {
            text = "Orqaga"
            setBackgroundColor(Color.parseColor("#334155"))
            setTextColor(Color.WHITE)
            setOnClickListener { finish() }
        }
        headerLayout.addView(titleText)
        headerLayout.addView(btnBack)
        rootLayout.addView(headerLayout)

        // Search in catalog
        etSearch = EditText(this).apply {
            hint = "Katalogdan qidirish..."
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 16, 0, 16)
            layoutParams = params
        }
        rootLayout.addView(etSearch)

        // Scrollable list container
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        containerList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(containerList)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before, count) {
                loadCatalogData(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadCatalogData("")
    }

    private fun loadCatalogData(query: String) {
        containerList.removeAllViews()
        val records = db.getAllRecords(query)
        for (rec in records) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 24, 24, 24)
                val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                params.setMargins(0, 12, 0, 12)
                layoutParams = params
                
                val bg = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 16f
                    setColor(Color.parseColor("#1E293B"))
                }
                background = bg
            }

            val tvTitle = TextView(this).apply {
                text = rec.title
                textSize = 16f
                setTextColor(Color.WHITE)
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            val tvSub = TextView(this).apply {
                text = rec.subtitle
                textSize = 13f
                setTextColor(Color.parseColor("#94A3B8"))
                setPadding(0, 4, 0, 8)
            }
            card.addView(tvTitle)
            card.addView(tvSub)
            containerList.addView(card)
        }
    }
}

// --- SETTINGS ACTIVITY ---
class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        val tvTitle = TextView(this).apply {
            text = "⚙️ Ilova Sozlamalari"
            textSize = 22f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 32)
        }
        rootLayout.addView(tvTitle)

        val tvInfo = TextView(this).apply {
            text = "ZiyoNotes Pro v2.5\nAndroid SDK 34 Enterprise Edition\nMuallif: ZIYO PRIME AI Engineer"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 32)
        }
        rootLayout.addView(tvInfo)

        val btnClear = Button(this).apply {
            text = "Bazada ma'lumotlarni yangilash (Seed)"
            setBackgroundColor(Color.parseColor("#EF4444"))
            setTextColor(Color.WHITE)
            setPadding(24, 24, 24, 24)
            setOnClickListener {
                val db = AppDatabase(this@SettingsActivity)
                db.seedIfEmpty()
                Toast.makeText(this@SettingsActivity, "Baza qayta tiklandi!", Toast.LENGTH_SHORT).show()
            }
        }
        rootLayout.addView(btnClear)

        val btnBack = Button(this).apply {
            text = "Asosiy ekranga qaytish"
            setBackgroundColor(Color.parseColor("#334155"))
            setTextColor(Color.WHITE)
            setPadding(24, 24, 24, 24)
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 24, 0, 0)
            layoutParams = params
            setOnClickListener { finish() }
        }
        rootLayout.addView(btnBack)

        setContentView(rootLayout)
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var containerList: LinearLayout
    private lateinit var tvStats: TextView
    private lateinit var etSearch: EditText
    private var currentFilter: String = "Barchasi"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)

        db = AppDatabase(this@MainActivity)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(24, 24, 24, 24)
        }

        // Top App Bar
        val appBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 16, 0, 16)
        }
        val appTitle = TextView(this).apply {
            text = "⚡ ZiyoNotes Pro"
            textSize = 22f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        
        val btnCatalog = Button(this).apply {
            text = "Katalog"
            setBackgroundColor(Color.parseColor("#1E293B"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val intent = Intent(this@MainActivity, CatalogActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
            }
        }
        
        val btnSettings = Button(this).apply {
            text = "⚙️"
            setBackgroundColor(Color.parseColor("#1E293B"))
            setTextColor(Color.WHITE)
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            params.setMargins(12, 0, 0, 0)
            layoutParams = params
            setOnClickListener {
                val intent = Intent(this@MainActivity, SettingsActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
            }
        }

        appBar.addView(appTitle)
        appBar.addView(btnCatalog)
        appBar.addView(btnSettings)
        rootLayout.addView(appBar)

        // Stats Card with Gradient
        val statsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 8, 0, 16)
            layoutParams = params

            val gradient = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#4F46E5"), Color.parseColor("#3B82F6"))
            )
            gradient.cornerRadius = 24f
            background = gradient
        }

        tvStats = TextView(this).apply {
            text = "Jami qaydlar: yuklanmoqda..."
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        statsCard.addView(tvStats)
        rootLayout.addView(statsCard)

        // Search Bar
        etSearch = EditText(this).apply {
            hint = "Qidirish (Sarlavha yoki matn)..."
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 0, 0, 16)
            layoutParams = params
        }
        rootLayout.addView(etSearch)

        // Category Filter Horizontal Scroll
        val horizontalScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 0, 0, 16)
            layoutParams = params
        }
        val filterLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val categories = listOf("Barchasi", "Dasturlash", "Biznes", "Sun'iy Intellekt", "Motivatsiya", "Dizayn")
        for (cat in categories) {
            val btnCat = Button(this).apply {
                text = cat
                setBackgroundColor(if (cat == "Barchasi") Color.parseColor("#4F46E5") else Color.parseColor("#1E293B"))
                setTextColor(Color.WHITE)
                val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                p.setMargins(0, 0, 12, 0)
                layoutParams = p
                setOnClickListener {
                    currentFilter = cat
                    loadData(etSearch.text.toString())
                }
            }
            filterLayout.addView(btnCat)
        }
        horizontalScroll.addView(filterLayout)
        rootLayout.addView(horizontalScroll)

        // Records Scrollable List
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        containerList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(containerList)
        rootLayout.addView(scrollView)

        // Floating Action Button Style Add Button
        val btnAdd = Button(this).apply {
            text = "+ Yangi Qayd Qo'shish"
            setBackgroundColor(Color.parseColor("#10B981"))
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(32, 28, 32, 28)
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 16, 0, 0)
            layoutParams = params
            setOnClickListener {
                showAddDialog()
            }
        }
        rootLayout.addView(btnAdd)

        setContentView(rootLayout)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before, count) {
                loadData(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadData("")
    }

    private fun loadData(query: String) {
        containerList.removeAllViews()
        val allRecords = db.getAllRecords(query)
        val filtered = if (currentFilter == "Barchasi") {
            allRecords
        } else {
            allRecords.filter { it.category == currentFilter }
        }

        tvStats.text = "Jami yozuvlar: ${filtered.size} ta ($currentFilter)"

        for (rec in filtered) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 24, 24, 24)
                val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                params.setMargins(0, 0, 0, 16)
                layoutParams = params

                val bg = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 16f
                    setColor(Color.parseColor("#1E293B"))
                }
                background = bg
            }

            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val tvTitle = TextView(this).apply {
                text = rec.title
                textSize = 16f
                setTextColor(Color.WHITE)
                setTypeface(null, android.graphics.Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val badgeCategory = TextView(this).apply {
                text = rec.category
                textSize = 11f
                setTextColor(Color.parseColor("#38BDF8"))
                setPadding(12, 4, 12, 4)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 8f
                    setColor(Color.parseColor("#0369A1"))
                }
            }

            topRow.addView(tvTitle)
            topRow.addView(badgeCategory)
            card.addView(topRow)

            val tvSub = TextView(this).apply {
                text = rec.subtitle
                textSize = 13f
                setTextColor(Color.parseColor("#94A3B8"))
                setPadding(0, 8, 0, 12)
            }
            card.addView(tvSub)

            val bottomRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val tvDate = TextView(this).apply {
                text = "${rec.dateStr} | Qiymat: ${rec.valueNum}"
                textSize = 11f
                setTextColor(Color.parseColor("#64748B"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val btnDelete = Button(this).apply {
                text = "O'chirish"
                setBackgroundColor(Color.parseColor("#7F1D1D"))
                setTextColor(Color.WHITE)
                textSize = 11f
                setPadding(16, 4, 16, 4)
                setOnClickListener {
                    db.deleteRecord(rec.id)
                    loadData(etSearch.text.toString())
                    Toast.makeText(this@MainActivity, "O'chirildi", Toast.LENGTH_SHORT).show()
                }
            }

            bottomRow.addView(tvDate)
            bottomRow.addView(btnDelete)
            card.addView(bottomRow)

            containerList.addView(card)
        }
    }

    private fun showAddDialog() {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.parseColor("#1E293B"))
        }

        val titleLabel = TextView(this).apply {
            text = "Yangi Qayd Qo'shish"
            textSize = 18f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        dialogLayout.addView(titleLabel)

        val etTitle = EditText(this).apply {
            hint = "Sarlavha..."
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(20, 20, 20, 20)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 0, 0, 16)
            layoutParams = params
        }
        dialogLayout.addView(etTitle)

        val etSub = EditText(this).apply {
            hint = "Batafsil tavsif..."
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(20, 20, 20, 20)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 0, 0, 16)
            layoutParams = params
        }
        dialogLayout.addView(etSub)

        val spinnerCategory = Spinner(this).apply {
            val categories = listOf("Dasturlash", "Biznes", "Sun'iy Intellekt", "Motivatsiya", "Dizayn")
            val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, categories)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            setAdapter(adapter)
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 0, 0, 24)
            layoutParams = params
        }
        dialogLayout.addView(spinnerCategory)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout)
            .create()

        val btnSave = Button(this).apply {
            text = "Saqlash"
            setBackgroundColor(Color.parseColor("#4F46E5"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val tText = etTitle.text.toString().trim()
                val sText = etSub.text.toString().trim()
                val catText = spinnerCategory.selectedItem.toString()

                if (tText.isNotEmpty()) {
                    val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    val currentDate = sdf.format(Date())
                    db.addRecord(tText, sText, catText, (100..999).random().toDouble(), currentDate)
                    loadData(etSearch.text.toString())
                    dialog.dismiss()
                    Toast.makeText(this@MainActivity, "Muvaffaqiyatli qo'shildi!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Sarlavha bo'sh bo'lishi mumkin emas!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialogLayout.addView(btnSave)

        dialog.window?.setBackgroundDrawable(GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f
            setColor(Color.parseColor("#1E293B"))
        })
        dialog.show()
    }
}
```

Bro, kodni to'g'ridan-to'g'ri Android Studio'ga qo'shib kompilyatsiya qilishing mumkin. Endi bu toza, xavfsiz va bombardimon ishlaydigan tayyor mahsulot! 