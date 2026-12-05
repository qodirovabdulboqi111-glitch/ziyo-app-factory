package com.ziyo.app.ziyostreampro

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val category: String,
    var isFavorite: Boolean
)

class AppDatabase(context: Context) : SQLiteOpenHelper(
    context.getDatabasePath("ziyo_stream.db").apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() },
    DATABASE_NAME, 
    null, 
    DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "ziyo_stream.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_SONGS = "songs"
        const val TABLE_HISTORY = "history"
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
                played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY(song_id) REFERENCES $TABLE_SONGS(id)
            )
        """)

        seedData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SONGS")
        onCreate(db)
    }

    private fun seedData(db: SQLiteDatabase) {
        val categories = listOf("O'zbek", "Xorij", "Turk", "Rus")
        val artists = listOf("Sevara Nazarkhan", "Tarkan", "Eminem", "Polina Gagarina", "Jaloliddin Ahmadaliyev", "Konsta", "Sardor Mamadaliyev", "Nilufar Usmonova")
        
        for (i in 1..200) {
            val cat = categories[(i - 1) % categories.size]
            val art = artists[(i - 1) % artists.size]
            val isFav = if (i % 7 == 0) 1 else 0
            db.execSQL("INSERT INTO $TABLE_SONGS (title, artist, category, isFavorite) VALUES ('Ziyo Track $i', '$art', '$cat', $isFav)")
        }
    }

    fun getSongsByCategory(category: String): List<Song> {
        val list = mutableListOf<Song>()
        val db = readableDatabase
        val query: String
        val args: Array<String>?

        if (category == "Sevimlilar") {
            query = "SELECT * FROM $TABLE_SONGS WHERE isFavorite = 1"
            args = null
        } else if (category == "Tarix") {
            query = """
                SELECT s.id, s.title, s.artist, s.category, s.isFavorite 
                FROM $TABLE_HISTORY h 
                JOIN $TABLE_SONGS s ON h.song_id = s.id 
                ORDER BY h.id DESC
            """
            args = null
        } else {
            query = "SELECT * FROM $TABLE_SONGS WHERE category = ?"
            args = arrayOf(category)
        }
        
        val cursor = db.rawQuery(query, args)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Song(
                        id = cursor.getInt(0),
                        title = cursor.getString(1),
                        artist = cursor.getString(2),
                        category = cursor.getString(3),
                        isFavorite = cursor.getInt(4) == 1
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun toggleFavorite(songId: Int, isFav: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply { 
            put("isFavorite", if (isFav) 1 else 0) 
        }
        db.update(TABLE_SONGS, values, "id = ?", arrayOf(songId.toString()))
    }

    fun addToHistory(songId: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("song_id", songId)
        }
        db.insert(TABLE_HISTORY, null, values)
    }
}