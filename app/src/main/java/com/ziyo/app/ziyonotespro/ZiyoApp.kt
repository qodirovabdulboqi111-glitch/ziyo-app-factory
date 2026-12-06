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
import android.media.MediaRecorder




import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- DATABASE HELPER (SQLite Offline-First) ---
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NOTES = "notes"
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_CONTENT = "content"
        const val COL_TAG = "tag"
        const val COL_COLOR = "color"
        const val COL_DATE = "date"
        const val COL_AUDIO_PATH = "audio_path"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE $TABLE_NOTES (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT, " +
                "$COL_CONTENT TEXT, " +
                "$COL_TAG TEXT, " +
                "$COL_COLOR INTEGER, " +
                "$COL_DATE TEXT, " +
                "$COL_AUDIO_PATH TEXT)")
        db.execSQL(createTableQuery)
        
        // Dastlabki tayyor 3 ta namuna ma'lumot
        val sample1 = "INSERT INTO $TABLE_NOTES ($COL_TITLE, $COL_CONTENT, $COL_TAG, $COL_COLOR, $COL_DATE, $COL_AUDIO_PATH) VALUES ('ZiyoNotes Pro ga xush kelibsiz!', 'Bu sizning eng mukammal kundalik va eslatmalar ilovangiz. Barcha maʼlumotlar xavfsiz saqlanadi.', 'Muhim', 0xFFFFCDD2.toInt(), '2023-10-25 12:00', '');"
        val sample2 = "INSERT INTO $TABLE_NOTES ($COL_TITLE, $COL_CONTENT, $COL_TAG, $COL_COLOR, $COL_DATE, $COL_AUDIO_PATH) VALUES ('Dasturlash rejalari', 'Kotlin va Jetpack Compose texnologiyalarini chuqur oʻrganish, yangi loyiha boshlash.', 'Ish', 0xFFC8E6C9.toInt(), '2023-10-25 14:30', '');"
        val sample3 = "INSERT INTO $TABLE_NOTES ($COL_TITLE, $COL_CONTENT, $COL_TAG, $COL_COLOR, $COL_DATE, $COL_AUDIO_PATH) VALUES ('Xaridlar roʻyxati', 'Sut, non, mevalar, shokolad va yangi kitob sotib olish.', 'Shaxsiy', 0xFFBBDEFB.toInt(), '2023-10-25 18:00', '');"
        db.execSQL(sample1)
        db.execSQL(sample2)
        db.execSQL(sample3)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun addNote(title: String, content: String, tag: String, color: Int, date: String, audioPath: String): Boolean {
        val db = this.writableDatabase
        val query = "INSERT INTO $TABLE_NOTES ($COL_TITLE, $COL_CONTENT, $COL_TAG, $COL_COLOR, $COL_DATE, $COL_AUDIO_PATH) VALUES (?, ?, ?, ?, ?, ?)"
        val statement = db.compileStatement(query)
        statement.bindString(1, title)
        statement.bindString(2, content)
        statement.bindString(3, tag)
        statement.bindLong(4, color.toLong())
        statement.bindString(5, date)
        statement.bindString(6, audioPath)
        val result = statement.executeInsert()
        return result != -1L
    }

    fun getAllNotes(): List<NoteModel> {
        val list = mutableListOf<NoteModel>()
        val db = this.readableReader
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_NOTES ORDER BY $COL_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val note = NoteModel(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TAG)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_COLOR)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_AUDIO_PATH))
                )
                list.add(note)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    private val readableReader: SQLiteDatabase
        get() = this.readableDatabase

    fun deleteNote(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_NOTES, "$COL_ID = ?", arrayOf(id.toString()))
    }
}

// --- MODEL ---
data class NoteModel(
    val id: Int,
    val title: String,
    val content: String,
    val tag: String,
    val color: Int,
    val date: String,
    val audioPath: String
)

// --- ADAPTER ---
class NotesAdapter(
    private var notesList: List<NoteModel>,
    private val onItemClick: (NoteModel) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: MaterialCardView = itemView.findViewById(R.id.noteCard)
        val titleTV: TextView = itemView.findViewById(R.id.noteTitle)
        val contentTV: TextView = itemView.findViewById(R.id.noteContent)
        val tagTV: TextView = itemView.findViewById(R.id.noteTag)
        val dateTV: TextView = itemView.findViewById(R.id.noteDate)
        val audioIndicator: ImageView = itemView.findViewById(R.id.audioIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notesList[position]
        holder.titleTV.text = note.title
        holder.contentTV.text = note.content
        holder.tagTV.text = note.tag
        holder.dateTV.text = note.date
        holder.card.setCardBackgroundColor(note.color)

        if (note.audioPath.isNotEmpty()) {
            holder.audioIndicator.visibility = View.VISIBLE
        } else {
            holder.audioIndicator.visibility = View.GONE
        }

        // Animatsiya effekti
        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).setInterpolator(DecelerateInterpolator()).start()

        holder.itemView.setOnClickListener { onItemClick(note) }
    }

    override fun getItemCount(): Int = notesList.size

    fun updateList(newList: List<NoteModel>) {
        notesList = newList
        notifyDataSetChanged()
    }
}

// --- ADD/EDIT BOTTOM SHEET DIALOG ---
class AddNoteBottomSheet(private val onNoteAdded: () -> Unit) : BottomSheetDialogFragment() {
    private lateinit var dbHelper: DatabaseHelper
    private var selectedColor: Int = 0xFFFFCDD2.toInt()
    private var mediaRecorder: MediaRecorder? = null
    private var audioFilePath: String = ""
    private var isRecording = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startRecording()
        } else {
            Toast.makeText(requireContext(), "Ovoz yozish uchun ruxsat kerak!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.bottom_sheet_add_note, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        val titleET = view.findViewById<TextInputEditText>(R.id.etTitle)
        val contentET = view.findViewById<TextInputEditText>(R.id.etContent)
        val tagChipGroup = view.findViewById<ChipGroup>(R.id.chipGroupTags)
        val saveBtn = view.findViewById<Button>(R.id.btnSaveNote)
        val recordBtn = view.findViewById<Button>(R.id.btnRecordAudio)

        recordBtn.setOnClickListener {
            if (!isRecording) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    startRecording()
                    recordBtn.text = "⏸ Yozishni to'xtatish"
                    recordBtn.setBackgroundColor(0xFFFF5252.toInt())
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            } else {
                stopRecording()
                recordBtn.text = "🎤 Ovozli eslatma yozish"
                recordBtn.setBackgroundColor(0xFF6200EE.toInt())
                Toast.makeText(requireContext(), "Ovoz saqlandi!", Toast.LENGTH_SHORT).show()
            }
        }

        saveBtn.setOnClickListener {
            val title = titleET.text.toString().trim()
            val content = contentET.text.toString().trim()
            if (title.isEmpty() && content.isEmpty()) {
                Toast.makeText(requireContext(), "Sarlavha yoki matn kiriting!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val checkedChipId = tagChipGroup.checkedChipId
            val tag = if (checkedChipId != View.NO_ID) {
                view.findViewById<Chip>(checkedChipId).text.toString()
            } else {
                "Umumiy"
            }

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val currentDate = dateFormat.format(Date())

            val success = dbHelper.addNote(title, content, tag, selectedColor, currentDate, audioFilePath)
            if (success) {
                Toast.makeText(requireContext(), "Eslatma saqlandi!", Toast.LENGTH_SHORT).show()
                onNoteAdded()
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Xatolik yuz berdi", Toast.LENGTH_SHORT).show()
            }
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
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            isRecording = false
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var notesAdapter: NotesAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchView: androidx.appcompat.widget.SearchView
    private lateinit var tagChipGroup: ChipGroup
    private var allNotesList = listOf<NoteModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        recyclerView = findViewById(R.id.notesRecyclerView)
        searchView = findViewById(R.id.searchView)
        tagChipGroup = findViewById(R.id.mainChipGroup)
        val fab = findViewById<FloatingActionButton>(R.id.fabAdd)
        val themeSwitchBtn = findViewById<ImageButton>(R.id.btnThemeToggle)

        recyclerView.layoutManager = LinearLayoutManager(this)
        loadNotes()

        fab.setOnClickListener {
            val bottomSheet = AddNoteBottomSheet {
                loadNotes()
            }
            bottomSheet.show(supportFragmentManager, "AddNoteBottomSheet")
        }

        themeSwitchBtn.setOnClickListener {
            val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterNotes(query, null)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterNotes(newText, null)
                return true
            }
        })

        tagChipGroup.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            val tag = chip?.text?.toString()
            filterNotes(searchView.query.toString(), tag)
        }
    }

    private fun loadNotes() {
        allNotesList = dbHelper.getAllNotes()
        notesAdapter = NotesAdapter(allNotesList) { note ->
            // O'chirish yoki batafsil ko'rsatish dialogi
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(note.title)
                .setMessage("${note.content}\n\nSana: ${note.date}")
                .setPositiveButton("O'chirish") { _, _ ->
                    dbHelper.deleteNote(note.id)
                    loadNotes()
                    Toast.makeText(this, "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Yopish", null)
                .show()
        }
        recyclerView.adapter = notesAdapter
    }

    private fun filterNotes(query: String?, selectedTag: String?) {
        var filtered = allNotesList

        if (!query.isNullOrEmpty()) {
            filtered = filtered.filter { 
                it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true) 
            }
        }

        if (!selectedTag.isNullOrEmpty() && selectedTag != "Barchasi") {
            filtered = filtered.filter { it.tag.equals(selectedTag, ignoreCase = true) }
        }

        notesAdapter.updateList(filtered)
    }
}

// --- LAYOUTS (XML string sifatida taqdim etiladi) ---
/*
res/layout/activity_main.xml:
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="?attr/colorSurface"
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
            android:contentDescription="Rejimni o'zgartirish"/>
    </LinearLayout>

    <androidx.appcompat.widget.SearchView
        android:id="@+id/searchView"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_search"
        app:iconifiedByDefault="false"
        app:queryHint="Eslatmalarni qidirish..."
        android:layout_marginBottom="12dp"/>

    <HorizontalScrollView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:scrollbars="none"
        android:layout_marginBottom="12dp">

        <com.google.android.material.chip.ChipGroup
            android:id="@+id/mainChipGroup"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            app:singleSelection="true"
            app:selectionRequired="true">

            <com.google.android.material.chip.Chip
                style="@style/Widget.Material3.Chip.Filter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Barchasi"
                android:checked="true"/>

            <com.google.android.material.chip.Chip
                style="@style/Widget.Material3.Chip.Filter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Muhim"/>

            <com.google.android.material.chip.Chip
                style="@style/Widget.Material3.Chip.Filter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Ish"/>

            <com.google.android.material.chip.Chip
                style="@style/Widget.Material3.Chip.Filter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Shaxsiy"/>
        </com.google.android.material.chip.ChipGroup>
    </HorizontalScrollView>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/notesRecyclerView"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"/>

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabAdd"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="end|bottom"
        android:layout_margin="16dp"
        android:src="@android:drawable/ic_input_add"
        app:tint="@android:color/white"/>
</LinearLayout>

res/layout/item_note.xml:
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/noteCard"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    app:cardCornerRadius="16dp"
    app:cardElevation="4dp"
    app:strokeWidth="0dp">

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
                android:id="@+id/noteTitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:textSize="18sp"
                android:textStyle="bold"
                android:textColor="@android:color/black"/>

            <ImageView
                android:id="@+id/audioIndicator"
                android:layout_width="20dp"
                android:layout_height="20dp"
                android:src="@android:drawable/stat_sys_speakerphone"
                android:tint="@android:color/black"
                android:visibility="gone"
                android:layout_marginEnd="8dp"
                android:contentDescription="Ovozli eslatma"/>

            <TextView
                android:id="@+id/noteTag"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_tag"
                android:paddingHorizontal="8dp"
                android:paddingVertical="2dp"
                android:textSize="12sp"
                android:textColor="@android:color/black"/>
        </LinearLayout>

        <TextView
            android:id="@+id/noteContent"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="14sp"
            android:textColor="@android:color/darker_gray"
            android:maxLines="3"
            android:ellipsize="end"
            android:layout_marginBottom="8dp"/>

        <TextView
            android:id="@+id/noteDate"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="10sp"
            android:textColor="@android:color/darker_gray"
            android:gravity="end"/>
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>

res/layout/bottom_sheet_add_note.xml:
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="20dp"
    android:background="?attr/colorSurface">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Yangi eslatma yaratish"
        android:textSize="20sp"
        android:textStyle="bold"
        android:layout_marginBottom="16dp"
        android:textColor="?attr/colorOnSurface"/>

    <com.google.android.material.textfield.TextInputLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginBottom="12dp"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Sarlavha"/>
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginBottom="12dp"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etContent"
            android:layout_width="match_parent"
            android:layout_height="120dp"
            android:gravity="top"
            android:hint="Matnni kiriting..."/>
    </com.google.android.material.textfield.TextInputLayout>

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Kategoriya (Tag):"
        android:textSize="14sp"
        android:layout_marginBottom="6dp"
        android:textColor="?attr/colorOnSurface"/>

    <com.google.android.material.chip.ChipGroup
        android:id="@+id/chipGroupTags"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        app:singleSelection="true"
        app:selectionRequired="true"
        android:layout_marginBottom="16dp">

        <com.google.android.material.chip.Chip
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Muhim"
            android:checked="true"/>

        <com.google.android.material.chip.Chip
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Ish"/>

        <com.google.android.material.chip.Chip
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Shaxsiy"/>
    </com.google.android.material.chip.ChipGroup>

    <Button
        android:id="@+id/btnRecordAudio"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="🎤 Ovozli eslatma yozish"
        android:backgroundTint="#6200EE"
        android:layout_marginBottom="12dp"/>

    <Button
        android:id="@+id/btnSaveNote"
        android:layout_width="match_parent"
        android:layout_height="50dp"
        android:text="Saqlash"
        android:textSize="16sp"/>
</LinearLayout>
*/