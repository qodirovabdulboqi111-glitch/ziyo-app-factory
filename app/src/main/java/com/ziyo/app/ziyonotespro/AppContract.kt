package uz.ziyoprime.ziyonotes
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




import android.content.res.Configuration

import android.graphics.drawable.GradientDrawable

import android.speech.RecognizerIntent



import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

// --- DATABASE & MODELS ---

data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String,
    val color: Int,
    val isImportant: Boolean,
    val date: String
)

class NoteDatabaseHelper(context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_notes_db", Context.MODE_PRIVATE)

    fun getAllNotes(): List<Note> {
        val count = prefs.getInt("note_count", 0)
        val list = mutableListOf<Note>()
        for (i in 0 until count) {
            val id = prefs.getLong("note_$i\_id", 0)
            val title = prefs.getString("note_$i\_title", "") ?: ""
            val content = prefs.getString("note_$i\_content", "") ?: ""
            val cat = prefs.getString("note_$i\_cat", "Umumiy") ?: "Umumiy"
            val color = prefs.getInt("note_$i\_color", Color.parseColor("#1E1E1E"))
            val imp = prefs.getBoolean("note_$i\_imp", false)
            val date = prefs.getString("note_$i\_date", "") ?: ""
            list.add(Note(id, title, content, cat, color, imp, date))
        }
        return list.sortedByDescending { it.id }
    }

    fun saveNote(note: Note): List<Note> {
        val notes = getAllNotes().toMutableList()
        val newId = if (note.id == 0L) System.currentTimeMillis() else note.id
        val newNote = note.copy(id = newId)
        
        val index = notes.indexOfFirst { it.id == newId }
        if (index != -1) {
            notes[index] = newNote
        } else {
            notes.add(0, newNote)
        }
        
        commitNotes(notes)
        return notes
    }

    fun deleteNote(id: Long): List<Note> {
        val notes = getAllNotes().toMutableList()
        notes.removeAll { it.id == id }
        commitNotes(notes)
        return notes
    }

    private fun commitNotes(notes: List<Note>) {
        val editor = prefs.edit()
        editor.clear()
        editor.putInt("note_count", notes.size)
        notes.forEachIndexed { i, n ->
            editor.putLong("note_$i\_id", n.id)
            editor.putString("note_$i\_title", n.title)
            editor.putString("note_$i\_content", n.content)
            editor.putString("note_$i\_cat", n.category)
            editor.putInt("note_$i\_color", n.color)
            editor.putBoolean("note_$i\_imp", n.isImportant)
            editor.putString("note_$i\_date", n.date)
        }
        editor.apply()
    }
}

// --- ADAPTER ---

class NotesAdapter(private val onClick: (Note) -> Unit, private val onDelete: (Long) -> Unit) :
    ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: View = view.findViewById(R.id.noteCard)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val content: TextView = view.findViewById(R.id.tvContent)
        val date: TextView = view.findViewById(R.id.tvDate)
        val category: TextView = view.findViewById(R.id.tvCategory)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
        val impIndicator: View = view.findViewById(R.id.viewImportant)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.title.text = note.title
        holder.content.text = note.content
        holder.date.text = note.date
        holder.category.text = note.category
        holder.impIndicator.visibility = if (note.isImportant) View.VISIBLE else View.GONE

        val drawable = holder.card.background as? GradientDrawable ?: GradientDrawable()
        drawable.cornerRadius = 32f
        drawable.setColor(note.color)
        holder.card.background = drawable

        holder.itemView.setOnClickListener { onClick(note) }
        holder.btnDelete.setOnClickListener { onDelete(note.id) }
        
        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).setInterpolator(DecelerateInterpolator()).start()
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note) = oldItem == newItem
}

// --- MAIN ACTIVITY ---

class MainActivity : AppCompatActivity() {

    private lateinit var db: NoteDatabaseHelper
    private lateinit var adapter: NotesAdapter
    private lateinit var searchInput: EditText
    private lateinit var emptyView: LinearLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var themeToggle: ImageButton
    
    private var currentFilterCat = "Hammasi"
    private var allNotes = listOf<Note>()

    private val speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = data?.get(0) ?: ""
            if (spokenText.isNotEmpty()) {
                showAddEditBottomSheet(null, initialContent = spokenText)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Dynamic programmatic UI setup (Zero XML dependency on startup crashes)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(if (isDarkMode()) Color.parseColor("#121212") else Color.parseColor("#F8F9FA"))
            setPadding(32, 48, 32, 32)
        }

        // Header
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        
        val titleView = TextView(this).apply {
            text = "ZiyoNotes Pro 🚀"
            textSize = 24f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(if (isDarkMode()) Color.WHITE else Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        themeToggle = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_day)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { toggleTheme() }
        }

        headerLayout.addView(titleView)
        headerLayout.addView(themeToggle)
        rootLayout.addView(headerLayout)

        // Search Bar
        searchInput = EditText(this).apply {
            hint = "🔍 Eslatmalarni qidirish..."
            setPadding(32, 24, 32, 24)
            background = createRoundedBg(if (isDarkMode()) Color.parseColor("#1E1E1E") else Color.WHITE)
            setTextColor(if (isDarkMode()) Color.WHITE else Color.BLACK)
            setHintTextColor(Color.GRAY)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 24
                bottomMargin = 16
            }
        }
        rootLayout.addView(searchInput)

        // Categories Horizontal Scroll
        val categoriesScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 16
            }
        }
        val categoriesLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val cats = listOf("Hammasi", "Muhim", "Ish", "Shaxsiy", "O'qish")
        cats.forEach { cat ->
            val btn = Button(this).apply {
                text = cat
                isAllCaps = false
                setBackgroundColor(Color.TRANSPARENT)
                setTextColor(if (isDarkMode()) Color.LIGHT_GRAY else Color.DARK_GRAY)
                setOnClickListener { filterByCategory(cat) }
            }
            categoriesLayout.addView(btn)
        }
        categoriesScroll.addView(categoriesLayout)
        rootLayout.addView(categoriesScroll)

        // RecyclerView Container
        val recyclerContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        }
        recyclerContainer.addView(recyclerView)

        emptyView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            visibility = View.GONE
            val tv = TextView(this@MainActivity).apply {
                text = "Hozircha eslatmalar yo'q ✨\nPastdagi tugmani bosing!"
                textSize = 16f
                gravity = android.view.Gravity.CENTER
                setTextColor(Color.GRAY)
            }
            addView(tv)
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        }
        recyclerContainer.addView(emptyView)
        rootLayout.addView(recyclerContainer)

        // Bottom Actions (FAB & Voice)
        val actionLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.END
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 16
            }
        }

        val voiceBtn = ExtendedFloatingActionButton(this).apply {
            text = "Ovozli 🎙️"
            setOnClickListener { startVoiceRecognition() }
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#6200EE"))
            setTextColor(Color.WHITE)
        }

        val addBtn = ExtendedFloatingActionButton(this).apply {
            text = "+ Yangi"
            setOnClickListener { showAddEditBottomSheet(null) }
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#03DAC6"))
            setTextColor(Color.BLACK)
        }

        actionLayout.addView(voiceBtn)
        val space = View(this).apply { layoutParams = LinearLayout.LayoutParams(16, 0) }
        actionLayout.addView(space)
        actionLayout.addView(addBtn)
        rootLayout.addView(actionLayout)

        setContentView(rootLayout)

        // Init logic
        db = NoteDatabaseHelper(this)
        adapter = NotesAdapter(
            onClick = { note -> showAddEditBottomSheet(note) },
            onDelete = { id -> 
                allNotes = db.deleteNote(id)
                filterAndRender()
                Toast.makeText(this, "O'chirildi 🗑️", Toast.LENGTH_SHORT).show()
            }
        )
        recyclerView.adapter = adapter

        allNotes = db.getAllNotes()
        if (allNotes.isEmpty()) {
            // Seed sample data for first run
            db.saveNote(Note(title = "ZiyoNotes Pro'ga xush kelibsiz! 👋", content = "Bu sizning mukammal yordamchingiz. Xohlagancha eslatma yozing va saqlang!", category = "Muhim", color = Color.parseColor("#2C2C2C"), isImportant = true, date = getFormattedDate()))
            allNotes = db.getAllNotes()
        }
        filterAndRender()

        searchInput.addTextChangedListener { text ->
            filterAndRender(query = text.toString())
        }
    }

    private fun filterByCategory(category: String) {
        currentFilterCat = category
        filterAndRender(query = searchInput.text.toString())
    }

    private fun filterAndRender(query: String = "") {
        var filtered = allNotes
        if (currentFilterCat == "Muhim") {
            filtered = filtered.filter { it.isImportant }
        } else if (currentFilterCat != "Hammasi") {
            filtered = filtered.filter { it.category.equals(currentFilterCat, true) }
        }

        if (query.isNotEmpty()) {
            filtered = filtered.filter { it.title.contains(query, true) || it.content.contains(query, true) }
        }

        adapter.submitList(filtered)
        emptyView.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showAddEditBottomSheet(noteToEdit: Note?, initialContent: String = "") {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_note, null) ?: createBottomSheetView(noteToEdit, initialContent, dialog)
        dialog.setContentView(view)
        dialog.show()
    }

    private fun createBottomSheetView(noteToEdit: Note?, initialContent: String, dialog: BottomSheetDialog): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(if (isDarkMode()) Color.parseColor("#1E1E1E") else Color.WHITE)
        }

        val titleInput = TextInputEditText(this).apply {
            hint = "Sarlavha..."
            setText(noteToEdit?.title ?: "")
            setTextColor(if (isDarkMode()) Color.WHITE else Color.BLACK)
            setHintTextColor(Color.GRAY)
        }
        layout.addView(titleInput)

        val contentInput = TextInputEditText(this).apply {
            hint = "Matn yozing..."
            setText(noteToEdit?.content ?: initialContent)
            setTextColor(if (isDarkMode()) Color.WHITE else Color.BLACK)
            setHintTextColor(Color.GRAY)
            minLines = 4
        }
        layout.addView(contentInput)

        val categorySpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Umumiy", "Ish", "Shaxsiy", "O'qish"))
            if (noteToEdit != null) {
                val cats = listOf("Umumiy", "Ish", "Shaxsiy", "O'qish")
                setSelection(cats.indexOf(noteToEdit.category).coerceAtLeast(0))
            }
        }
        layout.addView(categorySpinner)

        val impCheck = CheckBox(this).apply {
            text = "Muhim belgilash ⭐"
            isChecked = noteToEdit?.isImportant ?: false
            setTextColor(if (isDarkMode()) Color.WHITE else Color.BLACK)
        }
        layout.addView(impCheck)

        val saveBtn = MaterialButton(this).apply {
            text = "Saqlash 💾"
            setOnClickListener {
                val title = titleInput.text.toString().trim()
                val content = contentInput.text.toString().trim()
                if (title.isEmpty() && content.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Bo'sh eslatma saqlanmaydi!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                val colors = listOf(
                    Color.parseColor("#264653"), Color.parseColor("#2a9d8f"), 
                    Color.parseColor("#e76f51"), Color.parseColor("#457b9d"), Color.parseColor("#6d597a")
                )
                val color = noteToEdit?.color ?: colors.random()

                val newNote = Note(
                    id = noteToEdit?.id ?: 0,
                    title = if (title.isEmpty()) "Eslatma" else title,
                    content = content,
                    category = categorySpinner.selectedItem.toString(),
                    color = color,
                    isImportant = impCheck.isChecked,
                    date = getFormattedDate()
                )

                allNotes = db.saveNote(newNote)
                filterAndRender()
                dialog.dismiss()
                Toast.makeText(this@MainActivity, "Muvaffaqiyatli saqlandi! 🎉", Toast.LENGTH_SHORT).show()
            }
        }
        layout.addView(saveBtn)

        return layout
    }

    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Gapiring, eslatma yozib olaman...")
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Ovozli qidiruv qo'llab-quvvatlanmaydi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleTheme() {
        val current = AppCompatDelegate.getDefaultNightMode()
        if (current == AppCompatDelegate.MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        }
    }

    private fun isDarkMode(): Boolean {
        return when (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
            Configuration.UI_MODE_NIGHT_YES -> true
            else -> false
        }
    }

    private fun createRoundedBg(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            cornerRadius = 24f
            setColor(color)
        }
    }

    private fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}