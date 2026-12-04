```kotlin
package com.ziyo.app.ziyostreampro

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ziyostream.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE favorites (id INTEGER PRIMARY KEY AUTOINCREMENT, videoId TEXT, title TEXT, artist TEXT, thumbnail TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS favorites")
        onCreate(db)
    }

    fun addFavorite(item: VideoItem) {
        val db = writableDatabase
        val v = ContentValues().apply {
            put("videoId", item.videoId)
            put("title", item.title)
            put("artist", item.artist)
            put("thumbnail", item.thumbnail)
        }
        db.insert("favorites", null, v)
    }

    fun isFavorite(videoId: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM favorites WHERE videoId = ?", arrayOf(videoId))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }
}
```

---

###