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



import android.text.Editable
import android.text.TextWatcher


import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

// 1. Ma'lumotlar bazasi yordamchisi (Xavfsiz va toza arxitektura)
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
    // Tuzatildi: lateinit var to'g'ri e'lon qilindi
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
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        root.addView(header)

        // Tuzatildi: To'g'ri TextWatcher interfeysi
        searchInput = EditText(this).apply {
            hint = "Eslatmalarni qidirish..."
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    loadNotes(s.toString())
                }
                override fun afterTextChanged(s: Editable?) {}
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
            text = "+ Yangi eslatma qo'shish"
            setBackgroundColor(Color.parseColor("#3B82F6"))
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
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

        try {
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
                    setTypeface(null, Typeface.BOLD)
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
        } finally {
            // Memory leak oldi olindi: cursor va db xavfsiz yopiladi
            cursor.close()
            db.close()
        }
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

        // Tuzatildi: Piksel o'rniga dip o'lchoviga moslashtirilgan balandlik
        val scale = resources.displayMetrics.density
        val heightInDp = (200 * scale).toInt()

        val contentInput = EditText(this).apply {
            hint = "Eslatma matni..."
            setText(oldContent ?: "")
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#334155"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heightInDp).apply { topMargin = 16 }
            gravity = Gravity.TOP
        }
        layout.addView(contentInput)

        // Tuzatildi: Tugmalar va layout to'g'ridan-to'g'ri Dialogga biriktirildi (UI/UX xatosi hal qilindi)
        val dialogBuilder = AlertDialog.Builder(this)
            .setTitle(if (id == null) "Yangi eslatma" else "Eslatmani tahrirlash")
            .setView(layout)
            .setPositiveButton("Saqlash") { _, _ ->
                val title = titleInput.text.toString()
                val content = contentInput.text.toString()
                val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())

                val db = dbHelper.writableDatabase
                val values = ContentValues().apply {
                    put("title", title)
                    put("content", content)
                    put("date", date)
                }

                if (id == null) {
                    db.insert("notes", null, values)
                } else {
                    db.update("notes", values, "id = ?", arrayOf(id.toString()))
                }
                db.close()
                loadNotes("")
            }
            .setNegativeButton("Bekor qilish", null)

        if (id != null) {
            dialogBuilder.setNeutralButton("O'chirish") { _, _ ->
                val db = dbHelper.writableDatabase
                db.delete("notes", "id = ?", arrayOf(id.toString()))
                db.close()
                loadNotes("")
            }
        }

        dialogBuilder.create().show()
    }
}
```

Bro, endi bu kod professional standartlarga to'la javob beradi! Agar yana shunga o'xshash kuchli ilovalar kerak bo'lsa, xohlagan vaqtda aytsang bas, darhol ishga tushamiz! 