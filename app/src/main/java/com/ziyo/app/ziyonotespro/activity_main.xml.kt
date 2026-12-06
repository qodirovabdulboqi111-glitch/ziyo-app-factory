package com.ziyoprime.ziyonotespro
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
import android.content.res.Configuration
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.media.MediaRecorder


import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.Editable
import android.text.TextWatcher




import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- APPLICATION ---
class ZiyoNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }
}

// --- DATABASE HELPER ---
data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val category: String,
    val priority: Int, // 1: Past, 2: O'rta, 3: Muhim
    val colorHex: String,
    val date: String,
    val audioPath: String?
)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NOTES = "notes"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_CONTENT = "content"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_PRIORITY = "priority"
        const val COLUMN_COLOR = "color"
        const val COLUMN_DATE = "date"
        const val COLUMN_AUDIO = "audio"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NOTES (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_CONTENT TEXT, " +
                "$COLUMN_CATEGORY TEXT, " +
                "$COLUMN_PRIORITY INTEGER, " +
                "$COLUMN_COLOR TEXT, " +
                "$COLUMN_DATE TEXT, " +
                "$COLUMN_AUDIO TEXT)"
        db.execSQL(createTable)
        insertDefaults(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    private fun insertDefaults(db: SQLiteDatabase) {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val now = sdf.format(Date())
        db.execSQL("INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_PRIORITY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_AUDIO) VALUES ('ZiyoNotes Pro ga xush kelibsiz!', 'Bu sizning mukammal kundalik yordamchingiz. Eslatmalar yozing, ovozli xabarlar saqlang va tartibda saqlang, bro!', 'Shaxsiy', 3, '#6200EE', '$now', null)")
        db.execSQL("INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_PRIORITY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_AUDIO) VALUES ('Ish rejalari', '1. Kotlin SDK 34 o\'rganish\n2. Material 3 dizaynni tatbiq etish\n3. SQLite bazasini sozlash', 'Ish', 2, '#03DAC6', '$now', null)")
        db.execSQL("INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_PRIORITY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_AUDIO) VALUES ('Sotib olishlar ro\'yxati', 'Sut, Non, Tuxum, Mevalar va shirinliklar.', 'Xarid', 1, '#FF0266', '$now', null)")
    }

    fun getAllNotes(query: String = "", category: String = "Barchasi"): List<Note> {
        val list = mutableListOf<Note>()
        val db = readableDatabase
        var selection: String? = null
        var selectionArgs: Array<String>? = null

        val conditions = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (query.isNotEmpty()) {
            conditions.add("($COLUMN_TITLE LIKE ? OR $COLUMN_CONTENT LIKE ?)")
            args.add("%$query%")
            args.add("%$query%")
        }

        if (category != "Barchasi") {
            conditions.add("$COLUMN_CATEGORY = ?")
            args.add(category)
        }

        if (conditions.isNotEmpty()) {
            selection = conditions.joinToString(" AND ")
            selectionArgs = args.toTypedArray()
        }

        val cursor: Cursor = db.query(TABLE_NOTES, null, selection, selectionArgs, null, null, "$COLUMN_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Note(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COLOR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUDIO))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun addNote(note: Note) {
        val db = writableDatabase
        db.execSQL(
            "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_PRIORITY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_AUDIO) VALUES (?, ?, ?, ?, ?, ?, ?)",
            arrayOf(note.title, note.content, note.category, note.priority, note.colorHex, note.date, note.audioPath)
        )
        db.close()
    }

    fun updateNote(note: Note) {
        val db = writableDatabase
        db.execSQL(
            "UPDATE $TABLE_NOTES SET $COLUMN_TITLE = ?, $COLUMN_CONTENT = ?, $COLUMN_CATEGORY = ?, $COLUMN_PRIORITY = ?, $COLUMN_COLOR = ?, $COLUMN_AUDIO = ? WHERE $COLUMN_ID = ?",
            arrayOf(note.title, note.content, note.category, note.priority, note.colorHex, note.audioPath, note.id)
        )
        db.close()
    }

    fun deleteNote(id: Long) {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_NOTES WHERE $COLUMN_ID = $id")
        db.close()
    }
}

// --- ADAPTER ---
class NotesAdapter(
    private var notes: List<Note>,
    private val onNoteClick: (Note) -> Unit,
    private val onNoteDelete: (Long) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.cardNote)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvContent: TextView = view.findViewById(R.id.tvContent)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val viewPriority: View = view.findViewById(R.id.viewPriority)
        val btnPlayAudio: ImageButton = view.findViewById(R.id.btnPlayAudio)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.tvTitle.text = note.title
        holder.tvContent.text = note.content
        holder.tvCategory.text = note.category
        holder.tvDate.text = note.date

        // Rangli fon va prioritet
        try {
            val drawable = holder.card.background as? GradientDrawable ?: GradientDrawable()
            drawable.setColor(Color.parseColor(note.colorHex))
            holder.card.background = drawable
        } catch (e: Exception) {
            holder.card.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
        }

        when (note.priority) {
            3 -> holder.viewPriority.setBackgroundColor(Color.parseColor("#FF0266")) // Muhim
            2 -> holder.viewPriority.setBackgroundColor(Color.parseColor("#FFBB00")) // O'rta
            else -> holder.viewPriority.setBackgroundColor(Color.parseColor("#03DAC6")) // Past
        }

        if (!note.audioPath.isNullOrEmpty()) {
            holder.btnPlayAudio.visibility = View.VISIBLE
            holder.btnPlayAudio.setOnClickListener {
                try {
                    val player = MediaPlayer().apply {
                        setDataSource(note.audioPath)
                        prepare()
                        start()
                    }
                    Toast.makeText(holder.itemView.context, "Ovozli eslatma ijro etilmoqda...", Toast.LENGTH_SHORT).show()
                } catch (e: IOException) {
                    Toast.makeText(holder.itemView.context, "Ovozni topib bo'lmadi", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            holder.btnPlayAudio.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onNoteClick(note) }
        holder.btnDelete.setOnClickListener { onNoteDelete(note.id) }
    }

    override fun getItemCount() = notes.size

    fun updateList(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotesAdapter
    private lateinit var etSearch: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var fabAdd: FloatingActionButton

    private var currentCategory = "Barchasi"

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Mikrofondan foydalanish ruxsati berilmadi!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        initViews()
        setupRecyclerView()
        setupListeners()
        loadNotes()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewNotes)
        etSearch = findViewById(R.id.etSearch)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        fabAdd = findViewById(R.id.fabAdd)

        val categories = arrayOf("Barchasi", "Shaxsiy", "Ish", "Xarid", "Muhim")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = spinnerAdapter
    }

    private fun setupRecyclerView() {
        adapter = NotesAdapter(
            emptyList(),
            onNoteClick = { note -> showAddEditDialog(note) },
            onNoteDelete = { id ->
                dbHelper.deleteNote(id)
                loadNotes()
                Toast.makeText(this, "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before, count) {
                loadNotes(s.toString(), currentCategory)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentCategory = parent?.getItemAtPosition(position).toString()
                loadNotes(etSearch.text.toString(), currentCategory)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        fabAdd.setOnClickListener {
            showAddEditDialog(null)
        }
    }

    private fun loadNotes(query: String = "", category: String = "Barchasi") {
        val notes = dbHelper.getAllNotes(query, category)
        adapter.updateList(notes)
    }

    private fun showAddEditDialog(noteToEdit: Note?) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.dialog_add_note, null)
        dialog.setContentView(view)

        val etTitle = view.findViewById<TextInputEditText>(R.id.etDialogTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etDialogContent)
        val spinnerDialogCategory = view.findViewById<Spinner>(R.id.spinnerDialogCategory)
        val radioGroupPriority = view.findViewById<RadioGroup>(R.id.radioGroupPriority)
        val btnSave = view.findViewById<Button>(R.id.btnSaveNote)
        val btnRecordAudio = view.findViewById<ImageButton>(R.id.btnRecordAudio)
        val tvAudioStatus = view.findViewById<TextView>(R.id.tvAudioStatus)

        val categories = arrayOf("Shaxsiy", "Ish", "Xarid", "Muhim")
        spinnerDialogCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        var audioPath: String? = null
        var selectedColor = "#FFFFFF"

        // Agar tahrirlanayotgan bo'lsa
        if (noteToEdit != null) {
            etTitle.setText(noteToEdit.title)
            etContent.setText(noteToEdit.content)
            audioPath = noteToEdit.audioPath
            selectedColor = noteToEdit.colorHex
            val catIndex = categories.indexOf(noteToEdit.category)
            if (catIndex >= 0) spinnerDialogCategory.setSelection(catIndex)

            when (noteToEdit.priority) {
                3 -> radioGroupPriority.check(R.id.rbHigh)
                2 -> radioGroupPriority.check(R.id.rbMedium)
                else -> radioGroupPriority.check(R.id.rbLow)
            }
            if (!audioPath.isNullOrEmpty()) {
                tvAudioStatus.text = "Ovozli eslatma biriktirilgan"
                tvAudioStatus.visibility = View.VISIBLE
            }
        }

        // Ovoz yozish mexanizmi
        var mediaRecorder: MediaRecorder? = null
        var isRecording = false

        btnRecordAudio.setOnClickListener {
            if (!isRecording) {
                val fileName = "audio_${System.currentTimeMillis()}.3gp"
                audioPath = "${externalCacheDir?.absoluteFile}/$fileName"

                mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                    setOutputFile(audioPath)
                    try {
                        prepare()
                        start()
                        isRecording = true
                        btnRecordAudio.setColorFilter(Color.RED)
                        tvAudioStatus.text = "Yozilmoqda..."
                        tvAudioStatus.visibility = View.VISIBLE
                        Toast.makeText(this@MainActivity, "Ovoz yozilyapti...", Toast.LENGTH_SHORT).show()
                    } catch (e: IOException) {
                        Toast.makeText(this@MainActivity, "Xatolik yuz berdi", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                try {
                    mediaRecorder?.stop()
                    mediaRecorder?.release()
                    mediaRecorder = null
                    isRecording = false
                    btnRecordAudio.colorFilter = null
                    tvAudioStatus.text = "Ovoz muvaffaqiyatli saqlandi!"
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "To'xtatishda xatolik", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Rang tanlash tugmalari
        val colorCard1 = view.findViewById<View>(R.id.colorCard1)
        val colorCard2 = view.findViewById<View>(R.id.colorCard2)
        val colorCard3 = view.findViewById<View>(R.id.colorCard3)
        val colorCard4 = view.findViewById<View>(R.id.colorCard4)

        colorCard1.setOnClickListener { selectedColor = "#FFF9C4" } // Sariq
        colorCard2.setOnClickListener { selectedColor = "#C8E6C9" } // Yashil
        colorCard3.setOnClickListener { selectedColor = "#BBDEFB" } // Ko'k
        colorCard4.setOnClickListener { selectedColor = "#FFCDD2" } // Qizil

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            val category = spinnerDialogCategory.selectedItem.toString()
            val priority = when (radioGroupPriority.checkedRadioButtonId) {
                R.id.rbHigh -> 3
                R.id.rbMedium -> 2
                else -> 1
            }

            if (title.isEmpty()) {
                etTitle.error = "Sarlavha bo'sh bo'lmasligi kerak!"
                return@setOnClickListener
            }

            val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val date = sdf.format(Date())

            if (noteToEdit == null) {
                val newNote = Note(0, title, content, category, priority, selectedColor, date, audioPath)
                dbHelper.addNote(newNote)
                Toast.makeText(this, "Eslatma qo'shildi, bro!", Toast.LENGTH_SHORT).show()
            } else {
                val updatedNote = Note(noteToEdit.id, title, content, category, priority, selectedColor, date, audioPath)
                dbHelper.updateNote(updatedNote)
                Toast.makeText(this, "Eslatma yangilandi!", Toast.LENGTH_SHORT).show()
            }

            loadNotes(etSearch.text.toString(), currentCategory)
            dialog.dismiss()
        }

        dialog.show()
    }
}

// --- XML LAYOUTS GENERATOR (RES) ---
/*
Ushbu qism Android Studio loyihasidagi res/layout va res/values papkalariga mos keluvchi XML tuzilmalarni anglatadi:

1. activity_main.xml:
- Asosiy ekran: Linear/ConstraintLayout
- Yuqori qism: EditText (Qidiruv) + Spinner (Kategoriya filtri)
- O'rta qism: RecyclerView (Eslatmalar ro'yxati)
- Pastki qism: FloatingActionButton (Yangi eslatma qo'shish)

2. item_note.xml:
- CardView (M3 dizayn, burchaklari yumaloq)
- Ichida: LinearLayout, TextView (Title, Content, Date, Category), ImageButton (Ovoz tinglash, O'chirish), Prioritet chizig'i.

3. dialog_add_note.xml:
- BottomSheet formasi: TextInputEditText, Spinner, RadioGroup (Prioritet), Rang tanlash palitrasi va Ovoz yozish tugmasi.
*/