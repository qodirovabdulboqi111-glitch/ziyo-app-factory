package com.ziyo.app.ziyonotes_pro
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
            addRecord("O'zbekiston bo'ylab sayohat rejasi", "Xiva, Buxoro va Samarqandga yillik oilaviy sayohat xarajatlari va manzillar ro'yxati.", "Shaxsiy", 2500000.0, "2026-05-10");
            addRecord("Dasturlash darslari taqvimi", "Kotlin va Jetpack Compose bo'yicha har hafta bajariladigan amaliy vazifalar.", "Ta'lim", 0.0, "2026-03-01");
            addRecord("Uy uchun oziq-ovqat mahsulotlari", "Bozordan xarid qilinishi kerak bo'lgan masalliqlar va ularning taxminiy narxlari.", "Bozor", 450000.0, "2026-02-15");
            addRecord("Mobil ilova g'oyalari", "Sun'iy intellekt yordamida ishlaydigan yangi startap loyihalar konsepsiyasi.", "Biznes", 1200000.0, "2026-06-20");
            addRecord("Kitoblar mutolaasi", "2026-yilda o'qib chiqilishi kerak bo'lgan badiiy va ilmiy kitoblar ro'yxati.", "Shaxsiy", 150000.0, "2026-01-10");
            addRecord("Fitnes va sport mashqlari", "Har kuni bajariladigan ertalabki badantarbiya va yugurish mashqlari rejasi.", "Salomatlik", 0.0, "2026-02-01");
            addRecord("Avtomobil texnik ko'rigi", "Moshina moyini almashtirish, tormoz tizimini tekshirish va sug'urta muddati.", "Transport", 850000.0, "2026-04-12");
            addRecord("Yangi oy uchun byudjet", "Kirim va chiqimlar balansini hisob-kitob qilish hamda jamg'arma rejalari.", "Moliya", 5000000.0, "2026-03-01");
            addRecord("Dasturiy ta'minot litsenziyalari", "Foydalaniladigan IDE, server va bulutli xizmatlar uchun oylik to'lovlar ro'yxati.", "Biznes", 350000.0, "2026-03-05");
            addRecord("Ingliz tili lug'ati", "Yodlanishi kerak bo'lgan IT sohasidagi yangi inglizcha atamalar va iboralar.", "Ta'lim", 0.0, "2026-02-28");
            addRecord("Uy ta'mirlash ishlari", "Oshxona va mehmonxona uchun zarur bo'lgan qurilish materiallari narxlari.", "Uy", 3200000.0, "2026-07-15");
            addRecord("Sovg'alar ro'yxati", "Yaqin qarindoshlarning tug'ilgan kunlari va ular uchun mo'ljallangan sovg'alar.", "Shaxsiy", 600000.0, "2026-04-05");
            addRecord("Tezyordam va dorixona", "Uy sharoitida doim bo'lishi kerak bo'lgan birinchi yordam dorilari.", "Salomatlik", 200000.0, "2026-01-20");
            addRecord("Server zaxira nusxasi (Backup)", "Barcha muhim bazalar va shaxsiy fayllarni bulutga ko'chirish sanalari.", "Texnologiya", 0.0, "2026-02-18");
            addRecord("Dam olish kuni rejalari", "Shanba va yakshanba kunlari oila bilan tabiat qo'yniga chiqish uchun masalliqlar.", "Dam olish", 300000.0, "2026-02-22");
        }
    }
}