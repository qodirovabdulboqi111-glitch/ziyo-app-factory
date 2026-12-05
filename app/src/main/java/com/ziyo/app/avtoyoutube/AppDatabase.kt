package com.ziyo.app.avtoyoutube

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class SingerItem(
    val id: Long = 0,
    val name: String,
    val category: String,
    val isFavorite: Boolean = false,
    val isSelected: Boolean = false
)

data class TrackItem(
    val id: Long = 0,
    val title: String,
    val artist: String,
    val queryUrl: String,
    val category: String
)

data class HistoryItem(
    val id: Long = 0,
    val title: String,
    val url: String,
    val playedAt: Long = System.currentTimeMillis()
)

class AppDatabase(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "avtoyoutube_sapphire.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_SINGERS = "singers"
        const val TABLE_FAVORITES = "favorites"
        const val TABLE_HISTORY = "history"
        const val TABLE_TOP50 = "top50_tracks"

        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_CATEGORY = "category"
        const val COL_IS_FAV = "is_fav"
        const val COL_TITLE = "title"
        const val COL_ARTIST = "artist"
        const val COL_URL = "url"
        const val COL_PLAYED_AT = "played_at"
    }

    init {
        context.getDatabasePath(DATABASE_NAME).apply { parentFile?.mkdirs() }.apply {
            parentFile?.mkdirs()
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_SINGERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_IS_FAV INTEGER DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_FAVORITES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_ARTIST TEXT DEFAULT '',
                $COL_URL TEXT NOT NULL UNIQUE,
                $COL_CATEGORY TEXT DEFAULT 'General'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_HISTORY (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_URL TEXT NOT NULL,
                $COL_PLAYED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_TOP50 (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_ARTIST TEXT NOT NULL,
                $COL_URL TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL
            )
            """.trimIndent()
        )

        insertInitialCatalog(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SINGERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TOP50")
        onCreate(db)
    }

    private fun insertInitialCatalog(db: SQLiteDatabase) {
        val singersMap = mapOf(
            "UZBEK" to listOf(
                "Sherali Jo'rayev", "Ozoda Nursaidova", "Botir Qodirov", "Yulduz Usmonova",
                "Shohruhxon", "Jaloliddin Ahmadaliyev", "Munisa Rizayeva", "Ulug'bek Rahmatullayev",
                "Rayhon", "Shahzoda", "Hamdam Sobirov", "Konsta", "Tohir Sodiqov",
                "Sardor Rahimxon", "Doston Ubaydullayev", "Bunyodbek Saidov", "Sevara Nazrxon",
                "Lola Yo'ldosheva", "Nilufar Usmonova", "Jasur Umirov", "Alisher Fayz",
                "Otabek Muhammadzohid", "Xurshid Rasulov", "Gulsanam Mamazoitova", "Avazbek Olimov",
                "Ziyoda", "Manzura", "Shohjahon Jo'rayev", "Zohirshoh Jo'rayev", "Anvar G'aniyev",
                "Dildora Niyozova", "Malika Ravshanova", "VIA Marokand", "Bojalar guruhi",
                "Shahriyor", "Massa", "Janob Rasul", "Hulkar Abdullayeva"
            ),
            "TURK" to listOf(
                "Tarkan", "Sezen Aksu", "Mustafa Ceceli", "Edis", "Zeynep Bastık",
                "Semicenk", "İbrahim Tatlıses", "Ebru Gündeş", "Serdar Ortaç", "Hadise",
                "Murat Boz", "Derya Uluğ", "Simge", "Buray", "Merve Özbey",
                "Bilal Sonses", "Reynmen", "Kurtuluş Kuş", "Burak Bulut", "İlyas Yalçıntaş",
                "Tuğçe Kandemir", "Ferhat Göçer", "Yalın", "Gökhan Türkmen", "Mabel Matiz",
                "Koray Avcı", "Kaan Malkoç", "Emre Aydın", "Gripin", "Duman",
                "Mor ve Ötesi", "Sertab Erener", "Hande Yener", "Demet Akalın", "Kenan Doğulu"
            ),
            "RUS" to listOf(
                "Miyagi & Andy Panda", "Jah Khalib", "Basta", "Anna Asti", "Jony",
                "Macan", "Mot", "HammAli & Navai", "Emin", "Artik & Asti",
                "Timati", "Egor Kreed", "Polina Gagarina", "Zivert", "Ramil",
                "Guf", "Scriptonite", "Max Korzh", "L'One", "Slava Marlow",
                "Niletto", "Klava Koka", "Mari Kraimbrery", "Gayazovs Brothers", "Bahh Tee",
                "Xcho", "Konfuz", "Andro", "Elman", "Gafur",
                "Lyube", "Ruki Vverh", "Grigory Leps", "Valery Meladze", "Leonid Agutin"
            ),
            "WORLD" to listOf(
                "The Weeknd", "Dua Lipa", "Eminem", "Billie Eilish", "Shakira",
                "Adele", "Bruno Mars", "Ed Sheeran", "Taylor Swift", "Coldplay",
                "Imagine Dragons", "Post Malone", "Rihanna", "Drake", "Justin Bieber",
                "Ariana Grande", "Harry Styles", "Sam Smith", "Lady Gaga", "Beyonce",
                "Katy Perry", "Maroon 5", "Shawn Mendes", "Camila Cabello", "Charlie Puth",
                "Sia", "David Guetta", "Calvin Harris", "Marshmello", "Alan Walker",
                "Avicii", "The Chainsmokers", "Kendrick Lamar", "Travis Scott", "Linkin Park"
            )
        )

        val top50Map = mapOf(
            "UZBEK" to listOf(
                Pair("Yurak", "Hamdam Sobirov"),
                Pair("Odamlar nima deydi", "Konsta"),
                Pair("Ketma", "Jaloliddin Ahmadaliyev"),
                Pair("Holimga qara", "Ozoda Nursaidova"),
                Pair("Muhabbat", "Yulduz Usmonova"),
                Pair("Janona", "Botir Qodirov"),
                Pair("Aldama", "Shohruhxon"),
                Pair("Bevafo", "Munisa Rizayeva"),
                Pair("Qirmizi olma", "Ulug'bek Rahmatullayev"),
                Pair("Sensiz", "Rayhon"),
                Pair("Bor", "Shahzoda"),
                Pair("Kelgin gulim", "Tohir Sodiqov"),
                Pair("Sensiz yashay olaman", "Bunyodbek Saidov"),
                Pair("Otamdan yodgorim", "Shohjahon Jo'rayev"),
                Pair("Yuragim", "Konsta"),
                Pair("Do'st bo'lib qol", "Jaloliddin Ahmadaliyev"),
                Pair("Maktabimda", "Hamdam Sobirov"),
                Pair("Alamlar", "Ozoda Nursaidova"),
                Pair("San'atdan baxt topganlar", "Yulduz Usmonova"),
                Pair("Yig'lamagin", "Doston Ubaydullayev"),
                Pair("Jonim", "VIA Marokand"),
                Pair("Sevgi sharobi", "Nilufar Usmonova"),
                Pair("Dard", "Konsta ft. Timur Alixonov"),
                Pair("Osmondagi oyim", "Janob Rasul"),
                Pair("Qora ko'z", "Jasur Umirov"),
                Pair("Gulim", "Konsta"),
                Pair("Aytolmadim", "Alisher Fayz"),
                Pair("Yig'lama qizaloq", "Sherali Jo'rayev"),
                Pair("Sevgi sinovlari", "Ziyoda"),
                Pair("Erkalanma", "Hamdam Sobirov"),
                Pair("Lola", "Konsta"),
                Pair("Bilmadi", "Jaloliddin Ahmadaliyev"),
                Pair("Yuragim ezildi", "Ozoda Nursaidova"),
                Pair("Ayriliq", "Ulug'bek Rahmatullayev"),
                Pair("Unutma meni", "Rayhon"),
                Pair("Yo'qchilik", "Xurshid Rasulov"),
                Pair("Onam", "Botir Qodirov"),
                Pair("Muhabbatim", "Shohruhxon"),
                Pair("Unutolmadim", "Munisa Rizayeva"),
                Pair("Hayot", "Konsta"),
                Pair("Ey do'st", "Sherali Jo'rayev"),
                Pair("Kechir", "Shahzoda"),
                Pair("Jonli ijro xit", "Otabek Muhammadzohid"),
                Pair("Biyo-biyo", "VIA Marokand"),
                Pair("Yana sog'indim", "Zohirshoh Jo'rayev"),
                Pair("Dardi bedavoman", "Gulsanam Mamazoitova"),
                Pair("Dastingdan", "Hamdam Sobirov"),
                Pair("Guli", "Jaloliddin Ahmadaliyev"),
                Pair("Men bilan qol", "Konsta"),
                Pair("O'zbekiston elim mening", "Yulduz Usmonova")
            ),
            "TURK" to listOf(
                Pair("Kuzu Kuzu", "Tarkan"),
                Pair("Mesafe", "Semicenk"),
                Pair("Dudu", "Tarkan"),
                Pair("Unutamam", "Mustafa Ceceli"),
                Pair("Yalan", "Edis"),
                Pair("Ara", "Zeynep Bastık"),
                Pair("Aramam", "İbrahim Tatlıses"),
                Pair("Fırtınalar", "Ebru Gündeş"),
                Pair("Poşet", "Serdar Ortaç"),
                Pair("Düm Tek Tek", "Hadise"),
                Pair("Janti", "Murat Boz"),
                Pair("Okyanus", "Derya Uluğ"),
                Pair("Miş Miş", "Simge"),
                Pair("Aşk Mı Lazım", "Buray"),
                Pair("Vurur Yüze İfadesi", "Merve Özbey"),
                Pair("İçimdeki Sen", "Bilal Sonses & Tuğçe Kandemir"),
                Pair("Derdim Olsun", "Reynmen"),
                Pair("Sevmedim Deme", "Kurtuluş Kuş & Burak Bulut"),
                Pair("İncir", "İlyas Yalçıntaş"),
                Pair("Cennet", "Ferhat Göçer"),
                Pair("Zalim", "Yalın"),
                Pair("Büyük İnsan", "Gökhan Türkmen"),
                Pair("Antidepresan", "Mabel Matiz & Mert Demir"),
                Pair("Sen", "Koray Avcı"),
                Pair("Belki", "Dedublüman"),
                Pair("Beni Sen İnandır", "Pinhani"),
                Pair("Dinle", "Mahsun Kırmızıgül"),
                Pair("Hoşçakal", "Emre Aydın"),
                Pair("Aşk Nereden Nereye", "Gripin"),
                Pair("Her Şeyi Yak", "Duman"),
                Pair("Bir Derdim Var", "Mor ve Ötesi"),
                Pair("Everyway That I Can", "Sertab Erener"),
                Pair("Kırmızı", "Hande Yener"),
                Pair("Afedersin", "Demet Akalın"),
                Pair("Çakkıdı", "Kenan Doğulu"),
                Pair("Aşk Kaç Beden Giyer", "Hadise"),
                Pair("Gül Döktüm Yollarına", "Tarkan"),
                Pair("Rastgele", "Burak Bulut & Kurtuluş Kuş"),
                Pair("Yankı", "Simge"),
                Pair("Geri Dönüş Olsa", "Murat Boz"),
                Pair("Feryat", "Hadise"),
                Pair("Yolun Sonu Görünüyor", "Musa Eroğlu"),
                Pair("Yalnız Çiçek", "Aleyna Tilki"),
                Pair("Canın Sağ Olsun", "Semicenk"),
                Pair("Can Dostum", "Tarkan"),
                Pair("Gülümse", "Sezen Aksu"),
                Pair("Ben Yoruldum Hayat", "Mümin Sarıkaya"),
                Pair("Git", "Sezen Aksu"),
                Pair("Sultanım", "Mustafa Ceceli"),
                Pair("Öp", "Tarkan")
            ),
            "RUS" to listOf(
                Pair("Minor", "Miyagi & Andy Panda"),
                Pair("Medina", "Jah Khalib"),
                Pair("Sansara", "Basta"),
                Pair("Po Baram", "Anna Asti"),
                Pair("Kometa", "Jony"),
                Pair("ASPHALT 8", "Macan"),
                Pair("Kapkan", "Mot"),
                Pair("Pryatki", "HammAli & Navai"),
                Pair("Otpusti", "Emin"),
                Pair("Grustny Dens", "Artik & Asti"),
                Pair("Lada Sedan", "Timati"),
                Pair("Serdceedka", "Egor Kreed"),
                Pair("Kukushka", "Polina Gagarina"),
                Pair("Life", "Zivert"),
                Pair("Siyay", "Ramil"),
                Pair("Gorod Dorog", "Guf"),
                Pair("Polozhenie", "Scriptonite"),
                Pair("Zhit v kayf", "Max Korzh"),
                Pair("Tigr", "L'One"),
                Pair("Snova ya napivayus", "Slava Marlow"),
                Pair("Lyubimka", "Niletto"),
                Pair("Pokinula Chat", "Klava Koka"),
                Pair("Okean", "Mari Kraimbrery"),
                Pair("Malinovaya Lada", "Gayazovs Brothers"),
                Pair("Kryl'ya", "Bahh Tee"),
                Pair("Vorona", "Xcho"),
                Pair("Kaif ty poymala", "Konfuz"),
                Pair("Inoplanetyanin", "Andro"),
                Pair("Loki", "Elman"),
                Pair("Atom", "Gafur"),
                Pair("Tam za tumanami", "Lyube"),
                Pair("Kroshka moya", "Ruki Vverh"),
                Pair("Ryomka vodki na stole", "Grigory Leps"),
                Pair("Krasivo", "Valery Meladze"),
                Pair("Aeroporty", "Leonid Agutin & Vladimir Presnyakov"),
                Pair("Vypusknoy (Medlyachok)", "Basta"),
                Pair("Tsariça", "Anna Asti"),
                Pair("Titanik", "Jony"),
                Pair("Ostansya", "Macan"),
                Pair("Kosa", "Miyagi & Andy Panda"),
                Pair("Leila", "Jah Khalib"),
                Pair("Devochka tantsuy", "Artik & Asti"),
                Pair("Credo", "Zivert"),
                Pair("Ne ishchi menya", "A-Sen"),
                Pair("Uletay", "Kravts"),
                Pair("Samolyot", "Valeriya"),
                Pair("Chashka kofeyu", "Marina Khlebnikova"),
                Pair("Zima-kholoda", "Andrey Gubin"),
                Pair("Pozovi menya tikhonko po imeni", "Lyube"),
                Pair("18 mne uzhe", "Ruki Vverh")
            ),
            "WORLD" to listOf(
                Pair("Blinding Lights", "The Weeknd"),
                Pair("Levitating", "Dua Lipa"),
                Pair("Lose Yourself", "Eminem"),
                Pair("Bad Guy", "Billie Eilish"),
                Pair("Hips Don't Lie", "Shakira"),
                Pair("Rolling in the Deep", "Adele"),
                Pair("Uptown Funk", "Bruno Mars ft. Mark Ronson"),
                Pair("Shape of You", "Ed Sheeran"),
                Pair("Cruel Summer", "Taylor Swift"),
                Pair("Viva La Vida", "Coldplay"),
                Pair("Believer", "Imagine Dragons"),
                Pair("Circles", "Post Malone"),
                Pair("Diamonds", "Rihanna"),
                Pair("God's Plan", "Drake"),
                Pair("Peaches", "Justin Bieber"),
                Pair("7 Rings", "Ariana Grande"),
                Pair("As It Was", "Harry Styles"),
                Pair("Unholy", "Sam Smith & Kim Petras"),
                Pair("Bad Romance", "Lady Gaga"),
                Pair("Halo", "Beyonce"),
                Pair("Roar", "Katy Perry"),
                Pair("Sugar", "Maroon 5"),
                Pair("Senorita", "Shawn Mendes & Camila Cabello"),
                Pair("Attention", "Charlie Puth"),
                Pair("Chandelier", "Sia"),
                Pair("Titanium", "David Guetta ft. Sia"),
                Pair("Summer", "Calvin Harris"),
                Pair("Happier", "Marshmello ft. Bastille"),
                Pair("Faded", "Alan Walker"),
                Pair("Wake Me Up", "Avicii"),
                Pair("Closer", "The Chainsmokers ft. Halsey"),
                Pair("HUMBLE.", "Kendrick Lamar"),
                Pair("Sicko Mode", "Travis Scott"),
                Pair("In the End", "Linkin Park"),
                Pair("Numb", "Linkin Park"),
                Pair("Starboy", "The Weeknd ft. Daft Punk"),
                Pair("Save Your Tears", "The Weeknd"),
                Pair("Don't Start Now", "Dua Lipa"),
                Pair("Without Me", "Eminem"),
                Pair("Lovely", "Billie Eilish & Khalid"),
                Pair("Waka Waka", "Shakira"),
                Pair("Someone Like You", "Adele"),
                Pair("Just the Way You Are", "Bruno Mars"),
                Pair("Perfect", "Ed Sheeran"),
                Pair("Blank Space", "Taylor Swift"),
                Pair("Yellow", "Coldplay"),
                Pair("Thunder", "Imagine Dragons"),
                Pair("Sunflower", "Post Malone & Swae Lee"),
                Pair("Umbrella", "Rihanna"),
                Pair("One Dance", "Drake")
            )
        )

        db.beginTransaction()
        try {
            for ((category, singers) in singersMap) {
                for (singer in singers) {
                    val cv = ContentValues().apply {
                        put(COL_NAME, singer)
                        put(COL_CATEGORY, category)
                        put(COL_IS_FAV, 0)
                    }
                    db.insert(TABLE_SINGERS, null, cv)
                }
            }

            for ((category, tracks) in top50Map) {
                for (pair in tracks) {
                    val encodedQuery = "${pair.second}+${pair.first}".replace(" ", "+")
                    val queryUrl = "https://m.youtube.com/results?search_query=$encodedQuery"
                    val cv = ContentValues().apply {
                        put(COL_TITLE, pair.first)
                        put(COL_ARTIST, pair.second)
                        put(COL_URL, queryUrl)
                        put(COL_CATEGORY, category)
                    }
                    db.insert(TABLE_TOP50, null, cv)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getSingersByCategory(category: String): List<SingerItem> {
        val list = mutableListOf<SingerItem>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM $TABLE_SINGERS WHERE $COL_CATEGORY = ? ORDER BY $COL_NAME ASC",
            arrayOf(category)
        )
        cursor.use {
            if (it.moveToFirst()) {
                do {
                    list.add(
                        SingerItem(
                            id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                            name = it.getString(it.getColumnIndexOrThrow(COL_NAME)),
                            category = it.getString(it.getColumnIndexOrThrow(COL_CATEGORY)),
                            isFavorite = it.getInt(it.getColumnIndexOrThrow(COL_IS_FAV)) == 1
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return list
    }

    fun addCustomSinger(name: String, category: String): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_CATEGORY, category)
            put(COL_IS_FAV, 0)
        }
        return db.insert(TABLE_SINGERS, null, cv)
    }

    fun toggleSingerFavorite(singerId: Long, isFav: Boolean): Int {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_IS_FAV, if (isFav) 1 else 0)
        }
        return db.update(TABLE_SINGERS, cv, "$COL_ID = ?", arrayOf(singerId.toString()))
    }

    fun toggleFavorite(title: String, url: String, artist: String = "YouTube"): Boolean {
        val db = writableDatabase
        val check = db.rawQuery("SELECT $COL_ID FROM $TABLE_FAVORITES WHERE $COL_URL = ?", arrayOf(url))
        val exists = check.count > 0
        check.close()

        return if (exists) {
            db.delete(TABLE_FAVORITES, "$COL_URL = ?", arrayOf(url))
            false
        } else {
            val cv = ContentValues().apply {
                put(COL_TITLE, title)
                put(COL_ARTIST, artist)
                put(COL_URL, url)
                put(COL_CATEGORY, "Favorites")
            }
            db.insertWithOnConflict(TABLE_FAVORITES, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun isFavorite(url: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $COL_ID FROM $TABLE_FAVORITES WHERE $COL_URL = ?", arrayOf(url))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getFavorites(): List<TrackItem> {
        val list = mutableListOf<TrackItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_FAVORITES ORDER BY $COL_ID DESC", null)
        cursor.use {
            if (it.moveToFirst()) {
                do {
                    list.add(
                        TrackItem(
                            id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                            title = it.getString(it.getColumnIndexOrThrow(COL_TITLE)),
                            artist = it.getString(it.getColumnIndexOrThrow(COL_ARTIST)),
                            queryUrl = it.getString(it.getColumnIndexOrThrow(COL_URL)),
                            category = "FAV"
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return list
    }

    fun addHistory(title: String, url: String) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_TITLE, title)
            put(COL_URL, url)
            put(COL_PLAYED_AT, System.currentTimeMillis())
        }
        db.insert(TABLE_HISTORY, null, cv)
    }

    fun getHistory(limit: Int = 50): List<HistoryItem> {
        val list = mutableListOf<HistoryItem>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_HISTORY ORDER BY $COL_PLAYED_AT DESC LIMIT ?",
            arrayOf(limit.toString())
        )
        cursor.use {
            if (it.moveToFirst()) {
                do {
                    list.add(
                        HistoryItem(
                            id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                            title = it.getString(it.getColumnIndexOrThrow(COL_TITLE)),
                            url = it.getString(it.getColumnIndexOrThrow(COL_URL)),
                            playedAt = it.getLong(it.getColumnIndexOrThrow(COL_PLAYED_AT))
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return list
    }

    fun clearHistory() {
        val db = writableDatabase
        db.delete(TABLE_HISTORY, null, null)
    }

    fun getTop50ByCategory(category: String): List<TrackItem> {
        val list = mutableListOf<TrackItem>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_TOP50 WHERE $COL_CATEGORY = ? ORDER BY $COL_ID ASC",
            arrayOf(category)
        )
        cursor.use {
            if (it.moveToFirst()) {
                do {
                    list.add(
                        TrackItem(
                            id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                            title = it.getString(it.getColumnIndexOrThrow(COL_TITLE)),
                            artist = it.getString(it.getColumnIndexOrThrow(COL_ARTIST)),
                            queryUrl = it.getString(it.getColumnIndexOrThrow(COL_URL)),
                            category = it.getString(it.getColumnIndexOrThrow(COL_CATEGORY))
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return list
    }

    fun searchCatalog(keyword: String): List<TrackItem> {
        val list = mutableListOf<TrackItem>()
        val db = readableDatabase
        val filter = "%$keyword%"
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_TOP50 WHERE $COL_TITLE LIKE ? OR $COL_ARTIST LIKE ? ORDER BY $COL_ID ASC",
            arrayOf(filter, filter)
        )
        cursor.use {
            if (it.moveToFirst()) {
                do {
                    list.add(
                        TrackItem(
                            id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                            title = it.getString(it.getColumnIndexOrThrow(COL_TITLE)),
                            artist = it.getString(it.getColumnIndexOrThrow(COL_ARTIST)),
                            queryUrl = it.getString(it.getColumnIndexOrThrow(COL_URL)),
                            category = it.getString(it.getColumnIndexOrThrow(COL_CATEGORY))
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return list
    }
}