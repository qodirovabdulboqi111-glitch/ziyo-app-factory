package com.ziyo.app.ziyonotespro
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
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer



import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.*

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val tag: String,
    val color: String,
    val timestamp: String
)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NOTES = "notes"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_TAG = "tag"
        private const val COLUMN_COLOR = "color"
        private const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE " + TABLE_NOTES + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITLE + " TEXT,"
                + COLUMN_CONTENT + " TEXT,"
                + COLUMN_TAG + " TEXT,"
                + COLUMN_COLOR + " TEXT,"
                + COLUMN_TIMESTAMP + " TEXT)")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun addNote(title: String, content: String, tag: String, color: String): Long {
        val db = this.writableDatabase
        val values = android.content.ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_TAG, tag)
            put(COLUMN_COLOR, color)
            put(COLUMN_TIMESTAMP, Date().toString())
        }
        val id = db.insert(TABLE_NOTES, null, values)
        db.close()
        return id
    }

    fun getAllNotes(): List<Note> {
        val noteList = ArrayList<Note>()
        val selectQuery = "SELECT * FROM $TABLE_NOTES ORDER BY $COLUMN_ID DESC"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)
        if (cursor.moveToFirst()) {
            do {
                val note = Note(
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TAG)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COLOR)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                )
                noteList.add(note)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return noteList
    }

    fun deleteNote(id: Long) {
        val db = this.writableDatabase
        db.delete(TABLE_NOTES, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }
}

class NotesAdapter(private var notes: List<Note>, private val onDeleteClick: (Long) -> Unit) :
    RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.noteTitle)
        val content: TextView = view.findViewById(R.id.noteContent)
        val tag: TextView = view.findViewById(R.id.noteTag)
        val deleteBtn: ImageButton = view.findViewById(R.id.deleteBtn)
        val card: View = view.findViewById(R.id.noteCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.title.text = note.title
        holder.content.text = note.content
        holder.tag.text = "#${note.tag}"
        
        when (note.color) {
            "Red" -> holder.card.setBackgroundColor(0xFFEF9A9A.toInt())
            "Yellow" -> holder.card.setBackgroundColor(0xFFFFF59D.toInt())
            "Green" -> holder.card.setBackgroundColor(0xFFA5D6A7.toInt())
            else -> holder.card.setBackgroundColor(0xFF90CAF9.toInt())
        }

        holder.deleteBtn.setOnClickListener { onDeleteClick(note.id) }
    }

    override fun getItemCount() = notes.size

    fun updateData(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: NotesAdapter
    private lateinit var speechRecognizer: SpeechRecognizer
    private var isListening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        
        val linearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val titleInput = EditText(this).apply {
            hint = "Eslatma sarlavhasi..."
            textSize = 18f
        }
        linearLayout.addView(titleInput)

        val contentInput = EditText(this).apply {
            hint = "Batafsil matn yoki ovozli yozuv..."
            textSize = 16f
        }
        linearLayout.addView(contentInput)

        val buttonLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val saveBtn = Button(this).apply {
            text = "Saqlash"
        }
        buttonLayout.addView(saveBtn)

        val micBtn = Button(this).apply {
            text = "Ovozli yozish"
        }
        buttonLayout.addView(micBtn)

        linearLayout.addView(buttonLayout)

        val searchInput = EditText(this).apply {
            hint = "Qidirish..."
        }
        linearLayout.addView(searchInput)

        val recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }
        linearLayout.addView(recyclerView)

        setContentView(linearLayout)

        db = DatabaseHelper(this)
        val allNotes = db.getAllNotes()
        adapter = NotesAdapter(allNotes) { id ->
            db.deleteNote(id)
            adapter.updateData(db.getAllNotes())
        }
        recyclerView.adapter = adapter

        saveBtn.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val content = contentInput.text.toString().trim()
            if (title.isNotEmpty() || content.isNotEmpty()) {
                db.addNote(title, content, "Muhim", "Blue")
                titleInput.setText("")
                contentInput.setText("")
                adapter.updateData(db.getAllNotes())
                Toast.makeText(this, "Saqlandi, bro!", Toast.LENGTH_SHORT).show()
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val speechIntent = android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    contentInput.setText(matches[0])
                }
                isListening = false
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        micBtn.setOnClickListener {
            if (!isListening) {
                speechRecognizer.startListening(speechIntent)
                isListening = true
                Toast.makeText(this, "Tinglayapman...", Toast.LENGTH_SHORT).show()
            } else {
                speechRecognizer.stopListening()
                isListening = false
            }
        }

        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().toLowerCase(Locale.ROOT)
                val filtered = db.getAllNotes().filter {
                    it.title.toLowerCase(Locale.ROOT).contains(query) ||
                    it.content.toLowerCase(Locale.ROOT).contains(query)
                }
                adapter.updateData(filtered)
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer.destroy()
    }
}