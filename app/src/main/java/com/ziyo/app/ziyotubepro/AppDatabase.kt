package com.ziyo.app.ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.content.*
import android.database.sqlite.*
data class ZiyoRecord(val id: Long, val title: String, val subtitle: String, val category: String, val valueNum: Double, val dateStr: String)
class AppDatabase(ctx: Context) : SQLiteOpenHelper(ctx, "ziyotube.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) { db.execSQL("CREATE TABLE records(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, subtitle TEXT, category TEXT, valueNum REAL, dateStr TEXT)") }
    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) { db.execSQL("DROP TABLE IF EXISTS records"); onCreate(db) }
    fun addRecord(t: String, s: String, c: String, v: Double = 0.0, d: String = ""): Long {
        val cv = ContentValues().apply { put("title", t); put("subtitle", s); put("category", c); put("valueNum", v); put("dateStr", d) }
        return writableDatabase.insert("records", null, cv)
    }
    fun getAllRecords(q: String = ""): List<ZiyoRecord> {
        val l = mutableListOf<ZiyoRecord>()
        val c = readableDatabase.rawQuery("SELECT * FROM records ORDER BY id DESC", null)
        while (c.moveToNext()) l.add(ZiyoRecord(c.getLong(0), c.getString(1)?:"", c.getString(2)?:"", c.getString(3)?:"", c.getDouble(4), c.getString(5)?:""))
        c.close(); return l
    }
    fun deleteRecord(id: Long) { writableDatabase.delete("records", "id=?", arrayOf(id.toString())) }
    fun seedIfEmpty() { if (getAllRecords().isEmpty()) {
        addRecord("O'zbekiston Top 50", "Yulduz, Shohruhxon, Munisa, Konsta", "O'zbekiston")
        addRecord("Rossiya Top 50", "Miyagi, Macan, Anna Asti, Jony", "Rossiya")
        addRecord("AQSH Top 50", "The Weeknd, Drake, Eminem, Taylor Swift", "AQSH")
        addRecord("Turkiya Top 50", "Tarkan, Semicenk, Zeynep Bastik", "Turkiya")
        addRecord("Koreya K-Pop Top 50", "BTS, BLACKPINK, Stray Kids", "Koreya")
        addRecord("Milliy va Estrada Top 50", "Ozodbek, Botir Qodirov, Jahongir", "Estrada")
        addRecord("Hip-Hop va Rap Top 50", "Konsta, Shokir, Massa, Eminem", "Rap")
    }}
}