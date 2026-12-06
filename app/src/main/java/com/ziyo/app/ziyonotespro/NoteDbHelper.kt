package com.ziyoprime.notesapp
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*




import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- 1. DATABASE HELPER ---
class NoteDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ziyo_notes.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NOTES = "notes"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_CONTENT = "content"
        const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE $TABLE_NOTES ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_TITLE TEXT, "
                + "$COLUMN_CONTENT TEXT, "
                + "$COLUMN_TIMESTAMP TEXT)")
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun addNote(title: String, content: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_TIMESTAMP, SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()))
        }
        val id = db.insert(TABLE_NOTES, null, values)
        db.close()
        return id
    }

    fun updateNote(id: Long, title: String, content: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_TIMESTAMP, SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()))
        }
        val rows = db.update(TABLE_NOTES, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    fun deleteNote(id: Long): Int {
        val db = this.writableDatabase
        val rows = db.delete(TABLE_NOTES, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    fun getAllNotes(): List<Note> {
        val noteList = mutableListOf<Note>()
        val db = this.readableDatabase
        val cursor: Cursor? = db.rawQuery("SELECT * FROM $TABLE_NOTES ORDER BY $COLUMN_ID DESC", null)

        cursor?.use {
            val idCol = it.getColumnIndex(COLUMN_ID)
            val titleCol = it.getColumnIndex(COLUMN_TITLE)
            val contentCol = it.getColumnIndex(COLUMN_CONTENT)
            val timeCol = it.getColumnIndex(COLUMN_TIMESTAMP)

            while (it.moveToNext()) {
                val id = it.getLong(idCol)
                val title = it.getString(titleCol)
                val content = it.getString(contentCol)
                val timestamp = it.getString(timeCol)
                noteList.add(Note(id, title, content, timestamp))
            }
        }
        db.close()
        return noteList
    }
}

// --- 2. MODEL ---
data class Note(
    val id: Long,
    var title: String,
    var content: String,
    val timestamp: String
)

// --- 3. ADAPTER (RecyclerView) ---