package com.ziyo.app.ziyonotespro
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {

    private lateinit var notesContainer: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var categorySpinner: Spinner
    private var notesList: ArrayList<HashMap<String, String>> = ArrayList()
    private val PREF_NAME = "ZiyoNotesProPrefs"
    private val KEY_NOTES = "notes_data"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Full screen and window settings
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)

        // Root layout setup
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(32, 32, 32, 32)
        }

        // Header Title
        val titleText = TextView(this).apply {
            text = "✨ ZiyoNotes Pro"
            textSize = 28f
            setTextColor(Color.parseColor("#00E676"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(titleText)

        // Search & Filter Bar Layout
        val filterLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 24)
        }

        searchInput = EditText(this).apply {
            hint = "Qidirish..."
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        filterLayout.addView(searchInput)

        val categories = arrayOf("Barchasi", "Shaxsiy", "Ish", "O'qish", "Muhim")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        categorySpinner = Spinner(this).apply {
            adapter = spinnerAdapter
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(16, 16, 16, 16)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        filterLayout.addView(categorySpinner)
        rootLayout.addView(filterLayout)

        // Notes Scroll Container
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
        }

        notesContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(notesContainer)
        rootLayout.addView(scrollView)

        // Add Note Floating Style Button
        val addButton = Button(this).apply {
            text = "+ Yangi eslatma"
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#6200EE"))
            setPadding(32, 24, 32, 24)
            setOnClickListener {
                showNoteEditorDialog(null, -1)
            }
        }
        
        val btnParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 24
        }
        rootLayout.addView(addButton, btnParams)

        setContentView(rootLayout)

        // Load saved notes
        loadNotesFromStorage()
        renderNotes(notesList)

        // Search text watcher
        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterAndRender()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterAndRender()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun filterAndRender() {
        val query = searchInput.text.toString().toLowerCase(Locale.getDefault())
        val selectedCategory = categorySpinner.selectedItem.toString()

        val filteredList = ArrayList<HashMap<String, String>>()
        for (note in notesList) {
            val title = note["title"]?.toLowerCase(Locale.getDefault()) ?: ""
            val content = note["content"]?.toLowerCase(Locale.getDefault()) ?: ""
            val category = note["category"] ?: "Shaxsiy"

            val matchesQuery = title.contains(query) || content.contains(query)
            val matchesCategory = selectedCategory == "Barchasi" || category == selectedCategory

            if (matchesQuery && matchesCategory) {
                filteredList.add(note)
            }
        }
        renderNotes(filteredList)
    }

    private fun renderNotes(list: ArrayList<HashMap<String, String>>) {
        notesContainer.removeAllViews()

        if (list.size == 0) {
            val emptyView = TextView(this).apply {
                text = "Hozircha eslatmalar yo'q. Pastdagi tugma orqali qo'shing!"
                setTextColor(Color.parseColor("#757575"))
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(32, 64, 32, 64)
            }
            notesContainer.addView(emptyView)
            return
        }

        for (i in 0 until list.size) {
            val note = list[i]
            val card = createNoteCard(note, i)
            notesContainer.addView(card)
        }
    }

    private fun createNoteCard(note: HashMap<String, String>, index: Int): View {
        val cardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val titleView = TextView(this).apply {
            text = note["title"] ?: ""
            textSize = 18f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        topRow.addView(titleView)

        val categoryBadge = TextView(this).apply {
            text = note["category"] ?: "Shaxsiy"
            textSize = 12f
            setTextColor(Color.parseColor("#00E676"))
            setPadding(12, 6, 12, 6)
            setBackgroundColor(Color.parseColor("#003311"))
        }
        topRow.addView(categoryBadge)
        cardLayout.addView(topRow)

        val contentView = TextView(this).apply {
            text = note["content"] ?: ""
            textSize = 14f
            setTextColor(Color.parseColor("#B0BEC5"))
            setPadding(0, 12, 0, 16)
        }
        cardLayout.addView(contentView)

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        val dateView = TextView(this).apply {
            text = note["date"] ?: ""
            textSize = 12f
            setTextColor(Color.parseColor("#757575"))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        bottomRow.addView(dateView)

        val editBtn = Button(this).apply {
            text = "Tahrirlash"
            textSize = 12f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#03A9F4"))
            setPadding(16, 8, 16, 8)
            setOnClickListener {
                showNoteEditorDialog(note, index)
            }
        }
        val editParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            rightMargin = 12
        }
        bottomRow.addView(editBtn, editParams)

        val deleteBtn = Button(this).apply {
            text = "O'chirish"
            textSize = 12f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#D32F2F"))
            setPadding(16, 8, 16, 8)
            setOnClickListener {
                deleteNote(index)
            }
        }
        bottomRow.addView(deleteBtn)

        cardLayout.addView(bottomRow)
        return cardLayout
    }

    private fun showNoteEditorDialog(note: HashMap<String, String>?, index: Int) {
        val dialog = Dialog(this)
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#212121"))
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val dialogTitle = TextView(this).apply {
            text = if (note == null) "Yangi Eslatma" else "Eslatmani Tahrirlash"
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        dialogLayout.addView(dialogTitle)

        val titleInput = EditText(this).apply {
            hint = "Sarlavha"
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setText(note?.get("title") ?: "")
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            setPadding(24, 24, 24, 24)
        }
        dialogLayout.addView(titleInput)

        val contentInput = EditText(this).apply {
            hint = "Matn..."
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setText(note?.get("content") ?: "")
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            setPadding(24, 24, 24, 24)
            minLines = 4
        }
        val contentParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 16
        }
        dialogLayout.addView(contentInput, contentParams)

        val categories = arrayOf("Shaxsiy", "Ish", "O'qish", "Muhim")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        val catSpinner = Spinner(this).apply {
            adapter = spinnerAdapter
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            setPadding(16, 16, 16, 16)
            if (note != null) {
                val cat = note["category"]
                for (i in 0 until categories.size) {
                    if (categories[i] == cat) {
                        setSelection(i)
                        break
                    }
                }
            }
        }
        val spinnerParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 16
            bottomMargin = 24
        }
        dialogLayout.addView(catSpinner, spinnerParams)

        val saveButton = Button(this).apply {
            text = "Saqlash"
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#00E676"))
            setPadding(32, 24, 32, 24)
            setOnClickListener {
                val titleStr = titleInput.text.toString().trim()
                val contentStr = contentInput.text.toString().trim()
                val catStr = catSpinner.selectedItem.toString()

                if (titleStr.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Sarlavha bo'sh bo'lishi mumkin emas!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                val currentDate = sdf.format(Date())

                val newNote = HashMap<String, String>().apply {
                    put("title", titleStr)
                    put("content", contentStr)
                    put("category", catStr)
                    put("date", currentDate)
                }

                if (index == -1) {
                    notesList.add(0, newNote)
                } else {
                    notesList[index] = newNote
                }

                saveNotesToStorage()
                filterAndRender()
                dialog.dismiss()
            }
        }
        dialogLayout.addView(saveButton)

        dialog.setContentView(dialogLayout)
        dialog.show()
    }

    private fun deleteNote(index: Int) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("O'chirish")
        builder.setMessage("Haqiqatan ham bu eslatmani o'chirmoqchimisiz?")
        builder.setPositiveButton("Ha") { _, _ ->
            if (index >= 0 && index < notesList.size) {
                notesList.removeAt(index)
                saveNotesToStorage()
                filterAndRender()
            }
        }
        builder.setNegativeButton("Yo'q", null)
        builder.show()
    }

    private fun saveNotesToStorage() {
        val prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val sb = StringBuilder()
        for (note in notesList) {
            val t = note["title"]?.replace(";;;", "_") ?: ""
            val c = note["content"]?.replace(";;;", "_") ?: ""
            val cat = note["category"] ?: "Shaxsiy"
            val d = note["date"] ?: ""
            sb.append("$t;;;$c;;;$cat;;;$d:::")
        }
        editor.putString(KEY_NOTES, sb.toString())
        editor.apply()
    }

    private fun loadNotesFromStorage() {
        val prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val data = prefs.getString(KEY_NOTES, "") ?: ""
        notesList.clear()

        if (data.isNotEmpty()) {
            val items = data.split(":::".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            for (item in items) {
                val parts = item.split(";;;".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                if (parts.size >= 4) {
                    val note = HashMap<String, String>().apply {
                        put("title", parts[0])
                        put("content", parts[1])
                        put("category", parts[2])
                        put("date", parts[3])
                    }
                    notesList.add(note)
                }
            }
        }

        // Agar xotira bo'sh bo'lsa, boshlang'ich namunalar qo'shamiz
        if (notesList.size == 0) {
            notesList.add(HashMap<String, String>().apply {
                put("title", "ZiyoNotes Pro'ga xush kelibsiz!")
                put("content", "Bu sizning mukammal va abadiy eslatmalar ilovangiz. Istalgancha eslatma yozing, qidiring va kategoriyalarga ajrating.")
                put("category", "Muhim")
                put("date", "01.01.2025 12:00")
            })
        }
    }
}