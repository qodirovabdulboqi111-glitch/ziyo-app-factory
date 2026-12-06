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
            addRecord("Yomg'ir", "Shohruhxon ijrosidagi sokin va ommabop tarona", "O'zbek Pop", 4.25, "2026-12-06");
            addRecord("Aldangan yurak", "Toxir Sodiqov va Bolalar guruhining xit qo'shig'i", "Retro Pop", 3.50, "2026-12-06");
            addRecord("Bilmaysan", "Konsta ijrosidagi zamonaviy ma'noli hip-hop trek", "O'zbek Rap", 3.15, "2026-12-06");
            addRecord("Go'zalim", "Xamdam Sobirov kuylagan lirik va ritmik musiqa", "Milliy Estrada", 3.40, "2026-12-06");
            addRecord("Bevafo", "Ozodbek Nazarbekovning klassik milliy estradasi", "Milliy Estrada", 4.10, "2026-12-06");
            addRecord("Yurak", "Munisa Rizayeva ijrosidagi dinamik raqsbop qo'shiq", "Dance Pop", 3.30, "2026-12-06");
            addRecord("Oq kabutarlar", "Rayhon ijrosidagi romantik va mashhur kompozitsiya", "O'zbek Pop", 3.45, "2026-12-06");
            addRecord("Men shu yerdaman", "Jaloliddin Ahmadaliyevning mashhur xalqona taronasi", "Folk Pop", 3.55, "2026-12-06");
            addRecord("Sevgi qissasi", "Sevara Nazirxon ijrosidagi lirik va teran vokal asari", "Acoustic Pop", 4.50, "2026-12-06");
            addRecord("Dengiz", "Ulug'bek Rahmatullayevning mashhur sokin qo'shig'i", "O'zbek Pop", 4.05, "2026-12-06");
            addRecord("Boricha sev", "Doston Ergashev ijrosidagi hit lirik taronalardan biri", "Milliy Estrada", 3.20, "2026-12-06");
            addRecord("Sening ko'zlaring", "Massa tomonidan kuylangan zamonaviy shahar musiqasi", "Hip-Hop", 2.50, "2026-12-06");
            addRecord("Jonim mening", "Yulduz Usmonovaning mashhur va jo'shqin klassikasi", "Klassik Estrada", 4.30, "2026-12-06");
            addRecord("Eski shahar", "Sahar guruhining afsonaviy rok yo'nalishidagi asari", "O'zbek Rock", 3.40, "2026-12-06");
            addRecord("Unutma", "Tohir Usmonov ijrosidagi sokin va his-tuyg'ularga boy qo'shiq", "Lirik Pop", 3.50, "2026-12-06");
        }
    }
}