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

        const val TABLE_ARTISTS = "custom_artists"
        const val COL_ARTIST_NAME = "name"
        const val COL_COUNTRY = "country_code"
        const val COL_IS_SELECTED = "is_selected"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createFavoritesTable = ("CREATE TABLE $TABLE_FAVORITES ("
                + "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COL_VIDEO_ID TEXT UNIQUE, "
                + "$COL_TITLE TEXT, "
                + "$COL_ARTIST TEXT, "
                + "$COL_DURATION TEXT, "
                + "$COL_THUMBNAIL TEXT)")
        db.execSQL(createFavoritesTable)

        val createArtistsTable = ("CREATE TABLE $TABLE_ARTISTS ("
                + "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COL_ARTIST_NAME TEXT UNIQUE, "
                + "$COL_COUNTRY TEXT, "
                + "$COL_IS_SELECTED INTEGER)")
        db.execSQL(createArtistsTable)

        // Boshlang'ich xonandalarni kiritish
        insertDefaultArtists(db)
    }

    private fun insertDefaultArtists(db: SQLiteDatabase) {
        val defaultArtists = listOf(
            Triple("Ozodbek Nazarbekov", "uz", 1),
            Triple("Rayhon G'aniyeva", "uz", 1),
            Triple("Sardor Mamadaliyev", "uz", 0),
            Triple("Sevara Nazarxon", "uz", 1),
            Triple("Tarkan", "tr", 1),
            Triple("Mustafa Sandal", "tr", 0),
            Triple("Edis", "tr", 1),
            Triple("Aleksandr Rybak", "ru", 1),
            Triple("Polina Gagarina", "ru", 1),
            Triple("Dima Bilan", "ru", 0),
            Triple("Ed Sheeran", "global", 1),
            Triple("The Weeknd", "global", 1),
            Triple("Dua Lipa", "global", 0)
        )

        for (artist in defaultArtists) {
            val values = ContentValues().apply {
                put(COL_ARTIST_NAME, artist.first)
                put(COL_COUNTRY, artist.second)
                put(COL_IS_SELECTED, artist.third)
            }
            db.insertWithOnConflict(TABLE_ARTISTS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ARTISTS")
        onCreate(db)
    }

    fun addFavorite(videoId: String, title: String, artist: String, duration: String, thumbnail: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_VIDEO_ID, videoId)
            put(COL_TITLE, title)
            put(COL_ARTIST, artist)
            put(COL_DURATION, duration)
            put(COL_THUMBNAIL, thumbnail)
        }
        val result = db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return result != -1L
    }

    fun removeFavorite(videoId: String) {
        val db = writableDatabase
        db.delete(TABLE_FAVORITES, "$COL_VIDEO_ID = ?", arrayOf(videoId))
    }

    fun isFavorite(videoId: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(TABLE_FAVORITES, arrayOf(COL_ID), "$COL_VIDEO_ID = ?", arrayOf(videoId), null, null, null)
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getFavorites(): List<SongModel> {
        val list = mutableListOf<SongModel>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_FAVORITES ORDER BY $COL_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    SongModel(
                        videoId = cursor.getString(cursor.getColumnIndexOrThrow(COL_VIDEO_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        artist = cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST)),
                        duration = cursor.getString(cursor.getColumnIndexOrThrow(COL_DURATION)),
                        thumbnailUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_THUMBNAIL))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getArtists(countryCode: String): List<ArtistModel> {
        val list = mutableListOf<ArtistModel>()
        val db = readableDatabase
        val cursor = db.query(TABLE_ARTISTS, null, "$COL_COUNTRY = ?", arrayOf(countryCode), null, null, null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    ArtistModel(
                        name = cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST_NAME)),
                        countryCode = cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTRY)),
                        isSelected = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_SELECTED)) == 1
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun addArtist(name: String, countryCode: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_ARTIST_NAME, name)
            put(COL_COUNTRY, countryCode)
            put(COL_IS_SELECTED, 1)
        }
        db.insertWithOnConflict(TABLE_ARTISTS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun updateArtistSelection(name: String, isSelected: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_IS_SELECTED, if (isSelected) 1 else 0)
        }
        db.update(TABLE_ARTISTS, values, "$COL_ARTIST_NAME = ?", arrayOf(name))
    }
}

data class SongModel(
    val videoId: String,
    val title: String,
    val artist: String,
    val duration: String,
    val thumbnailUrl: String
)

data class ArtistModel(
    val name: String,
    val countryCode: String,
    var isSelected: Boolean
)