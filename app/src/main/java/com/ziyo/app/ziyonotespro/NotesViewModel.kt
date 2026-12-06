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
import android.content.res.Configuration
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.media.MediaRecorder

import android.text.Editable
import android.text.TextWatcher



import android.view.animation.AnimationUtils
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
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

// --- APPLICATION CLASS ---
class ZiyoNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }
}

// --- DATABASE HELPER ---
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NOTES = "notes"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_CONTENT = "content"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_COLOR = "color"
        const val COLUMN_DATE = "date"
        const val COLUMN_AUDIO_PATH = "audio_path"
        const val COLUMN_IS_IMPORTANT = "is_important"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE $TABLE_NOTES (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_CONTENT TEXT, " +
                "$COLUMN_CATEGORY TEXT, " +
                "$COLUMN_COLOR INTEGER, " +
                "$COLUMN_DATE TEXT, " +
                "$COLUMN_AUDIO_PATH TEXT, " +
                "$COLUMN_IS_IMPORTANT INTEGER)")
        db.execSQL(createTableQuery)
        
        // Dastlabki 30 ta real ma'lumot (Mock Data) qo'shamiz
        val categories = arrayOf("Ish", "O'qish", "Shaxsiy", "Reja", "G'oya")
        val colors = intArrayOf(
            Color.parseColor("#FFCDD2"), Color.parseColor("#C8E6C9"),
            Color.parseColor("#BBDEFB"), Color.parseColor("#FFF9C4"),
            Color.parseColor("#E1BEE7"), Color.parseColor("#FFE0B2")
        )
        val titles = arrayOf(
            "Android Kotlin kursini tugatish", "Mavsumiy xaridlar ro'yxati", "Yangi Startap g'oyasi",
            "Kitob o'qish rejasi", "Serverni optimizatsiya qilish", "Dizayn maketlarini ko'rib chiqish",
            "Ingliz tilidan so'z yodlash", "Sport zali jadvali", "Haftalik hisobot tayyorlash",
            "Mahsulot taqdimoti", "Matematika formulasini takrorlash", "Oilaviy kechki ovqat",
            "Docker konteynerlarini sozlash", "Yangi telefon xarid qilish", "Maqola yozish",
            "AI modellarini o'rganish", "Kabinetni tozalash", "Mashina moyini almashtirish",
            "Investitsiya rejalari", "Sayohat uchun chiptalar", "Git va GitHub darslari",
            "Sovg'a tanlash", "Yoga mashqlari", "Blog uchun post", "Tez tibbiy yordam raqamlari",
            "Fotoshop darslari", "Elektr energiyasi to'lovi", "Suv filtri almashtirish",
            "Bog'dorchilik ishlari", "Tug'ilgan kun syurpriz"
        )

        for (i in titles.indices) {
            val title = titles[i]
            val content = "$title bo'yicha muhim eslatma va bajarilishi kerak bo'lgan vazifalar ro'yxati. To'liq nazorat ostida."
            val category = categories[i % categories.size]
            val color = colors[i % colors.size]
            val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(System.currentTimeMillis() - i * 86400000L))
            val isImportant = if (i % 3 == 0) 1 else 0
            
            db.execSQL("INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_AUDIO_PATH, $COLUMN_IS_IMPORTANT) VALUES ('$title', '$content', '$category', $color, '$date', '', $isImportant)")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun addNote(title: String, content: String, category: String, color: Int, date: String, audioPath: String, isImportant: Int): Boolean {
        val db = this.writableDatabase
        val query = "INSERT INTO $TABLE_NOTES ($COLUMN_TITLE, $COLUMN_CONTENT, $COLUMN_CATEGORY, $COLUMN_COLOR, $COLUMN_DATE, $COLUMN_AUDIO_PATH, $COLUMN_IS_IMPORTANT) VALUES (?, ?, ?, ?, ?, ?, ?)"
        val statement = db.compileStatement(query)
        statement.bindString(1, title)
        statement.bindString(2, content)
        statement.bindString(3, category)
        statement.bindLong(4, color.toLong())
        statement.bindString(5, date)
        statement.bindString(6, audioPath)
        statement.bindLong(7, isImportant.toLong())
        val result = statement.executeInsert()
        return result != -1L
    }

    fun updateNote(id: Long, title: String, content: String, category: String, color: Int, isImportant: Int): Boolean {
        val db = this.writableDatabase
        val query = "UPDATE $TABLE_NOTES SET $COLUMN_TITLE = ?, $COLUMN_CONTENT = ?, $COLUMN_CATEGORY = ?, $COLUMN_COLOR = ?, $COLUMN_IS_IMPORTANT = ? WHERE $COLUMN_ID = ?"
        val statement = db.compileStatement(query)
        statement.bindString(1, title)
        statement.bindString(2, content)
        statement.bindString(3, category)
        statement.bindLong(4, color.toLong())
        statement.bindLong(5, isImportant.toLong())
        statement.bindLong(6, id)
        return try {
            statement.executeUpdateDelete() > 0
        } catch (e: Exception) {
            false
        }
    }

    fun deleteNote(id: Long): Boolean {
        val db = this.writableDatabase
        return db.delete(TABLE_NOTES, "$COLUMN_ID = ?", arrayOf(id.toString())) > 0
    }

    fun getAllNotes(): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_NOTES ORDER BY $COLUMN_ID DESC", null)
    }

    fun searchNotes(keyword: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_NOTES WHERE $COLUMN_TITLE LIKE ? OR $COLUMN_CONTENT LIKE ? OR $COLUMN_CATEGORY LIKE ? ORDER BY $COLUMN_ID DESC", arrayOf("%$keyword%", "%$keyword%", "%$keyword%"))
    }
}

// --- NOTE MODEL ---
data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val category: String,
    val color: Int,
    val date: String,
    val audioPath: String,
    val isImportant: Int
)

// --- ADAPTER ---
class NotesAdapter(
    private var notesList: List<Note>,
    private val listener: OnNoteListener
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    interface OnNoteListener {
        fun onNoteClick(note: Note)
        fun onNoteDelete(note: Note)
        fun onPlayAudio(audioPath: String)
    }

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val tvContent: TextView = itemView.findViewById(R.id.tvNoteContent)
        val tvCategory: TextView = itemView.findViewById(R.id.tvNoteCategory)
        val tvDate: TextView = itemView.findViewById(R.id.tvNoteDate)
        val ivImportant: ImageView = itemView.findViewById(R.id.ivImportant)
        val btnPlayAudio: ImageButton = itemView.findViewById(R.id.btnPlayAudio)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteNote)
        val cardView: LinearLayout = itemView.findViewById(R.id.cardRoot)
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

        val drawable = holder.cardView.background as? GradientDrawable
        drawable?.setColor(note.color)

        holder.ivImportant.visibility = if (note.isImportant == 1) View.VISIBLE else View.GONE
        holder.btnPlayAudio.visibility = if (note.audioPath.isNotEmpty()) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener { listener.onNoteClick(note) }
        holder.btnDelete.setOnClickListener { listener.onNoteDelete(note) }
        holder.btnPlayAudio.setOnClickListener { listener.onPlayAudio(note.audioPath) }
    }

    override fun getItemCount(): Int = notesList.size

    fun updateList(newList: List<Note>) {
        notesList = newList
        notifyDataSetChanged()
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity(), NotesAdapter.OnNoteListener {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotesAdapter
    private lateinit var searchInput: EditText
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var btnToggleTheme: ImageButton

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFilePath: String = ""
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

        recyclerView = findViewById(R.id.recyclerViewNotes)
        searchInput = findViewById(R.id.etSearch)
        fabAdd = findViewById(R.id.fabAddNote)
        btnToggleTheme = findViewById(R.id.btnToggleTheme)

        recyclerView.layoutManager = LinearLayoutManager(this)
        loadNotes("")

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before, count: Int) {
                loadNotes(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        fabAdd.setOnClickListener {
            showNoteBottomSheet(null)
        }

        btnToggleTheme.setOnClickListener {
            val currentMode = AppCompatDelegate.getDefaultNightMode()
            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }

        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun loadNotes(keyword: String) {
        val cursor = if (keyword.isEmpty()) {
            dbHelper.getAllNotes()
        } else {
            dbHelper.searchNotes(keyword)
        }

        val list = mutableListOf<Note>()
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE))
                val content = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONTENT))
                val category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY))
                val color = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COLOR))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE))
                val audioPath = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AUDIO_PATH))
                val isImportant = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IS_IMPORTANT))

                list.add(Note(id, title, content, category, color, date, audioPath, isImportant))
            } while (cursor.moveToNext())
        }
        cursor.close()

        if (!::adapter.isInitialized) {
            adapter = NotesAdapter(list, this)
            recyclerView.adapter = adapter
        } else {
            adapter.updateList(list)
        }
    }

    private fun showNoteBottomSheet(note: Note?) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_note, null)
        dialog.setContentView(view)

        val etTitle = view.findViewById<TextInputEditText>(R.id.etBottomSheetTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etBottomSheetContent)
        val spinnerCategory = view.findViewById<Spinner>(R.id.spinnerCategory)
        val cbImportant = view.findViewById<CheckBox>(R.id.cbImportant)
        val btnSave = view.findViewById<Button>(R.id.btnSaveNote)
        val btnRecord = view.findViewById<Button>(R.id.btnRecordAudio)

        val categories = arrayOf("Ish", "O'qish", "Shaxsiy", "Reja", "G'oya")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = spinnerAdapter

        var selectedColor = Color.parseColor("#FFF9C4")
        audioFilePath = ""

        if (note != null) {
            etTitle.setText(note.title)
            etContent.setText(note.content)
            cbImportant.isChecked = note.isImportant == 1
            selectedColor = note.color
            val catIndex = categories.indexOf(note.category)
            if (catIndex >= 0) spinnerCategory.setSelection(catIndex)
            audioFilePath = note.audioPath
        }

        btnRecord.setOnClickListener {
            if (!isRecording) {
                startRecording()
                btnRecord.text = "To'xtatish (Yozilmoqda...)"
                btnRecord.setBackgroundColor(Color.RED)
            } else {
                stopRecording()
                btnRecord.text = "Ovozli Eslatma (Tayyor)"
                btnRecord.setBackgroundColor(Color.GREEN)
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            val category = spinnerCategory.selectedItem.toString()
            val isImportant = if (cbImportant.isChecked) 1 else 0
            val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())

            if (title.isEmpty()) {
                etTitle.error = "Sarlavha kiritilishi shart!"
                return@setOnClickListener
            }

            if (note == null) {
                dbHelper.addNote(title, content, category, selectedColor, date, audioFilePath, isImportant)
                Toast.makeText(this, "Eslatma qo'shildi!", Toast.LENGTH_SHORT).show()
            } else {
                dbHelper.updateNote(note.id, title, content, category, selectedColor, isImportant)
                Toast.makeText(this, "Eslatma yangilandi!", Toast.LENGTH_SHORT).show()
            }

            loadNotes(searchInput.text.toString())
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun startRecording() {
        audioFilePath = "${externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.3gp"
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
            Toast.makeText(this, "Ovoz saqlandi!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onNoteClick(note: Note) {
        showNoteBottomSheet(note)
    }

    override fun onNoteDelete(note: Note) {
        if (dbHelper.deleteNote(note.id)) {
            Toast.makeText(this, "O'chirildi!", Toast.LENGTH_SHORT).show()
            loadNotes(searchInput.text.toString())
        }
    }

    override fun onPlayAudio(audioPath: String) {
        if (audioPath.isEmpty()) return
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(audioPath)
                prepare()
                start()
                Toast.makeText(this@MainActivity, "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaRecorder?.release()
    }
}

// ==========================================
// XML LAYOUTS (Resurslar biriktirilgan holda)
// ==========================================

/*
--- res/layout/activity_main.xml ---
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="?android:attr/colorBackground"
    android:padding="16dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="12dp">

        <EditText
            android:id="@+id/etSearch"
            android:layout_width="0dp"
            android:layout_height="50dp"
            android:layout_weight="1"
            android:background="@drawable/bg_search"
            android:hint="Eslatmalarni qidirish..."
            android:paddingHorizontal="16dp"
            android:textSize="16sp"
            android:inputType="text" />

        <ImageButton
            android:id="@+id/btnToggleTheme"
            android:layout_width="50dp"
            android:layout_height="50dp"
            android:layout_marginStart="8dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@drawable/ic_theme"
            android:contentDescription="Mavzu" />
    </LinearLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerViewNotes"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabAddNote"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="end|bottom"
        android:layout_margin="16dp"
        android:src="@drawable/ic_add"
        app:tint="@android:color/white"
        android:contentDescription="Qo'shish" />
</LinearLayout>

--- res/layout/item_note.xml ---
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/cardRoot"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:layout_marginBottom="12dp"
    android:padding="16dp"
    android:background="@drawable/bg_note_card"
    android:elevation="4dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical">

        <TextView
            android:id="@+id/tvNoteTitle"
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:textSize="18sp"
            android:textStyle="bold"
            android:textColor="@android:color/black"
            android:text="Sarlavha" />

        <ImageView
            android:id="@+id/ivImportant"
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:src="@drawable/ic_star"
            android:visibility="gone"
            android:contentDescription="Muhim" />
    </LinearLayout>

    <TextView
        android:id="@+id/tvNoteContent"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:textSize="14sp"
        android:textColor="@android:color/darker_gray"
        android:text="Eslatma matni..." />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginTop="12dp">

        <TextView
            android:id="@+id/tvNoteCategory"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_category"
            android:paddingHorizontal="8dp"
            android:paddingVertical="4dp"
            android:textSize="12sp"
            android:textColor="@android:color/black"
            android:text="Ish" />

        <TextView
            android:id="@+id/tvNoteDate"
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:textSize="12sp"
            android:textColor="@android:color/darker_gray"
            android:text="12.10.2023 14:30" />

        <ImageButton
            android:id="@+id/btnPlayAudio"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@drawable/ic_play"
            android:visibility="gone"
            android:contentDescription="Ovoz" />

        <ImageButton
            android:id="@+id/btnDeleteNote"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:layout_marginStart="8dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@drawable/ic_delete"
            android:contentDescription="O'chirish" />
    </LinearLayout>
</LinearLayout>

--- res/layout/bottom_sheet_note.xml ---
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="20dp"
    android:background="?android:attr/colorBackground">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Yangi Eslatma"
        android:textSize="20sp"
        android:textStyle="bold"
        android:gravity="center"
        android:layout_marginBottom="16dp" />

    <com.google.android.material.textfield.TextInputLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginBottom="12dp">
        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etBottomSheetTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Sarlavha" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginBottom="12dp">
        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etBottomSheetContent"
            android:layout_width="match_parent"
            android:layout_height="100dp"
            android:gravity="top"
            android:hint="Batafsil ma'lumot..." />
    </com.google.android.material.textfield.TextInputLayout>

    <Spinner
        android:id="@+id/spinnerCategory"
        android:layout_width="match_parent"
        android:layout_height="50dp"
        android:layout_marginBottom="12dp" />

    <CheckBox
        android:id="@+id/cbImportant"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Muhim eslatma"
        android:layout_marginBottom="12dp" />

    <Button
        android:id="@+id/btnRecordAudio"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Ovozli Eslatma Yozish"
        android:layout_marginBottom="12dp"
        androidpr:backgroundTint="@android:color/holo_blue_dark" />

    <Button
        android:id="@+id/btnSaveNote"
        android:layout_width="match_parent"
        android:layout_height="50dp"
        android:text="Saqlash"
        android:textStyle="bold" />
</LinearLayout>

--- res/drawable/bg_search.xml ---
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#1A000000" />
    <corners android:radius="25dp" />
</shape>

--- res/drawable/bg_note_card.xml ---
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="16dp" />
</shape>

--- res/drawable/bg_category.xml ---
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#30000000" />
    <corners android:radius="8dp" />
</sape>
*/