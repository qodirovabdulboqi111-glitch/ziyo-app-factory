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

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class SongItem(
    val id: Int,
    val title: String,
    val artist: String,
    val category: String,
    var isFavorite: Boolean
)

class AppDatabase(context: Context) : SQLiteOpenHelper(
    context.getDatabasePath("ziyostream_pro.db").apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() },
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "ziyostream_pro.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_SONGS = "songs"
        private const val TABLE_HISTORY = "history"

        const val CAT_UZB = "O'zbek"
        const val CAT_FOREIGN = "Xorij"
        const val CAT_TURK = "Turk"
        const val CAT_RUS = "Rus"
        const val CAT_FAV = "Sevimlilar"
        const val CAT_HISTORY = "Tarix"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_SONGS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                artist TEXT,
                category TEXT,
                isFavorite INTEGER
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_HISTORY (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                song_id INTEGER,
                title TEXT,
                artist TEXT,
                timestamp INTEGER
            )
        """)

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SONGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val categories = listOf(CAT_UZB, CAT_FOREIGN, CAT_TURK, CAT_RUS)
        val artistsMap = mapOf(
            CAT_UZB to listOf("Konsta", "Shahzoda", "Jaloliddin Ahmadaliyev", "Sevara Nazarxon", "Bojalar", "Ozoda Nursaidova", "Sardor Rahimxon", "Rayhon", "Ulug‘bek Rahmatullayev", "Ziyoda"),
            CAT_FOREIGN to listOf("The Weeknd", "Billie Eilish", "Dua Lipa", "Imagine Dragons", "Ed Sheeran", "Taylor Swift", "Justin Bieber", "Bruno Mars", "Ariana Grande", "Shawn Mendes"),
            CAT_TURK to listOf("Tarkan", "Hadise", "Mustafa Sandal", "Aleyna Tilki", "Murat Boz", "Sila", "Edis", "Gülşen", "Demet Akalın", "Kenan Doğulu"),
            CAT_RUS to listOf("Zivert", "Morgenshtern", "Max Barskih", "Egor Kreed", "Polina Gagarina", "Jony", "Niletto", "Klava Koka", "Scriptonite", "Ani Lorak")
        )

        for (cat in categories) {
            val artists = artistsMap[cat] ?: continue
            for (i in 1..50) {
                val artist = artists[(i - 1) % artists.size]
                val title = "$cat Xit Trek #$i"
                val values = ContentValues().apply {
                    put("title", title)
                    put("artist", artist)
                    put("category", cat)
                    put("isFavorite", if (i <= 5) 1 else 0)
                }
                db.insert(TABLE_SONGS, null, values)
            }
        }
    }

    fun getSongsByCategory(category: String): List<SongItem> {
        val list = mutableListOf<SongItem>()
        val db = readableDatabase
        val cursor = when (category) {
            CAT_FAV -> db.rawQuery("SELECT * FROM $TABLE_SONGS WHERE isFavorite = 1", null)
            CAT_HISTORY -> db.rawQuery("""
                s.id, s.title, s.artist, s.category, s.isFavorite 
                FROM $TABLE_HISTORY h 
                JOIN $TABLE_SONGS s ON h.song_id = s.id 
                ORDER BY h.timestamp DESC
            """.trimIndent(), null)
            else -> db.rawQuery("SELECT * FROM $TABLE_SONGS WHERE category = ?", arrayOf(category))
        }

        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    SongItem(
                        id = it.getInt(0),
                        title = it.getString(1),
                        artist = it.getString(2),
                        category = it.getString(3),
                        isFavorite = it.getInt(4) == 1
                    )
                )
            }
        }
        return list
    }

    fun updateFavorite(songId: Int, isFavorite: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("isFavorite", if (isFavorite) 1 else 0)
        }
        db.update(TABLE_SONGS, values, "id = ?", arrayOf(songId.toString()))
    }

    fun addToHistory(songId: Int, title: String, artist: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("song_id", songId)
            put("title", title)
            put("artist", artist)
            put("timestamp", System.currentTimeMillis())
        }
        db.insert(TABLE_HISTORY, null, values)
    }
}