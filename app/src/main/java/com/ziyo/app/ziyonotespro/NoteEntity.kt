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
import android.media.MediaPlayer
import android.media.MediaRecorder




import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- APP & DATABASE ---
class ZiyoNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }
}

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val category: String,
    val priority: Int, // 1: Past, 2: O'rta, 3: Yuqori
    val colorHex: String,
    val audioPath: String?,
    val dateMillis: Long
)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NOTES = "notes"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_CONTENT = "content"
        private const val COL_CATEGORY = "category"
        private const val COL_PRIORITY = "priority"
        private const val COL_COLOR = "color"
        private const val COL_AUDIO = "audio"
        private const val COL_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NOTES (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT, " +
                "$COL_CONTENT TEXT, " +
                "$COL_CATEGORY TEXT, " +
                "$COL_PRIORITY INTEGER, " +
                "$COL_COLOR TEXT, " +
                "$COL_AUDIO TEXT, " +
                "$COL_DATE INTEGER)"
        db.execSQL(createTable)
        // Boshlang'ich ma'lumotlar
        db.execSQL("INSERT INTO $TABLE_NOTES ($COL_TITLE, $COL_CONTENT, $COL_CATEGORY, $COL_PRIORITY, $COL_COLOR, $COL_AUDIO, $COL_DATE) VALUES ('Xush kelibsiz!', 'ZiyoNotes Pro ilovasiga xush kelibsiz. Bu yerda eslatmalar va ovozli xabarlar saqlanadi.', 'Shaxsiy', 3, '#1976D2', NULL, ${System.currentTimeMillis()})")
        db.execSQL("INSERT INTO $TABLE_NOTES ($COL_TITLE, $COL_CONTENT, $COL_CATEGORY, $COL_PRIORITY, $COL_COLOR, $COL_AUDIO, $COL_DATE) VALUES ('Loyiha rejalari', 'Kotlin va Material Design 3 yordamida mukammal arxitektura tuzish.', 'Ish', 2, '#388E3C', NULL, ${System.currentTimeMillis() - 86400000})")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun getAllNotes(searchQuery: String = "", filterCategory: String = "Barchasi"): List<Note> {
        val list = mutableListOf<Note>()
        val db = readableCursor
        var query = "SELECT * FROM $TABLE_NOTES WHERE 1=1"
        val args = mutableListOf<String>()

        if (searchQuery.isNotBlank()) {
            query += " AND ($COL_TITLE LIKE ? OR $COL_CONTENT LIKE ?)"
            args.add("%$searchQuery%")
            args.add("%$searchQuery%")
        }
        if (filterCategory != "Barchasi") {
            query += " AND $COL_CATEGORY = ?"
            args.add(filterCategory)
        }
        query += " ORDER BY $COL_DATE DESC"

        val cursor: Cursor = db.rawQuery(query, args.toTypedArray())
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Note(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        content = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT)),
                        category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        priority = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRIORITY)),
                        colorHex = cursor.getString(cursor.getColumnIndexOrThrow(COL_COLOR)),
                        audioPath = cursor.getString(cursor.getColumnIndexOrThrow(COL_AUDIO)),
                        dateMillis = cursor.getLong(cursor.getColumnIndexOrThrow(COL_DATE))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    private val readableCursor: SQLiteDatabase get() = this.readableDatabase

    fun insertNote(note: Note) {
        val db = writableDatabase
        db.execSQL(
            "INSERT INTO $TABLE_NOTES ($COL_TITLE, $COL_CONTENT, $COL_CATEGORY, $COL_PRIORITY, $COL_COLOR, $COL_AUDIO, $COL_DATE) VALUES (?, ?, ?, ?, ?, ?, ?)",
            arrayOf(note.title, note.content, note.category, note.priority, note.colorHex, note.audioPath, note.dateMillis)
        )
        db.close()
    }

    fun updateNote(note: Note) {
        val db = writableDatabase
        db.execSQL(
            "UPDATE $TABLE_NOTES SET $COL_TITLE=?, $COL_CONTENT=?, $COL_CATEGORY=?, $COL_PRIORITY=?, $COL_COLOR=?, $COL_AUDIO=? WHERE $COL_ID=?",
            arrayOf(note.title, note.content, note.category, note.priority, note.colorHex, note.audioPath, note.id)
        )
        db.close()
    }

    fun deleteNote(id: Long) {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_NOTES WHERE $COL_ID=?", arrayOf(id))
        db.close()
    }
}

// --- ADAPTER ---
class NotesAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onDeleteClick: (Long) -> Unit,
    private val onPlayAudio: (String) -> Unit
) : ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: MaterialCardView = itemView.findViewById(R.id.noteCard)
        val title: TextView = itemView.findViewById(R.id.noteTitle)
        val content: TextView = itemView.findViewById(R.id.noteContent)
        val category: TextView = itemView.findViewById(R.id.noteCategory)
        val date: TextView = itemView.findViewById(R.id.noteDate)
        val btnAudio: ImageButton = itemView.findViewById(R.id.btnPlayAudio)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.title.text = note.title
        holder.content.text = note.content
        holder.category.text = note.category
        
        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("uz", "UZ"))
        holder.date.text = sdf.format(Date(note.dateMillis))

        holder.card.setCardBackgroundColor(android.graphics.Color.parseColor(note.colorHex))
        
        if (!note.audioPath.isNullOrEmpty()) {
            holder.btnAudio.visibility = View.VISIBLE
            holder.btnAudio.setOnClickListener { onPlayAudio(note.audioPath) }
        } else {
            holder.btnAudio.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onNoteClick(note) }
        holder.btnDelete.setOnClickListener { onDeleteClick(note.id) }
        
        // Animatsiya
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

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: NotesAdapter
    private var currentFilter = "Barchasi"
    private var currentSearch = ""

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFilePath: String? = null
    private var isRecording = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Ovoz yozish uchun ruxsat kerak!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        setupUI()
        loadNotes()
    }

    private fun setupUI() {
        val recyclerView = findViewById<RecyclerView>(R.id.notesRecyclerView)
        val searchInput = findViewById<TextInputEditText>(R.id.searchInput)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddNote)
        val chipGroup = findViewById<HorizontalScrollView>(R.id.chipScrollView)

        adapter = NotesAdapter(
            onNoteClick = { note -> showNoteDialog(note) },
            onDeleteClick = { id -> 
                dbHelper.deleteNote(id)
                loadNotes()
                Toast.makeText(this, "O'chirildi", Toast.LENGTH_SHORT).show()
            },
            onPlayAudio = { path -> playAudio(path) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        searchInput.addTextChangedListener { text ->
            currentSearch = text.toString()
            loadNotes()
        }

        fabAdd.setOnClickListener { showNoteDialog(null) }

        // Filtr chipslari harakati
        val chipAll = findViewById<Button>(R.id.chipAll)
        val chipPersonal = findViewById<Button>(R.id.chipPersonal)
        val chipWork = findViewById<Button>(R.id.chipWork)
        val chipImportant = findViewById<Button>(R.id.chipImportant)

        val filterClickListener = View.OnClickListener { v ->
            currentFilter = (v as Button).text.toString()
            loadNotes()
        }

        chipAll.setOnClickListener(filterClickListener)
        chipPersonal.setOnClickListener(filterClickListener)
        chipWork.setOnClickListener(filterClickListener)
        chipImportant.setOnClickListener(filterClickListener)
    }

    private fun loadNotes() {
        val notes = dbHelper.getAllNotes(currentSearch, currentFilter)
        adapter.submitList(notes)
    }

    private fun showNoteDialog(note: Note?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_note, null)
        val edtTitle = dialogView.findViewById<TextInputEditText>(R.id.edtNoteTitle)
        val edtContent = dialogView.findViewById<TextInputEditText>(R.id.edtNoteContent)
        val spinnerCategory = dialogView.findViewById<Spinner>(R.id.spinnerCategory)
        val btnRecord = dialogView.findViewById<MaterialButton>(R.id.btnRecordAudio)
        val txtAudioStatus = dialogView.findViewById<TextView>(R.id.txtAudioStatus)

        var selectedColor = "#1976D2"
        audioFilePath = note?.audioPath

        val categories = arrayOf("Shaxsiy", "Ish", "Muhim", "Boshqa")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = adapterSpinner

        if (note != null) {
            edtTitle.setText(note.title)
            edtContent.setText(note.content)
            val catIndex = categories.indexOf(note.category)
            if (catIndex >= 0) spinnerCategory.setSelection(catIndex)
            selectedColor = note.colorHex
            if (!note.audioPath.isNullOrEmpty()) {
                txtAudioStatus.text = "Ovozli xabar biriktirilgan"
            }
        }

        // Rang tanlash tugmalari
        val colorRed = dialogView.findViewById<View>(R.id.colorRed)
        val colorGreen = dialogView.findViewById<View>(R.id.colorGreen)
        val colorBlue = dialogView.findViewById<View>(R.id.colorBlue)
        val colorYellow = dialogView.findViewById<View>(R.id.colorYellow)

        colorRed.setOnClickListener { selectedColor = "#C62828" }
        colorGreen.setOnClickListener { selectedColor = "#2E7D32" }
        colorBlue.setOnClickListener { selectedColor = "#1565C0" }
        colorYellow.setOnClickListener { selectedColor = "#F57F17" }

        btnRecord.setOnClickListener {
            if (!isRecording) {
                startRecording()
                btnRecord.text = "To'xtatish"
                txtAudioStatus.text = "Yozilmoqda..."
                isRecording = true
            } else {
                stopRecording()
                btnRecord.text = "Ovoz yozish"
                txtAudioStatus.text = "Ovoz saqlandi!"
                isRecording = false
            }
        }

        AlertDialog.Builder(this)
            .setTitle(if (note == null) "Yangi Eslatma" else "Tahrirlash")
            .setView(dialogView)
            .setPositiveButton("Saqlash") { _, _ ->
                val title = edtTitle.text.toString().trim()
                val content = edtContent.text.toString().trim()
                val category = spinnerCategory.selectedItem.toString()

                if (title.isNotEmpty()) {
                    if (note == null) {
                        val newNote = Note(
                            id = 0,
                            title = title,
                            content = content,
                            category = category,
                            priority = 2,
                            colorHex = selectedColor,
                            audioPath = audioFilePath,
                            dateMillis = System.currentTimeMillis()
                        )
                        dbHelper.insertNote(newNote)
                    } else {
                        val updatedNote = Note(
                            id = note.id,
                            title = title,
                            content = content,
                            category = category,
                            priority = note.priority,
                            colorHex = selectedColor,
                            audioPath = audioFilePath,
                            dateMillis = System.currentTimeMillis()
                        )
                        dbHelper.updateNote(updatedNote)
                    }
                    loadNotes()
                } else {
                    Toast.makeText(this, "Sarlavha bo'sh bo'lishi mumkin emas", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun startRecording() {
        val audioDir = externalCacheDir?.absolutePath ?: cacheDir.absolutePath
        audioFilePath = "$audioDir/audio_${System.currentTimeMillis()}.3gp"
        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFilePath)
            try {
                prepare()
                start()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playAudio(path: String) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
            Toast.makeText(this, "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Ovozni ochib bo'lmadi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaRecorder?.release()
    }
}