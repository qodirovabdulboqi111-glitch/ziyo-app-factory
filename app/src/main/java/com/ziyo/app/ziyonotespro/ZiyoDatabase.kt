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


import android.Manifest



import android.content.pm.PackageManager
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer



import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

// --- DATABASE HELPER ---
class NotesDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NOTES = "notes"
        
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_COLOR = "color"
        private const val COLUMN_DATE = "date"
        private const val COLUMN_IS_IMPORTANT = "is_important"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE $TABLE_NOTES (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_CONTENT TEXT, " +
                "$COLUMN_CATEGORY TEXT, " +
                "$COLUMN_COLOR INTEGER, " +
                "$COLUMN_DATE TEXT, " +
                "$COLUMN_IS_IMPORTANT INTEGER)")
        db.execSQL(createTableQuery)
        
        // Dastlabki 3 ta namuna eslatma
        val sample1 = "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_IS_IMPORTANT) VALUES ('ZiyoNotes ga xush kelibsiz! 🚀', 'Bu sizning eng mukammal kundalik yordamchingiz. Barcha eslatmalar oflayn rejimda xavfsiz saqlanadi.', 'Shaxsiy', 0xFFE57373.toInt(), '${getCurrentDate()}', 1)"
        val sample2 = "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_IS_IMPORTANT) VALUES ('Dasturlash vazifalari 💻', '1. Kotlin MVVM arxitekturasini o''rganish\n2. Material Design 3 komponentlarini tatbiq etish', 'Ish', 0xFF64B5F6.toInt(), '${getCurrentDate()}', 0)"
        val sample3 = "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_IS_IMPORTANT) VALUES ('Sotib olinadigan mahsulotlar 🛒', 'Non, sut, qahva, mevalar va shokolad.', 'Bozor', 0xFF81C784.toInt(), '${getCurrentDate()}', 0)"
        
        db.execSQL(sample1)
        db.execSQL(sample2)
        db.execSQL(sample3)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun getAllNotes(): List<NoteModel> {
        val noteList = ArrayList<NoteModel>()
        val db = this.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_NOTES ORDER BY $COLUMN_IS_IMPORTANT DESC, $COLUMN_ID DESC", null)
        
        if (cursor.moveToFirst()) {
            do {
                val note = NoteModel(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    color = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COLOR)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                    isImportant = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_IMPORTANT)) == 1
                )
                noteList.add(note)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return noteList
    }

    fun addNote(note: NoteModel) {
        val db = this.writableDatabase
        val query = "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_IS_IMPORTANT) VALUES (?, ?, ?, ?, ?, ?)"
        val statement = db.compileStatement(query)
        statement.bindString(1, note.title)
        statement.bindString(2, note.content)
        statement.bindString(3, note.category)
        statement.bindLong(4, note.color.toLong())
        statement.bindString(5, note.date)
        statement.bindLong(6, if (note.isImportant) 1 else 0)
        statement.executeInsert()
        db.close()
    }

    fun updateNote(note: NoteModel) {
        val db = this.writableDatabase
        val query = "UPDATE $TABLE_NOTES SET $COLUMN_TITLE = ?, $COLUMN_CONTENT = ?, $COLUMN_CATEGORY = ?, $COLUMN_COLOR = ?, $COLUMN_DATE = ?, $COLUMN_IS_IMPORTANT = ? WHERE $COLUMN_ID = ?"
        val statement = db.compileStatement(query)
        statement.bindString(1, note.title)
        statement.bindString(2, note.content)
        statement.bindString(3, note.category)
        statement.bindLong(4, note.color.toLong())
        statement.bindString(5, note.date)
        statement.bindLong(6, if (note.isImportant) 1 else 0)
        statement.bindLong(7, note.id)
        statement.executeUpdateDelete()
        db.close()
    }

    fun deleteNote(id: Long) {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM $TABLE_NOTES WHERE $COLUMN_ID = $id")
        db.close()
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}

// --- MODEL ---
data class NoteModel(
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String,
    val color: Int,
    val date: String,
    val isImportant: Boolean
)

// --- ADAPTER ---
class NotesAdapter(private val onNoteClick: (NoteModel) -> Unit) :
    ListAdapter<NoteModel, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: com.google.android.material.card.MaterialCardView = itemView.findViewById(R.id.cardNote)
        val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val tvContent: TextView = itemView.findViewById(R.id.tvNoteContent)
        val tvCategory: TextView = itemView.findViewById(R.id.tvNoteCategory)
        val tvDate: TextView = itemView.findViewById(R.id.tvNoteDate)
        val ivImportant: ImageView = itemView.findViewById(R.id.ivImportantIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.tvTitle.text = note.title
        holder.tvContent.text = note.content
        holder.tvCategory.text = note.category
        holder.tvDate.text = note.date
        
        holder.cardView.setCardBackgroundColor(note.color)
        holder.ivImportant.visibility = if (note.isImportant) View.VISIBLE else View.GONE

        // Animatsiya qo'shish
        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).setInterpolator(DecelerateInterpolator()).start()

        holder.itemView.setOnClickListener { onNoteClick(note) }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<NoteModel>() {
    override fun areItemsTheSame(oldItem: NoteModel, newItem: NoteModel): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: NoteModel, newItem: NoteModel): Boolean = oldItem == newItem
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {

    var dbHelper: NotesDatabaseHelper
    private lateinit var adapter: NotesAdapter
    private var allNotesList = listOf<NoteModel>()
    
    private lateinit var searchView: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var btnThemeToggle: ImageView
    private lateinit var chipGroup: LinearLayout
    
    private var selectedCategoryFilter = "Barchasi"
    private var isDarkMode = false

    private val speechResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                showAddEditNoteDialog(null, spokenText = matches[0])
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            startVoiceRecognition()
        } else {
            Toast.makeText(this, "Ovozli yozuv uchun mikrofondan foydalanish ruxsati kerak bro!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = NotesDatabaseHelper(this)
        
        initViews()
        setupRecyclerView()
        setupListeners()
        loadNotes()
    }

    private fun initViews() {
        searchView = findViewById(R.id.etSearch)
        recyclerView = findViewById(R.id.rvNotes)
        fabAdd = findViewById(R.id.fabAddNote)
        btnThemeToggle = findViewById(R.id.btnThemeToggle)
        chipGroup = findViewById(R.id.chipGroupCategories)
    }

    private fun setupRecyclerView() {
        adapter = NotesAdapter { note ->
            showAddEditNoteDialog(note)
        }
        recyclerView.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        fabAdd.setOnClickListener { showAddEditNoteDialog(null) }

        btnThemeToggle.setOnClickListener {
            isDarkMode = !isDarkMode
            if (isDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                btnThemeToggle.setImageResource(R.drawable.ic_sun)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                btnThemeToggle.setImageResource(R.drawable.ic_moon)
            }
        }

        searchView.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before, count) {
                filterNotes(s.toString(), selectedCategoryFilter)
            }
            override fun afterTextChanged(s: android.text.TextWatcher?) {}
        })

        // Ovozli qidiruv / yozuv tugmasi (agar bosilsa)
        findViewById<View>(R.id.btnVoiceInput)?.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startVoiceRecognition()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    private fun loadNotes() {
        allNotesList = dbHelper.getAllNotes()
        filterNotes(searchView.text.toString(), selectedCategoryFilter)
    }

    private fun filterNotes(query: String, category: String) {
        val filtered = allNotesList.filter { note ->
            val matchesQuery = note.title.contains(query, true) || note.content.contains(query, true)
            val matchesCategory = category == "Barchasi" || note.category == category
            matchesQuery && matchesCategory
        }
        adapter.submitList(filtered)
    }

    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "ZiyoNotes eslatmani ayting...")
        }
        try {
            speechResultLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Ovozli tanib olish qurilmangizda ishlamaydi bro", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAddEditNoteDialog(noteToEdit: NoteModel?, spokenText: String = "") {
        val dialog = BottomSheetDialog(this, R.style.BottomSheetDialogTheme)
        val view = layoutInflater.inflate(R.layout.dialog_add_note, null)
        dialog.setContentView(view)

        val etTitle = view.findViewById<TextInputEditText>(R.id.etDialogTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etDialogContent)
        val spinnerCategory = view.findViewById<Spinner>(R.id.spinnerCategory)
        val cbImportant = view.findViewById<CheckBox>(R.id.cbImportant)
        val btnSave = view.findViewById<Button>(R.id.btnSaveNote)
        val btnDelete = view.findViewById<Button>(R.id.btnDeleteNote)
        
        // Rang tanlash tugmalari
        val colorRed = view.findViewById<View>(R.id.colorRed)
        val colorBlue = view.findViewById<View>(R.id.colorBlue)
        val colorGreen = view.findViewById<View>(R.id.colorGreen)
        val colorYellow = view.findViewById<View>(R.id.colorYellow)
        val colorDefault = view.findViewById<View>(R.id.colorDefault)

        var selectedColor = 0xFFFFF9C4.toInt() // Standart och sariq

        val categories = arrayOf("Shaxsiy", "Ish", "Bozor", "O'qish", "Muhim")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = adapterSpinner

        if (noteToEdit != null) {
            etTitle.setText(noteToEdit.title)
            etContent.setText(noteToEdit.content)
            cbImportant.isChecked = noteToEdit.isImportant
            selectedColor = noteToEdit.color
            val catIndex = categories.indexOf(noteToEdit.category)
            if (catIndex >= 0) spinnerCategory.setSelection(catIndex)
            btnDelete.visibility = View.VISIBLE
        } else {
            if (spokenText.isNotEmpty()) {
                etContent.setText(spokenText)
                etTitle.text = android.text.Editable.Factory.getInstance().newEditable("Ovozli eslatma 🎙️")
            }
            btnDelete.visibility = View.GONE
        }

        val updateColorSelection = { color: Int ->
            selectedColor = color
            view.setBackgroundColor(color)
        }

        colorRed.setOnClickListener { updateColorSelection(0xFFE57373.toInt()) }
        colorBlue.setOnClickListener { updateColorSelection(0xFF64B5F6.toInt()) }
        colorGreen.setOnClickListener { updateColorSelection(0xFF81C784.toInt()) }
        colorYellow.setOnClickListener { updateColorSelection(0xFFFFD54F.toInt()) }
        colorDefault.setOnClickListener { updateColorSelection(0xFFFFF9C4.toInt()) }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            val category = spinnerCategory.selectedItem.toString()
            val isImportant = cbImportant.isChecked

            if (title.isEmpty() && content.isEmpty()) {
                Toast.makeText(this, "Hech bo'lmaganda sarlavha yoki matn yozing bro!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sdf = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
            val currentDate = sdf.format(Date())

            if (noteToEdit == null) {
                val newNote = NoteModel(
                    title = if (title.isEmpty()) "Eslatma" else title,
                    content = content,
                    category = category,
                    color = selectedColor,
                    date = currentDate,
                    isImportant = isImportant
                )
                dbHelper.addNote(newNote)
                Toast.makeText(this, "Eslatma qo'shildi bro! ✨", Toast.LENGTH_SHORT).show()
            } else {
                val updatedNote = NoteModel(
                    id = noteToEdit.id,
                    title = if (title.isEmpty()) "Eslatma" else title,
                    content = content,
                    category = category,
                    color = selectedColor,
                    date = currentDate,
                    isImportant = isImportant
                )
                dbHelper.updateNote(updatedNote)
                Toast.makeText(this, "Eslatma yangilandi bro! 🔄", Toast.LENGTH_SHORT).show()
            }

            loadNotes()
            dialog.dismiss()
        }

        btnDelete.setOnClickListener {
            if (noteToEdit != null) {
                dbHelper.deleteNote(noteToEdit.id)
                Toast.makeText(this, "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
                loadNotes()
                dialog.dismiss()
            }
        }

        dialog.show()
    }
}