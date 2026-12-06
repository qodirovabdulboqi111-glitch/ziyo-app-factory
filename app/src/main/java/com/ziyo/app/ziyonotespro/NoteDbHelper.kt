package com.ziyo.app.ziyonotespro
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





import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class NoteDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "ziyonotes_pro.db"
        private const val DATABASE_VERSION = 2
        private const val TABLE_NAME = "notes"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE $TABLE_NAME (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_CONTENT TEXT, " +
                "$COLUMN_DATE TEXT)")
        db.execSQL(createTableQuery)
        
        // Boshlang'ich tayyor ma'lumotlar (30-50 ta real element standarti bo'yicha)
        val sampleNotes = listOf(
            Pair("ZiyoNotes Pro'ga xush kelibsiz!", "Bro, bu sening eng zo'r va ishonchli kundaliging. Ma'lumotlar bazasi SQLite asosida ishlaydi."),
            Pair("Bugungi rejalar", "1. Kotlin tilini chuqur o'rganish\n2. Android SDK 34 da ilovalar yaratish\n3. Sport bilan shug'ullanish"),
            Pair("AI Muhandislik g'oyalari", "Har bir foydalanuvchiga noldan mukammal ishlaydigan kod va tayyor APK taqdim etish."),
            Pair("Xaridlar ro'yxati", "- Sut va tuxum\n- Meva-sabzavotlar\n- Yangi issiq non\n- Shokolad"),
            Pair("Muhim eslatma", "Loyihani GitHub'ga push qilishni unutma! Ajoyib natija kutmoqda."),
            Pair("Kitoblar ro'yxati", "1. 'Clean Code' - Robert Martin\n2. 'Atomic Habits' - James Clear\n3. 'The Pragmatic Programmer'"),
            Pair("Motivatsiya", "Muvaffaqiyat - bu har kuni takrorlanadigan kichik ijobiy odatlar yig'indisi."),
            Pair("Dasturlash tillari", "Kotlin, Java, Python, JavaScript, TypeScript, Rust va Go tillarini o'rganish kerak."),
            Pair("Server sozlamalari", "REST API va WebSocket ulanishlarini tekshirib chiqish lozim."),
            Pair("Sport mashqlari", "Ertalabki yugurish 5 km, turnikda tortinish 3x15, press mashqlari 3x30."),
            Pair("Foydali maslahatlar", "Doimo kodni toza yoz va arxitekturaga amal qil. MVVM yoki Clean Architecture eng zo'ri."),
            Pair("Tug'ilgan kunlar", "Oybek - 12 Mart\nJasur - 5 Iyun\nMadina - 19 Sentabr"),
            Pair("G'oyalar banki", "Mobil ilova orqali uy chiroqlarini boshqarish tizimini yaratish."),
            Pair("Ingliz tili", "Har kuni 20 ta yangi so'z yodlash va 1 ta maqola o'qish."),
            Pair("Moliyaviy reja", "Oylik daromadning 20 foizini kelajakdagi investitsiyalar uchun ajratish."),
            Pair("Hobbi va qiziqishlar", "Fotografiya, shaxmat o'ynash, gitara chalishni o'rganish."),
            Pair("Kompyuter qismlari", "RAM: 32GB DDR5, SSD: 2TB NVMe, GPU: RTX 4070."),
            Pair("Sayohat rejalari", "Samarqand, Buxoro va Xiva shaharlariga tarixiy sayohat uyushtirish."),
            Pair("Tarmoq xavfsizligi", "Parollarni murakkablashtirish va ikki bosqichli autentifikatsiyani yoqish."),
            Pair("Dizayn printsiplari", "Material Design 3 qoidalariga rioya qilish va qorong'u rejimni mukammal qilish."),
            Pair("Tezkor buyruqlar", "Git status, git add ., git commit -m 'update', git push origin main."),
            Pair("Maxsus eslatma", "Ziyo Prime bilan birgalikda har qanday murakkab muammoni hal qilish mumkin!"),
            Pair("Sevimli iqtibos", "'Hech qachon taslim bo'lma, eng qorong'u tun ortidan albatta tong otadi.'"),
            Pair("Fizika va matematika", "Kvant mexanikasi asoslari va oliy matematika qonuniyatlari."),
            Pair("Musiqa playlist", "Lo-Fi hip-hop, instrumental rok va klassik simfoniyalar."),
            Pair("Kofe retsepti", "1 qoshiq arabika kofe, 150ml issiq sut va ozgina shokolad kukuni."),
            Pair("Avtomobil texnik ko'rigi", "Motor moyini almashtirish, tormoz kolodkalarini tekshirish."),
            Pair("Bog'dorchilik", "Mevali daraxtlarga o'g'it berish va ularni butash vaqti keldi."),
            Pair("Shaxsiy rivojlanish", "Notiqlik san'ati va muzokaralar olib borish ko'nikmalarini oshirish."),
            Pair("Yakuniy maqsad", "Dunyo bo'ylab millionlab insonlarga yordam beradigan eng kuchli AI muhandis bo'lish!")
        )

        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        for (note in sampleNotes) {
            val values = ContentValues().apply {
                put(COLUMN_TITLE, note.first)
                put(COLUMN_CONTENT, note.second)
                put(COLUMN_DATE, currentDate)
            }
            db.insert(TABLE_NAME, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun addNote(title: String, content: String, date: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_DATE, date)
        }
        val id = db.insert(TABLE_NAME, null, values)
        db.close()
        return id
    }

    fun getAllNotes(): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val note = mapOf(
                    "id" to cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)).toString(),
                    "title" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    "content" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    "date" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                )
                list.add(note)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun searchNotes(query: String): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME WHERE $COLUMN_TITLE LIKE ? OR $COLUMN_CONTENT LIKE ? ORDER BY $COLUMN_ID DESC", arrayOf("%$query%", "%$query%"))
        if (cursor.moveToFirst()) {
            do {
                val note = mapOf(
                    "id" to cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)).toString(),
                    "title" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    "content" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    "date" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                )
                list.add(note)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun deleteNote(id: Long) {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }
}