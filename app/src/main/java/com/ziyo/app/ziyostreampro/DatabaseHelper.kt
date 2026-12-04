package com.ziyo.app.ziyostreampro

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ziyostream.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE favorites (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                videoId TEXT UNIQUE,
                title TEXT,
                artist TEXT,
                thumbnail TEXT,
                duration TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS favorites")
        onCreate(db)
    }

    fun addFavorite(item: VideoItem): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("videoId", item.videoId)
            put("title", item.title)
            put("artist", item.artist)
            put("thumbnail", item.thumbnail)
            put("duration", item.duration)
        }
        return db.insertWithOnConflict(
            "favorites",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun removeFavorite(videoId: String): Int {
        val db = writableDatabase
        return db.delete("favorites", "videoId = ?", arrayOf(videoId))
    }

    fun isFavorite(videoId: String): Boolean {
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT 1 FROM favorites WHERE videoId = ? LIMIT 1",
            arrayOf(videoId)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    fun getAllFavorites(): List<VideoItem> {
        val list = mutableListOf<VideoItem>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT videoId, title, artist, thumbnail, duration FROM favorites ORDER BY id DESC",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val videoId = cursor.getString(cursor.getColumnIndexOrThrow("videoId"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val artist = cursor.getString(cursor.getColumnIndexOrThrow("artist"))
                val thumbnail = cursor.getString(cursor.getColumnIndexOrThrow("thumbnail"))
                val duration = cursor.getString(cursor.getColumnIndexOrThrow("duration")) ?: "0:00"

                list.add(VideoItem(videoId, title, artist, thumbnail, duration))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}