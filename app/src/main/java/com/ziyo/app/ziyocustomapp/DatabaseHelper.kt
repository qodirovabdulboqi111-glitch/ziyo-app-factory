package com.ziyo.app.menga_ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*





import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper






class DatabaseHelper : Activity() {

    private lateinit var dbHelper: LocalDatabaseHelper
    private lateinit var contentLayout: LinearLayout

    companion object {
        private const val DATABASE_NAME = "ziyotube_pro.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_HISTORY = "history"
        private const val TABLE_FAVORITES = "favorites"
        
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_URL = "url"
    }

    class LocalDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
        override fun onCreate(db: SQLiteDatabase) {
            val createHistoryTable = ("CREATE TABLE " + TABLE_HISTORY + "("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COL_TITLE + " TEXT,"
                    + COL_URL + " TEXT)")
            db.execSQL(createHistoryTable)

            val createFavoritesTable = ("CREATE TABLE " + TABLE_FAVORITES + "("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COL_TITLE + " TEXT,"
                    + COL_URL + " TEXT)")
            db.execSQL(createFavoritesTable)
            
            // Boshlang'ich kesh ma'lumotlarini kiritish
            val cv = ContentValues()
            cv.put(COL_TITLE, "ZiyoTube Pro - Kirish va Qo'llanma")
            cv.put(COL_URL, "https://www.youtube.com/watch?v=ziyoprime")
            db.insert(TABLE_HISTORY, null, cv)
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
            onCreate(db)
        }

        fun addHistory(title: String, url: String) {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COL_TITLE, title)
                put(COL_URL, url)
            }
            db.insert(TABLE_HISTORY, null, values)
            db.close()
        }

        fun getAllHistory(): List<String> {
            val list = mutableListOf<String>()
            val db = this.readableDatabase
            val cursor = db.rawQuery("SELECT * FROM $TABLE_HISTORY ORDER BY $COL_ID DESC", null)
            if (cursor.moveToFirst()) {
                do {
                    val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE))
                    list.add(title)
                } while (cursor.moveToNext())
            }
            cursor.close()
            db.close()
            return list
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        dbHelper = LocalDatabaseHelper(this)
        NeuralEngine.init(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        // Orqaga qaytish tugmasi
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "Kesh va Ma'lumotlar Bazasi"
            textSize = 22f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0, 32, 0, 16)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        rootLayout.addView(titleView)

        val descView = TextView(this).apply {
            text = "ZiyoTube Pro SQLite yordamida barcha qidiruvlar va tarixni abadiy xotirada saqlaydi."
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(descView)

        // Test uchun ma'lumot qo'shish tugmasi
        val addTestBtn = UiKit.pillBtn(this, "+ Test Tarix Qo'shish", "#2563EB") {
            dbHelper.addHistory("ZiyoTube Pro 4K Treklari - ${System.currentTimeMillis()}", "https://youtube.com/ziyo")
            Toast.makeText(this, "Ma'lumot bazaga saqlandi!", Toast.LENGTH_SHORT).show()
            loadHistoryData()
        }
        rootLayout.addView(addTestBtn)

        // Dinamik ro'yxat qismi uchun ScrollView
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            ).apply { setMargins(0, 24, 0, 0) }
        }

        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
        loadHistoryData()
    }

    private fun loadHistoryData() {
        contentLayout.removeAllViews()
        val historyList = dbHelper.getAllHistory()

        if (historyList.isEmpty()) {
            val emptyTxt = TextView(this).apply {
                text = "Hozircha kesh bo'sh."
                setTextColor(android.graphics.Color.parseColor("#64748B"))
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(0, 50, 0, 0)
            }
            contentLayout.addView(emptyTxt)
        } else {
            for (item in historyList) {
                val itemCard = TextView(this).apply {
                    text = "• $item"
                    textSize = 14f
                    setTextColor(android.graphics.Color.parseColor("#E2E8F0"))
                    setPadding(24, 24, 24, 24)
                    setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 0, 0, 12) }
                    layoutParams = params
                }
                contentLayout.addView(itemCard)
            }
        }
    }
}