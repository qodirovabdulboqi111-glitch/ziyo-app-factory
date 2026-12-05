package com.ziyo.app.avtomutube

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class FavoriteItem(val id: Long, val title: String, val queryUrl: String, val category: String)

class AppDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ziyostream.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_FAVORITES = "favorites"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_URL = "url"
        private const val COL_CATEGORY = "category"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_FAVORITES (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT, " +
                "$COL_URL TEXT, " +
                "$COL_CATEGORY TEXT)"
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        onCreate(db)
    }

    fun addFavorite(title: String, url: String, category: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TITLE, title)
            put(COL_URL, url)
            put(COL_CATEGORY, category)
        }
        return db.insert(TABLE_FAVORITES, null, values)
    }

    fun removeFavorite(url: String) {
        val db = writableDatabase
        db.delete(TABLE_FAVORITES, "$COL_URL = ?", arrayOf(url))
    }

    fun isFavorite(url: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(TABLE_FAVORITES, arrayOf(COL_ID), "$COL_URL = ?", arrayOf(url), null, null, null)
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    fun getAllFavorites(): List<FavoriteItem> {
        val list = mutableListOf<FavoriteItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_FAVORITES ORDER BY $COL_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE))
                val url = cursor.getString(cursor.getColumnIndexOrThrow(COL_URL))
                val cat = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY))
                list.add(FavoriteItem(id, title, url, cat))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}