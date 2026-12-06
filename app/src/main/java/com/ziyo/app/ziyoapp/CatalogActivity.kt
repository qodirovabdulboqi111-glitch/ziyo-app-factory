package com.ziyo.app.ziyoapp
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





import android.text.Editable
import android.text.TextWatcher



import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var searchEditText: EditText
    private lateinit var tabLayout: TabLayout
    private lateinit var checkTech: CheckBox
    private lateinit var checkAi: CheckBox
    private lateinit var checkBusiness: CheckBox
    private lateinit var checkHealth: CheckBox
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmptyState: TextView

    private var allItems = listOf<Map<String, String>>()
    private var currentCategory = "Barchasi"
    private var searchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // UI elementlarini dasturiy ravishda yaratish (XML ishlatmasdan)
        val rootLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(android.graphics.Color.parseColor("#F8F9FA"))
        }

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "ZiyoApp Katalog"
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(android.graphics.Color.parseColor("#1A1A1A"))
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(titleView)

        // Qidiruvmaydoni
        searchEditText = EditText(this).apply {
            hint = "Top 50 ro'yxatidan qidirish..."
            setPadding(24, 24, 24, 24)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(android.graphics.Color.WHITE)
                cornerRadius = 16f
                setStroke(2, android.graphics.Color.parseColor("#E0E0E0"))
            }
        }
        rootLayout.addView(searchEditText, android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, 24) })

        // Tablar (Kategoriyalar uchun TabLayout)
        tabLayout = TabLayout(this).apply {
            addTab(newTab().setText("Barchasi"))
            addTab(newTab().setText("Texnologiya"))
            addTab(newTab().setText("Sun'iy Intellekt"))
            addTab(newTab().setText("Biznes"))
            addTab(newTab().setText("Salomatlik"))
            setPadding(0, 0, 0, 16)
        }
        rootLayout.addView(tabLayout)

        // CheckBox filtrlari konteyneri
        val checkLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 16)
        }

        checkTech = CheckBox(this).text = "Texnologiya"
        checkAi = CheckBox(this).text = "AI"
        checkBusiness = CheckBox(this).text = "Biznes"
        checkHealth = CheckBox(this).text = "Salomatlik"

        // CheckBoxlarni qo'shish
        listOf(checkTech, checkAi, checkBusiness, checkHealth).forEach { cb ->
            cb.textSize = 12f
            checkLayout.addView(cb)
        }
        rootLayout.addView(checkLayout)

        // Bo'sh holat matni
        tvEmptyState = TextView(this).apply {
            text = "Hech qanday ma'lumot topilmadi"
            textSize = 16f
            setTextColor(android.graphics.Color.GRAY)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            visibility = android.view.View.GONE
            setPadding(0, 64, 0, 0)
        }

        // RecyclerView
        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@CatalogActivity)
        }
        
        val listContainer = android.widget.FrameLayout(this)
        listContainer.addView(recyclerView, android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT
        ))
        listContainer.addView(tvEmptyState)

        rootLayout.addView(listContainer, android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT
        ))

        setContentView(rootLayout)

        // Ma'lumotlar bazasi bilan ishlash
        db = AppDatabase(this)
        allItems = db.getAllItems()

        setupListeners()
        filterAndDisplay()
    }

    private fun setupListeners() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence))
}}}