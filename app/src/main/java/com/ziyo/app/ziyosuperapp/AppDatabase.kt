package com.ziyo.app.ziyosuperapp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File

class AppDatabase private constructor(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "ziyostream_sapphire.db"
        private const val DATABASE_VERSION = 2

        // Sevimlilar jadvali
        const val TABLE_FAVORITES = "favorites"
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_ARTIST = "artist"
        const val COL_URL = "url"
        const val COL_CATEGORY = "category"
        const val COL_TIMESTAMP = "timestamp"

        // Tarix jadvali
        const val TABLE_HISTORY = "history"
        const val COL_HIST_ID = "id"
        const val COL_HIST_TITLE = "title"
        const val COL_HIST_ARTIST = "artist"
        const val COL_HIST_URL = "url"
        const val COL_HIST_CATEGORY = "category"
        const val COL_HIST_TIMESTAMP = "timestamp"

        // Maxsus xonandalar jadvali
        const val TABLE_CUSTOM_SINGERS = "custom_singers"
        const val COL_SINGER_NAME = "name"
        const val COL_SINGER_CATEGORY = "cat_key"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                context.getDatabasePath(DATABASE_NAME).apply { parentFile?.mkdirs() }.apply {
                    parentFile?.mkdirs()
                }
                val instance = AppDatabase(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }

        // =========================================================================
        // HAR BIR KATEGORIYA UCHUN BOY VA TO'LIQ TAYYOR RO'YXATLAR (30-50 TA ELEMENT)
        // =========================================================================

        val UZBEK_SONGS = listOf(
            SongItem("Munojot", "Sherali Jo'rayev", "Sherali Jo'rayev Munojot", "O'zbek"),
            SongItem("Karvon", "Sherali Jo'rayev", "Sherali Jo'rayev Karvon", "O'zbek"),
            SongItem("O'zbekiston", "Sherali Jo'rayev", "Sherali Jo'rayev Ozbekiston", "O'zbek"),
            SongItem("Gulbadam", "Sherali Jo'rayev", "Sherali Jo'rayev Gulbadam", "O'zbek"),
            SongItem("Holimga Boq", "Ozoda Nursaidova", "Ozoda Nursaidova Holimga boq", "O'zbek"),
            SongItem("Alamlar", "Ozoda Nursaidova", "Ozoda Nursaidova Alamlar", "O'zbek"),
            SongItem("Ketma", "Ozoda Nursaidova", "Ozoda Nursaidova Ketma", "O'zbek"),
            SongItem("Yomg'irlar", "Botir Qodirov", "Botir Qodirov Yomgirlar", "O'zbek"),
            SongItem("Seni O'ylayman", "Botir Qodirov", "Botir Qodirov Seni oylayman", "O'zbek"),
            SongItem("Adashdim", "Botir Qodirov", "Botir Qodirov Adashdim", "O'zbek"),
            SongItem("Men Seni Sevaman", "Yulduz Usmonova", "Yulduz Usmonova Men seni sevaman", "O'zbek"),
            SongItem("Muhabbat", "Yulduz Usmonova", "Yulduz Usmonova Muhabbat", "O'zbek"),
            SongItem("Dardi Bedavoman", "Yulduz Usmonova", "Yulduz Usmonova Dardi bedavoman", "O'zbek"),
            SongItem("Aldama", "Shohruhxon", "Shohruhxon Aldama", "O'zbek"),
            SongItem("Yig'lama Muhabbat", "Shohruhxon", "Shohruhxon Yiglama muhabbat", "O'zbek"),
            SongItem("Yurak", "Shohruhxon", "Shohruhxon Yurak", "O'zbek"),
            SongItem("Yuragimdan Urding", "Jaloliddin Ahmadaliyev", "Jaloliddin Ahmadaliyev Yuragimdan urding", "O'zbek"),
            SongItem("Janona", "Jaloliddin Ahmadaliyev", "Jaloliddin Ahmadaliyev Janona", "O'zbek"),
            SongItem("Charchadim ona", "Jaloliddin Ahmadaliyev", "Jaloliddin Ahmadaliyev Charchadim ona", "O'zbek"),
            SongItem("Yorim Bo'l", "Munisa Rizayeva", "Munisa Rizayeva Yorim bol", "O'zbek"),
            SongItem("Yetmadimi", "Munisa Rizayeva", "Munisa Rizayeva Yetmadimi", "O'zbek"),
            SongItem("Ayna", "Munisa Rizayeva", "Munisa Rizayeva Ayna", "O'zbek"),
            SongItem("Bilmaysan", "Ulug'bek Rahmatullayev", "Ulugbek Rahmatullayev Bilmaysan", "O'zbek"),
            SongItem("Qirmizi Olma", "Ulug'bek Rahmatullayev", "Ulugbek Rahmatullayev Qirmizi olma", "O'zbek"),
            SongItem("Bemor", "Rayhon", "Rayhon Bemor", "O'zbek"),
            SongItem("Yurak Ur ur", "Rayhon", "Rayhon Yurak ur ur", "O'zbek"),
            SongItem("Keragimsan", "Shahzoda", "Shahzoda Keragimsan", "O'zbek"),
            SongItem("Tilayman", "Shahzoda", "Shahzoda Tilayman", "O'zbek"),
            SongItem("Maktabimda", "Hamdam Sobirov", "Hamdam Sobirov Maktabimda", "O'zbek"),
            SongItem("Tentakcham", "Hamdam Sobirov", "Hamdam Sobirov Tentakcham", "O'zbek"),
            SongItem("Odamlar Nima Deydi", "Konsta", "Konsta Odamlar nima deydi", "O'zbek"),
            SongItem("Poytaxt", "Konsta", "Konsta Poytaxt", "O'zbek"),
            SongItem("Gulim", "Tohir Sodiqov", "Tohir Sodiqov Gulim", "O'zbek"),
            SongItem("Sen Ketgan Kuni", "Tohir Sodiqov", "Tohir Sodiqov Sen ketgan kuni", "O'zbek"),
            SongItem("Sevgi Bahori", "Sevara Nazrxon", "Sevara Nazrxon Sevgi bahori", "O'zbek"),
            SongItem("Ulug'imsan Vatanim", "Sevara Nazrxon", "Sevara Nazrxon Ulugimsan Vatanim", "O'zbek"),
            SongItem("Majnuntol", "G'ulomjon Yoqubov", "Gulomjon Yoqubov Majnuntol", "O'zbek"),
            SongItem("Otamga Raqib Bo'lma", "G'ulomjon Yoqubov", "Gulomjon Yoqubov Otamga raqib bolma", "O'zbek"),
            SongItem("Kechalar", "Setora", "Setora guruhi Kechalar", "O'zbek"),
            SongItem("Sen Bo'lmasang Yonimda", "Setora", "Setora Sen bolmasang yonimda", "O'zbek")
        )

        val FOREIGN_SONGS = listOf(
            SongItem("Blinding Lights", "The Weeknd", "The Weeknd Blinding Lights official audio", "Xorij"),
            SongItem("Save Your Tears", "The Weeknd", "The Weeknd Save Your Tears", "Xorij"),
            SongItem("Starboy", "The Weeknd", "The Weeknd Starboy audio", "Xorij"),
            SongItem("Levitating", "Dua Lipa", "Dua Lipa Levitating", "Xorij"),
            SongItem("Don't Start Now", "Dua Lipa", "Dua Lipa Dont Start Now", "Xorij"),
            SongItem("New Rules", "Dua Lipa", "Dua Lipa New Rules", "Xorij"),
            SongItem("Lose Yourself", "Eminem", "Eminem Lose Yourself", "Xorij"),
            SongItem("Without Me", "Eminem", "Eminem Without Me", "Xorij"),
            SongItem("Mockingbird", "Eminem", "Eminem Mockingbird", "Xorij"),
            SongItem("Bad Guy", "Billie Eilish", "Billie Eilish Bad Guy", "Xorij"),
            SongItem("Lovely", "Billie Eilish ft. Khalid", "Billie Eilish Khalid Lovely", "Xorij"),
            SongItem("Birds of a Feather", "Billie Eilish", "Billie Eilish Birds of a Feather", "Xorij"),
            SongItem("Hips Don't Lie", "Shakira", "Shakira Hips Dont Lie", "Xorij"),
            SongItem("Waka Waka", "Shakira", "Shakira Waka Waka", "Xorij"),
            SongItem("Rolling in the Deep", "Adele", "Adele Rolling in the Deep", "Xorij"),
            SongItem("Someone Like You", "Adele", "Adele Someone Like You", "Xorij"),
            SongItem("Easy On Me", "Adele", "Adele Easy On Me", "Xorij"),
            SongItem("God's Plan", "Drake", "Drake Gods Plan", "Xorij"),
            SongItem("One Dance", "Drake", "Drake One Dance", "Xorij"),
            SongItem("Shape of You", "Ed Sheeran", "Ed Sheeran Shape of You", "Xorij"),
            SongItem("Perfect", "Ed Sheeran", "Ed Sheeran Perfect", "Xorij"),
            SongItem("Bad Habits", "Ed Sheeran", "Ed Sheeran Bad Habits", "Xorij"),
            SongItem("Blank Space", "Taylor Swift", "Taylor Swift Blank Space", "Xorij"),
            SongItem("Cruel Summer", "Taylor Swift", "Taylor Swift Cruel Summer", "Xorij"),
            SongItem("Anti-Hero", "Taylor Swift", "Taylor Swift Anti Hero", "Xorij"),
            SongItem("Believer", "Imagine Dragons", "Imagine Dragons Believer", "Xorij"),
            SongItem("Demons", "Imagine Dragons", "Imagine Dragons Demons", "Xorij"),
            SongItem("Radioactive", "Imagine Dragons", "Imagine Dragons Radioactive", "Xorij"),
            SongItem("Stay", "The Kid LAROI & Justin Bieber", "The Kid LAROI Justin Bieber Stay", "Xorij"),
            SongItem("Peaches", "Justin Bieber", "Justin Bieber Peaches", "Xorij"),
            SongItem("Flowers", "Miley Cyrus", "Miley Cyrus Flowers", "Xorij"),
            SongItem("Counting Stars", "OneRepublic", "OneRepublic Counting Stars", "Xorij"),
            SongItem("Wake Me Up", "Avicii", "Avicii Wake Me Up", "Xorij"),
            SongItem("Faded", "Alan Walker", "Alan Walker Faded", "Xorij"),
            SongItem("Uptown Funk", "Mark Ronson ft. Bruno Mars", "Mark Ronson Bruno Mars Uptown Funk", "Xorij")
        )

        val TURKISH_SONGS = listOf(
            SongItem("Dudu", "Tarkan", "Tarkan Dudu", "Turk"),
            SongItem("Kuzu Kuzu", "Tarkan", "Tarkan Kuzu Kuzu", "Turk"),
            SongItem("Şıkıdım", "Tarkan", "Tarkan Sikidim Hepsi Senin Mi", "Turk"),
            SongItem("Öp", "Tarkan", "Tarkan Op", "Turk"),
            SongItem("Yalnızlık Senfonisi", "Sezen Aksu", "Sezen Aksu Yalnizlik Senfonisi", "Turk"),
            SongItem("Tükeneceğiz", "Sezen Aksu", "Sezen Aksu Tukenecegiz", "Turk"),
            SongItem("Vazgeçtim", "Sezen Aksu", "Sezen Aksu Vazgectim", "Turk"),
            SongItem("Belli Mi Olur", "Sezen Aksu", "Sezen Aksu Belli Mi Olur", "Turk"),
            SongItem("Mühür", "Mustafa Ceceli", "Mustafa Ceceli Muhur", "Turk"),
            SongItem("Sultanım", "Mustafa Ceceli", "Mustafa Ceceli Sultanim", "Turk"),
            SongItem("Gül Rengi", "Mustafa Ceceli", "Mustafa Ceceli Gul Rengi", "Turk"),
            SongItem("Emri Olur", "Mustafa Ceceli", "Mustafa Ceceli Emri Olur", "Turk"),
            SongItem("Martılar", "Edis", "Edis Martilar", "Turk"),
            SongItem("Çok Çok", "Edis", "Edis Cok Cok", "Turk"),
            SongItem("Arıyorum", "Edis", "Edis Ariyorum", "Turk"),
            SongItem("Felaket", "Zeynep Bastık", "Zeynep Bastik Felaket", "Turk"),
            SongItem("Uslanmıyor Bu", "Zeynep Bastık", "Zeynep Bastik Uslanmiyor Bu", "Turk"),
            SongItem("Ara", "Zeynep Bastık", "Zeynep Bastik Ara", "Turk"),
            SongItem("Canın Sağ Olsun", "Semicenk", "Semicenk Canin Sag Olsun", "Turk"),
            SongItem("Düşer Aklıma", "Semicenk", "Semicenk Duser Aklima", "Turk"),
            SongItem("Mesafe", "Semicenk", "Semicenk Mesafe", "Turk"),
            SongItem("Kehribar", "Burak Bulut", "Burak Bulut Kehribar", "Turk"),
            SongItem("Sevmedim Deme", "Burak Bulut & Kurtuluş Kuş", "Burak Bulut Kurtulus Kus Sevmedim Deme", "Turk"),
            SongItem("Nabız", "Burak Bulut", "Burak Bulut Nabiz", "Turk"),
            SongItem("Kalbimin Tek Sahibine", "İrem Derici", "Irem Derici Kalbimin Tek Sahibine", "Turk"),
            SongItem("Dantel", "İrem Derici", "Irem Derici Dantel", "Turk"),
            SongItem("Yansın Bakalım", "İrem Derici", "Irem Derici Yansin Bakalim", "Turk"),
            SongItem("Aramam", "İbrahim Tatlıses", "Ibrahim Tatlises Aramam", "Turk"),
            SongItem("Dom Dom Kurşunu", "İbrahim Tatlıses", "Ibrahim Tatlises Dom Dom Kursunu", "Turk"),
            SongItem("Mavi Mavi", "İbrahim Tatlıses", "Ibrahim Tatlises Mavi Mavi", "Turk"),
            SongItem("Aşk Kitabı", "Nilüfer", "Nilufer Ask Kitabi", "Turk"),
            SongItem("Son Arzum", "Nilüfer", "Nilufer Son Arzum", "Turk"),
            SongItem("Beni Aşka İnandır", "Kolpa", "Kolpa Beni Aska Inandir", "Turk"),
            SongItem("Böyle Ayrılık Olmaz", "Coşkun Sabah", "Coskun Sabah Boyle Ayrilik Olmaz", "Turk"),
            SongItem("Unutamadım", "Barış Manço", "Baris Manco Unutamadim", "Turk")
        )

        val RUSSIAN_SONGS = listOf(
            SongItem("I Got Love", "Miyagi & Andy Panda", "Miyagi Andy Panda I Got Love", "Rus"),
            SongItem("Captain", "Miyagi", "Miyagi Captain", "Rus"),
            SongItem("Yamakasi", "Miyagi & Andy Panda", "Miyagi Andy Panda Yamakasi", "Rus"),
            SongItem("Minor", "Miyagi & Andy Panda", "Miyagi Andy Panda Minor", "Rus"),
            SongItem("Kosandra", "Miyagi & Andy Panda", "Miyagi Andy Panda Kosandra", "Rus"),
            SongItem("Medina", "Jah Khalib", "Jah Khalib Medina", "Rus"),
            SongItem("Leila", "Jah Khalib", "Jah Khalib Leila", "Rus"),
            SongItem("Mamasita", "Jah Khalib", "Jah Khalib Mamasita", "Rus"),
            SongItem("Sozvezdie Angela", "Jah Khalib", "Jah Khalib Sozvezdie angela", "Rus"),
            SongItem("Sansara", "Basta", "Basta Sansara", "Rus"),
            SongItem("Moya Igra", "Basta", "Basta Moya Igra", "Rus"),
            SongItem("Medlyachok", "Basta", "Basta Vipusknoy Medlyachok", "Rus"),
            SongItem("Po Baram", "Anna Asti", "Anna Asti Po baram", "Rus"),
            SongItem("Carica", "Anna Asti", "Anna Asti Carica", "Rus"),
            SongItem("Nomer Odin", "Anna Asti", "Anna Asti Nomer odin", "Rus"),
            SongItem("Kometa", "Jony", "Jony Kometa", "Rus"),
            SongItem("Titry", "Jony", "Jony Titry", "Rus"),
            SongItem("Love Your Voice", "Jony", "Jony Love Your Voice", "Rus"),
            SongItem("Alley", "Jony", "Jony Alley", "Rus"),
            SongItem("Asphalt 8", "Macan", "Macan Asphalt 8", "Rus"),
            SongItem("Bez Nazvaniya", "Macan", "Macan Bez nazvaniya", "Rus"),
            SongItem("Yug", "Macan", "Macan Yug", "Rus"),
            SongItem("Ostanus Zdes", "Macan", "Macan Ostanus zdes", "Rus"),
            SongItem("Ptichka", "HammAli & Navai", "HammAli Navai Ptichka", "Rus"),
            SongItem("Pryatki", "HammAli & Navai", "HammAli Navai Pryatki", "Rus"),
            SongItem("Devochka-Voyna", "HammAli & Navai", "HammAli Navai Devochka voyna", "Rus"),
            SongItem("Cadillac", "Morgenshtern", "Morgenshtern Cadillac", "Rus"),
            SongItem("Aristocrat", "Morgenshtern", "Morgenshtern Aristocrat", "Rus"),
            SongItem("Grustny Dens", "Artik & Asti", "Artik Asti Grustny dens", "Rus"),
            SongItem("Pod Gipnozom", "Artik & Asti", "Artik Asti Pod gipnozom", "Rus"),
            SongItem("Dusha", "Mot", "Mot Dusha", "Rus"),
            SongItem("Kapkan", "Mot", "Mot Kapkan", "Rus"),
            SongItem("August", "Intelligency", "Intelligency August", "Rus"),
            SongItem("Malinoviy Svet", "Lyosha Svik", "Lyosha Svik Malinoviy svet", "Rus"),
            SongItem("Samolyot", "Tima Belorusskih", "Tima Belorusskih Samolyot", "Rus")
        )

        val RETRO_GOLDEN_SONGS = listOf(
            SongItem("Sallamno", "Ma'murjon Uzoqov", "Mamurjon Uzoqov Sallamno", "Retro"),
            SongItem("Mustahzod", "Ma'murjon Uzoqov", "Mamurjon Uzoqov Mustahzod", "Retro"),
            SongItem("Surating", "Komiljon Otaniyozov", "Komiljon Otaniyozov Surating", "Retro"),
            SongItem("Dog'man", "Komiljon Otaniyozov", "Komiljon Otaniyozov Dogman", "Retro"),
            SongItem("Fasli Navbahor O'ldi", "Tavakkal Qodirov", "Tavakkal Qodirov Fasli navbahor oldi", "Retro"),
            SongItem("O'xshaydi Ku", "Tavakkal Qodirov", "Tavakkal Qodirov Oxshaydi ku", "Retro"),
            SongItem("Keldilar", "Faxriddin Umarov", "Faxriddin Umarov Keldilar", "Retro"),
            SongItem("Ey Muhabbat", "Faxriddin Umarov", "Faxriddin Umarov Ey muhabbat", "Retro"),
            SongItem("Uchquduq", "Yalla Guruhi", "Yalla guruhi Uchquduq uch kuduk", "Retro"),
            SongItem("Chayxona", "Yalla Guruhi", "Yalla guruhi Chayxona", "Retro"),
            SongItem("Shahrisabz", "Yalla Guruhi", "Yalla guruhi Shahrisabz", "Retro"),
            SongItem("Majnuntol", "Yalla Guruhi", "Yalla guruhi Majnuntol", "Retro"),
            SongItem("Boychechak", "Yalla Guruhi", "Yalla guruhi Boychechak", "Retro"),
            SongItem("Yomg'ir Yog'ar", "Bolalar Guruhi", "Bolalar guruhi Yomgir yogar", "Retro"),
            SongItem("Eski Shahar", "Bolalar Guruhi", "Bolalar guruhi Eski shahar", "Retro"),
            SongItem("Kerak Emas", "Bolalar Guruhi", "Bolalar guruhi Kerak emas", "Retro"),
            SongItem("O'sha Senmisan", "Bolalar Guruhi", "Bolalar guruhi Osha senmisan", "Retro"),
            SongItem("Muhabbat Mayxonasi", "Ortiq Otajonov", "Ortiq Otajonov Muhabbat mayxonasi", "Retro"),
            SongItem("Umr O'tar", "Ortiq Otajonov", "Ortiq Otajonov Umr otar", "Retro"),
            SongItem("Lazgi", "Ortiq Otajonov", "Ortiq Otajonov Lazgi", "Retro"),
            SongItem("Guloyim", "Orolmirzo Safarov", "Orolmirzo Safarov Guloyim", "Retro"),
            SongItem("Kechir Meni", "Rustam G'oipov", "Rustam Goipov Kechir meni", "Retro"),
            SongItem("Xiva Lazgisi", "Xorazm Yulduzlari", "Xorazm Xiva lazgisi jonli", "Retro"),
            SongItem("Kuygay", "Sherali Jo'rayev", "Sherali Jorayev Kuygay mumtoz", "Retro"),
            SongItem("Oshiq Bo'ldim", "Sherali Jo'rayev", "Sherali Jorayev Oshiq boldim", "Retro"),
            SongItem("Otam Yurtim", "Sherali Jo'rayev", "Sherali Jorayev Otam yurtim", "Retro"),
            SongItem("Sanamjon", "Muhammadkarim Soipov", "Muhammadkarim Soipov Sanamjon", "Retro"),
            SongItem("Ey Sarvi Ravon", "Juraxon Sultonov", "Juraxon Sultonov Ey sarvi ravon", "Retro"),
            SongItem("Tanavor", "Berta Davidova", "Berta Davidova Tanavor mumtoz", "Retro"),
            SongItem("Munojot (Klassik)", "Berta Davidova", "Berta Davidova Munojot", "Retro"),
            SongItem("Jonon Bo'laman Deb", "Habiba Oxunova", "Habiba Oxunova Jonon bolaman deb", "Retro"),
            SongItem("Dutorim Sadolari", "Turg'un Alimatov", "Turgun Alimatov Dutor sadosi", "Retro")
        )
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_FAVORITES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_ARTIST TEXT,
                $COL_URL TEXT UNIQUE NOT NULL,
                $COL_CATEGORY TEXT,
                $COL_TIMESTAMP INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_HISTORY (
                $COL_HIST_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HIST_TITLE TEXT NOT NULL,
                $COL_HIST_ARTIST TEXT,
                $COL_HIST_URL TEXT NOT NULL,
                $COL_HIST_CATEGORY TEXT,
                $COL_HIST_TIMESTAMP INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_CUSTOM_SINGERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_SINGER_NAME TEXT NOT NULL,
                $COL_SINGER_CATEGORY TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CUSTOM_SINGERS")
        onCreate(db)
    }

    // ==========================================
    // SEVIMLILAR (FAVORITES) AMALLARI
    // ==========================================

    fun addFavorite(title: String, artist: String, url: String, category: String): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_TITLE, title.ifEmpty { "Noma'lum ijro" })
            put(COL_ARTIST, artist.ifEmpty { "ZiyoStream Artist" })
            put(COL_URL, url)
            put(COL_CATEGORY, category.ifEmpty { "Umumiy" })
            put(COL_TIMESTAMP, System.currentTimeMillis())
        }
        return db.insertWithOnConflict(TABLE_FAVORITES, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun removeFavoriteByUrl(url: String): Int {
        val db = writableDatabase
        return db.delete(TABLE_FAVORITES, "$COL_URL = ?", arrayOf(url))
    }

    fun isFavorite(url: String): Boolean {
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT 1 FROM $TABLE_FAVORITES WHERE $COL_URL = ? LIMIT 1", arrayOf(url))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getAllFavorites(): List<FavoriteItem> {
        val list = mutableListOf<FavoriteItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_FAVORITES ORDER BY $COL_TIMESTAMP DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val item = FavoriteItem(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    artist = cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST)),
                    url = cursor.getString(cursor.getColumnIndexOrThrow(COL_URL)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                    timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COL_TIMESTAMP))
                )
                list.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // ==========================================
    // IJRO TARIXI (HISTORY) AMALLARI
    // ==========================================

    fun addToHistory(title: String, artist: String, url: String, category: String): Long {
        val db = writableDatabase
        // Bir xil URL qayta kelsa, oxirgi vaqtini yangilash uchun avvalgisini tozalash
        db.delete(TABLE_HISTORY, "$COL_HIST_URL = ?", arrayOf(url))

        val cv = ContentValues().apply {
            put(COL_HIST_TITLE, title.ifEmpty { "Noma'lum ijro" })
            put(COL_HIST_ARTIST, artist.ifEmpty { "ZiyoStream Artist" })
            put(COL_HIST_URL, url)
            put(COL_HIST_CATEGORY, category.ifEmpty { "Umumiy" })
            put(COL_HIST_TIMESTAMP, System.currentTimeMillis())
        }
        val insertedId = db.insert(TABLE_HISTORY, null, cv)

        // Tarix hajmini me'yorda (oxirgi 200 ta) saqlash
        db.execSQL(
            """
            DELETE FROM $TABLE_HISTORY 
            WHERE $COL_HIST_ID NOT IN (
                SELECT $COL_HIST_ID FROM $TABLE_HISTORY 
                ORDER BY $COL_HIST_TIMESTAMP DESC LIMIT 200
            )
            """.trimIndent()
        )

        return insertedId
    }

    fun getAllHistory(): List<HistoryItem> {
        val list = mutableListOf<HistoryItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HISTORY ORDER BY $COL_HIST_TIMESTAMP DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val item = HistoryItem(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_HIST_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_TITLE)),
                    artist = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_ARTIST)),
                    url = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_URL)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_CATEGORY)),
                    timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COL_HIST_TIMESTAMP))
                )
                list.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun clearHistory(): Int {
        val db = writableDatabase
        return db.delete(TABLE_HISTORY, null, null)
    }

    // ==========================================
    // MAXSUS QO'SHILGAN XONANDALAR AMALLARI
    // ==========================================

    fun addCustomSinger(name: String, categoryKey: String): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_SINGER_NAME, name.trim())
            put(COL_SINGER_CATEGORY, categoryKey)
        }
        return db.insert(TABLE_CUSTOM_SINGERS, null, cv)
    }

    fun getCustomSingers(categoryKey: String): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_SINGER_NAME FROM $TABLE_CUSTOM_SINGERS WHERE $COL_SINGER_CATEGORY = ?",
            arrayOf(categoryKey)
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getCategorySongs(tabIndex: Int): List<SongItem> {
        return when (tabIndex) {
            0 -> UZBEK_SONGS
            1 -> FOREIGN_SONGS
            2 -> TURKISH_SONGS
            3 -> RUSSIAN_SONGS
            else -> RETRO_GOLDEN_SONGS
        }
    }
}

data class FavoriteItem(
    val id: Long,
    val title: String,
    val artist: String,
    val url: String,
    val category: String,
    val timestamp: Long = 0L
)

data class HistoryItem(
    val id: Long,
    val title: String,
    val artist: String,
    val url: String,
    val category: String,
    val timestamp: Long
)

data class SongItem(
    val title: String,
    val artist: String,
    val query: String,
    val category: String
)