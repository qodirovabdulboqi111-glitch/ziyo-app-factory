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
class AppDatabase(ctx: Context) : SQLiteOpenHelper(ctx, "ziyo_data.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE records(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, subtitle TEXT, category TEXT, valueNum REAL, dateStr TEXT)")
    }
    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) { db.execSQL("DROP TABLE IF EXISTS records"); onCreate(db) }
    fun addRecord(title: String, subtitle: String, category: String, valueNum: Double = 0.0, dateStr: String = ""): Long {
        val cv = ContentValues().apply { put("title", title); put("subtitle", subtitle); put("category", category); put("valueNum", valueNum); put("dateStr", dateStr) }
        return writableDatabase.insert("records", null, cv)
    }
    fun getAllRecords(query: String = ""): List<ZiyoRecord> {
        val list = mutableListOf<ZiyoRecord>()
        val c = if (query.isBlank()) readableDatabase.rawQuery("SELECT * FROM records ORDER BY id DESC", null)
                else readableDatabase.rawQuery("SELECT * FROM records WHERE title LIKE ? OR subtitle LIKE ? ORDER BY id DESC", arrayOf("%$query%", "%$query%"))
        while (c.moveToNext()) list.add(ZiyoRecord(c.getLong(0), c.getString(1) ?: "", c.getString(2) ?: "", c.getString(3) ?: "", c.getDouble(4), c.getString(5) ?: ""))
        c.close(); return list
    }
    fun deleteRecord(id: Long) { writableDatabase.delete("records", "id=?", arrayOf(id.toString())) }
    fun seedIfEmpty() {
        if (getAllRecords().isEmpty()) {
            addRecord("Yomg'ir", "Jaloliddin Ahmadaliyev - Yurakni ezuvchi yangi tarona", "O'zbekiston", 4.2, "2026-01-15")
            addRecord("Meniki emas", "Konsta feat. Timur Alixonov - Chuqur ma'noli ijtimoiy trek", "O'zbekiston", 3.5, "2026-02-10")
            addRecord("Aldama", "Shohruhxon - Sho'x va raqsbop hit qo'shiq", "O'zbekiston", 3.8, "2026-03-01")
            addRecord("Janona", "Yulduz Usmonova - Milliy estrada klassikasi", "O'zbekiston", 5.0, "2026-03-10")
            addRecord("Xafa bo'lma, qizaloq", "Doston Ergashev - Dardli sevgi taronasi", "O'zbekiston", 4.0, "2026-01-18")
            addRecord("Kometa", "JONY - Romantik estrada xiti", "Rossiya", 3.4, "2026-02-05")
            addRecord("Poyasok", "MiyaGi & Andy Panda - Chuqur ma'noli hip-hop", "Rossiya", 4.1, "2026-01-22")
            addRecord("Cadillac", "Morgenshtern & Eldzhey - Sho'x va ritmik rep", "Rossiya", 2.9, "2026-02-28")
            addRecord("Shape of You", "Ed Sheeran - Dunyo bo'yicha eng mashhur pop xit", "AQSH", 4.1, "2026-01-12")
            addRecord("Blinding Lights", "The Weeknd - Retro synthwave uslubidagi global hit", "AQSH", 3.7, "2026-02-18")
            addRecord("Mockingbird", "Eminem - Dunyo rap afsonasining eng mashhur treki", "AQSH", 4.3, "2026-02-25")
            addRecord("Aramam", "Ibrahim Tatlises - Afsonaviy turk qo'shig'i", "Turkiya", 4.5, "2026-01-28")
            addRecord("Antidepresan", "Mert Demir & Mabel Matiz - Trenddagi sokin tarona", "Turkiya", 3.9, "2026-02-22")
            addRecord("Seven", "Jungkook feat. Latto - Global Billboard cho'qqisidagi K-Pop", "Koreya", 3.2, "2026-01-30")
            addRecord("Dynamite", "BTS - Quvnoq va energiyaga boy jahon xiti", "Koreya", 3.8, "2026-02-14")
        }
    }
}