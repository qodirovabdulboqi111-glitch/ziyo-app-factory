package com.ziyo.app.ziyostream_pro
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


import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class SongItem(
    val id: Long,
    val title: String,
    val artist: String,
    val category: String,
    val youtubeId: String,
    var isFavorite: Boolean = false
)

data class ArtistItem(
    val id: Long,
    val name: String,
    val category: String,
    var isSelected: Boolean = false
)

class AppDatabase private constructor(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "ziyostream_pro.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_SONGS = "songs"
        private const val TABLE_ARTISTS = "artists"
        private const val TABLE_FAVORITES = "favorites"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                context.getDatabasePath(DATABASE_NAME).apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply {
                    parentFile?.mkdirs()
                }
                instance ?: AppDatabase(context).also { instance = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_SONGS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                artist TEXT NOT NULL,
                category TEXT NOT NULL,
                youtube_id TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_ARTISTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_FAVORITES (
                song_id INTEGER PRIMARY KEY,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SONGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ARTISTS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val artists = listOf(
            Pair("Sherali Jo'rayev", "O'zbek"),
            Pair("Yulduz Usmonova", "O'zbek"),
            Pair("Ozodbek Nazarbekov", "O'zbek"),
            Pair("Sevara Nazarkhan", "O'zbek"),
            Pair("Shohruhxon", "O'zbek"),
            Pair("Munisa Rizayeva", "O'zbek"),
            Pair("Konsta", "O'zbek"),
            Pair("Ziyoda", "O'zbek"),
            Pair("Botir Zokirov", "O'zbek"),
            Pair("Nasiba Abdullayeva", "O'zbek"),
            Pair("Gulsanam Mamazoitova", "O'zbek"),
            Pair("Otabek Mutalxo'jayev", "O'zbek"),
            Pair("Nilufar Usmonova", "O'zbek"),
            Pair("Sardor Mamadaliyev", "O'zbek"),
            Pair("Ulug'bek Rahmatullayev", "O'zbek"),
            
            Pair("The Weeknd", "Xorij"),
            Pair("Dua Lipa", "Xorij"),
            Pair("Imagine Dragons", "Xorij"),
            Pair("Coldplay", "Xorij"),
            Pair("Ed Sheeran", "Xorij"),
            Pair("Billie Eilish", "Xorij"),
            Pair("Taylor Swift", "Xorij"),
            Pair("Justin Bieber", "Xorij"),
            Pair("Bruno Mars", "Xorij"),
            Pair("Shawn Mendes", "Xorij"),
            Pair("Ariana Grande", "Xorij"),
            Pair("Sam Smith", "Xorij"),
            Pair("Adele", "Xorij"),
            Pair("Post Malone", "Xorij"),
            Pair("Rihanna", "Xorij"),

            Pair("Tarkan", "Turk"),
            Pair("Sezen Aksu", "Turk"),
            Pair("Mustafa Ceceli", "Turk"),
            Pair("İbrahim Tatlıses", "Turk"),
            Pair("Burak Bulut", "Turk"),
            Pair("Sila", "Turk"),
            Pair("Hadise", "Turk"),
            Pair("Murat Boz", "Turk"),
            Pair("Edis", "Turk"),
            Pair("Aleyna Tilki", "Turk"),
            Pair("Zeynep Bastik", "Turk"),
            Pair("Sertab Erener", "Turk"),
            Pair("Teoman", "Turk"),
            Pair("Duman", "Turk"),
            Pair("Mabel Matiz", "Turk"),

            Pair("Jony", "Rus"),
            Pair("MiyaGi & Andy Panda", "Rus"),
            Pair("Basta", "Rus"),
            Pair("HammAli & Navai", "Rus"),
            Pair("Polina Gagarina", "Rus"),
            Pair("Egor Creed", "Rus"),
            Pair("Zivert", "Rus"),
            Pair("Niletto", "Rus"),
            Pair("Klava Koka", "Rus"),
            Pair("Dima Bilan", "Rus"),
            Pair("Sergey Lazarev", "Rus"),
            Pair("Mot", "Rus"),
            Pair("L’One", "Rus"),
            Pair("Monatik", "Rus"),
            Pair("Timati", "Rus")
        )

        artists.forEach { (name, cat) ->
            val cv = ContentValues().apply {
                put("name", name)
                put("category", cat)
            }
            db.insert(TABLE_ARTISTS, null, cv)
        }

        val songs = mutableListOf<Triple<String, String, String>>()

        val uzbekSongs = listOf(
            "Karvon", "Sanamjon", "Jiyan", "Ulug'imsan Vatanim", "Gulim", "Yurak", "Yetmadimi", 
            "O'zbegim", "Darak Ber", "Inson", "Ayriliq", "Armon bo'ldi", "Vatan", "Bevafo", 
            "Lolalar", "Sevgi", "Yomg'ir", "Muhabbat", "Omon-omon", "Layli", "Biyo", "Yig'lama", 
            "Sensiz", "Hayot", "Kechir", "Onajon", "Do'st", "Baxt", "Oqibat", "Sarson", 
            "Ufq", "Shahzoda", "Malikam", "Tun", "Yulduz", "Sehrgar", "Visol", "Hijron", 
            "Umr", "Ziyo", "Olov", "To'fon", "Samo", "Daryo", "Quyosh", "Shabnam", "Buloq", 
            "Archa", "Qish", "Bahor"
        )
        uzbekSongs.forEachIndexed { i, title ->
            val artist = artists.filter { it.second == "O'zbek" }[i % 15].first
            songs.add(Triple(title, artist, "O'zbek"))
        }

        val foreignSongs = listOf(
            "Blinding Lights", "Levitating", "Believer", "Viva La Vida", "Shape of You", 
            "Save Your Tears", "Bones", "Yellow", "Perfect", "Don't Start Now", "Starboy", 
            "Demons", "Bad Guy", "Anti-Hero", "Stay", "Locked Out of Heaven", "Senorita", 
            "Thank U Next", "Too Good At Goodbyes", "Hello", "Circles", "Diamonds", "Watermelon Sugar", 
            "As It Was", "Peaches", "Positions", "Drivers License", "Industry Baby", "Montero", 
            "Stay With Me", "Havana", "Senorita", "One Dance", "Sorry", "Love Yourself", "Thinking Out Loud", 
            "Photograph", "Let Her Go", "Counting Stars", "Radioactive", "Demons", "Thunder", 
            "Enemy", "Natural", "Whatever It Takes", "Eyes Closed", "Shivers", "Bad Habits", "Castle on the Hill"
        )
        foreignSongs.forEachIndexed { i, title ->
            val artist = artists.filter { it.second == "Xorij" }[i % 15].first
            songs.add(Triple(title, artist, "Xorij"))
        }

        val turkishSongs = listOf(
            "Şımarık", "Belalim", "Mühür", "Aramam", "Kehribar", "Dudu", "Gülümse", 
            "Hastalıkta Sağlıkta", "Haydi Söyle", "Nabız", "Kuzu Kuzu", "Tükeneceğiz", 
            "Yandim", "Aşk", "Unutamam", "Acayipsin", "Simdi Uzaklardasin", "Firuze", "Gözleri Aşka Gülen", 
            "Yalnız Kuş", "Hayat Devam Ediyor", "Seni Istiyorum", "Kop Gel Urfaya", "Ağrı Dağı Efsanesi", 
            "Leylim Ley", "Mavi Boncuk", "Gesi Bağları", "Çiçek Abbas", "Ölürüm Türkiyem", "Esmerim", 
            "Antep Mezarlığı", "Urfa Etrafında", "Nemrut Dağı", "Zühtü", "Fidayda", "Aynacı", 
            "Cemile", "Şapkam Düşe", "Findik", "Karahisar", "Yüksek Minare", "Sarı Gelin", 
            "Çalın Davul", "Bülbül", "Kırmızı Gül", "Eklemedir Kavak", "Köroğlu", "Evlerinin Önü", "Manastır", "Vardar Ovası"
        )
        turkishSongs.forEachIndexed { i, title ->
            val artist = artists.filter { it.second == "Turk" }[i % 15].first
            songs.add(Triple(title, artist, "Turk"))
        }

        val russianSongs = listOf(
            "Kometa", "I Got Love", "Sansara", "Pryatki", "Kukushka", "Titry", "Minor", 
            "Medlyak", "Devochka voyna", "Spektakl okonchen", "Alley", "Tamada", "Moya igra", 
            "Chiornyy buumer", "Yagodka malinka", "Malchik na vode", "Golos", "Ne molchi", 
            "Superstar", "V tvoikh glazakh", "Vremya", "Plach", "Serdtse", "Luna", "Zhizn", 
            "Okean", "Voin", "Pust vsegda budet", "Kryl'ya", "Turist", "Avtobus", "Doroga", 
            "Piter", "Moskva", "Sibir", "Baikal", "Taiga", "Zima", "Leto", "Osen", 
            "Vesna", "Prazdnik", "Nastroenie", "Melodiya", "Pesnya", "Stikh", "Ritm", "Tanets", "Noch", "Svet"
        )
        russianSongs.forEachIndexed { i, title ->
            val artist = artists.filter { it.second == "Rus" }[i % 15].first
            songs.add(Triple(title, artist, "Rus"))
        }

        songs.forEachIndexed { index, (title, artist, cat) ->
            val cv = ContentValues().apply {
                put("title", title)
                put("artist", artist)
                put("category", cat)
                put("youtube_id", "dQw4w9WgXcQ_$index")
            }
            db.insert(TABLE_SONGS, null, cv)
        }
    }

    fun getArtistsByCategory(category: String): List<ArtistItem> {
        val list = mutableListOf<ArtistItem>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT id, name, category FROM $TABLE_ARTISTS WHERE category = ?",
            arrayOf(category)
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    ArtistItem(
                        id = it.getLong(0),
                        name = it.getString(1),
                        category = it.getString(2)
                    )
                )
            }
        }
        return list
    }

    fun getSongs(category: String, selectedArtists: List<String> = emptyList()): List<SongItem> {
        val list = mutableListOf<SongItem>()
        val db = readableDatabase

        val query: String
        val args: Array<String>

        if (category == "Sevimlilar") {
            query = """
                SELECT s.id, s.title, s.artist, s.category, s.youtube_id, 1 AS is_fav
                FROM $TABLE_SONGS s
                INNER JOIN $TABLE_FAVORITES f ON s.id = f.song_id
                ORDER BY f.created_at DESC
            """.trimIndent()
            args = emptyArray()
        } else {
            val baseQuery = """
                SELECT s.id, s.title, s.artist, s.category, s.youtube_id,
                       CASE WHEN f.song_id IS NOT NULL THEN 1 ELSE 0 END AS is_fav
                FROM $TABLE_SONGS s
                LEFT JOIN $TABLE_FAVORITES f ON s.id = f.song_id
                WHERE s.category = ?
            """.trimIndent()

            if (selectedArtists.isNotEmpty()) {
                val placeholders = selectedArtists.joinToString(",") { "?" }
                query = "$baseQuery AND s.artist IN ($placeholders) ORDER BY s.id ASC"
                args = arrayOf(category, *selectedArtists.toTypedArray())
            } else {
                query = "$baseQuery ORDER BY s.id ASC"
                args = arrayOf(category)
            }
        }

        val cursor = db.rawQuery(query, args)
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    SongItem(
                        id = it.getLong(0),
                        title = it.getString(1),
                        artist = it.getString(2),
                        category = it.getString(3),
                        youtubeId = it.getString(4),
                        isFavorite = it.getInt(5) == 1
                    )
                )
            }
        }
        return list
    }

    fun toggleFavorite(songId: Long): Boolean {
        val db = writableDatabase
        val cursor = db.rawQuery("SELECT song_id FROM $TABLE_FAVORITES WHERE song_id = ?", arrayOf(songId.toString()))
        val exists = cursor.use { it.moveToFirst() }

        return if (exists) {
            db.delete(TABLE_FAVORITES, "song_id = ?", arrayOf(songId.toString()))
            false
        } else {
            val cv = ContentValues().apply {
                put("song_id", songId)
                put("created_at", System.currentTimeMillis())
            }
            db.insert(TABLE_FAVORITES, null, cv)
            true
        }
    }
}