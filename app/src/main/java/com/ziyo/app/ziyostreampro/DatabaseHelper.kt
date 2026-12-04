```kotlin
package com.ziyo.app.ziyostreampro

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ziyo_stream.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE favorites (id INTEGER PRIMARY KEY AUTOINCREMENT, video_id TEXT, title TEXT, artist TEXT, thumbnail TEXT)")
        db.execSQL("CREATE TABLE artists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, country TEXT, is_selected INTEGER DEFAULT 0)")
        
        // Dastlabki xonandalar
        val initialArtists = arrayOf(
            Triple("Sherali Jo'rayev", "UZ", 0),
            Triple("Tarkan", "TR", 0),
            Triple("Jony", "RU", 0),
            Triple("The Weeknd", "Xorij", 0)
        )
        initialArtists.forEach { (name, country, fav) ->
            db.execSQL("INSERT INTO artists (name, country, is_selected) VALUES ('$name', '$country', $fav)")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {}

    fun addFavorite(videoId: String, title: String, artist: String, thumb: String) {
        val values = ContentValues().apply {
            put("video_id", videoId); put("title", title); put("artist", artist); put("thumbnail", thumb)
        }
        writableDatabase.insert("favorites", null, values)
    }

    fun getFavorites(): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM favorites", null)
        while (cursor.moveToNext()) {
            list.add(mapOf("id" to cursor.getString(1), "title" to cursor.getString(2)))
        }
        cursor.close()
        return list
    }
}
```