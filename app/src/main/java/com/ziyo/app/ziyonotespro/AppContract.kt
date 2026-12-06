package com.ziyoprime.notesapp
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






import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import android.graphics.drawable.GradientDrawable

import android.text.Editable
import android.text.TextWatcher



import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

// --- DATABASE HELPER ---
class NoteDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyoprime_notes.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NAME = "notes"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_CONTENT = "content"
        const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NAME (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_CONTENT TEXT, " +
                "$COLUMN_TIMESTAMP TEXT)"
        db.execSQL(createTable)
        
        // Boshlang'ich ma'lumotlar (Mock data)
        val sampleNotes = listOf(
            Pair("Ziyo Prime bilan salomlashish", "Android SDK 34 va SQLite asosida mukammal ishlaydigan eslatmalar ilovasi."),
            Pair("Bugungi rejalar", "1. Kotlin tilini mukammal o'rganish\n2. SQLite ma'lumotlar bazasini optimizatsiya qilish\n3. Material Design 3 ni joriy etish"),
            Pair("Muhim g'oyalar", "Sun'iy intellekt yordamida avtomatik kod generatsiya qilish tizimini yaratish.")
        )
        
        for (note in sampleNotes) {
            val values = ContentValues().apply {
                put(COLUMN_TITLE, note.first)
                put(COLUMN_CONTENT, note.second)
                put(COLUMN_TIMESTAMP, SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()))
            }
            db.insert(TABLE_NAME, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun getAllNotes(searchQuery: String = ""): List<Note> {
        val noteList = mutableListOf<Note>()
        val db = this.readableDatabase
        val selection = if (searchQuery.isNotEmpty()) "$COLUMN_TITLE LIKE ? OR $COLUMN_CONTENT LIKE ?" else null
        val selectionArgs = if (searchQuery.isNotEmpty()) arrayOf("%$searchQuery%", "%$searchQuery%") else null
        
        val cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, "$COLUMN_ID DESC")
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
                val content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT))
                val timestamp = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                noteList.add(Note(id, title, content, timestamp))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return noteList
    }

    fun addNote(title: String, content: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_TIMESTAMP, SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()))
        }
        val id = db.insert(TABLE_NAME, null, values)
        db.close()
        return id
    }

    fun updateNote(id: Long, title: String, content: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_TIMESTAMP, SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()))
        }
        val rows = db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    fun deleteNote(id: Long): Int {
        val db = this.writableDatabase
        val rows = db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }
}

data class Note(val id: Long, val title: String, val content: String, val timestamp: String)

// --- ADAPTER ---
class NotesAdapter(
    private var notes: List<Note>,
    private val onItemClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(101)
        val contentText: TextView = itemView.findViewById(102)
        val timeText: TextView = itemView.findViewById(103)
        val deleteBtn: ImageView = itemView.findViewById(104)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val context = parent.context
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(24, 12, 24, 12)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(Color.parseColor("#1E1E2C"))
            }
            setPadding(36, 36, 36, 36)
            isClickable = true
            isFocusable = true
        }

        val topLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        val titleTv = TextView(context).apply {
            id = 101
            textSize = 18f
            setTextColor(Color.parseColor("#FFFFFF"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val deleteIv = ImageView(context).apply {
            id = 104
            setImageResource(android.R.drawable.ic_menu_delete)
            setColorFilter(Color.parseColor("#FF5252"))
            layoutParams = LinearLayout.LayoutParams(70, 70)
            setPadding(12, 12, 12, 12)
        }

        topLayout.addView(titleTv)
        topLayout.addView(deleteIv)

        val contentTv = TextView(context).apply {
            id = 102
            textSize = 14f
            setTextColor(Color.parseColor("#B0BEC5"))
            maxLines = 3
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 12
                bottomMargin = 16
            }
        }

        val timeTv = TextView(context).apply {
            id = 103
            textSize = 12f
            setTextColor(Color.parseColor("#78909C"))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        cardView.addView(topLayout)
        cardView.addView(contentTv)
        cardView.addView(timeTv)

        return NoteViewHolder(cardView)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.titleText.text = note.title
        holder.contentText.text = note.content
        holder.timeText.text = note.timestamp

        holder.itemView.setOnClickListener { onItemClick(note) }
        holder.deleteBtn.setOnClickListener { onDeleteClick(note) }
    }

    override fun getItemCount(): Int = notes.size

    fun updateData(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}

// --- ADD / EDIT ACTIVITY ---
class AddEditNoteActivity : AppCompatActivity() {
    private var noteId: Long = -1L
    private lateinit var titleInput: EditText
    private lateinit var contentInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = NoteDbHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121218"))
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        val headerText = TextView(this).apply {
            text = "Eslatma"
            textSize = 22f
            setTextColor(Color.parseColor("#FFFFFF"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 24
            }
        }

        titleInput = EditText(this).apply {
            hint = "Sarlavha..."
            setHintTextColor(Color.parseColor("#78909C"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 18f
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 16f
                setColor(Color.parseColor("#1E1E2C"))
            }
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 20
            }
        }

        contentInput = EditText(this).apply {
            hint = "Eslatma matnini kiriting..."
            setHintTextColor(Color.parseColor("#78909C"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 16f
            gravity = Gravity.TOP
            minHeight = 400
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 16f
                setColor(Color.parseColor("#1E1E2C"))
            }
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f).apply {
                bottomMargin = 24
            }
        }

        val saveButton = Button(this).apply {
            text = "Saqlash"
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 16f
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 16f
                setColor(Color.parseColor("#6200EE"))
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 140)
            setOnClickListener { saveNote() }
        }

        rootLayout.addView(headerText)
        rootLayout.addView(titleInput)
        rootLayout.addView(contentInput)
        rootLayout.addView(saveButton)

        setContentView(rootLayout)

        noteId = intent.getLongExtra("NOTE_ID", -1L)
        if (noteId != -1L) {
            titleInput.setText(intent.getStringExtra("NOTE_TITLE"))
            contentInput.setText(intent.getStringExtra("NOTE_CONTENT"))
        }
    }

    private fun saveNote() {
        val title = titleInput.text.toString().trim()
        val content = contentInput.text.toString().trim()

        if (title.isEmpty() && content.isEmpty()) {
            Toast.makeText(this, "Iltimos, matn kiriting!", Toast.LENGTH_SHORT).show()
            return
        }

        if (noteId == -1L) {
            db.addNote(title.ifEmpty { "Nomsiz eslatma" }, content)
        } else {
            db.updateNote(noteId, title.ifEmpty { "Nomsiz eslatma" }, content)
        }

        finish()
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {
    private lateinit var dbHelper: NoteDbHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotesAdapter
    private lateinit var searchInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = NoteDbHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121218"))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        // App Bar / Header
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 24)
            setBackgroundColor(Color.parseColor("#181824"))
        }

        val appTitle = TextView(this).apply {
            text = "Ziyo Notes 💡"
            textSize = 26f
            setTextColor(Color.parseColor("#FFFFFF"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 16
            }
        }

        searchInput = EditText(this).apply {
            hint = "Eslatmalarni qidirish..."
            setHintTextColor(Color.parseColor("#78909C"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 16f
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 16f
                setColor(Color.parseColor("#262636"))
            }
            setPadding(32, 24, 32, 24)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    filterNotes(s.toString())
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }

        headerLayout.addView(appTitle)
        headerLayout.addView(searchInput)

        // FrameLayout for RecyclerView and FAB
        val bodyLayout = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        }

        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        }

        val fab = Button(this).apply {
            text = "+"
            textSize = 32f
            setTextColor(Color.parseColor("#FFFFFF"))
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#6200EE"))
            }
            layoutParams = FrameLayout.LayoutParams(160, 160).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                setMargins(0, 0, 48, 48)
            }
            setOnClickListener {
                val intent = Intent(this@MainActivity, AddEditNoteActivity::class.java)
                startActivity(intent)
            }
        }

        bodyLayout.addView(recyclerView)
        bodyLayout.addView(fab)

        rootLayout.addView(headerLayout)
        rootLayout.addView(bodyLayout)

        setContentView(rootLayout)

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val notes = dbHelper.getAllNotes()
        adapter = NotesAdapter(
            notes = notes,
            onItemClick = { note ->
                val intent = Intent(this, AddEditNoteActivity::class.java).apply {
                    putExtra("NOTE_ID", note.id)
                    putExtra("NOTE_TITLE", note.title)
                    putExtra("NOTE_CONTENT", note.content)
                }
                startActivity(intent)
            },
            onDeleteClick = { note ->
                AlertDialog.Builder(this)
                    .setTitle("O'chirish")
                    .setMessage("Ushbu eslatmani o'chirmoqchimisiz?")
                    .setPositiveButton("Ha") { _, _ ->
                        dbHelper.deleteNote(note.id)
                        filterNotes(searchInput.text.toString())
                        Toast.makeText(this, "O'chirildi", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Yo'q", null)
                    .show()
            }
        )
        recyclerView.adapter = adapter
    }

    private fun filterNotes(query: String) {
        val notes = dbHelper.getAllNotes(query)
        adapter.updateData(notes)
    }

    override fun onResume() {
        super.onResume()
        filterNotes(searchInput.text.toString())
    }
}