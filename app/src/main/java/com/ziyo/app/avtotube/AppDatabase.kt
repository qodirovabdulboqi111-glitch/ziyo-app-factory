package com.ziyo.app.avtotube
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



import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context) : SQLiteOpenHelper(
    context.getDatabasePath("tungi_safir_catalog.db").apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() },
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "tungi_safir.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_TRACKS = "tracks"
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_ARTIST = "artist"
        const val COL_CATEGORY = "category"
        const val COL_IS_FAVORITE = "is_favorite"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_TRACKS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT,
                $COL_ARTIST TEXT,
                $COL_CATEGORY TEXT,
                $COL_IS_FAVORITE INTEGER DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createTable)
        insertInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRACKS")
        onCreate(db)
    }

    private fun insertInitialData(db: SQLiteDatabase) {
        val categories = listOf("O'zbek", "Xorij", "Turk", "Rus", "Sevimlilar")
        val artists = listOf(
            "Botir Zokirov", "Rayhon", "Tarkan", "Sezen Aksu", 
            "Instasamka", "Eminem", "D Billions", "Yulduz Usmonova",
            "Ozodbek Nazarbekov", "Sardor Mamadaliyev", "Nilufar Usmonova",
            "Jahongir Poziljonov", "Munisa Rizayeva", "Shahzoda", "Lola"
        )

        categories.forEach { cat ->
            for (i in 1..40) {
                val artist = artists.random()
                val isFav = if (cat == "Sevimlilar" || i <= 5) 1 else 0
                val query = "INSERT INTO $TABLE_TRACKS ($COL_TITLE, $COL_ARTIST, $COL_CATEGORY, $COL_IS_FAVORITE) VALUES ('Xit Qo''shiq $i', '$artist', '$cat', $isFav)"
                db.execSQL(query)
            }
        }
    }

    fun getTracksByCategory(category: String): List<TrackItem> {
        val list = mutableListOf<TrackItem>()
        val db = readableDatabase
        val query = if (category == "Sevimlilar") {
            "SELECT * FROM $TABLE_TRACKS WHERE $COL_IS_FAVORITE = 1"
        } else {
            "SELECT * FROM $TABLE_TRACKS WHERE $COL_CATEGORY = '$category'"
        }
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    TrackItem(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4) == 1
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateFavorite(id: Int, isFavorite: Boolean) {
        val db = writableDatabase
        val favVal = if (isFavorite) 1 else 0
        db.execSQL("UPDATE $TABLE_TRACKS SET $COL_IS_FAVORITE = $favVal WHERE $COL_ID = $id")
    }
}

data class TrackItem(
    val id: Int,
    val title: String,
    val artist: String,
    val category: String,
    var isFavorite: Boolean
)