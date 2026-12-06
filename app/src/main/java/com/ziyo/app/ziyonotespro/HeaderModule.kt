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




import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper






import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class NoteDetailActivity : AppCompatActivity() {
    private lateinit var dbHelper: NoteDbHelper
    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = NoteDbHelper(this)
        noteId = intent.getStringExtra("NOTE_ID")

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(32, 32, 32, 32)
        }

        val titleView = TextView(this).apply {
            text = if (noteId == null) "Yangi Eslatma" else "Eslatmani Tahrirlash"
            textSize = 24f
            setTextColor(Color.parseColor("#00E676"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(titleView)

        val titleInput = EditText(this).apply {
            hint = "Sarlavha..."
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 24, 24, 24)
        }
        val inputParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 0, 0, 16)
        }
        titleInput.layoutParams = inputParams
        rootLayout.addView(titleInput)

        val contentInput = EditText(this).apply {
            hint = "Batafsil matn..."
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 24, 24, 24)
            minLines = 6
            gravity = Gravity.TOP
        }
        contentInput.layoutParams = inputParams
        rootLayout.addView(contentInput)

        // Agar tahrirlash bo'lsa, ma'lumotni to'ldiramiz
        if (noteId != null) {
            val notes = dbHelper.getAllNotes()
            val note = notes.find { it["id"] == noteId }
            if (note != null) {
                titleInput.setText(note["title"])
                contentInput.setText(note["content"])
            }
        }

        val saveBtn = Button(this).apply {
            text = "Saqlash, Bro!"
            setBackgroundColor(Color.parseColor("#00E676"))
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
            setOnClickListener {
                val title = titleInput.text.toString().trim()
                val content = contentInput.text.toString().trim()
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    val date = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
                    if (noteId == null) {
                        dbHelper.addNote(title, content, date)
                    } else {
                        dbHelper.updateNote(noteId!!, title, content, date)
                    }
                    Toast.makeText(this@NoteDetailActivity, "Muvaffaqiyatli saqlandi!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@NoteDetailActivity, "Maydonlarni bo'sh qoldirma!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        rootLayout.addView(saveBtn)

        setContentView(rootLayout)
    }
}