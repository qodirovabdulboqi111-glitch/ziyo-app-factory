package com.ziyo.app.musicnavo

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ziyomusic.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_DOWNLOADS = "downloads"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_PATH = "path"
        const val COLUMN_SIZE = "size"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE " + TABLE_DOWNLOADS + " (" +))
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_PATH + " TEXT, " +
                COLUMN_SIZE + " TEXT)")
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DOWNLOADS")
        onCreate(db)
    }

    fun addDownload(title: String, path: String, size: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_PATH, path)
            put(COLUMN_SIZE, size)
        }
        val result = db.insert(TABLE_DOWNLOADS, null, values)
        db.close()
        return result != -1L
    }

    fun getAllDownloads(): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_DOWNLOADS", null)
        if (cursor.moveToFirst()) {
            do {
                val map = mutableMapOf<String, String>()
                map[COLUMN_ID] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
                map[COLUMN_TITLE] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
                map[COLUMN_PATH] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PATH))
                map[COLUMN_SIZE] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SIZE))
                list.add(map)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun deleteDownload(id: String): Int {
        val db = this.writableDatabase
        val result = db.delete(TABLE_DOWNLOADS, "$COLUMN_ID = ?", arrayOf(id))
        db.close()
        return result
    }
}