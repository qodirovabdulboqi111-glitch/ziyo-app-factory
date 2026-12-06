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
import android.media.MediaPlayer
import android.media.MediaRecorder






import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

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
    val color: Int,
    val audioPath: String?,
    val timestamp: String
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
        const val COLUMN_AUDIO = "audio_path"
        const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NOTES (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_CONTENT TEXT, " +
                "$COLUMN_CATEGORY TEXT, " +
                "$COLUMN_PRIORITY INTEGER, " +
                "$COLUMN_COLOR INTEGER, " +
                "$COLUMN_AUDIO TEXT, " +
                "$COLUMN_TIMESTAMP TEXT)"
        db.execSQL(createTable)
        insertMockData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    private fun insertMockData(db: SQLiteDatabase) {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val now = sdf.format(Date())
        val mockNotes = listOf(
            Triple("ZiyoNotes Pro'ga xush kelibsiz!", "Bu sizning mukammal va ishonchli yordamchingiz. Barcha eslatmalar va vazifalar xavfsiz saqlanadi.", "Umumiy"),
            Triple("Dasturlash rejasi", "Kotlin va Jetpack Compose arxitekturasini o'rganishni davom ettirish. 5 ta amaliy loyiha qilish.", "Ish"),
            Triple("Xaridlar ro'yxati", "1. Sut\n2. Non\n3. Qahva\n4. Olma va banan", "Shaxsiy"),
            Triple("G'oyalar va loyihalar", "Sun'iy intellekt yordamida ishlaydigan mobil ilovalar ekotizimini yaratish.", "G'oya"),
            Triple("Sport mashg'ulotlari", "Har kuni ertalab 30 minut yugurish va 50 marta to'shakdan sakrash.", "Salomatlik")
        )

        for ((index, note) in mockNotes.withIndex()) {
            val color = when(index % 4) {
                0 -> 0xFFE3F2FD.toInt()
                1 -> 0xFFE8F5E9.toInt()
                2 -> 0xFFFFF3E0.toInt()
                else -> 0xFFFFEBEE.toInt()
            }
            val query = "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_PRIORITY, $COLUMN_COLOR, $COLUMN_AUDIO, $COLUMN_TIMESTAMP) VALUES ('${note.first}', '${note.second}', '${note.third}', ${index % 3 + 1}, $color, NULL, '$now')"
            db.execSQL(query)
        }
    }

    fun getAllNotes(): List<Note> {
        val list = mutableListOf<Note>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_NOTES ORDER BY $COLUMN_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Note(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COLOR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUDIO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertNote(note: Note) {
        val db = writableDatabase
        val query = "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_PRIORITY, $COLUMN_COLOR, $COLUMN_AUDIO, $COLUMN_TIMESTAMP) VALUES (?, ?, ?, ?, ?, ?, ?)"
        val statement = db.compileStatement(query)
        statement.bindString(1, note.title)
        statement.bindString(2, note.content)
        statement.bindString(3, note.category)
        statement.bindLong(4, note.priority.toLong())
        statement.bindLong(5, note.color.toLong())
        if (note.audioPath != null) statement.bindString(6, note.audioPath) else statement.bindNull(6)
        statement.bindString(7, note.timestamp)
        statement.executeInsert()
    }

    fun deleteNote(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_NOTES, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }
}

class NotesAdapter(private val onDeleteClick: (Long) -> Unit, private val onAudioPlay: (String) -> Unit) :
    ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(itemView: View, val onDeleteClick: (Long) -> Unit, val onAudioPlay: (String) -> Unit) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val content: TextView = itemView.findViewById(R.id.tvNoteContent)
        val category: TextView = itemView.findViewById(R.id.tvNoteCategory)
        val timestamp: TextView = itemView.findViewById(R.id.tvNoteTimestamp)
        val card: View = itemView.findViewById(R.id.cardViewNote)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDeleteNote)
        val btnPlayAudio: View = itemView.findViewById(R.id.btnPlayAudio)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view, onDeleteClick, onAudioPlay)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.title.text = note.title
        holder.content.text = note.content
        holder.category.text = "#${note.category}"
        holder.timestamp.text = note.timestamp
        holder.card.setBackgroundColor(note.color)

        holder.btnDelete.setOnClickListener { onDeleteClick(note.id) }
        
        if (!note.audioPath.isNullOrEmpty()) {
            holder.btnPlayAudio.visibility = View.VISIBLE
            holder.btnPlayAudio.setOnClickListener { onAudioPlay(note.audioPath) }
        } else {
            holder.btnPlayAudio.visibility = View.GONE
        }

        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).setInterpolator(DecelerateInterpolator()).start()
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
}

class AddNoteBottomSheet(private val onSave: (Note) -> Unit) : BottomSheetDialogFragment() {
    private var mediaRecorder: MediaRecorder? = null
    private var audioFilePath: String? = null
    private var isRecording = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) startRecording()
        else Toast.makeText(requireContext(), "Mikrofondan foydalanish ruxsati berilmadi!", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.bottom_sheet_add_note, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etTitle = view.findViewById<TextInputEditText>(R.id.etTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etContent)
        val spinnerCategory = view.findViewById<Spinner>(R.id.spinnerCategory)
        val btnSave = view.findViewById<Button>(R.id.btnSaveNote)
        val btnRecord = view.findViewById<Button>(R.id.btnRecordAudio)
        val tvRecordStatus = view.findViewById<TextView>(R.id.tvRecordStatus)

        val categories = arrayOf("Umumiy", "Ish", "Shaxsiy", "G'oya", "Salomatlik")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = adapter

        var selectedColor = 0xFFE3F2FD.toInt()

        view.findViewById<View>(R.id.colorBlue).setOnClickListener { selectedColor = 0xFFE3F2FD.toInt() }
        view.findViewById<View>(R.id.colorGreen).setOnClickListener { selectedColor = 0xFFE8F5E9.toInt() }
        view.findViewById<View>(R.id.colorYellow).setOnClickListener { selectedColor = 0xFFFFF3E0.toInt() }
        view.findViewById<View>(R.id.colorRed).setOnClickListener { selectedColor = 0xFFFFEBEE.toInt() }

        btnRecord.setOnClickListener {
            if (!isRecording) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    startRecording()
                    btnRecord.text = "Tugatish"
                    tvRecordStatus.text = "Ovoz yozilmoqda..."
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            } else {
                stopRecording()
                btnRecord.text = "Ovozli eslatma yozish"
                tvRecordStatus.text = "Ovoz saqlandi!"
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(requireContext(), "Sarlavha va matn bo'sh bo'lmasligi kerak!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val time = sdf.format(Date())

            val note = Note(
                id = 0,
                title = title,
                content = content,
                category = spinnerCategory.selectedItem.toString(),
                priority = 2,
                color = selectedColor,
                audioPath = audioFilePath,
                timestamp = time
            )

            onSave(note)
            dismiss()
        }
    }

    private fun startRecording() {
        audioFilePath = "${requireContext().externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.3gp"
        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFilePath)
            try {
                prepare()
                start()
                isRecording = true
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    private fun stopRecording() {
        mediaRecorder?.apply {
            stop()
            release()
        }
        mediaRecorder = null
        isRecording = false
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaRecorder?.release()
        mediaRecorder = null
    }
}

class MainActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var notesAdapter: NotesAdapter
    private lateinit var rvNotes: RecyclerView
    private lateinit var etSearch: EditText
    private var allNotes = listOf<Note>()
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        rvNotes = findViewById(R.id.rvNotes)
        etSearch = findViewById(R.id.etSearch)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddNote)
        val switchTheme = findViewById<Switch>(R.id.switchTheme)

        switchTheme.isChecked = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        notesAdapter = NotesAdapter(
            onDeleteClick = { id ->
                dbHelper.deleteNote(id)
                loadNotes()
                Toast.makeText(this, "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
            },
            onAudioPlay = { path ->
                playAudio(path)
            }
        )

        rvNotes.layoutManager = LinearLayoutManager(this)
        rvNotes.adapter = notesAdapter

        loadNotes()

        fabAdd.setOnClickListener {
            val bottomSheet = AddNoteBottomSheet { newNote ->
                dbHelper.insertNote(newNote)
                loadNotes()
                Toast.makeText(this, "Eslatma saqlandi!", Toast.LENGTH_SHORT).show()
            }
            bottomSheet.show(supportFragmentManager, bottomSheet.tag)
        }

        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterNotes(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun loadNotes() {
        allNotes = dbHelper.getAllNotes()
        notesAdapter.submitList(allNotes)
    }

    private fun filterNotes(query: String) {
        val filtered = allNotes.filter {
            it.title.contains(query, true) || it.content.contains(query, true) || it.category.contains(query, true)
        }
        notesAdapter.submitList(filtered)
    }

    private fun playAudio(path: String) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
            Toast.makeText(this, "Ovozli eslatma ijro etilmoqda...", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Ovozni ijro etishda xatolik!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}