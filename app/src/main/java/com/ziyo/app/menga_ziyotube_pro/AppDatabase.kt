package com.ziyo.app.menga_ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.content.*
import android.database.sqlite.*
data class ZiyoItem(val id: Long, val title: String, val subtitle: String, val category: String, val amount: Double)
class AppDatabase(ctx: Context) : SQLiteOpenHelper(ctx, "ziyo_sovereign.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) { db.execSQL("CREATE TABLE items(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, subtitle TEXT, category TEXT, amount REAL)") }
    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) { db.execSQL("DROP TABLE IF EXISTS items"); onCreate(db) }
    fun addItem(t: String, s: String, c: String, a: Double = 0.0): Long {
        val cv = ContentValues().apply { put("title", t); put("subtitle", s); put("category", c); put("amount", a) }
        return writableDatabase.insert("items", null, cv)
    }
    fun getItems(q: String = ""): List<ZiyoItem> {
        val l = mutableListOf<ZiyoItem>()
        val c = if (q.isBlank()) readableDatabase.rawQuery("SELECT * FROM items ORDER BY id DESC", null)
                else readableDatabase.rawQuery("SELECT * FROM items WHERE title LIKE ? OR category LIKE ? ORDER BY id DESC", arrayOf("%$q%", "%$q%"))
        while (c.moveToNext()) l.add(ZiyoItem(c.getLong(0), c.getString(1)?:"", c.getString(2)?:"", c.getString(3)?:"", c.getDouble(4)))
        c.close(); return l
    }
    fun deleteItem(id: Long) { writableDatabase.delete("items", "id=?", arrayOf(id.toString())) }
    fun clearAll() { writableDatabase.execSQL("DELETE FROM items") }
    fun seedIfEmpty() { if (getItems().isEmpty()) {
        addItem("Namuna", "Tayyor yozuv", "Asosiy", 1.0)
    }}
}