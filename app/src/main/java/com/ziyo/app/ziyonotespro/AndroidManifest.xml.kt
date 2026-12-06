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


import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer



import android.view.animation.OvershootInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- DATABASE & MODELS ---

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val priority: Int, // 0: Past, 1: O'rta, 2: Yuqori
    val color: String, // Hex color
    val tag: String,
    val date: String,
    val audioPath: String?
)

class NotesDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NOTES = "notes"
        
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_PRIORITY = "priority"
        private const val COLUMN_COLOR = "color"
        private const val COLUMN_TAG = "tag"
        private const val COLUMN_DATE = "date"
        private const val COLUMN_AUDIO = "audio"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NOTES (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_CONTENT TEXT, " +
                "$COLUMN_PRIORITY INTEGER, " +
                "$COLUMN_COLOR TEXT, " +
                "$COLUMN_TAG TEXT, " +
                "$COLUMN_DATE TEXT, " +
                "$COLUMN_AUDIO TEXT)"
        db.execSQL(createTable)
        
        // Boshlang'ich ma'lumotlar (30+ ta element)
        val tags = listOf("#Ish", "#Shaxsiy", "#Oqish", "#Goyalar")
        val colors = listOf("#FFEB3B", "#4CAF50", "#2196F3", "#FF9800", "#E91E63", "#9C27B0")
        for (i in 1..35) {
            val title = "ZiyoNote Professional #$i"
            val content = "Bu avtomatik tarzda yaratilgan mukammal eslatma bo'lib, ZIYO PRIME tomonidan offline SQLite bazasida saqlanadi. Muhim ishlar ro'yxati va g'oyalar."
            val priority = i % 3
            val color = colors[i % colors.size]
            val tag = tags[i % tags.size]
            val date = "2023-10-${String.format("%02d", (i % 28) + 1)}"
            db.execSQL("INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_PRIORITY, $COLUMN_COLOR, $COLUMN_TAG, $COLUMN_DATE, $COLUMN_AUDIO) VALUES ('$title', '$content', $priority, '$color', '$tag', '$date', NULL)")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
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
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COLOR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TAG)),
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

    fun insertNote(note: Note) {
        val db = writableDatabase
        db.execSQL(
            "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_PRIORITY, $COLUMN_COLOR, $COLUMN_TAG, $COLUMN_DATE, $COLUMN_AUDIO) VALUES (?, ?, ?, ?, ?, ?, ?)",
            arrayOf(note.title, note.content, note.priority, note.color, note.tag, note.date, note.audioPath)
        )
        db.close()
    }

    fun updateNote(note: Note) {
        val db = writableDatabase
        db.execSQL(
            "UPDATE $TABLE_NOTES SET $COLUMN_TITLE = ?, $COLUMN_CONTENT = ?, $COLUMN_PRIORITY = ?, $COLUMN_COLOR = ?, $COLUMN_TAG = ?, $COLUMN_AUDIO = ? WHERE $COLUMN_ID = ?",
            arrayOf(note.title, note.content, note.priority, note.color, note.tag, note.audioPath, note.id)
        )
        db.close()
    }

    fun deleteNote(id: Long) {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_NOTES WHERE $COLUMN_ID = ?", arrayOf(id))
        db.close()
    }
}

// --- VIEWMODEL ---

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = NotesDatabaseHelper(application)
    private val _notesLiveData = MutableLiveData<List<Note>>()
    val notesLiveData: LiveData<List<Note>> get() = _notesLiveData

    init {
        loadNotes()
    }

    fun loadNotes() {
        _notesLiveData.value = dbHelper.getAllNotes()
    }

    fun addNote(note: Note) {
        dbHelper.insertNote(note)
        loadNotes()
    }

    fun updateNote(note: Note) {
        dbHelper.updateNote(note)
        loadNotes()
    }

    fun deleteNote(id: Long) {
        dbHelper.deleteNote(id)
        loadNotes()
    }
}

// --- ADAPTER ---

class NotesAdapter(private val onNoteClick: (Note) -> Unit) :
    ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardNote)
        val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val tvContent: TextView = itemView.findViewById(R.id.tvNoteContent)
        val tvTag: TextView = itemView.findViewById(R.id.tvNoteTag)
        val tvDate: TextView = itemView.findViewById(R.id.tvNoteDate)
        val btnPlayAudio: ImageButton = itemView.findViewById(R.id.btnPlayAudio)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.tvTitle.text = note.title
        holder.tvContent.text = note.content
        holder.tvTag.text = note.tag
        holder.tvDate.text = note.date

        try {
            holder.cardView.setCardBackgroundColor(Color.parseColor(note.color))
        } catch (e: Exception) {
            holder.cardView.setCardBackgroundColor(Color.WHITE)
        }

        if (!note.audioPath.isNullOrEmpty()) {
            holder.btnPlayAudio.visibility = View.VISIBLE
            holder.btnPlayAudio.setOnClickListener {
                try {
                    val mediaPlayer = MediaPlayer().apply {
                        setDataSource(note.audioPath)
                        prepare()
                        start()
                    }
                    mediaPlayer.setOnCompletionListener { it.release() }
                } catch (e: Exception) {
                    Toast.makeText(holder.itemView.context, "Ovozni ijro etishda xatolik", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            holder.btnPlayAudio.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onNoteClick(note)
        }

        // Animatsiya
        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).start()
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
}

// --- MAIN ACTIVITY ---

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NotesAdapter
    private var allNotesList: List<Note> = listOf()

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

        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewNotes)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddNote)
        val searchView = findViewById<SearchView>(R.id.searchViewNotes)
        val spinnerFilter = findViewById<Spinner>(R.id.spinnerFilter)
        val btnThemeToggle = findViewById<ImageButton>(R.id.btnThemeToggle)

        adapter = NotesAdapter { note ->
            showNoteBottomSheet(note)
        }
        recyclerView.adapter = adapter

        viewModel.notesLiveData.observe(this) { notes ->
            allNotesList = notes
            adapter.submitList(notes)
        }

        fabAdd.setOnClickListener {
            showNoteBottomSheet(null)
        }

        // Qidiruv
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterNotes(query, spinnerFilter.selectedItem.toString())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterNotes(newText, spinnerFilter.selectedItem.toString())
                return true
            }
        })

        // Filtr Spinner
        ArrayAdapter.createFromResource(
            this,
            R.array.filter_tags_array,
            android.R.layout.simple_spinner_item
        ).also { arrayAdapter ->
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerFilter.adapter = arrayAdapter
        }

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterNotes(searchView.query.toString(), parent?.getItemAtPosition(position).toString())
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Tema o'zgartirish
        btnThemeToggle.setOnClickListener {
            val currentMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            if (currentMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }
    }

    private fun filterNotes(query: String?, tagFilter: String) {
        val filtered = allNotesList.filter { note ->
            val matchesQuery = query.isNullOrEmpty() ||
                    note.title.contains(query, true) ||
                    note.content.contains(query, true)
            val matchesTag = tagFilter == "Barchasi" || note.tag == tagFilter
            matchesQuery && matchesTag
        }
        adapter.submitList(filtered)
    }

    private fun showNoteBottomSheet(existingNote: Note?) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_note, null)
        dialog.setContentView(view)

        val etTitle = view.findViewById<TextInputEditText>(R.id.etSheetTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etSheetContent)
        val spinnerTag = view.findViewById<Spinner>(R.id.spinnerSheetTag)
        val btnSave = view.findViewById<Button>(R.id.btnSheetSave)
        val btnDelete = view.findViewById<Button>(R.id.btnSheetDelete)
        val btnRecordAudio = view.findViewById<ImageButton>(R.id.btnSheetRecordAudio)
        val tvAudioStatus = view.findViewById<TextView>(R.id.tvAudioStatus)

        var selectedColor = "#FFEB3B"
        var audioFilePath: String? = existingNote?.audioPath

        val colors = listOf("#FFEB3B", "#4CAF50", "#2196F3", "#FF9800", "#E91E63")
        val colorLayout = view.findViewById<LinearLayout>(R.id.layoutColorPicker)
        colors.forEach { colorStr ->
            val colorView = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(80, 80).apply { setMargins(8, 0, 8, 0) }
                setBackgroundColor(Color.parseColor(colorStr))
                setOnClickListener { selectedColor = colorStr }
            }
            colorLayout.addView(colorView)
        }

        ArrayAdapter.createFromResource(
            this,
            R.array.filter_tags_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerTag.adapter = adapter
        }

        if (existingNote != null) {
            etTitle.setText(existingNote.title)
            etContent.setText(existingNote.content)
            selectedColor = existingNote.color
            btnDelete.visibility = View.VISIBLE
            if (!existingNote.audioPath.isNullOrEmpty()) {
                tvAudioStatus.text = "Ovozli eslatma mavjud"
            }
        } else {
            btnDelete.visibility = View.GONE
        }

        // Ovoz yozish mexanizmi
        var mediaRecorder: MediaRecorder? = null
        var isRecording = false

        btnRecordAudio.setOnClickListener {
            if (!isRecording) {
                try {
                    val audioDir = externalCacheDir?.absolutePath ?: cacheDir.absolutePath
                    audioFilePath = "$audioDir/audio_${System.currentTimeMillis()}.3gp"
                    mediaRecorder = MediaRecorder().apply {
                        setAudioSource(MediaRecorder.AudioSource.MIC)
                        setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                        setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                        setOutputFile(audioFilePath)
                        prepare()
                        start()
                    }
                    isRecording = true
                    btnRecordAudio.setImageResource(android.R.drawable.ic_media_pause)
                    tvAudioStatus.text = "Yozilmoqda..."
                } catch (e: Exception) {
                    Toast.makeText(this, "Ovoz yozib bo'lmadi", Toast.LENGTH_SHORT).show()
                }
            } else {
                try {
                    mediaRecorder?.stop()
                    mediaRecorder?.release()
                    mediaRecorder = null
                    isRecording = false
                    btnRecordAudio.setImageResource(android.R.drawable.ic_btn_speak_now)
                    tvAudioStatus.text = "Ovoz saqlandi!"
                } catch (e: Exception) {
                    Toast.makeText(this, "Xatolik", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            val tag = spinnerTag.selectedItem.toString()
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            if (title.isEmpty() && content.isEmpty()) {
                Toast.makeText(this, "Iltimos, ma'lumot kiriting", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (existingNote == null) {
                val newNote = Note(0, title, content, 1, selectedColor, tag, date, audioFilePath)
                viewModel.addNote(newNote)
            } else {
                val updatedNote = Note(existingNote.id, title, content, existingNote.priority, selectedColor, tag, date, audioFilePath)
                viewModel.updateNote(updatedNote)
            }
            dialog.dismiss()
        }

        btnDelete.setOnClickListener {
            if (existingNote != null) {
                viewModel.deleteNote(existingNote.id)
                dialog.dismiss()
            }
        }

        dialog.show()
    }
}

// --- XML RESURSLAR (Strings, Layouts) ---
/* 
res/values/strings.xml:
<resources>
    <string name="app_name">ZiyoNotes Pro</string>
    <string-array name="filter_tags_array">
        <item>Barchasi</item>
        <item>#Ish</item>
        <item>#Shaxsiy</item>
        <item>#Oqish</item>
        <item>#Goyalar</item>
    </string-array>
</resources>

res/layout/activity_main.xml:
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout 
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:padding="8dp">

            <SearchView
                android:id="@+id/searchViewNotes"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:queryHint="Eslatmalarni qidirish..." />

            <ImageButton
                android:id="@+id/btnThemeToggle"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:src="@android:drawable/ic_menu_compass" />
        </LinearLayout>

        <Spinner
            android:id="@+id/spinnerFilter"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:padding="8dp" />

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/recyclerViewNotes"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />

    </LinearLayout>

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabAddNote"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="16dp"
        android:src="@android:drawable/ic_input_add" />

</androidx.coordinatorlayout.widget.CoordinatorLayout>

res/layout/item_note.xml:
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView 
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/cardNote"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="8dp"
    app:cardCornerRadius="16dp"
    app:cardElevation="4dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <TextView
            android:id="@+id/tvNoteTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="18sp"
            android:textStyle="bold"
            android:textColor="@android:color/black" />

        <TextView
            android:id="@+id/tvNoteContent"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:textColor="@android:color/darker_gray" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/tvNoteTag"
                android:layout_width="wrap_content"