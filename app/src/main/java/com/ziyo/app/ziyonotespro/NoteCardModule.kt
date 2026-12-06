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
import java.text.SimpleDateFormat
import java.util.*

class NoteDbHelper(context: Context) : SQLiteOpenHelper(context, "ziyo_notes.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, content TEXT, date TEXT)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS notes")
        onCreate(db)
    }
}

class MainActivity : Activity() {
    private lateinit var dbHelper: NoteDbHelper
    private lateinit var container: LinearLayout
    private lateinit var searchInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = NoteDbHelper(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        val header = TextView(this).apply {
            text = "ZiyoNotes Pro 🚀"
            textSize = 24f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        root.addView(header)

        searchInput = EditText(this).apply {
            hint = "Qidirish..."
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    loadNotes(s.toString())
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        root.addView(searchInput)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply {
                topMargin = 24
                bottomMargin = 24
            }
        }

        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(container)
        root.addView(scroll)

        val fab = Button(this).apply {
            text = "+ Yangi eslatma"
            setBackgroundColor(Color.parseColor("#3B82F6"))
            setTextColor(Color.WHITE)
            setOnClickListener { showNoteDialog(null, null, null) }
        }
        root.addView(fab)

        setContentView(root)
        loadNotes("")
    }

    private fun loadNotes(query: String) {
        container.removeAllViews()
        val db = dbHelper.readableDatabase
        val cursor = if (query.isEmpty()) {
            db.rawQuery("SELECT * FROM notes ORDER BY id DESC", null)
        } else {
            db.rawQuery("SELECT * FROM notes WHERE title LIKE ? OR content LIKE ? ORDER BY id DESC", arrayOf("%$query%", "%$query%"))
        }

        while (cursor.moveToNext()) {
            val id = cursor.getLong(0)
            val title = cursor.getString(1)
            val content = cursor.getString(2)
            val date = cursor.getString(3)

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.parseColor("#1E293B"))
                setPadding(24, 24, 24, 24)
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = 16
                }
                setOnClickListener { showNoteDialog(id, title, content) }
            }

            val tView = TextView(this).apply {
                text = title
                textSize = 18f
                setTextColor(Color.WHITE)
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            card.addView(tView)

            val cView = TextView(this).apply {
                text = content
                textSize = 14f
                setTextColor(Color.parseColor("#CBD5E1"))
                setPadding(0, 8, 0, 8)
                maxLines = 3
            }
            card.addView(cView)

            val dView = TextView(this).apply {
                text = date
                textSize = 12f
                setTextColor(Color.parseColor("#64748B"))
            }
            card.addView(dView)

            container.addView(card)
        }
        cursor.close()
        db.close()
    }

    private fun showNoteDialog(id: Long?, oldTitle: String?, oldContent: String?) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.parseColor("#1E293B"))
        }

        val titleInput = EditText(this).apply {
            hint = "Sarlavha"
            setText(oldTitle ?: "")
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#334155"))
            setPadding(24, 24, 24, 24)
        }
        layout.addView(titleInput)

        val contentInput = EditText(this).apply {
            hint = "Matn..."
            setText(oldContent ?: "")
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#334155"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 400).apply { topMargin = 16 }
            gravity = Gravity.TOP
        }
        layout.addView(contentInput)

        val dialogBuilder = AlertDialog.Builder(this)
            .setView(layout)

        val dialog = dialogBuilder.create()

        val btnLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 0, 32, 32)
            setBackgroundColor(Color.parseColor("#1E293B"))
        }

        val saveBtn = Button(this).apply {
            text = "Saqlash"
            setBackgroundColor(Color.parseColor("#22C55E"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                val title = titleInput.text.toString()
                val content = contentInput.text.toString()
                val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())

                val db = dbHelper.writableDatabase
                if (id == null) {
                    val values = ContentValues().apply {
                        put("title", title)
                        put("content", content)
                        put("date", date)
                    }
                    db.insert("notes", null, values)
                } else {
                    val values = ContentValues().apply {
                        put("title", title)
                        put("content", content)
                        put("date", date)
                    }
                    db.update("notes", values, "id = ?", arrayOf(id.toString()))
                }
                db.close()
                dialog.dismiss()
                loadNotes("")
            }
        }
        btnLayout.addView(saveBtn)

        if (id != null) {
            val delBtn = Button(this).apply {
                text = "O'chirish"
                setBackgroundColor(Color.parseColor("#EF4444"))
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = 16 }
                setOnClickListener {
                    val db = dbHelper.writableDatabase
                    db.delete("notes", "id = ?", arrayOf(id.toString()))
                    db.close()
                    dialog.dismiss()
                    loadNotes("")
                }
            }
            btnLayout.addView(delBtn)
        }

        dialog.show()
    }
}