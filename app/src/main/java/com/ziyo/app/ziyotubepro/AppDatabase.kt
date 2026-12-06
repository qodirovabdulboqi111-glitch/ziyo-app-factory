package com.ziyo.app.ziyotubepro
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
            addRecord("Dasturlashni noldan o'rganish: 2026 yo'l xaritasi", "IT sohasiga kirish, to'g'ri yo'nalish tanlash va dastlabki amaliy qadamlar bo'yicha to'liq qo'llanma.", "Ta'lim", 45.2, "2026-12-06")
            addRecord("Sun'iy intellekt kelajagi: Yangi imkoniyatlar", "Zamonaviy AI texnologiyalari kundalik turmush va raqamli kasblarni qanday o'zgartirayotgani tahlili.", "Texnologiya", 28.0, "2026-12-05")
            addRecord("O'zbekistonning so'lim go'shalari: Zomin tog'lari", "Tabiat bag'riga sayohat, maftunkor manzaralar va dam olish maskanlari bo'ylab video-ekskursiya.", "Sayohat", 18.5, "2026-12-04")
            addRecord("Samarali vaqt boshqaruvi sirlari", "Kuningizni to'g'ri rejalashtirish va chalg'ituvchi omillarni bartaraf etish orqali unumdorlikni oshirish.", "Rivojlanish", 15.0, "2026-12-03")
            addRecord("Maftunkor milliy taomlar: Haqiqiy palov siri", "Choyxona palovining barcha nozik jihatlari, go'shtni yumshoq pishirish va ziravorlar mutanosibligi.", "Pazandachilik", 32.4, "2026-12-02")
            addRecord("Ingliz tili so'zlashuvini tezkor o'rganish", "Kundalik muloqotda eng ko'p qo'llanuvchi 100 ta ibora va ularning to'g'ri talaffuz mashqlari.", "Ta'lim", 22.0, "2026-12-01")
            addRecord("Kiberxavfsizlik asoslari: Ma'lumotlarni asrash", "Parollar xavfsizligi, fishing hujumlari va internet tarmog'ida shaxsiy ma'lumotlarni himoyalash.", "Texnologiya", 19.3, "2026-11-30")
            addRecord("Ertalabki 15 daqiqalik yengil badantarbiya", "Kun bo'yi tetik va baquvvat yurish uchun mo'ljallangan qulay kardio va cho'zilish mashqlari.", "Sport", 15.0, "2026-11-29")
            addRecord("Moliyaviy erkinlik: Jamg'arish va investitsiya", "Oylik byudjetni samarali taqsimlash, ortiqcha xarajatlarni qisqartirish va passiv daromad manbalari.", "Biznes", 36.8, "2026-11-28")
            addRecord("Avtomobil tanlash sharhi: Zamonaviy gibridlar", "Yoqilg'i tejamkorligi va qulaylik bo'yicha eng ommabop gibrid modellar solishtiruvi va xulosalar.", "Avto", 25.5, "2026-11-27")
            addRecord("Diqqatni jamlash san'ati: Chuqur ishlash qoidalari", "Ish jarayonida diqqatni sochilmasdan bir nuqtaga yo'naltirish va charchoqni kamaytirish usullari.", "Rivojlanish", 21.0, "2026-11-26")
            addRecord("Koinot sirlari: Jeyms Uebb yangi fotosuratlari", "Yangi topilgan galaktikalar, qora tuynuklar va yulduzlar paydo bo'lish jarayoni haqida ma'lumotlar.", "Ilm-fan", 40.5, "2026-11-25")
            addRecord("Mobil fotografiya: Telefonda sifatli rasm olish", "Yorug'lik manbalari, to'g'ri kompozitsiya va smartfon kamerasida professional tahrir qilish.", "Ijod", 17.2, "2026-11-24")
            addRecord("Tinchlantiruvchi milliy kuylar to'plami", "O'qish, ishlash va hordiq chiqarish jarayonida xotirjamlik bag'ishlovchi ohanglar.", "Musiqa", 60.0, "2026-11-23")
            addRecord("Startup ochish yo'riqnomasi: G'oyadan sotuvgacha", "Bozorni tahlil qilish, jamoa shakllantirish va minimal ishchi mahsulot (MVP) yaratish qadamlari.", "Biznes", 50.0, "2026-11-22")
        }
    }
}