package com.ziyo.app.smart_fridge___recipe_ai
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


import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var searchInput: EditText
    private lateinit var tabAll: Button
    private lateinit var tabMilliy: Button
    private lateinit var tabSoup: Button
    private lateinit var tabBaking: Button
    private lateinit var container: LinearLayout
    
    private val selectedRecipes = mutableSetOf<Int>()
    private var currentCategory = "Barchasi"
    private var searchQuery = ""
    
    private val allRecipes = mutableListOf<Recipe>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)
        allRecipes.addAll(db.getAllRecipes())

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFFF8FAFC.toInt())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val title = TextView(this).apply {
            text = "📖 Retseptlar Katalogi (Top 50)"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(0xFF0F172A.toInt())
            setPadding(0, 0, 0, 16)
        }
        root.addView(title)

        searchInput = EditText(this).apply {
            hint = "Taom nomi yoki masalliq bo'yicha qidirish..."
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFFFFFFFF.toInt())
            textSize = 15f
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    searchQuery = s.toString().lowercase()
                    filterAndDisplayRecipes()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        root.addView(searchInput)

        val tabsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 16, 0, 16)
        }

        tabAll = createTabButton("Barchasi", true)
        tabMilliy = createTabButton("Milliy", false)
        tabSoup = createTabButton("Sho'rva", false)
        tabBaking = createTabButton("Pishiriq", false)

        tabsLayout.addView(tabAll)
        tabsLayout.addView(tabMilliy)
        tabsLayout.addView(tabSoup)
        tabsLayout.addView(tabBaking)
        root.addView(tabsLayout)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(container)
        root.addView(scrollView)

        val confirmBtn = Button(this).apply {
            text = "✅ Tanlanganlarni tasdiqlash"
            setBackgroundColor(0xFF6366F1.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
            setPadding(24, 24, 24, 24)
            setOnClickListener {
                val resultIntent = Intent().apply {
                    putExtra("selected_recipes", selectedRecipes.toIntArray())
                    putExtra("selected_count", selectedRecipes.size)
                }
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        }
        root.addView(confirmBtn)

        setContentView(root)
        filterAndDisplayRecipes()
    }

    private fun createTabButton(text: String, isActive: Boolean): Button {
        return Button(this).apply {
            this.text = text
            textSize = 13f
            setBackgroundColor(if (isActive) 0xFF6366F1.toInt() else 0xFFE2E8F0.toInt())
            setTextColor(if (isActive) 0xFFFFFFFF.toInt() else 0xFF475569.toInt())
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(4, 0, 4, 0)
            }
            setOnClickListener {
                currentCategory = text
                updateTabStyles()
                filterAndDisplayRecipes()
            }
        }
    }

    private fun updateTabStyles() {
        val buttons = listOf(tabAll, tabMilliy, tabSoup, tabBaking)
        val categories = listOf("Barchasi", "Milliy", "Sho'rva", "Pishiriq")
        for (i in buttons.indices) {
            val isActive = categories[i] == currentCategory
            buttons[i].setBackgroundColor(if (isActive) 0xFF6366F1.toInt() else 0xFFE2E8F0.toInt())
            buttons[i].setTextColor(if (isActive) 0xFFFFFFFF.toInt() else 0xFF475569.toInt())
        }
    }

    private fun filterAndDisplayRecipes() {
        container.removeAllViews()
        
        val filtered = allRecipes.filter { recipe ->
            val matchesCategory = currentCategory == "Barchasi" || recipe.category.equals(currentCategory, ignoreCase = true)
            val matchesSearch = recipe.title.lowercase().contains(searchQuery) || recipe.ingredients.lowercase().contains(searchQuery)
            matchesCategory && matchesSearch
        }

        for (recipe in filtered) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(20, 20, 20, 20)
                setBackgroundColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER_VERTICAL
                val params = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 8, 0, 8)
                layoutParams = params
            }

            val checkBox = CheckBox(this).apply {
                isChecked = selectedRecipes.contains(recipe.id)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedRecipes.add(recipe.id)
                    } else {
                        selectedRecipes.remove(recipe.id)
                    }
                }
            }
            card.addView(checkBox)

            val textLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(16, 0, 0, 0)
                }
            }

            val titleView = TextView(this).apply {
                text = recipe.title
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(0xFF1E293B.toInt())
            }
            textLayout.addView(titleView)

            val detailsView = TextView(this).apply {
                text = "⏱️ ${recipe.time}  |  🔥 ${recipe.calories} kcal\n🥗 ${recipe.ingredients}"
                textSize = 12f
                setTextColor(0xFF64748B.toInt())
                setPadding(0, 4, 0, 0)
            }
            textLayout.addView(detailsView)

            card.addView(textLayout)
            container.addView(card)
        }
    }
}