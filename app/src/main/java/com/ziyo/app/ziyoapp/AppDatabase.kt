package com.ziyo.app.ziyoapp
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
    context.getDatabasePath(DATABASE_NAME).apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.let {
        it.parentFile?.mkdirs()
        it.absolutePath
    },
    null,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "ziyo_app_database.db"
        private const val DATABASE_VERSION = 1

        // Jadvallar
        const val TABLE_FAVORITES = "favorites"
        const val TABLE_HISTORY = "history"
        const val TABLE_ITEMS = "items"

        // Umumiy ustunlar
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_CATEGORY = "category"
        const val COL_DESCRIPTION = "description"
        const val COL_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createItemsTable = ("CREATE TABLE $TABLE_ITEMS (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT, " +
                "$COL_CATEGORY TEXT, " +
                "$COL_DESCRIPTION TEXT)")

        val createFavoritesTable = ("CREATE TABLE $TABLE_FAVORITES (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT UNIQUE, " +
                "$COL_CATEGORY TEXT, " +
                "$COL_DESCRIPTION TEXT)")

        val createHistoryTable = ("CREATE TABLE $TABLE_HISTORY (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT, " +
                "$COL_TIMESTAMP DATETIME DEFAULT CURRENT_TIMESTAMP)")

        db.execSQL(createItemsTable)
        db.execSQL(createFavoritesTable)
        db.execSQL(createHistoryTable)

        // Boy boshlang'ich ma'lumotlar (35 ta real element, har xil kategoriyalar bo'yicha)
        insertInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ITEMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        onCreate(db)
    }

    private fun insertInitialData(db: SQLiteDatabase) {
        val initialList = listOf(
            // Texnologiya
            Triple("Kotlin Basics", "Texnologiya", "Zamonaviy Android dasturlash tili asoslari."),
            Triple("Jetpack Compose", "Texnologiya", "UI yaratish uchun deklarativ zamonaviy yondashuv."),
            Triple("Room Database", "Texnologiya", "SQLite ustiga qurilgan qulayORM kutubxonasi."),
            Triple("Coroutines", "Texnologiya", "Asinxron va oqimli dasturlash vositasi."),
            Triple("Retrofit Client", "Texnologiya", "Tarmoq so'rovlarini amalga oshirish uchun HTTP mijoz."),
            Triple("MVVM Architecture", "Texnologiya", "Model-View-ViewModel arxitektura namunasi."),
            Triple("Dependency Injection", "Texnologiya", "Hilt va Koin yordamida obyektlarni boshqarish."),
            Triple("Android SDK 34", "Texnologiya", "Eng so'nggi Android platformasi imkoniyatlari."),
            Triple("Git Version Control", "Texnologiya", "Kodlar tarixini saqlash va jamoaviy ishlash."),
            Triple("CI/CD Pipelines", "Texnologiya", "Avtomatlashtirilgan test vadeploy jarayonlari."),

            // Sun'iy Intellekt
            Triple("Machine Learning", "Sun'iy Intellekt", "Kompyuterlarni ma'lumotlar asosida o'qitish."),
            Triple("Neural Networks", "Sun'iy Intellekt", "Inson miyasi ishiga taqlid qiluvchi tarmoqlar."),
            Triple("Natural Language Processing", "Sun'iy Intellekt", "Matnli ma'lumotlarni tahlil qilish va tushunish."),
            Triple("Computer Vision", "Sun'iy Intellekt", "Rasm va videolarni qayta ishlash texnologiyalari."),
            Triple("Large Language Models", "Sun'iy Intellekt", "GPT va boshqa katta til modellari arxitekturasi."),
            Triple("TensorFlow Lite", "Sun'iy Intellekt", "Mobil qurilmalar uchun yengil AI modellari."),
            Triple("PyTorch Mobile", "Sun'iy Intellekt", "Mobil ilovalarda neyron tarmoqlarni ishlatish."),
            Triple("Prompt Engineering", "Sun'iy Intellekt", "AI modellaridan aniq natija olish san'ati."),
            Triple("AI Agents", "Sun'iy Intellekt", "Mustaqil qaror qabul qiluvchi aqlli tizimlar."),
            Triple("Voice Synthesis", "Sun'iy Intellekt", "Matnni tabiiy ovozga o'tkazish texnologiyasi."),

            // Biznes va Motivatsiya
            Triple("Time Management", "Biznes", "Vaqtni samarali taqsimlash va Pomodoro usuli."),
            Triple("Financial Literacy", "Biznes", "Shaxsiy byudjet va investitsiya asoslari."),
            Triple("Startup Mindset", "Biznes", "G'oyadan million dollarlik kompaniya sari."),
            Triple("Public Speaking", "Biznes", "Ommaviy chiqishlar va qo'rquvni yengish."),
            Triple("Leadership Skills", "Biznes", "Jamoani boshqarish va ilhomlantirish sirlari."),
            Triple("Negotiation Tactics", "Biznes", "Muzokaralarda g'alaba qozonish strategiyalari."),
            Triple("Product Management", "Biznes", "Mahsulotni noldan bozorga chiqarish."),
            Triple("Marketing Funnels", "Biznes", "Mijozlarni jalb qilish va saqlab qolish yo'llari."),
            Triple("Remote Work Culture", "Biznes", "Masofaviy jamoalar bilan samarali ishlash."),
            Triple("Emotional Intelligence", "Biznes", "Hissiyotlarni boshqarish va empatiya."),

            // Salomatlik
            Triple("Daily Hydration", "Salomatlik", "Kuniga 2-3 litr toza suv ichish qoidalari."),
            Triple("Quality Sleep", "Salomatlik", "8 soatlik sog'lom uyqu va circadian ritmlar."),
            Triple("Active Stretching", "Salomatlik", "Ertalabki badan tarbiya va qon aylanishi."),
            Triple("Balanced Diet", "Salomatlik", "uglerod, oqsil va yog'larni to'g'ri muvozanatlash."),
            Triple("Mental Detox", "Salomatlik", "Stress va raqamli charchoqdan dam olish.")
        )

        for (item in initialList) {
            val values = ContentValues().apply {
                put(COL_TITLE, item.first)
                put(COL_CATEGORY, item.second)
                put(COL_DESCRIPTION, item.third)
            }
            db.insert(TABLE_ITEMS, null, values)
        }
    }

    // Sevimlilarga qo'shish
    fun addFavorite(title: String, category: String, description: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_TITLE, title)
            put(COL_CATEGORY, category)
            put(COL_DESCRIPTION, description)
        }
        val id = db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        return id != -1L
    }

    // Sevimlilardan o'chirish
    fun removeFavorite(title: String): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_FAVORITES, "$COL_TITLE = ?", arrayOf(title))
    }

    // Tarixga yozish
    fun addHistory(title: String) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_TITLE, title)
        }
        db.insert(TABLE_HISTORY, null, values)
    }

    // Barcha itemlarni olish (Qidiruv va filtr uchun)
    fun getAllItems(): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ITEMS", null)
        
        if (cursor.moveToFirst()) {
            do {
                val map = mapOf(
                    "title" to cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    "category" to cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                    "description" to cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION))
                )
                list.add(map)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}

---
Bro, kod tayyor! Shunchaki nusxalab loyihangga tashla va `.apk` qilib olaver. Yana qanday modul yoki funksiya kerak bo'lsa, darhol ayt!