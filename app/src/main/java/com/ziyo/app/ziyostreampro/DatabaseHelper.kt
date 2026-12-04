package com.ziyo.app.ziyostreampro

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ziyostream.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_FAVORITES = "favorites"
        const val COL_ID = "id"
        const val COL_VIDEO_ID = "video_id"
        const val COL_TITLE = "title"
        const val COL_ARTIST = "artist"
        const val COL_DURATION = "duration"
        const val COL_THUMBNAIL = "thumbnail_url"
        const val COL_TIMESTAMP = "timestamp"

        const val TABLE_ARTISTS = "custom_artists"
        const val COL_ARTIST_ID = "id"
        const val COL_ARTIST_NAME = "name"
        const val COL_ARTIST_COUNTRY = "country_code"
        const val COL_ARTIST_SELECTED = "is_selected"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createFavoritesTable = ("CREATE TABLE $TABLE_FAVORITES ("
                + "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COL_VIDEO_ID TEXT UNIQUE, "
                + "$COL_TITLE TEXT, "
                + "$COL_ARTIST TEXT, "
                + "$COL_DURATION TEXT, "
                + "$COL_THUMBNAIL TEXT, "
                + "$COL_TIMESTAMP INTEGER)")
        db.execSQL(createFavoritesTable)

        val createArtistsTable = ("CREATE TABLE $TABLE_ARTISTS ("
                + "$COL_ARTIST_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COL_ARTIST_NAME TEXT UNIQUE, "
                + "$COL_ARTIST_COUNTRY TEXT, "
                + "$COL_ARTIST_SELECTED INTEGER)")
        db.execSQL(createArtistsTable)

        // Boshlang'ich xonandalar
        val initialArtists = listOf(
            Triple("Ozodbek Nazarbekov", "UZ", 1),
            Triple("Rayhon", "UZ", 1),
            Triple("Shahzoda", "UZ", 1),
            Triple("Tarkan", "TR", 1),
            Triple("Mustafa Sandal", "TR", 1),
            Triple("Eminem", "EN", 1),
            Triple("Ed Sheeran", "EN", 1),
            Triple("Polina Gagarina", "RU", 1),
            Triple("Sergey Lazarev", "RU", 1)
        )

        for (artist in initialArtists) {
            val values = ContentValues().apply {
                put(COL_ARTIST_NAME, artist.first)
                put(COL_ARTIST_COUNTRY, artist.second)
                put(COL_ARTIST_SELECTED, artist.third)
            }
            db.insert(TABLE_ARTISTS, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ARTISTS")
        onCreate(db)
    }

    fun addFavorite(videoId: String, title: String, artist: String, duration: String, thumbnail: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_VIDEO_ID, videoId)
            put(COL_TITLE, title)
            put(COL_ARTIST, artist)
            put(COL_DURATION, duration)
            put(COL_THUMBNAIL, thumbnail)
            put(COL_TIMESTAMP, System.currentTimeMillis())
        }
        val result = db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return result != -1L
    }

    fun removeFavorite(videoId: String) {
        val db = this.writableDatabase
        db.delete(TABLE_FAVORITES, "$COL_VIDEO_ID = ?", arrayOf(videoId))
    }

    fun isFavorite(videoId: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_FAVORITES, arrayOf(COL_ID), "$COL_VIDEO_ID = ?", arrayOf(videoId), null, null, null)
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getFavorites(): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_FAVORITES ORDER BY $COL_TIMESTAMP DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val item = mapOf(
                    "video_id" to cursor.getString(cursor.getColumnIndexOrThrow(COL_VIDEO_ID)),
                    "title" to cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    "artist" to cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST)),
                    "duration" to cursor.getString(cursor.getColumnIndexOrThrow(COL_DURATION)),
                    "thumbnail_url" to cursor.getString(cursor.getColumnIndexOrThrow(COL_THUMBNAIL))
                )
                list.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getArtists(country: String): List<Map<String, Any>> {
        val list = mutableListOf<Map<String, Any>>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_ARTISTS, null, "$COL_ARTIST_COUNTRY = ?", arrayOf(country), null, null, null)
        if (cursor.moveToFirst()) {
            do {
                val item = mapOf(
                    "id" to cursor.getInt(cursor.getColumnIndexOrThrow(COL_ARTIST_ID)),
                    "name" to cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST_NAME)),
                    "country" to cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST_COUNTRY)),
                    "is_selected" to (cursor.getInt(cursor.getColumnIndexOrThrow(COL_ARTIST_SELECTED)) == 1)
                )
                list.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun addArtist(name: String, country: String) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_ARTIST_NAME, name)
            put(COL_ARTIST_COUNTRY, country)
            put(COL_ARTIST_SELECTED, 1)
        }
        db.insertWithOnConflict(TABLE_ARTISTS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun updateArtistSelection(id: Int, isSelected: Boolean) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_ARTIST_SELECTED, if (isSelected) 1 else 0)
        }
        db.update(TABLE_ARTISTS, values, "$COL_ARTIST_ID = ?", arrayOf(id.toString()))
    }
}