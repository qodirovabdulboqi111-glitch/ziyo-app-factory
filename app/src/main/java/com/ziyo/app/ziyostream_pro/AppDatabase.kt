package com.ziyo.app.ziyostream_pro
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

data class Song(val id: Int, val title: String, val artist: String, val category: String, var isFavorite: Boolean)

class AppDatabase(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME, null, DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "ziyostream_safir.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_SONGS = "songs"
        
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_ARTIST = "artist"
        private const val COL_CATEGORY = "category"
        private const val COL_FAVORITE = "is_favorite"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_SONGS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT,
                $COL_ARTIST TEXT,
                $COL_CATEGORY TEXT,
                $COL_FAVORITE INTEGER
            )
        """
        db.execSQL(createTable)
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SONGS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val categories = listOf("O'zbek", "Xorij", "Turk", "Rus")
        val artists = mapOf(
            "O'zbek" to listOf("Sevara Nazarxon", "Botir Zokirov", "Yulduz Usmonova", "Ozodbek Nazarbekov", "Ziyoda", "Shohjahon Jo'rayev", "Tohir Sodiqov"),
            "Xorij" to listOf("Ed Sheeran", "Billie Eilish", "The Weeknd", "Dua Lipa", "Justin Bieber", "Taylor Swift", "Bruno Mars"),
            "Turk" to listOf("Tarkan", "Mustafa Sandal", "Hadise", "Sıla", "Murat Boz", "Aleyna Tilki", "Edis"),
            "Rus" to listOf("Viktor Tsoy", "Polina Gagarina", "MiyaGi", "Zivert", "Egor Creed", "Basta", "Monatik")
        )

        for (cat in categories) {
            val artistList = artists[cat] ?: emptyList()
            for (i in 1..45) {
                val artist = artistList[(i - 1) % artistList.size]
                val title = "$cat Xit Treki #$i"
                val values = ContentValues().apply {
                    put(COL_TITLE, title)
                    put(COL_ARTIST, artist)
                    put(COL_CATEGORY, cat)
                    put(COL_FAVORITE, if (i <= 5) 1 else 0)
                }
                db.insert(TABLE_SONGS, null, values)
            }
        }
    }

    fun getSongsByCategory(category: String): List<Song> {
        val list = mutableListOf<Song>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_SONGS WHERE $COL_CATEGORY = ?", arrayOf(category))
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Song(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORITE)) == 1
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getFavoriteSongs(): List<Song> {
        val list = mutableListOf<Song>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_SONGS WHERE $COL_FAVORITE = 1", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Song(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        true
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateFavorite(songId: Int, isFavorite: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_FAVORITE, if (isFavorite) 1 else 0)
        }
        db.update(TABLE_SONGS, values, "$COL_ID = ?", arrayOf(songId.toString()))
    }
}