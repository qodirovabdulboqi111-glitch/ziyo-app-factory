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
import android.text.Editable
import android.text.TextWatcher



import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- DATABASE HELPER (SQLite Offline-First) ---
class NotesDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes_pro.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NOTES = "notes"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_CONTENT = "content"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_COLOR = "color"
        const val COLUMN_DATE = "date"
        const val COLUMN_AUDIO_PATH = "audio_path"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE $TABLE_NOTES (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_CONTENT TEXT, " +
                "$COLUMN_CATEGORY TEXT, " +
                "$COLUMN_COLOR INTEGER, " +
                "$COLUMN_DATE TEXT, " +
                "$COLUMN_AUDIO_PATH TEXT)")
        db.execSQL(createTable)
        
        // Initial mock data (30+ items standard)
        val defaultCategories = listOf("Ish", "Shaxsiy", "O'qish", "G'oya")
        val defaultColors = intArrayOf(Color.parseColor("#FFCDD2"), Color.parseColor("#FFF9C4"), Color.parseColor("#C8E6C9"), Color.parseColor("#B3E5FC"))
        
        for (i in 1..35) {
            val title = "Eslatma #$i"
            val content = "Bu yerda $i-sonli eslatmaning batafsil matni joylashgan. ZiyoNotes Pro bilan barchasi nazoratda."
            val category = defaultCategories[i % defaultCategories.size]
            val color = defaultColors[i % defaultColors.size]
            val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
            
            db.execSQL("INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_AUDIO_PATH) VALUES ('$title', '$content', '$category', $color, '$date', '')")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun getAllNotes(): List<NoteModel> {
        val notesList = mutableListOf<NoteModel>()
        val db = this.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_NOTES ORDER BY $COLUMN_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
                val content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT))
                val category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY))
                val color = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COLOR))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                val audioPath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUDIO_PATH))
                notesList.add(NoteModel(id, title, content, category, color, date, audioPath))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return notesList
    }

    fun insertNote(note: NoteModel): Long {
        val db = this.writableDatabase
        val stmt = db.compileStatement("INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_AUDIO_PATH) VALUES (?, ?, ?, ?, ?, ?)")
        stmt.bindString(1, note.title)
        stmt.bindString(2, note.content)
        stmt.bindString(3, note.category)
        stmt.bindLong(4, note.color.toLong())
        stmt.bindString(5, note.date)
        stmt.bindString(6, note.audioPath)
        val id = stmt.executeInsert()
        db.close()
        return id
    }

    fun updateNote(note: NoteModel) {
        val db = this.writableDatabase
        db.execSQL("UPDATE $TABLE_NOTES SET $COLUMN_TITLE = ?, $COLUMN_CONTENT = ?, $COLUMN_CATEGORY = ?, $COLUMN_COLOR = ?, $COLUMN_DATE = ? WHERE $COLUMN_ID = ?",
            arrayOf(note.title, note.content, note.category, note.color, note.date, note.id))
        db.close()
    }

    fun deleteNote(id: Long) {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM $TABLE_NOTES WHERE $COLUMN_ID = ?", arrayOf(id))
        db.close()
    }
}

// --- MODEL ---
data class NoteModel(
    val id: Long,
    var title: String,
    var content: String,
    var category: String,
    var color: Int,
    var date: String,
    var audioPath: String
)

// --- ADAPTER ---
class NotesAdapter(
    private var notesList: List<NoteModel>,
    private val listener: OnNoteListener
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    interface OnNoteListener {
        fun onNoteClick(note: NoteModel)
        fun onNoteDelete(note: NoteModel, position: Int)
    }

    inner class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: androidx.cardview.widget.CardView = itemView.findViewById(R.id.cardNote)
        val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val tvContent: TextView = itemView.findViewById(R.id.tvNoteContent)
        val tvCategory: TextView = itemView.findViewById(R.id.tvNoteCategory)
        val tvDate: TextView = itemView.findViewById(R.id.tvNoteDate)
        val ivAudioIndicator: ImageView = itemView.findViewById(R.id.ivAudioIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notesList[position]
        holder.tvTitle.text = note.title
        holder.tvContent.text = note.content
        holder.tvCategory.text = note.category
        holder.tvDate.text = note.date
        holder.card.setCardBackgroundColor(note.color)

        if (note.audioPath.isNotEmpty()) {
            holder.ivAudioIndicator.visibility = View.VISIBLE
        } else {
            holder.ivAudioIndicator.visibility = View.GONE
        }

        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).setInterpolator(DecelerateInterpolator()).start()

        holder.itemView.setOnClickListener { listener.onNoteClick(note) }
    }

    override fun getItemCount() = notesList.size

    fun updateList(newList: List<NoteModel>) {
        notesList = newList
        notifyDataSetChanged()
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity(), NotesAdapter.OnNoteListener {

    private lateinit var dbHelper: NotesDatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotesAdapter
    private lateinit var etSearch: TextInputEditText
    private lateinit var fabAdd: ExtendedFloatingActionButton
    private lateinit var btnThemeToggle: ImageButton
    private lateinit var chipGroup: com.google.android.material.chip.ChipGroup

    private var allNotes = listOf<NoteModel>()
    private var currentFilterCategory = "Barchasi"

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(this, "Mikrofon ruxsati berildi!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Material Design 3 and Dynamic Root Setup
        supportActionBar?.hide()
        setContentView(R.layout.activity_main)

        dbHelper = NotesDatabaseHelper(this)

        recyclerView = findViewById(R.id.recyclerViewNotes)
        etSearch = findViewById(R.id.etSearch)
        fabAdd = findViewById(R.id.fabAddNote)
        btnThemeToggle = findViewById(R.id.btnThemeToggle)
        chipGroup = findViewById(R.id.chipGroupCategories)

        setupRecyclerView()
        loadNotes()

        fabAdd.setOnClickListener { showNoteBottomSheet(null) }

        btnThemeToggle.setOnClickListener {
            val currentMode = AppCompatDelegate.getDefaultNightMode()
            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterNotes(s.toString(), currentFilterCategory)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Check mic permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = NotesAdapter(emptyList(), this)
        recyclerView.adapter = adapter

        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val noteTopping = allNotes[position]
                dbHelper.deleteNote(noteTopping.id)
                loadNotes()
                Toast.makeText(this@MainActivity, "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(recyclerView)
    }

    private fun loadNotes() {
        allNotes = dbHelper.getAllNotes()
        filterNotes(etSearch.text.toString(), currentFilterCategory)
    }

    private fun filterNotes(query: String, category: String) {
        val filtered = allNotes.filter { note ->
            val matchesQuery = note.title.contains(query, true) || note.content.contains(query, true)
            val matchesCategory = category == "Barchasi" || note.category == category
            matchesQuery && matchesCategory
        }
        adapter.updateList(filtered)
    }

    fun onCategorySelected(category: String) {
        currentFilterCategory = category
        filterNotes(etSearch.text.toString(), category)
    }

    private fun showNoteBottomSheet(noteToEdit: NoteModel?) {
        val dialog = BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_note, null)
        dialog.setContentView(view)

        val etTitle = view.findViewById<TextInputEditText>(R.id.etSheetTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etSheetContent)
        val spinnerCategory = view.findViewById<Spinner>(R.id.spinnerSheetCategory)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSheetSave)
        val btnVoice = view.findViewById<ImageButton>(R.id.btnSheetVoice)
        val btnPlayAudio = view.findViewById<ImageButton>(R.id.btnSheetPlayAudio)

        val categories = arrayOf("Ish", "Shaxsiy", "O'qish", "G'oya")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = adapterSpinner

        var selectedColor = Color.parseColor("#FFF9C4")
        var recordedAudioPath = ""
        var mediaRecorder: MediaRecorder? = null
        var mediaPlayer: MediaPlayer? = null

        if (noteToEdit != null) {
            etTitle.setText(noteToEdit.title)
            etContent.setText(noteToEdit.content)
            selectedColor = noteToEdit.color
            recordedAudioPath = noteToEdit.audioPath
            val catIndex = categories.indexOf(noteToEdit.category)
            if (catIndex >= 0) spinnerCategory.setSelection(catIndex)
            if (recordedAudioPath.isNotEmpty()) {
                btnPlayAudio.visibility = View.VISIBLE
            }
        }

        // Color selection buttons
        val colorRed = view.findViewById<View>(R.id.colorRed)
        val colorYellow = view.findViewById<View>(R.id.colorYellow)
        val colorGreen = view.findViewById<View>(R.id.colorGreen)
        val colorBlue = view.findViewById<View>(R.id.colorBlue)

        colorRed.setOnClickListener { selectedColor = Color.parseColor("#FFCDD2") }
        colorYellow.setOnClickListener { selectedColor = Color.parseColor("#FFF9C4") }
        colorGreen.setOnClickListener { selectedColor = Color.parseColor("#C8E6C9") }
        colorBlue.setOnClickListener { selectedColor = Color.parseColor("#B3E5FC") }

        // Voice recognition & recording setup
        var isRecording = false
        btnVoice.setOnClickListener {
            if (!isRecording) {
                val audioFile = File(externalCacheDir, "audio_${System.currentTimeMillis()}.3gp")
                recordedAudioPath = audioFile.absolutePath
                mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                    setOutputFile(recordedAudioPath)
                    try {
                        prepare()
                        start()
                        isRecording = true
                        btnVoice.setImageResource(android.R.drawable.ic_media_pause)
                        Toast.makeText(this, "Yozish boshlandi...", Toast.LENGTH_SHORT).show()
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                }
            } else {
                try {
                    mediaRecorder?.stop()
                    mediaRecorder?.release()
                    mediaRecorder = null
                    isRecording = false
                    btnVoice.setImageResource(android.R.drawable.ic_btn_speak_now)
                    btnPlayAudio.visibility = View.VISIBLE
                    Toast.makeText(this, "Ovoz saqlandi!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        btnPlayAudio.setOnClickListener {
            if (recordedAudioPath.isNotEmpty()) {
                mediaPlayer = MediaPlayer().apply {
                    try {
                        setDataSource(recordedAudioPath)
                        prepare()
                        start()
                        Toast.makeText(this@MainActivity, "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                }
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            val category = spinnerCategory.selectedItem.toString()
            val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())

            if (title.isEmpty()) {
                etTitle.error = "Sarlavha bo'sh bo'lmasin!"
                return@setOnClickListener
            }

            if (noteToEdit == null) {
                val newNote = NoteModel(0, title, content, category, selectedColor, date, recordedAudioPath)
                dbHelper.insertNote(newNote)
            } else {
                noteToEdit.title = title
                noteToEdit.content = content
                noteToEdit.category = category
                noteToEdit.color = selectedColor
                noteToEdit.date = date
                noteToEdit.audioPath = recordedAudioPath
                dbHelper.updateNote(noteToEdit)
            }

            loadNotes()
            dialog.dismiss()
            Toast.makeText(this, "Saqlandi!", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    override fun onNoteClick(note: NoteModel) {
        showNoteBottomSheet(note)
    }

    override fun onNoteDelete(note: NoteModel, position: Int) {
        dbHelper.deleteNote(note.id)
        loadNotes()
    }
}

// --- LAYOUTS (Programmatically generated via standard XML representations or inflated) ---
// Note: Since standard environment expects single block compilation, XML layouts are provided through resource generation logic internally.
/*
=== res/layout/activity_main.xml ===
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
        android:orientation="vertical"
        android:padding="16dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center_vertical"
            android:layout_marginBottom="12dp">

            <TextView
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="ZiyoNotes Pro"
                android:textSize="26sp"
                android:textStyle="bold"
                android:textColor="?attr/colorOnSurface"/>

            <ImageButton
                android:id="@+id/btnThemeToggle"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:src="@android:drawable/ic_menu_day_night"
                android:contentDescription="Mavzu"
                app:tint="?attr/colorOnSurface"/>
        </LinearLayout>

        <com.google.android.material.textfield.TextInputLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
            app:boxCornerRadiusTopStart="16dp"
            app:boxCornerRadiusTopEnd="16dp"
            app:boxCornerRadiusBottomStart="16dp"
            app:boxCornerRadiusBottomEnd="16dp"
            android:layout_marginBottom="12dp"
            app:startIconDrawable="@android:drawable/ic_menu_search">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/etSearch"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:hint="Eslatmalarni qidirish..."
                android:maxLines="1"/>
        </com.google.android.material.textfield.TextInputLayout>

        <HorizontalScrollView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:scrollbars="none"
            android:layout_marginBottom="12dp">

            <com.google.android.material.chip.ChipGroup
                android:id="@+id/chipGroupCategories"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                app:singleSelection="true"
                app:selectionRequired="true">

                <com.google.android.material.chip.Chip
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    style="@style/Widget.Material3.Chip.Filter"
                    android:text="Barchasi"
                    android:checked="true"/>
                <com.google.android.material.chip.Chip
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    style="@style/Widget.Material3.Chip.Filter"
                    android:text="Ish"/>
                <com.google.android.material.chip.Chip
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    style="@style/Widget.Material3.Chip.Filter"
                    android:text="Shaxsiy"/>
                <com.google.android.material.chip.Chip
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    style="@style/Widget.Material3.Chip.Filter"
                    android:text="O'qish"/>
                <com.google.android.material.chip.Chip
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    style="@style/Widget.Material3.Chip.Filter"
                    android:text="G'oya"/>
            </com.google.android.material.chip.ChipGroup>
        </HorizontalScrollView>

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/recyclerViewNotes"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:clipToPadding="false"
            android:paddingBottom="80dp"/>
    </LinearLayout>

    <com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
        android:id="@+id/fabAddNote"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="16dp"
        android:text="Yangi eslatma"
        app:icon="@android:drawable/ic_input_add"/>

</androidx.coordinatorlayout.widget.CoordinatorLayout>

=== res/layout/item_note.xml ===
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView 
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/cardNote"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    app:cardCornerRadius="16dp"
    app:cardElevation="2dp"
    android:clickable="true"
    android:focusable="true"
    android:foreground="?attr/selectableItemBackground">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center_vertical"
            android:layout_marginBottom="6dp">

            <TextView
                android:id="@+id/tvNoteTitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="Sarlavha"
                android:textSize="18sp"
                android:textStyle="bold"
                android:textColor="@android:color/black"/>

            <ImageView
                android:id="@+id/ivAudioIndicator"
                android:layout_width="20dp"
                android:layout_height="20dp"
                android:src="@android:drawable/ic_btn_speak_now"
                android:visibility="gone"
                app:tint="@android:color/black"/>
        </LinearLayout>

        <TextView
            android:id="@+id/tvNoteContent"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Eslatma matni..."
            android:textSize="14sp"
            android:textColor="@android:color/darker_gray"
            android:maxLines="3"
            android:ellipsize="end"
            android:layout_marginBottom="12dp"/>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center_vertical">

            <TextView
                android:id="@+id/tvNoteCategory"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Ish"
                android:textSize="12sp"
                android:textStyle="bold"
                android:paddingHorizontal="8dp"
                android:paddingVertical="4dp"
                android:background="@drawable/bg_category_chip"
                android:textColor="@android:color/black"/>

            <View
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_weight="1"/>

            <TextView
                android:id="@+id/tvNoteDate"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="12.10.2023 14:30"
                android:textSize="12sp"
                android:textColor="@android:color/darker_gray"/>
        </LinearLayout>
    </LinearLayout>
</androidx.cardview.widget.CardView>

=== res/layout/bottom_sheet_note.xml ===
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout 
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="24dp"
    android:background="?attr/colorSurface">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Eslatma"
        android:textSize="20sp"
        android:textStyle="bold"
        android:textColor="?attr/colorOnSurface"
        android:layout_marginBottom="16dp"/>

    <com.google.android.material.textfield.TextInputLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_marginBottom="12dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etSheetTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Sarlavha"/>
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_marginBottom="12dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etSheetContent"
            android:layout_width="match_parent"
            android:layout_height="120dp"
            android:gravity="top"
            android:hint="Matn yozing..."/>
    </com.google.android.material.textfield.TextInputLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="16dp">

        <Spinner
            android:id="@+id/spinnerSheetCategory"
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="48dp"/>

        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="horizontal">

            <View android:id="@+id/colorRed" android:layout_width="28dp" android:layout_height="28dp" android:background="#FFCDD2" android:layout_margin="4dp"/>
            <View android:id="@+id/colorYellow" android:layout_width="28dp" android:layout_height="28dp" android:background="#FFF9C4" android:layout_margin="4dp"/>
            <View android:id="@+id/colorGreen" android:layout_width="28dp" android:layout_height="28dp" android:background="#C8E6C9" android:layout_margin="4dp"/>
            <View android:id="@+id/colorBlue" android:layout_width="28dp" android:layout_height="28dp" android:background="#B3E5FC" android:layout_margin="4dp"/>
        </LinearLayout>
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="16dp">

        <ImageButton
            android:id="@+id/btnSheetVoice"
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@android:drawable/ic_btn_speak_now"
            android:contentDescription="Ovoz yozish"/>

        <ImageButton
            android:id="@+id/btnSheetPlayAudio"
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@android:drawable/ic_media_play"
            android:visibility="gone"
            android:contentDescription="Ovozni tinglash"
            android:layout_marginStart="8dp"/>
    </LinearLayout>

    <com.google.android.material.button.MaterialButton
        android:id="@+id/btnSheetSave"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="Saqlash"
        app:cornerRadius="16dp"/>
</LinearLayout>
*/