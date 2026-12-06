package com.ziyo.app.ziyotubepro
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
import android.text.TextWatcher
import android.util.TypedValue










import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var itemsContainer: LinearLayout
    private lateinit var searchInput: EditText
    private var selectedCategory: String = "Barchasi"
    private var currentSearchQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = AppDatabase(this)
        db.seedIfEmpty()

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Header
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(20), dp(20), dp(20), dp(12))
            gravity = Gravity.CENTER_VERTICAL
        }

        val headerTextLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val titleView = TextView(this).apply {
            text = "ZiyoTube Pro"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }

        val subtitleView = TextView(this).apply {
            text = "Video darsliklar va amaliy qo'llanmalar"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
        }

        headerTextLayout.addView(titleView)
        headerTextLayout.addView(subtitleView)
        headerLayout.addView(headerTextLayout)

        val addButton = Button(this).apply {
            text = "+ Qo'shish"
            setTextColor(Color.WHITE)
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            background = createRoundedDrawable(Color.parseColor("#3B82F6"), dp(12).toFloat())
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setOnClickListener { showAddDialog() }
        }
        headerLayout.addView(addButton)
        rootLayout.addView(headerLayout)

        // Qidiruv paneli
        val searchContainer = LinearLayout(this).apply {
            setPadding(dp(20), 0, dp(20), dp(12))
        }

        searchInput = EditText(this).apply {
            hint = "Mavzu yoki tavsif bo'yicha qidiruv..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = createRoundedDrawable(Color.parseColor("#1E293B"), dp(12).toFloat(), Color.parseColor("#334155"), 2)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    currentSearchQuery = s?.toString()?.trim() ?: ""
                    refreshList()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        searchContainer.addView(searchInput)
        rootLayout.addView(searchContainer)

        // Kategoriyalar
        val categoryScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(dp(20), 0, dp(20), dp(12))
        }

        val categoryLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val categories = listOf("Barchasi", "Ta'lim", "Texnologiya", "Sayohat", "Rivojlanish", "Pazandachilik", "Sport", "Biznes", "Ilm-fan", "Ijod", "Musiqa", "Avto")
        for (cat in categories) {
            val chip = TextView(this).apply {
                text = cat
                textSize = 13f
                setPadding(dp(16), dp(8), dp(16), dp(8))
                val isSelected = cat == selectedCategory
                setTextColor(if (isSelected) Color.WHITE else Color.parseColor("#94A3B8"))
                background = createRoundedDrawable(
                    if (isSelected) Color.parseColor("#2563EB") else Color.parseColor("#1E293B"),
                    dp(20).toFloat()
                )
                val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                params.setMargins(0, 0, dp(8), 0)
                layoutParams = params
                isClickable = true
                setOnClickListener {
                    selectedCategory = cat
                    for (i in 0 until categoryLayout.childCount) {
                        val child = categoryLayout.getChildAt(i) as? TextView
                        if (child != null) {
                            val active = child.text == selectedCategory
                            child.setTextColor(if (active) Color.WHITE else Color.parseColor("#94A3B8"))
                            child.background = createRoundedDrawable(
                                if (active) Color.parseColor("#2563EB") else Color.parseColor("#1E293B"),
                                dp(20).toFloat()
                            )
                        }
                    }
                    refreshList()
                }
            }
            categoryLayout.addView(chip)
        }
        categoryScroll.addView(categoryLayout)
        rootLayout.addView(categoryScroll)

        // Elementlar ro'yxati
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        itemsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(20))
        }

        scrollView.addView(itemsContainer)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
        refreshList()
    }

    private fun refreshList() {
        itemsContainer.removeAllViews()
        val allRecords = db.getAllRecords(currentSearchQuery)
        val filtered = if (selectedCategory == "Barchasi") {
            allRecords
        } else {
            allRecords.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }

        if (filtered.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "Hech qanday ma'lumot topilmadi"
                textSize = 15f
                setTextColor(Color.parseColor("#64748B"))
                gravity = Gravity.CENTER
                setPadding(0, dp(40), 0, 0)
            }
            itemsContainer.addView(emptyView)
            return
        }

        for (item in filtered) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
                background = createRoundedDrawable(Color.parseColor("#1E293B"), dp(16).toFloat())
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, dp(12))
                layoutParams = params
            }

            // Top badge & date
            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val badge = TextView(this).apply {
                text = item.category
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#60A5FA"))
                setPadding(dp(8), dp(3), dp(8), dp(3))
                background = createRoundedDrawable(Color.parseColor("#1E3A8A"), dp(6).toFloat())
            }

            val dateText = TextView(this).apply {
                text = "${item.dateStr}  •  ${item.valueNum} daq"
                textSize = 12f
                setTextColor(Color.parseColor("#64748B"))
                val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                params.setMargins(dp(10), 0, 0, 0)
                layoutParams = params
            }

            val deleteBtn = TextView(this).apply {
                text = "✕"
                textSize = 14f
                setTextColor(Color.parseColor("#EF4444"))
                setPadding(dp(8), dp(4), dp(8), dp(4))
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("O'chirish")
                        .setMessage("\"${item.title}\" o'chirilsinmi?")
                        .setPositiveButton("Ha") { _, _ ->
                            db.deleteRecord(item.id)
                            refreshList()
                            Toast.makeText(this@MainActivity, "O'chirildi", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Yo'q", null)
                        .show()
                }
            }

            topRow.addView(badge)
            topRow.addView(dateText)
            topRow.addView(deleteBtn)
            card.addView(topRow)

            // Title
            val titleView = TextView(this).apply {
                text = item.title
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, dp(10), 0, dp(6))
                layoutParams = params
            }
            card.addView(titleView)

            // Subtitle
            val subtitleView = TextView(this).apply {
                text = item.subtitle
                textSize = 13f
                setTextColor(Color.parseColor("#94A3B8"))
                setLineSpacing(4f, 1f)
            }
            card.addView(subtitleView)

            itemsContainer.addView(card)
        }
    }

    private fun showAddDialog() {
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(16), dp(24), dp(16))
        }

        val inputTitle = EditText(this).apply {
            hint = "Mavzu nomi"
            textSize = 14f
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        val inputDesc = EditText(this).apply {
            hint = "Tavsif yoki ma'lumot"
            textSize = 14f
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        val inputCategory = EditText(this).apply {
            hint = "Kategoriya (masalan: Ta'lim, Texnologiya)"
            textSize = 14f
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        val inputDuration = EditText(this).apply {
            hint = "Davomiyligi (daqiqada, masalan: 25.0)"
            textSize = 14f
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }

        dialogView.addView(inputTitle)
        dialogView.addView(inputDesc)
        dialogView.addView(inputCategory)
        dialogView.addView(inputDuration)

        AlertDialog.Builder(this)
            .setTitle("Yangi ma'lumot qo'shish")
            .setView(dialogView)
            .setPositiveButton("Qo'shish") { _, _ ->
                val title = inputTitle.text.toString().trim()
                val desc = inputDesc.text.toString().trim()
                val cat = inputCategory.text.toString().trim().ifEmpty { "Umumiy" }
                val dur = inputDuration.text.toString().toDoubleOrNull() ?: 10.0

                if (title.isNotEmpty()) {
                    db.addRecord(title, desc, cat, dur, "2026-12-06")
                    refreshList()
                    Toast.makeText(this, "Muvaffaqiyatli qo'shildi!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Mavzu nomi bo'sh bo'lmasligi kerak", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun createRoundedDrawable(bgColor: Int, radius: Float, strokeColor: Int = 0, strokeWidth: Int = 0): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(bgColor)
            cornerRadius = radius
            if (strokeWidth > 0) {
                setStroke(strokeWidth, strokeColor)
            }
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}