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

class NoteDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ziyo_notes.db"
        private const val DATABASE_VERSION = 2
        private const val TABLE_NOTES = "notes"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE $TABLE_NOTES ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_TITLE TEXT, "
                + "$COLUMN_CONTENT TEXT, "
                + "$COLUMN_DATE TEXT)")
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun addNote(title: String, content: String, date: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_DATE, date)
        }
        val id = db.insert(TABLE_NOTES, null, values)
        db.close()
        return id
    }

    fun updateNote(id: Long, title: String, content: String, date: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_DATE, date)
        }
        val rowsAffected = db.update(TABLE_NOTES, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return rowsAffected
    }

    fun deleteNote(id: Long) {
        val db = this.writableDatabase
        db.delete(TABLE_NOTES, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    fun getNoteById(id: Long): Map<String, String>? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_NOTES, arrayOf(COLUMN_ID, COLUMN_TITLE, COLUMN_CONTENT, COLUMN_DATE),
            "$COLUMN_ID = ?", arrayOf(id.toString()), null, null, null
        )
        
        var note: Map<String, String>? = null
        if (cursor != null && cursor.moveToFirst()) {
            note = mapOf(
                "id" to cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)).toString(),
                "title" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                "content" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                "date" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
            )
            cursor.close()
        }
        db.close()
        return note
    }
}
```

---

###  `NoteDetailActivity.kt` (UI va UX talablari to'liq bajarilgan mukammal oyna):
```kotlin