package com.ziyo.app.navolar

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyomusic.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_TRACKS = "tracks"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_PATH = "path"
        private const val COLUMN_SIZE = "size"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE " + TABLE_TRACKS + " (" +))
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_PATH + " TEXT, " +
                COLUMN_SIZE + " TEXT)")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TRACKS")
        onCreate(db)
    }

    fun addTrack(title: String, path: String, size: String) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_PATH, path)
            put(COLUMN_SIZE, size)
        }
        db.insert(TABLE_TRACKS, null, values)
        db.close()
    }

    fun getAllTracks(): List<TrackModel> {
        val trackList = ArrayList<TrackModel>()
        val selectQuery = "SELECT * FROM $TABLE_TRACKS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
                val path = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PATH))
                val size = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SIZE))
                trackList.add(TrackModel(id, title, path, size))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return trackList
    }

    fun deleteTrack(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_TRACKS, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }
}

data class TrackModel(val id: Int, val title: String, val path: String, val size: String)