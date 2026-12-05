package com.ziyo.app.smarttask_pro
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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class CatalogActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var searchEditText: EditText
    private lateinit var tabRadioGroup: RadioGroup
    private lateinit var recyclerView: RecyclerView
    private lateinit var selectAllCheckBox: CheckBox
    private lateinit var confirmSelectionButton: Button

    private val allTasksList = mutableListOf<TaskEntity>()
    private val favoriteTasksList = mutableListOf<TaskEntity>()
    private val displayedList = mutableListOf<TaskEntity>()
    
    // Tanlangan vazifalar ID lari va obyektlarini saqlash uchun set
    private val selectedTaskIds = mutableSetOf<Long>()
    
    private lateinit var adapter: CatalogAdapter
    private var currentTab = TAB_ALL

    companion object {
        const val TAB_ALL = 0
        const val TAB_FAVORITES = 1
        const val TAB_TOP_50 = 2
        const val TAB_HISTORY = 3
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Dinamik ravishda UI yaratamiz (XML fayllarsiz, to'liq Kotlin kodida mukammal Material dizayn)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0F172A.toInt()) // Qorong'u zamonaviy fon
            setPadding(24, 24, 24, 24)
        }

        // Sarlavha va Orqaga qaytish tugmasi
        val topBarLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 0, 0, 16)
        }

        val backButton = Button(this).apply {
            text = "← Orqaga"
            setBackgroundColor(0xFF1E293B.toInt())
            setTextColor(0xFFF8FAFC.toInt())
            setOnClickListener { finish() }
        }

        val titleTextView = TextView(this).apply {
            text = " SmartTask Katalog & Top 50"
            textSize = 20f
            setTextColor(0xFFF8FAFC.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(24, 12, 0, 0)
        }

        topBarLayout.addView(backButton)
        topBarLayout.addView(titleTextView)
        rootLayout.addView(topBarLayout)

        // Qidiruv satri
        searchEditText = EditText(this).apply {
            hint = "Vazifalarni qidirish..."
            setHintTextColor(0xFF64748B.toInt())
            setTextColor(0xFFF8FAFC.toInt())
            setBackgroundColor(0xFF1E293B.toInt())
            setPadding(32, 28, 32, 28)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 16) }
        }
        rootLayout.addView(searchEditText)

        // Tablar (Bo'limlar) uchun RadioGroup
        tabRadioGroup = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 16) }
        }

        val tabs = listOf("Barchasi", "Sevimlilar", "Top 50", "Tarix")
        tabs.forEachIndexed { index, tabName ->
            val radioButton = RadioButton(this).apply {
                text = tabName
                id = index
                setTextColor(0xFFF8FAFC.toInt())
                isChecked = (index == 0)
                setPadding(16, 0, 16, 0)
            }
            tabRadioGroup.addView(radioButton)
        }
        rootLayout.addView(tabRadioGroup)

        // CheckBox: Hammasini tanlash
        selectAllCheckBox = CheckBox(this).apply {
            text = "Barchasini belgilash / Bekor qilish"
            setTextColor(0xFF94A3B8.toInt())
            setPadding(0, 0, 0, 12)
        }
        rootLayout.addView(selectAllCheckBox)

        // RecyclerView - Ro'yxat
        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@CatalogActivity)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply { setMargins(0, 0, 0, 16) }
        }
        rootLayout.addView(recyclerView)

        // Tasdiqlash va MainActivityga qaytish tugmasi
        confirmSelectionButton = Button(this).apply {
            text = "Tanlanganlarni MainActivity ga yuborish 🚀"
            setBackgroundColor(0xFF6366F1.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        rootLayout.addView(confirmSelectionButton)

        setContentView(rootLayout)

        // Bazani ulash
        db = AppDatabase.getInstance(this)

        // Ma'lumotlarni yuklash
        loadData()

        // Adapter yaratish va ulash
        adapter = CatalogAdapter(displayedList, selectedTaskIds) { task, isSelected ->
            if (isSelected) {
                selectedTaskIds.add(task.id)
            } else {
                selectedTaskIds.remove(task.id)
            }
        }
        recyclerView.adapter = adapter

        // Listenerlar
        tabRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            currentTab = checkedId
            filterAndDisplayData()
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            afterTextChanged(s: Editable?) {
                filterAndDisplayData()
            }
        })

        selectAllCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                displayedList.forEach { selectedTaskIds.add(it.id) }
            } else {
                displayedList.forEach { selectedTaskIds.remove(it.id) }
            }
            adapter.notifyDataSetChanged()
        }

        confirmSelectionButton.setOnClickListener {
            // Tanlangan vazifalar ro'yxatini yig'amiz
            val selectedTasks = allTasksList.filter { selectedTaskIds.contains(it.id) }
            
            val resultIntent = Intent().apply {
                // ArrayList sifatida natijani qaytaramiz
                putExtra("selected_count", selectedTasks.size)
                // Istalgan birinchi tanlangan sarlavhani ham qo'shimcha yuboramiz
                if (selectedTasks.isNotEmpty()) {
                    putExtra("selected_title", selectedTasks.first().title)
                }
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }

    private fun loadData() {
        allTasksList.clear()
        allTasksList.addAll(db.getAllTasks())

        favoriteTasksList.clear()
        favoriteTasksList.addAll(db.getFavorites())

        filterAndDisplayData()
    }

    private fun filterAndDisplayData() {
        val query = searchEditText.text.toString().lowercase(Locale.getDefault())
        
        val sourceList = when (currentTab) {
            TAB_FAVORITES -> favoriteTasksList
            TAB_TOP_50 -> allTasksList.take(50) // Top 50 element
            TAB_HISTORY -> {
                // Tarix elementlarini ham TaskEntity korinishiga moslab chiqaramiz
                db.getHistory().map { hist ->
                    TaskEntity(
                        id = hist.id,
                        title = "[${hist.action}]",
                        description = hist.details,
                        category = "Tarix",
                        priority = "Normal",
                        dueDate = hist.timestamp
                    )
                }
            }
            else -> allTasksList
        }

        displayedList.clear()
        if (query.isBlank()) {
            displayedList.addAll(sourceList)
        } else {
            displayedList.addAll(sourceList.filter {
                it.title.lowercase(Locale.getDefault()).contains(query) ||
                it.description.lowercase(Locale.getDefault()).contains(query) ||
                it.category.lowercase(Locale.getDefault()).contains(query)
            })
        }
        
        if (::adapter.isInitialized) {
            adapter.notifyDataSetChanged()
        }
    }

    // --- RecyclerView Adapter ---
    class CatalogAdapter(
        private val tasks: List<TaskEntity>,
        private val selectedIds: MutableSet<Long>,
        private val onSelectionChanged: (TaskEntity, Boolean) -> Unit
    ) : RecyclerView.Adapter<CatalogAdapter.TaskViewHolder>() {

        class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val checkBox: CheckBox = itemView.findViewById(101)
            val titleView: TextView = itemView.findViewById(102)
            val descView: TextView = itemView.findViewById(103)
            val categoryBadge: TextView = itemView.findViewById(104)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
            val context = parent.context
            val cardLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(0xFF1E293B.toInt())
                setPadding(20, 20, 20, 20)
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 12) }
            }

            val checkBox = CheckBox(context).apply { id = 101 }
            
            val infoLayout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply { setMargins(16, 0, 0, 0) }
            }

            val titleView = TextView(context).apply {
                id = 102
                textSize = 16f
                setTextColor(0xFFF8FAFC.toInt())
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val descView = TextView(context).apply {
                id = 103
                textSize = 12f
                setTextColor(0xFF94A3B8.toInt())
            }

            val categoryBadge = TextView(context).apply {
                id = 104
                textSize = 10f
                setTextColor(0xFF6366F1.toInt())
                setPadding(8, 4, 8, 4)
            }

            infoLayout.addView(titleView)
            infoLayout.addView(descView)
            infoLayout.addView(categoryBadge)

            cardLayout.addView(checkBox)
            cardLayout.addView(infoLayout)

            return TaskViewHolder(cardLayout)
        }

        override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
            val task = tasks[position]
            holder.titleView.text = task.title
            holder.descView.text = task.description
            holder.categoryBadge.text = "📂 ${task.category} | ⚡ ${task.priority}"

            // Checkbox holatini to'g'ri o'rnatish
            holder.checkBox.setOnCheckedChangeListener(null)
            holder.checkBox.isChecked = selectedIds.contains(task.id)

            holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
                onSelectionChanged(task, isChecked)
            }

            holder.itemView.setOnClickListener {
                holder.checkBox.isChecked = !holder.checkBox.isChecked
            }
        }

        override fun getItemCount(): Int = tasks.size
    }
}