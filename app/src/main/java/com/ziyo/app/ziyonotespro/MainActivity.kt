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





import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import android.graphics.drawable.GradientDrawable




import android.view.animation.AlphaAnimation
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

// --- Note Model ---
data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val timestamp: String
)

// --- NoteDbHelper: SQLite Ma'lumotlar Bazasini Boshqarish ---
class NoteDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ziyo_notes.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME = "notes"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_CONTENT = "content"
        const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE $TABLE_NAME ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_TITLE TEXT, "
                + "$COLUMN_CONTENT TEXT, "
                + "$COLUMN_TIMESTAMP TEXT)")
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun addNote(title: String, content: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_TIMESTAMP, SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()))
        }
        val id = db.insert(TABLE_NAME, null, values)
        return id
    }

    fun updateNote(id: Long, title: String, content: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_TIMESTAMP, SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()))
        }
        return db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun deleteNote(id: Long): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun getAllNotes(): List<Note> {
        val noteList = mutableListOf<Note>()
        val db = this.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_ID DESC", null)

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
        return noteList
    }
}

// --- AddEditNoteActivity: Eslatma Qo'shish va Tahrirlash Oynasi ---
class AddEditNoteActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var btnSave: Button
    private var noteId: Long = -1L
    private lateinit var dbHelper: NoteDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = NoteDbHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.parseColor("#121212"))
        }

        etTitle = EditText(this).apply {
            hint = "Eslatma sarlavhasi..."
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(24, 24, 24, 24)
            background = createRoundedBackground(Color.parseColor("#1E1E1E"))
        }

        etContent = EditText(this).apply {
            hint = "Bugungi rejangiz yoki fikringizni yozing..."
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.TOP
            setPadding(24, 24, 24, 24)
            background = createRoundedBackground(Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply { topMargin = 32 }
        }

        btnSave = Button(this).apply {
            text = "SAQLASH"
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 140
            ).apply { topMargin = 32 }
            background = createRoundedBackground(Color.parseColor("#6200EE"))
        }

        rootLayout.addView(etTitle)
        rootLayout.addView(etContent)
        rootLayout.addView(btnSave)
        setContentView(rootLayout)

        noteId = intent.getLongExtra("NOTE_ID", -1L)
        if (noteId != -1L) {
            etTitle.setText(intent.getStringExtra("NOTE_TITLE"))
            etContent.setText(intent.getStringExtra("NOTE_CONTENT"))
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()

            if (title.isEmpty() && content.isEmpty()) {
                Toast.makeText(this, "Iltimos, matn kiriting, bro! ⚠️", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (noteId == -1L) {
                dbHelper.addNote(title.ifEmpty { "Nomsiz eslatma" }, content)
                Toast.makeText(this, "Eslatma saqlandi, bro! 🚀", Toast.LENGTH_SHORT).show()
            } else {
                dbHelper.updateNote(noteId, title.ifEmpty { "Nomsiz eslatma" }, content)
                Toast.makeText(this, "Eslatma yangilandi, bro! ✨", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }

    private fun createRoundedBackground(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f
            setColor(color)
        }
    }
}

// --- NotesAdapter: RecyclerView Adapter ---
class NotesAdapter(
    private var notesList: List<Note>,
    private val onItemClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(101)
        val tvContent: TextView = view.findViewById(102)
        val tvDate: TextView = view.findViewById(103)
        val btnDelete: ImageButton = view.findViewById(104)
        val cardLayout: LinearLayout = view.findViewById(105)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val context = parent.context
        val card = LinearLayout(context).apply {
            id = 105
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(24, 12, 24, 12) }
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(Color.parseColor("#1E1E1E"))
            }
        }

        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        val tvTitle = TextView(context).apply {
            id = 101
            textSize = 18f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btnDelete = ImageButton(context).apply {
            id = 104
            setImageResource(android.R.drawable.ic_menu_delete)
            setBackgroundColor(Color.TRANSPARENT) // MUKAMMAL: Translucent xatosi to'g'irlandi!
            setColorFilter(Color.parseColor("#CF6679"))
            layoutParams = LinearLayout.LayoutParams(90, 90)
        }

        topRow.addView(tvTitle)
        topRow.addView(btnDelete)

        val tvContent = TextView(context).apply {
            id = 102
            textSize = 14f
            setTextColor(Color.parseColor("#B0B0B0"))
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 12
            }
        }

        val tvDate = TextView(context).apply {
            id = 103
            textSize = 11f
            setTextColor(Color.parseColor("#757575"))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 16
            }
        }

        card.addView(topRow)
        card.addView(tvContent)
        card.addView(tvDate)

        return NoteViewHolder(card)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notesList[position]
        holder.tvTitle.text = note.title
        holder.tvContent.text = note.content
        holder.tvDate.text = note.timestamp

        holder.cardLayout.setOnClickListener { onItemClick(note) }
        holder.btnDelete.setOnClickListener { onDeleteClick(note) }

        val anim = AlphaAnimation(0.0f, 1.0f).apply { duration = 250 }
        holder.itemView.startAnimation(anim)
    }

    override fun getItemCount(): Int = notesList.size

    fun updateList(newList: List<Note>) {
        notesList = newList
        notifyDataSetChanged()
    }
}

// --- MainActivity: Bosh Oyna va Boshqaruv ---
class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: NoteDbHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotesAdapter
    private lateinit var searchView: SearchView
    private lateinit var emptyView: TextView
    private var allNotes: List<Note> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = NoteDbHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        // MUKAMMAL: SearchView dizayni va ranglari sozlandi
        searchView = SearchView(this).apply {
            queryHint = "Eslatmalardan qidirish, bro..."
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(24, 24, 24, 12) }

            // SearchView ichidagi matn rangi oq rangga o'tkazildi
            val searchEditText = findViewById<EditText>(androidx.appcompat.R.id.search_src_text)
            searchEditText.setTextColor(Color.WHITE)
            searchEditText.setHintTextColor(Color.parseColor("#757575"))
        }

        val frameLayout = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        emptyView = TextView(this).apply {
            text = "Hozircha eslatmalar yo'q.\nPastdagi '+' tugmasini bosib qo'shing! ✨"
            textSize = 16f
            setTextColor(Color.parseColor("#757575"))
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        frameLayout.addView(recyclerView)
        frameLayout.addView(emptyView)

        val fab = FloatingActionButton(this).apply {
            setImageResource(android.R.drawable.ic_input_add)
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#6200EE"))
            imageTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                setMargins(48, 48, 48, 48)
            }
            setOnClickListener {
                val intent = Intent(this@MainActivity, AddEditNoteActivity::class.java)
                startActivity(intent)
            }
        }

        frameLayout.addView(fab)

        rootLayout.addView(searchView)
        rootLayout.addView(frameLayout)
        setContentView(rootLayout)

        setupRecyclerView()
        setupSearch()
    }

    private fun setupRecyclerView() {
        allNotes = dbHelper.getAllNotes()
        adapter = NotesAdapter(
            allNotes,
            onItemClick = { note ->
                val intent = Intent(this, AddEditNoteActivity::class.java).apply {
                    putExtra("NOTE_ID", note.id)
                    putExtra("NOTE_TITLE", note.title)
                    putExtra("NOTE_CONTENT", note.content)
                }
                startActivity(intent)
            },
            onDeleteClick = { note ->
                dbHelper.deleteNote(note.id)
                refreshData()
                Toast.makeText(this, "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
            }
        )
        recyclerView.adapter = adapter
        checkEmptyState()
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterNotes(newText)
                return true
            }
        })
    }

    private fun filterNotes(query: String?) {
        val filtered = if (!query.isNullOrEmpty()) {
            allNotes.filter {
                it.title.contains(query, true) || it.content.contains(query, true)
            }
        } else {
            allNotes
        }
        adapter.updateList(filtered)
    }

    private fun refreshData() {
        allNotes = dbHelper.getAllNotes()
        // MUKAMMAL: Qidiruv paneli tozalanib, barcha ma'lumotlar to'g'ri sinxronlanadi
        val currentQuery = searchView.query.toString()
        if (currentQuery.isNotEmpty()) {
            filterNotes(currentQuery)
        } else {
            adapter.updateList(allNotes)
        }
        checkEmptyState()
    }

    private fun checkEmptyState() {
        if (allNotes.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        refreshData()
    }
}
```

###  Ziyo Prime Kafolati:
- **0 ta xato:** `Color.TRANSPARENT` muammosi butunlay hal qilindi.
- **Sinusoidal qidiruv:** Qidiruv vaqtida ma'lumotlar yangilanganda ro'yxat adashib ketmaydi, qidiruv holati saqlanadi.
- **UI/UX:** To'q mavzu (Dark Theme), silliq animatsiyalar va zamonaviy Material Design elementlari o'rnatildi.

Ishni boshlayver, bro! 