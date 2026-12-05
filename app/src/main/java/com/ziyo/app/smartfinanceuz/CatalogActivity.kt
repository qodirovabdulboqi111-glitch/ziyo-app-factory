package com.ziyo.app.smartfinanceuz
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
    private lateinit var tabLayout: TabLayout
    private lateinit var searchEditText: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnSelectAll: Button
    private lateinit var btnConfirmSelection: Button

    private var currentTabType = "transactions" // transactions, favorites, debts
    private val allItemsList = mutableListOf<FinanceItem>()
    private val filteredList = mutableListOf<FinanceItem>()
    private val selectedItemsMap = mutableMapOf<Long, FinanceItem>()
    
    private lateinit var adapter: CatalogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Dinamik UI yaratish (XML fayllarsiz to'g'ridan-to'g'ri Kotlin kodidan UI tuzish)
        val rootLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(android.graphics.Color.parseColor("#F8F9FA"))
        }

        // Sarlavha
        val titleText = TextView(this).apply {
            text = "SmartFinanceUZ Katalogi"
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(android.graphics.Color.parseColor("#1A1A1A"))
            setPadding(0, 0, 0, 16)
        }
        rootLayout.addView(titleText)

        // TabLayout (Bo'limlar)
        tabLayout = TabLayout(this).apply {
            addTab(newTab().setText("Tranzaksiyalar"))
            addTab(newTab().setText("Sevimlilar"))
            addTab(newTab().setText("Qarzlar"))
            setBackgroundColor(android.graphics.Color.WHITE)
        }
        rootLayout.addView(tabLayout)

        // Qidiruv maydoni
        searchEditText = EditText(this).apply {
            hint = "Qidirish (Sarlavha yoki kategoriya)..."
            setPadding(16, 16, 16, 16)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(android.graphics.Color.WHITE)
                cornerRadius = 12f
                setStroke(2, android.graphics.Color.parseColor("#E0E0E0"))
            }
            setSingleLine(true)
        }
        val searchParams = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 16, 0, 16) }
        rootLayout.addView(searchEditText, searchParams)

        // Tugmalar paneli (Hammasini tanlash va tasdiqlash)
        val buttonLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 12)
        }

        btnSelectAll = Button(this).apply {
            text = "Hammasini tanlash"
            isAllCaps = false
            layoutParams = android.widget.LinearLayout.LayoutParams(0, android.graphics.ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        buttonLayout.addView(btnSelectAll)

        btnConfirmSelection = Button(this).apply {
            text = "Tanlanganni qaytarish"
            isAllCaps = false
            setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"))
            setTextColor(android.graphics.Color.WHITE)
            layoutParams = android.widget.LinearLayout.LayoutParams(0, android.graphics.ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 16
            }
        }
        buttonLayout.addView(btnConfirmSelection)
        rootLayout.addView(buttonLayout)

        // RecyclerView
        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@CatalogActivity)
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.graphics.LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(recyclerView)

        setContentView(rootLayout)

        // Baza ulanishi
        db = AppDatabase.getInstance(this)

        // Adapter sozlash
        adapter = CatalogAdapter(filteredList, selectedItemsMap) { item, isChecked ->
            if (isChecked) {
                selectedItemsMap[item.id] = item
            } else {
                selectedItemsMap.remove(item.id)
            }
        }
        recyclerView.adapter = adapter

        // Ma'lumotlarni yuklash
        loadDataForCurrentTab()

        // Tab o'zgarganda
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTabType = when (tab?.position) {
                    1 -> "favorites"
                    2 -> "debts"
                    else -> "transactions"
                }
                loadDataForCurrentTab()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Qidiruv logikasi
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterItems(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Hammasini tanlash / bekor qilish
        var allSelected = false
        btnSelectAll.setOnClickListener {
            allSelected = !allSelected
            if (allSelected) {
                filteredList.forEach { selectedItemsMap[it.id] = it }
                btnSelectAll.text = "Tanlovni bekor qilish"
            } else {
                selectedItemsMap.clear()
                btnSelectAll.text = "Hammasini tanlash"
            }
            adapter.notifyDataSetChanged()
        }

        // Tanlangan elementlarni MainActivity ga qaytarish
        btnConfirmSelection.setOnClickListener {
            val selectedArray = ArrayList(selectedItemsMap.values)
            val resultIntent = Intent().apply {
                putParcelableArrayListExtra("selected_items", selectedArray)
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }

    private fun loadDataForCurrentTab() {
        allItemsList.clear()
        allItemsList.addAll(db.getItems(currentTabType))
        filterItems(searchEditText.text.toString())
    }

    private fun filterItems(query: String) {
        filteredList.clear()
        if (query.isEmpty()) {
            filteredList.addAll(allItemsList)
        } else {
            val lowerQuery = query.lowercase()
            for (item in allItemsList) {
                if (item.title.lowercase().contains(lowerQuery) || 
                    item.category.lowercase().contains(lowerQuery) ||
                    item.note.lowercase().contains(lowerQuery)) {
                    filteredList.add(item)
                }
            }
        }
        adapter.notifyDataSetChanged()
    }

    // RecyclerView Adapter klassi
    class CatalogAdapter(
        private val items: List<FinanceItem>,
        private val selectedMap: MutableMap<Long, FinanceItem>,
        private val onCheckChanged: (FinanceItem, Boolean) -> Unit
    ) : RecyclerView.Adapter<CatalogAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val checkBox: CheckBox = view.findViewById(101)
            val titleText: TextView = view.findViewById(102)
            val categoryText: TextView = view.findViewById(103)
            val amountText: TextView = view.findViewById(104)
            val dateText: TextView = view.findViewById(105)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val card = android.widget.LinearLayout(parent.context).apply {
                orientation = android.widget.LinearLayout.HORIZONTAL
                setPadding(16, 16, 16, 16)
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 8, 0, 8) }
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(android.graphics.Color.WHITE)
                    cornerRadius = 16f
                    setStroke(1, android.graphics.Color.parseColor("#E0E0E0"))
                }
            }

            val checkBox = CheckBox(parent.context).apply { id = 101 }
            card.addView(checkBox)

            val detailsLayout = android.widget.LinearLayout(parent.context).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                layoutParams = android.widget.LinearLayout.LayoutParams(0, android.graphics.ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = 16
                }
            }

            val titleText = TextView(parent.context).apply {
                id = 102
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(android.graphics.Color.parseColor("#212121"))
            }
            detailsLayout.addView(titleText)

            val categoryText = TextView(parent.context).apply {
                id = 103
                textSize = 13f
                setTextColor(android.graphics.Color.parseColor("#757575"))
            }
            detailsLayout.addView(categoryText)

            val dateText = TextView(parent.context).apply {
                id = 105
                textSize = 11f
                setTextColor(android.graphics.Color.parseColor("#9E9E9E"))
            }
            detailsLayout.addView(dateText)

            card.addView(detailsLayout)

            val amountText = TextView(parent.context).apply {
                id = 104
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = android.view.Gravity.END
            }
            card.addView(amountText)

            return ViewHolder(card)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.titleText.text = item.title
            holder.categoryText.text = "Kategoriya: ${item.category}"
            holder.dateText.text = item.date
            holder.amountText.text = "${item.amount} UZS"

            if (item.type == "INCOME") {
                holder.amountText.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
            } else {
                holder.amountText.setTextColor(android.graphics.Color.parseColor("#C62828"))
            }

            // CheckBox holatini to'g'ri o'rnatish (Scraping oldini olish uchun listenerni vaqtincha olib turamiz)
            holder.checkBox.setOnCheckedChangeListener(null)
            holder.checkBox.isChecked = selectedMap.containsKey(item.id)

            holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
                onCheckChanged(item, isChecked)
            }

            holder.itemView.setOnClickListener {
                holder.checkBox.isChecked = !holder.checkBox.isChecked
            }
        }

        override fun getItemCount(): Int = items.size
    }
}