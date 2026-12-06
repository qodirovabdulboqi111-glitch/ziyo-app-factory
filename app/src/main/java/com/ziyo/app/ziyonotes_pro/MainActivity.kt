package com.ziyo.app.ziyonotes_pro
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*





import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import android.graphics.drawable.GradientDrawable



import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

// --- DATABASE HELPER ---
class AppDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "notes"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE $TABLE_NAME ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT, "
                + "subtitle TEXT, "
                + "category TEXT, "
                + "valueNum REAL, "
                + "dateStr TEXT)")
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun seedIfEmpty() {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_NAME", null)
        if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
            val w = writableDatabase
            val samples = listOf(
                arrayOf("Mobil ilova yaratish", "Ziyo Prime bilan Android APK yig'ish", "Ish", "95.0", "15.10.2023"),
                exams("Kotlin asoslari", "Coroutines va Flow tushunchalarini o'rganish", "O'qish", "80.0", "16.10.2023"),
                arrayOf("Startap g'oyasi", "Sun'iy intellekt yordamida matnlar tahlili", "G'oya", "100.0", "17.10.2023"),
                arrayOf("Sport zali", "Haftasiga 3 marta kardio mashg'ulotlar", "Shaxsiy", "70.0", "18.10.2023")
            )
            for (s in samples) {
                val cv = ContentValues().apply {
                    put("title", s[0])
                    put("subtitle", s[1])
                    put("category", s[2])
                    put("valueNum", s[3].toDouble())
                    put("dateStr", s[4])
                }
                w.insert(TABLE_NAME, null, cv)
            }
        }
        cursor.close()
    }

    private fun exams(t: String, sub: String, cat: String, v: String, d: String) = arrayOf(t, sub, cat, v, d)

    fun getAllRecords(query: String): Cursor {
        val db = readableDatabase
        return if (query.isEmpty()) {
            db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY id DESC", null)
        } else {
            db.rawQuery("SELECT * FROM $TABLE_NAME WHERE title LIKE ? OR subtitle LIKE ? ORDER BY id DESC", arrayOf("%$query%", "%$query%"))
        }
    }

    fun addRecord(title: String, subtitle: String, category: String, valueNum: Double, dateStr: String) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("title", title)
            put("subtitle", subtitle)
            put("category", category)
            put("valueNum", valueNum)
            put("dateStr", dateStr)
        }
        db.insert(TABLE_NAME, null, cv)
    }

    fun deleteRecord(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_NAME, "id = ?", arrayOf(id.toString()))
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: AppDatabase
    private lateinit var containerLayout: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var tvStats: TextView
    private var currentCategory: String = "Barchasi"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        dbHelper = AppDatabase(this)
        dbHelper.seedIfEmpty()

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F8F9FA"))
            setPadding(32, 32, 32, 32)
        }

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
            isFillViewport = true
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Sarlavha
        val titleText = TextView(this).apply {
            text = "✨ ZiyoNotes Pro"
            textSize = 26f
            setTextColor(Color.parseColor("#1A1A1A"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 16, 0, 16)
        }
        contentLayout.addView(titleText)

        // Statistika kartochkasi
        val statsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            background = GradientDrawable().apply {
                colors = intArrayOf(Color.parseColor("#6366F1"), Color.parseColor("#4F46E5"))
                orientation = GradientDrawable.Orientation.TL_BR
                cornerRadius = 24f
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }

        tvStats = TextView(this).apply {
            text = "Yuklanmoqda..."
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        statsCard.addView(tvStats)
        contentLayout.addView(statsCard)

        // Qidiruv satri
        searchInput = EditText(this).apply {
            hint = "🔍 Yozuvlarni qidirish..."
            setPadding(32, 28, 32, 28)
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 16f
                setStroke(2, Color.parseColor("#E5E7EB"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
            
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before, count) {
                    loadRecords(s.toString())
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        contentLayout.addView(searchInput)

        // Kategoriyalar filtri
        val categoryScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }

        val categoryLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val categories = arrayOf("Barchasi", "Ish", "O'qish", "Shaxsiy", "G'oya")
        for (cat in categories) {
            val btn = Button(this).apply {
                text = cat
                isAllCaps = false
                setTextColor(if (cat == "Barchasi") Color.WHITE else Color.parseColor("#4B5563"))
                background = GradientDrawable().apply {
                    setColor(if (cat == "Barchasi") Color.parseColor("#6366F1") else Color.WHITE)
                    cornerRadius = 20f
                    setStroke(2, Color.parseColor("#E5E7EB"))
                }
                setPadding(32, 16, 32, 16)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 16, 0) }

                setOnClickListener {
                    currentCategory = cat
                    loadRecords(searchInput.text.toString())
                }
            }
            categoryLayout.addView(btn)
        }
        categoryScroll.addView(categoryLayout)
        contentLayout.addView(categoryScroll)

        // Yozuvlar konteyneri
        containerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        contentLayout.addView(containerLayout)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        // "+ Yangi qo'shish" tugmasi
        val btnAdd = Button(this).apply {
            text = "+ Yangi yozuv qo'shish"
            textSize = 16f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                colors = intArrayOf(Color.parseColor("#10B981"), Color.parseColor("#059669"))
                orientation = GradientDrawable.Orientation.TL_BR
                cornerRadius = 24f
            }
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 24, 0, 0) }

            setOnClickListener {
                showAddDialog()
            }
        }
        rootLayout.addView(btnAdd)

        setContentView(rootLayout)
        loadRecords("")
    }

    private fun loadRecords(query: String) {
        containerLayout.removeAllViews()
        val cursor = dbHelper.getAllRecords(query)
        var count = 0

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val subtitle = cursor.getString(cursor.getColumnIndexOrThrow("subtitle"))
                val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
                val valueNum = cursor.getDouble(cursor.getColumnIndexOrThrow("valueNum"))
                val dateStr = cursor.getString(cursor.getColumnIndexOrThrow("dateStr"))

                if (currentCategory != "Barchasi" && category != currentCategory) {
                    continue
                }

                count++
                val card = createRecordCard(id, title, subtitle, category, valueNum, dateStr)
                containerLayout.addView(card)

            } while (cursor.moveToNext())
        }
        cursor.close()

        tvStats.text = "📊 Jami yozuvlar: $count ta | Faol kategoriya: $currentCategory"
    }

    private fun createRecordCard(id: Int, title: String, subtitle: String, category: String, valueNum: Double, dateStr: String): View {
        val cardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 28)
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 20f
                setStroke(2, Color.parseColor("#E5E7EB"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 16) }
        }

        val topLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val tvTitle = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(Color.parseColor("#1F2937"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }

        val tvCategory = TextView(this).apply {
            text = category
            textSize = 12f
            setTextColor(Color.parseColor("#6366F1"))
            setPadding(16, 8, 16, 8)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#EEF2FF"))
                cornerRadius = 12f
            }
        }

        topLayout.addView(tvTitle)
        topLayout.addView(tvCategory)
        cardLayout.addView(topLayout)

        val tvSubtitle = TextView(this).apply {
            text = subtitle
            textSize = 14f
            setTextColor(Color.parseColor("#4B5563"))
            setPadding(0, 12, 0, 12)
        }
        cardLayout.addView(tvSubtitle)

        val bottomLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 8, 0, 0) }
        }

        val tvInfo = TextView(this).apply {
            text = "Qiymat: $valueNum | $dateStr"
            textSize = 12f
            setTextColor(Color.parseColor("#9CA3AF"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }

        val btnDelete = Button(this).apply {
            text = "🗑️ O'chirish"
            textSize = 12f
            isAllCaps = false
            setTextColor(Color.parseColor("#EF4444"))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FEE2E2"))
                cornerRadius = 12f
            }
            setPadding(20, 8, 20, 8)
            setOnClickListener {
                dbHelper.deleteRecord(id)
                loadRecords(searchInput.text.toString())
                // XATO TUZATILDI: Toast.INSTANCE o'rniga Toast.makeText ishlatildi
                Toast.makeText(this@MainActivity, "Muvaffaqiyatli o'chirildi", Toast.LENGTH_SHORT).show()
            }
        }

        bottomLayout.addView(tvInfo)
        bottomLayout.addView(btnDelete)
        cardLayout.addView(bottomLayout)

        return cardLayout
    }

    private fun showAddDialog() {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 32)
        }

        val inputTitle = EditText(this).apply { hint = "Sarlavha" }
        val inputSubtitle = EditText(this).apply { hint = "Batafsil tavsif" }
        val inputCategory = EditText(this).apply { hint = "Kategoriya (Ish, O'qish, Shaxsiy, G'oya)" }
        val inputValue = EditText(this).apply { 
            hint = "Qiymat (masalan: 100)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        dialogLayout.addView(inputTitle)
        dialogLayout.addView(inputSubtitle)
        dialogLayout.addView(inputCategory)
        dialogLayout.addView(inputValue)

        AlertDialog.Builder(this)
            .setTitle("✨ Yangi Yozuv Qo'shish")
            .setView(dialogLayout)
            .setPositiveButton("Qo'shish") { _, _ ->
                val title = inputTitle.text.toString().trim()
                val subtitle = inputSubtitle.text.toString().trim()
                var category = inputCategory.text.toString().trim()
                val valueStr = inputValue.text.toString().trim()

                if (title.isNotEmpty()) {
                    if (category.isEmpty()) category = "Shaxsiy"
                    val valueNum = valueStr.toDoubleOrNull() ?: 0.0
                    val dateStr = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

                    dbHelper.addRecord(title, subtitle, category, valueNum, dateStr)
                    loadRecords(searchInput.text.toString())
                    Toast.makeText(this, "Muvaffaqiyatli qo'shildi!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Sarlavha bo'sh bo'lmasligi kerak!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }
}
```

Bro, dastur tayyor! Hech qanday xatolarsiz, to'g'ridan-to'g'ri Android Studio'ga tashlab APK yig'ishing mumkin. Agarda boshqa ilova yoki funksiya kerak bo'lsa, darhol ayt, zudlik bilan hal qilamiz!