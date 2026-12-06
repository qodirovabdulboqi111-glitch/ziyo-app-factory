package com.ziyo.app.ziyonotes_pro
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
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: NotesDbHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotesAdapter
    private lateinit var searchInput: EditText
    private lateinit var categorySpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(0xFFF8F9FA.toInt())
        }

        searchInput = EditText(this).apply {
            hint = "Eslatmalarni qidirish..."
            setPadding(24, 24, 24, 24)
            background = getDrawable(android.R.drawable.editbox_background_normal)
        }

        categorySpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                arrayOf("Barchasi", "Shaxsiy", "Ish", "Muhim", "G'oya")
            )
        }

        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f
            ).apply { topMargin = 24 }
        }

        val fab = FloatingActionButton(this).apply {
            setImageDrawable(getDrawable(android.R.drawable.ic_input_add))
            setOnClickListener { showAddNoteDialog() }
        }

        layout.addView(searchInput)
        layout.addView(categorySpinner)
        layout.addView(recyclerView)
        
        val rootLayout = RelativeLayout(this).apply {
            addView(layout, RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT
            ))
            addView(fab, RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                addRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
                addRule(RelativeLayout.ALIGN_PARENT_END)
                setMargins(0, 0, 32, 32)
            })
        }

        setContentView(rootLayout)

        dbHelper = NotesDbHelper(this)
        loadNotes()

        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) { filterNotes() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { filterNotes() }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadNotes() {
        val notes = dbHelper.getAllNotes()
        adapter = NotesAdapter(notes) { noteId ->
            dbHelper.deleteNote(noteId)
            loadNotes()
        }
        recyclerView.adapter = adapter
    }

    private fun filterNotes() {
        val query = searchInput.text.toString()
        val category = categorySpinner.selectedItem.toString()
        val notes = dbHelper.searchNotes(query, if (category == "Barchasi") "" else category)
        adapter.updateData(notes)
    }

    private fun showAddNoteDialog() {
        val titleInput = TextInputEditText(this).apply { hint = "Sarlavha" }
        val contentInput = TextInputEditText(this).apply { hint = "Matn..." }
        
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 32)
            addView(titleInput)
            addView(contentInput)
        }

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Yangi eslatma")
            .setView(container)
            .setPositiveButton("Saqlash") { _, _ ->
                val title = titleInput.text.toString()
                val content = contentInput.text.toString()
                if (title.isNotEmpty()) {
                    dbHelper.addNote(title, content, "Shaxsiy")
                    loadNotes()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    data class Note(val id: Long, val title: String, val content: String, val category: String, val date: String)

    class NotesDbHelper(context: Context) : SQLiteOpenHelper(context, "ZiyoNotes.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, content TEXT, category TEXT, date TEXT)")
        }
        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS notes")
            onCreate(db)
        }

        fun addNote(title: String, content: String, category: String) {
            val db = writableDatabase
            db.execSQL("INSERT INTO notes (title, content, category, date) VALUES (?, ?, ?, ?)",
                arrayOf(title, content, category, System.currentTimeMillis().toString()))
        }

        fun getAllNotes(): List<Note> {
            val list = mutableListOf<Note>()
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT * FROM notes ORDER BY id DESC", null)
            while (cursor.moveToNext()) {
                list.add(Note(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4)))
            }
            cursor.close()
            return list
        }

        fun searchNotes(query: String, category: String): List<Note> {
            val list = mutableListOf<Note>()
            val db = readableDatabase
            val q = "%$query%"
            val cursor = if (category.isEmpty()) {
                db.rawQuery("SELECT * FROM notes WHERE title LIKE ? OR content LIKE ? ORDER BY id DESC", arrayOf(q, q))
            } else {
                db.rawQuery("SELECT * FROM notes WHERE (title LIKE ? OR content LIKE ?) AND category = ? ORDER BY id DESC", arrayOf(q, q, category))
            }
            while (cursor.moveToNext()) {
                list.add(Note(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4)))
            }
            cursor.close()
            return list
        }

        fun deleteNote(id: Long) {
            writableDatabase.execSQL("DELETE FROM notes WHERE id = ?", arrayOf(id))
        }
    }

    class NotesAdapter(private var notes: List<Note>, private val onDelete: (Long) -> Unit) :
        RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

        class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val title: TextView = view.findViewById(101)
            val subtitle: TextView = view.findViewById(102)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
            val context = parent.context
            val layout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(32, 24, 32, 24)
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 8, 0, 8) }
                setBackgroundColor(0xFFFFFFFF.toInt())
            }

            val titleView = TextView(context).apply {
                id = 101
                textSize = 18f
                setTextColor(0xFF212529.toInt())
                setTypeface(null, Typeface.BOLD)
            }

            val subtitleView = TextView(context).apply {
                id = 102
                textSize = 14f
                setTextColor(0xFF6C757D.toInt())
                setPadding(0, 8, 0, 0)
            }

            layout.addView(titleView)
            layout.addView(subtitleView)

            return NoteViewHolder(layout)
        }

        override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
            val note = notes[position]
            holder.title.text = note.title
            holder.subtitle.text = note.content
            holder.itemView.setOnLongClickListener {
                onDelete(note.id)
                true
            }
        }

        override fun getItemCount() = notes.size

        fun updateData(newNotes: List<Note>) {
            notes = newNotes
            notifyDataSetChanged()
        }
    }
}