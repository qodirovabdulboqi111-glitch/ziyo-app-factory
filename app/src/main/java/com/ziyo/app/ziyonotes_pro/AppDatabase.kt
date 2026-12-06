package com.ziyo.app.ziyonotes_pro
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
            addRecord("Dasturlash asoslari", "Kotlin va Java tillarini o'rganish bo'yicha boshlang'ich reja va eslatmalar.", "Ta'lim", 0.0, "2026-12-01");
            addRecord("Kunlik rejalar", "Bugungi bajarilishi kerak bo'lgan muhim vazifalar ro'yxati.", "Shaxsiy", 0.0, "2026-12-02");
            addRecord("Sun'iy intellekt", "AI muhandisligi va neyrotarmoqlar bo'yicha qiziqarli g'oyalar.", "Texnologiya", 0.0, "2026-12-03");
            addRecord("Biznes g'oyalar", "IT sohasida o'z стартапиmni boshlash uchun qadamlar.", "Biznes", 1500000.0, "2026-12-04");
            addRecord("Kitoblar ro'yxati", "Kelgusi oyda o'qib chiqilishi kerak bo'lgan badiiy va ilmiy kitoblar.", "Mutolaa", 120000.0, "2026-12-05");
            addRecord("Sport mashqlari", "Har kuni ertalab bajariladigan fitness va jismoniy tarbiya majmui.", "Salomatlik", 0.0, "2026-12-06");
            addRecord("Moliya hisobi", "Oylik daromadlar va xarajatlar taqsimoti, tejalgan mablag'lar.", "Moliya", 450000.0, "2026-12-06");
            addRecord("Loyihalar arxitekturasi", "Android ilovalari uchun eng yaxshi dizayn naqshlari va toza kod tamoyillari.", "Dasturlash", 0.0, "2026-12-06");
            addRecord("Ingliz tili so'zlari", "Har kuni yodlanishi kerak bo'lgan yangi akademik va biznes so'zlar.", "Ta'lim", 0.0, "2026-12-06");
            addRecord("Oshxona masalliqlari", "Dam olish kunida tayyorlanadigan milliy taomlar ro'yxati.", "Uy", 85000.0, "2026-12-06");
            addRecord("Sayohat rejalari", "Yozgi ta'tilda Samarqand va Buxoroga sayohat uyushtirish.", "Sayohat", 2500000.0, "2026-12-06");
            addRecord("Sovg'alar ro'yxati", "Yaqinlar uchun tug'ilgan kunga olinadigan sovg'alar g'oyasi.", "Shaxsiy", 300000.0, "2026-12-06");
            addRecord("Server sozlamalari", "Linux VPS serverida Docker va Nginx ni to'g'ri sozlash bo'yicha qo'llanma.", "Texnologiya", 0.0, "2026-12-06");
            addRecord("Musiqaakkordlari", "Gitarada chalinadigan yangi o'zbekcha qo'shiqlar akkordlari.", X, 0.0, "2026-12-06");
            addRecord("G'oyalar banki", "Kelajakda amalga oshiriladigan global loyihalar va innovatsiyalar.", "Biznes", 10000000.0, "2026-12-06");
        }
    }
}