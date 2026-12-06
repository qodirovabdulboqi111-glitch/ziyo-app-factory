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












import android.view.animation.AlphaAnimation







import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.HashSet
import java.util.Locale

class ThemeModule : Activity() {
    private lateinit var noteList: ArrayList<String>
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var prefs: SharedPreferences
    
    companion object {
        private const val PREF_NAME = "ZiyoThemeNotesPrefs"
        private const val KEY_NOTES = "theme_notes_set"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        noteList = ArrayList()
        loadNotesFromStorage()

        // Asosiy konteyner layout (Cyberpunk / Material Dark Theme)
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // Slate 900
            setPadding(40, 40, 40, 40)
        }

        // Fade-in animatsiyasi
        val fadeIn = AlphaAnimation(0.0f, 1.0f).apply {
            duration = 800
        }
        mainLayerAnimation(mainLayout, fadeIn)

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "⚡ ZIYO NOTES PRO v2.0"
            setTextColor(Color.parseColor("#38BDF8")) // Sky blue
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 40)
        }
        mainLayout.addView(titleView)

        // Eslatma kiritish maydoni
        val inputNote = EditText(this).apply {
            hint = "Yangi muhim vazifa yoki eslatma..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E293B")) // Slate 800
            setPadding(30, 30, 30, 30)
            textSize = 16f
        }
        mainLayout.addView(inputNote)

        // Qo'shish tugmasi
        val addBtn = Button(this).apply {
            text = "QO'SHISH, BRO!"
            setTextColor(Color.parseColor("#0F172A"))
            setBackgroundColor(Color.parseColor("#38BDF8"))
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 30, 0, 40)
            }
        }
        mainLayout.addView(addBtn)

        // Eslatmalar ro'yxati (ListView)
        val listView = ListView(this).apply {
            divider = null
            dividerHeight = 15
        }

        adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, noteList) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val tv = view.findViewById<TextView>(android.R.id.text1).apply {
                    setTextColor(Color.parseColor("#F1F5F9"))
                    setPadding(25, 25, 25, 25)
                    textSize = 15f
                }
                view.setBackgroundColor(Color.parseColor("#1E293B"))
                return view
            }
        }
        listView.adapter = adapter
        mainLayout.addView(listView)

        // Tugma bosilganda element qo'shish logikasi
        addBtn.setOnClickListener {
            val text = inputNote.text.toString().trim()
            if (text.isNotEmpty()) {
                val timeStamp = SimpleDateFormat("dd.MM.yyyy - HH:mm", Locale.getDefault()).format(Date())
                val fullNote = "$text\n🕒 [$timeStamp]"
                noteList.add(0, fullNote)
                saveNotesToStorage()
                adapter.notifyDataSetChanged()
                inputNote.setText("")
                Toast.makeText(this, "Muvaffaqiyatli saqlandi, bro! 🔥", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Bo'sh matn yozib bo'lmaydi, bro!", Toast.LENGTH_SHORT).show()
            }
        }

        // Elementni o'chirish uchun bosish
        listView.setOnItemClickListener { _, _, position, _ ->
            AlertDialog.Builder(this)
                .setTitle("O'chirishni tasdiqlang")
                .setMessage("Bu eslatmani o'chirib tashlaymizmi, bro?")
                .setPositiveButton("Ha, o'chir") { _, _ ->
                    noteList.removeAt(position)
                    saveNotesToStorage()
                    adapter.notifyDataSetChanged()
                    Toast.makeText(this, "Eslatma o'chirildi! 🗑️", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Yo'q", null)
                .show()
        }

        setContentView(mainLayout)
    }

    private fun mainLayerAnimation(view: View, animation: android.view.animation.Animation) {
        view.startAnimation(animation)
    }

    private fun saveNotesToStorage() {
        val set = HashSet(noteList)
        prefs.edit().putStringSet(KEY_NOTES, set).apply()
    }

    private fun loadNotesFromStorage() {
        val set = prefs.getStringSet(KEY_NOTES, HashSet())
        if (set != null) {
            noteList.clear()
            noteList.addAll(set)
        }
    }
}
```

Ishni bajardik, bro! Agar yana qandaydir modul yoki funksiya kerak bo'lsa, darhol ayt  to'xtamaymiz! 