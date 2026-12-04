package com.ziyo.app.ziyostreampro

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ziyostream.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE favorites (id INTEGER PRIMARY KEY AUTOINCREMENT, video_id TEXT, title TEXT, artist TEXT, thumbnail TEXT)")
        db.execSQL("CREATE TABLE artists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, country TEXT, is_checked INTEGER)")
        
        // Boshlang'ich san'atkorlarni kiritish
        val initialArtists = listOf(
            Pair("Sherali Jo'rayev", "O'zbek"),
            Pair("Ozoda Nursaidova", "O'zbek"),
            Pair("Botir Qodirov", "O'zbek"),
            Pair("Yulduz Usmonova", "O'zbek"),
            Pair("Shohruhxon", "O'zbek"),
            Pair("Jaloliddin Ahmadaliyev", "O'zbek"),
            Pair("Munisa Rizayeva", "O'zbek"),
            Pair("Rayhon", "O'zbek"),
            Pair("Shahzoda", "O'zbek"),
            Pair("Konsta", "O'zbek"),
            Pair("Tarkan", "Turk"),
            Pair("Sezen Aksu", "Turk"),
            Pair("Mustafa Ceceli", "Turk"),
            Pair("Edis", "Turk"),
            Pair("Zeynep Bastık", "Turk"),
            Pair("Semicenk", "Turk"),
            Pair("Miyagi", "Rus"),
            Pair("Jah Khalib", "Rus"),
            Pair("Basta", "Rus"),
            Pair("Anna Asti", "Rus"),
            Pair("Jony", "Rus"),
            Pair("Macan", "Rus"),
            Pair("The Weeknd", "Xorij"),
            Pair("Dua Lipa", "Xorij"),
            Pair("Eminem", "Xorij"),
            Pair("Billie Eilish", "Xorij"),
            Pair("Shakira", "Xorij"),
            Pair("Adele", "Xorij")
        )
        
        for (artist in initialArtists) {
            db.execSQL("INSERT INTO artists (name, country, is_checked) VALUES ('${artist.first}', '${artist.second}', 1)")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS favorites")
        db.execSQL("DROP TABLE IF EXISTS artists")
        onCreate(db)
    }
}