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
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.appcompat.app.AppCompatActivity

class NoteSearchModule(private val dbHelper: NoteDbHelper, private val container: LinearLayout, private val context: Context) {
    
    fun setupSearch(rootLayout: LinearLayout, onReload: () -> Unit) {
        val searchInput = EditText(context).apply {
            hint = "Eslatmalardan qidirish..."
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 16)
            }
            
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    filterNotes(s.toString(), onReload)
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        
        // Qidiruv maydonini sarlavha tagiga qo'shamiz (2-indeksga)
        rootLayout.addView(searchInput, 2)
    }

    private fun filterNotes(query: String, onReload: () -> Unit) {
        container.removeAllViews()
        val allNotes = dbHelper.getAllNotes()
        val filtered = allNotes.filter { note ->
            (note["title"]?.contains(query, ignoreCase = true) == true) || 
            (note["content"]?.contains(query, ignoreCase = true) == true)
        }
        
        for (note in filtered) {
            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.parseColor("#1E1E1E"))
                setPadding(24, 24, 24, 24)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 16)
                }
            }

            val tView = TextView(context).apply {
                text = note["title"]
                textSize = 18f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
            }
            card.addView(tView)

            val cView = TextView(context).apply {
                text = note["content"]
                textSize = 14f
                setTextColor(Color.parseColor("#B0BEC5"))
                setPadding(0, 8, 0, 8)
            }
            card.addView(cView)

            val dView = TextView(context).apply {
                text = note["date"]
                textSize = 12f
                setTextColor(Color.parseColor("#757575"))
            }
            card.addView(dView)

            val delBtn = Button(context).apply {
                text = "O'chirish"
                setBackgroundColor(Color.parseColor("#D32F2F"))
                setTextColor(Color.WHITE)
                setOnClickListener {
                    note["id"]?.let { id -> dbHelper.deleteNote(id) }
                    onReload()
                }
            }
            delBtn.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, 100
            ).apply {
                setMargins(0, 12, 0, 0)
            }
            card.addView(delBtn)

            container.addView(card)
        }
    }
}