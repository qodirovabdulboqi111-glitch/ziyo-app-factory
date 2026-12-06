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
        addItem("O'zbekiston 24 Jonli Efir", "Mamlakatimizdagi eng so'nggi yangiliklar va tahliliy ko'rsatuvlar.", "Yangiliklar", 15.4);
        addItem("Sevimli TV HD - Jonli Efir", "Sevimli seriallar, ko'ngilochar shoular va eksklyuziv loyihalar.", "Ko'ngilochar", 22.1);
        addItem("Zo'r TV - Milliy Telekanal", "Eng qiziqarli ko'rsatuvlar, kliplar va o'zbekcha filmlar makoni.", "Ko'ngilochar", 31.0);
        addItem("Yulduz Usmonova - Konsert 2023", "O'zbekiston xalq artisti Yulduz Usmonovaning jonli ijodiy kechasi.", "Musiqa", 125.6);
        addItem("Ozodbek Nazarbekov - Saralangan qo'shiqlar", "O'lmas taronalar va xalq sevgan milliy qo'shiqlar to'plami.", "Musiqa", 54.2);
        addItem("Shahzoda - Hit taronalar medlisi", "Pop yulduzining eng sara va dinamik video kliplari.", "Musiqa", 45.8);
        addItem("Tohir Sodiqov va 'Bolalar' guruhi", "Afsonaviy guruhning barcha davrlardagi eng mashhur hitlari.", "Musiqa", 89.3);
        addItem("Rayhon - Yurak urishi (Albomi)", "Yangi va esda qolarli taronalar, zamonaviy klip premyeralari.", "Musiqa", 38.4);
        addItem("Konsta - Rap va Realizm (Podkast)", "O'zbek rapiosining yetakchisi bilan samimiy va chuqur suhbat.", "Podkast", 76.2);
        addItem("Abror Alijonov - Ilmiy suhbatlar", "Diniy-ma'rifiy mavzularda hayotiy va foydali maslahatlar.", "Ma'rifat", 110.5);
        addItem("Aziz Rahimov - Dasturlashni 0 dan o'rganish", "Python va JavaScript bo'yicha mukammal o'zbekcha darslik.", "Ta'lim", 145.0);
        addItem("IT Park Uzbekistan - Kelajak kasblari", "Startaplar, frilanserlik va IT olamidagi so'nggi yangiliklar.", "Texnologiya", 42.1);
        addItem("Shavkat Mirziyoyev - Muhim yig'ilishlar", "Davlatimiz rahbarining iqtisodiy va ijtimoiy qarorlari.", "Siyosat", 67.4);
        addItem("Milliy Taomlar - O'zbek Palovi sirlari", "Toshkentcha to'y oshi tayyorlashning professional usullari.", "Oshxona", 28.9);
        addItem("Nonvoychi Ustoz - Tandir sirlari", "Uy sharoitida yumshoq va mazali non yopish texnologiyasi.", "Oshxona", 19.3);
        addItem("Super Sport Uz - Chempionlar Ligasi", "Yevropa futbolidagi eng sara gollar va tahlillar.", "Sport", 51.7);
        addItem("O'zbekiston Milliy Terma Jamoasi", "Jahon chempionati saralash o'yinlari va eng yorqin lahzalar.", "Sport", 88.2);
        addItem("UFC Uzbekistan - Mahmud Muradov", "Mundan tashqari jang san'atlari va hamyurtlarimiz g'alabalari.", "Sport", 64.0);
        addItem("Buxoro Tarixi - Qadimiy Sharq gavhari", "O'rta Osiyoning afsonaviy shahri haqida sirli faktlar.", "Tarix", 35.6);
        addItem("Samarqand Registri - Abadiy Go'zallik", "Temuriylar davri me'morchiligi va uning sir-asrorlari.", "Tarix", 41.25);
        addItem("Xiva - Ichan Qalqa muzey shahri", "Ochiq osmon ostidagi qadimiy shahar bo'ylab sayohat.", "Tarix", 33.1);
        addItem("Qiziqarlik Faktlar - Dunyo bo'ylab", "Siz bilmagan eng hayratlanarli ilmiy va tarixiy faktlar.", "Fan", 22.4);
        addItem("Kosmos Sirli Olami - Jeyms Vebb Teleskopi", "Koinotning cheksiz kengliklari va yangi kashfiyotlar.", "Fan", 59.8);
        addItem("Sun'iy Intellekt Kelajagi - ChatGPT va Insoniyat", "AI bizning hayotimizni qanday o'zgartirmoqda?", "Texnologiya", 71.3);
        addItem("English with Diyor - Ingliz tilini tez o'rganing", "0 dan boshlab ravon gapirish sirlari va grammatika.", "Ta'lim", 94.6);
        addItem("Rus tili 16 soatda - Professional kurs", "Tezkor usulda rus tilida erkin muloqot qilishni o'rganing.", "Ta'lim", 120.0);
        addItem("Koreys Tili - TOPIK imtihoniga tayyorgarlik", "Koreyada o'qish va ishlash istagida bo'lganlar uchun maxsus dars.", "Ta'lim", 85.4);
        addItem("Qiziqarlik Multfilmlar - Bolajonlar uchun", "O'zbek tiliga tarjima qilingan eng sara animatsion filmlar.", "Multfilm", 49.0);
        addItem("Masha va Ayiq - O'zbek tilida", "Barcha bolalarning sevimli multserialining yangi qismlari.", "Multfilm", 15.2);
        addItem("Tom va Jeri - Klassik sarguzashtlar", "Kulgili va quvnoq multfilm epizodlari to'plami.", "Multfilm", 24.8);
        addItem("O'zbekiston Tabiyati - Qo'riqxonalar", "Tyan-Shan tog'lari va Qizilqum sahrosining betakror manzaralari.", "Tabiat", 39.7);
        addItem("Dunyo Mo'jizalari - Sayohat Vlog", "Parij, Tokio va Nyu-York bo'ylab qiziqarli sayohatlar.", "Sayohat", 102.1);
        addItem("Samarqand Nonushtasi - Milliy retseptlar", "Tonggi kayfiyat va mazali taomlar tayyorlash jarayoni.", "Oshxona", 14.5);
        addItem("Kitobxonlik Klubi - 'O'tkan kunlar' tahlili", "Abdulla Qodiriyning o'lmas asari bo'yicha muhokama.", "Adabiyot", 63.9);
        addItem("Alisher Navoiy G'azallari sharhi", "Mumtoz adabiyotimiz durdonalari va ularning ma'nosi.", "Adabiyot", 47.3);
        addItem("Biznes va Motivatsiya - Muvaffaqiyat siri", "Boylik, vaqtni boshqarish va shaxsiy rivojlanish qoidalari.", "Biznes", 81.0);
        addItem("Marketing Darslari - SMM va Target 2024", "Ijtimoiy tarmoqlarda biznesni qanday qilib daromadli qilish mumkin?", "Biznes", 95.2);
        addItem("Kriptovalyuta va Treyding Asoslari", "Bitcoin, Blokcheyn va moliyaviy savodxonlik darslari.", "Moliyaviy", 134.5);
        addItem("Psixologiya va Ichki Xotirjamlik", "Stressni yengish va depressiyadan chiqish yo'llari.", "Psixologiya", 58.6);
        addItem("Menga ZiyoTube Pro - Xush Kelibsiz!", "Ilovaning imkoniyatlari, yangi funksiyalar va foydalanish qo'llanmasi.", "Maxsus", 10.0);
    }}
}