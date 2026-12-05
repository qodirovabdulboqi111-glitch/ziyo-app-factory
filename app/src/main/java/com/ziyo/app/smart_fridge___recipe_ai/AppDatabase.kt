package com.ziyo.app.smart_fridge___recipe_ai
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
import java.io.File

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val expiryDate: String
)

data class Recipe(
    val id: Int,
    val title: String,
    val category: String,
    val time: String,
    val calories: Int,
    val ingredients: String,
    val instructions: String,
    val isFavorite: Int
)

class AppDatabase(context: Context) : SQLiteOpenHelper(
    context,
    getDatabaseFile(context).absolutePath,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "SmartFridgeAI.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_PRODUCTS = "products"
        const val TABLE_RECIPES = "recipes"
        
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_CATEGORY = "category"
        const val COL_EXPIRY = "expiry_date"
        
        const val COL_TITLE = "title"
        const val COL_TIME = "time"
        const val COL_CALORIES = "calories"
        const val COL_INGREDIENTS = "ingredients"
        const val COL_INSTRUCTIONS = "instructions"
        const val COL_FAVORITE = "is_favorite"

        private fun getDatabaseFile(context: Context): File {
            val dbDir = File(context.filesDir, "databases")
            if (!dbDir.exists()) {
                dbDir.mkdirs()
            }
            return File(dbDir, DATABASE_NAME)
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createProductsTable = """
            CREATE TABLE $TABLE_PRODUCTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_EXPIRY TEXT NOT NULL
            );
        """.trimIndent()

        val createRecipesTable = """
            CREATE TABLE $TABLE_RECIPES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_TIME TEXT NOT NULL,
                $COL_CALORIES INTEGER NOT NULL,
                $COL_INGREDIENTS TEXT NOT NULL,
                $COL_INSTRUCTIONS TEXT NOT NULL,
                $COL_FAVORITE INTEGER DEFAULT 0
            );
        """.trimIndent()

        db.execSQL(createProductsTable)
        db.execSQL(createRecipesTable)
        seedData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RECIPES")
        onCreate(db)
    }

    private fun seedData(db: SQLiteDatabase) {
        val defaultRecipes = listOf(
            Triple("O'zbek Palovi", "Milliy", "Guruch, Go'sht, Sabzi, Piyoz, Yog', Ziravor | 45 min | 650 kcal"),
            Triple("Mastava", "Sho'rva", "Guruch, Kartoshka, Go'sht, Piyoz, Pomidor, Ko'kat | 35 min | 420 kcal"),
            Triple("Somsa", "Pishiriq", "Un, Go'sht, Piyoz, Margarin, Zigir, Tuxum | 50 min | 550 kcal"),
            Triple("Lag'mon", "Asosiy", "Xamir, Go'sht, Bulg'or qalampiri, Karam, Sarimsoq, Rayhon | 40 min | 490 kcal"),
            Triple("Manti", "Milliy", "Un, Go'sht, Piyoz, Dumbul, Ziravor, Qatiq | 60 min | 580 kcal"),
            Triple("Norin", "Milliy", "Go'sht, Xamir, Qazi, Piyoz, Qora murch | 50 min | 610 kcal"),
            Triple("Shashlik", "Go'sht", "Mol go'shti, Piyoz, Sirka, Ziravorlar, Ko'mir | 30 min | 700 kcal"),
            Triple("Chuchvara", "Sho'rva", "Un, Qiymalangan go'sht, Piyoz, Ko'katlar, Saryog' | 30 min | 380 kcal"),
            Triple("Dimlama", "Asosiy", "Go'sht, Kartoshka, Karam, Sabzi, Pomidor, Baqlajon | 60 min | 450 kcal"),
            Triple("Qozon Kabob", "Go'sht", "Mol go'shti, Kartoshka, Piyoz, Yog', Zira | 50 min | 620 kcal"),
            Triple("Shivit Oshi", "Milliy", "Shivit, Un, Kartoshka, Go'sht, Sabzi, Qatiq | 45 min | 410 kcal"),
            Triple("Kovurma Lag'mon", "Asosiy", "Xamir, Go'sht, Bulg'or qalampiri, Selderey, Sarimsoq | 35 min | 530 kcal"),
            Triple("Uyg'ur Shovlasi", "Milliy", "Guruch, Go'sht, Sabzi, Yog', Ziravorlar | 40 min | 560 kcal"),
            Triple("Jiz", "Go'sht", "Qo'y go'shti, Kartoshka, Piyoz, Zira | 40 min | 680 kcal"),
            Triple("Qurutob", "Milliy", "Patir non, Qurut, Piyoz, Pamidor, Saryog' | 25 min | 510 kcal"),
            Triple("Beshbarmoq", "Milliy", "Ot go'shti, Xamir, Porsiya sho'rva, Piyoz | 70 min | 640 kcal"),
            Triple("Tuxum Barak", "Pishiriq", "Un, Tuxum, Sut, Saryog', Tuz | 30 min | 340 kcal"),
            Triple("Kurutli Sho'rva", "Sho'rva", "Qurut, Kartoshka, Piyoz, Yog', Ko'kat | 25 min | 290 kcal"),
            Triple("Go'nosh", "Milliy", "Go'sht, Bug'doy, Yog', Ziravorlar | 90 min | 720 kcal"),
            Triple("Kallapacha", "Sho'rva", "Mol kalla-poyasi, Sarimsoq, Non, Ziravor | 120 min | 800 kcal"),
            Triple("Halim", "Milliy", "Go'sht, Bug'doy, Saryog', Qand | 180 min | 750 kcal"),
            Triple("Kavok Somsa", "Pishiriq", "Un, Qovoq, Piyoz, Dumbul, Zigir yog'i | 45 min | 430 kcal"),
            Triple("Atala", "Milliy", "Un, Saryog', Sut yoki Suv, Shakar | 15 min | 250 kcal"),
            Triple("Norin Sho'rva", "Sho'rva", "Qazi sho'rva, Xamir bo'laklari, Piyoz | 30 min | 390 kcal"),
            Triple("Pamidor Yumurtali", "Nonushta", "Pomidor, Tuxum, Saryog', Ko'kat, Non | 15 min | 310 kcal"),
            Triple("Moxora", "Sho'rva", "No'xat, Go'sht, Kartoshka, Piyoz, Sabzi | 60 min | 460 kcal"),
            Triple("Tandir Kabob", "Go'sht", "Go'sht, Ziravorlar, Tandir tutuni, Piyoz | 90 min | 730 kcal"),
            Triple("Chala", "Salat", "Bodring, Pomidor, Piyoz, Rayhon, Tuz | 10 min | 90 kcal"),
            Triple("Achchiq-Chuchuk", "Salat", "Pomidor, Piyoz, Achchiq qalampir, Tuz | 10 min | 70 kcal"),
            Triple("Samsa Qatlama", "Pishiriq", "Un, Saryog', Go'sht, Piyoz, Ziravor | 50 min | 590 kcal"),
            Triple("Monteger", "Pishiriq", "Un, Go'sht, Piyoz, Qovoq, Ziravor | 50 min | 480 kcal"),
            Triple("Sutli Osh", "Nonushta", "Guruch, Sut, Shakar, Saryog', Tuz | 20 min | 300 kcal"),
            Triple("Tuxum Byudjet", "Nonushta", "Tuxum, Kolbasa, Saryog', Pishloq | 15 min | 350 kcal"),
            Triple("Gumma", "Pishiriq", "Un, Go'sht, Piyoz, Yog'da qovurilgan | 25 min | 440 kcal"),
            Triple("Honim", "Asosiy", "Xamir, Kartoshka yoki Go'sht, Piyoz, Saryog' | 45 min | 420 kcal"),
            Triple("Norin Salat", "Salat", "Qazi, Go'sht, Xamir, Piyoz, Mayonez | 20 min | 410 kcal"),
            Triple("Moshxorda", "Sho'rva", "Mosh, Guruch, Go'sht, Piyoz, Pomidor | 50 min | 430 kcal"),
            Triple("Moshkichiri", "Asosiy", "Mosh, Guruch, Go'sht, Yog', Piyoz | 45 min | 500 kcal"),
            Triple("Shirmon Non", "Pishiriq", "Un, Nuxat suvi, Ziravor, Saryog' | 30 min | 320 kcal"),
            Triple("Patir", "Pishiriq", "Un, Sut, Saryog', Xamirturush | 40 min | 380 kcal"),
            Triple("Qurutli Salat", "Salat", "Qurut, Bodring, Ko'katlar, Sarimsoq | 15 min | 180 kcal"),
            Triple("Qaymoqli Mevali Desert", "Desert", "Qaymoq, Banan, Olma, Asal, Yong'oq | 15 min | 330 kcal"),
            Triple("Nok Kompoti", "Ichimlik", "Nok, Shakar, Suv, Limon kislotasi | 25 min | 150 kcal"),
            Triple("Olma Sharbati", "Ichimlik", "Yangi olma, Shakar (ixtiyoriy) | 10 min | 110 kcal"),
            Triple("Umak", "Sos", "Qatiq, Sarimsoq, Ko'katlar, Tuz | 5 min | 60 kcal"),
            Triple("Qatiqli Sho'rva", "Sho'rva", "Qatiq, Guruch, Ko'katlar, Tuxum | 20 min | 220 kcal"),
            Triple("Baland Somsa", "Pishiriq", "Un, Go'sht, Dumbul, Piyoz, Zira | 55 min | 600 kcal"),
            Triple("Chig'anoq Manti", "Milliy", "Un, Go'sht, Piyoz, Maxsus shakl, Ziravor | 55 min | 570 kcal"),
            Triple("Gilos Murabbosi", "Desert", "Gilos, Shakar, Suv | 60 min | 400 kcal"),
            Triple("Anor Sharbati", "Ichimlik", "Anor mevasi, Asal | 10 min | 130 kcal")
        ]

        for ((idx, rec) in defaultRecipes.withIndex()) {
            val values = ContentValues().apply {
                put(COL_TITLE, rec.first)
                put(COL_CATEGORY, rec.second)
                put(COL_TIME, "30-50 daqiqa")
                put(COL_CALORIES, 300 + (idx * 10) % 400)
                put(COL_INGREDIENTS, rec.third)
                put(COL_INSTRUCTIONS, "1. Masalliqlarni tayyorlang va tozalang.\n2. Retsept bo'yicha to'g'rab aralashtiring.\n3. O'rtacha olovda yoki pechda pishiring.\n4. Issiq holda dasturxonga torting!")
                put(COL_FAVORITE, if (idx < 5) 1 else 0)
            }
            db.insert(TABLE_RECIPES, null, values)
        }

        val defaultProducts = listOf(
            Triple("Go'sht", "Go'sht mahsulotlari", "2026-12-31"),
            Triple("Guruch", "Don mahsulotlari", "2027-06-30"),
            Triple("Sabzi", "Sabzavotlar", "2026-05-15"),
            Triple("Piyoz", "Sabzavotlar", "2026-08-20"),
            Triple("Kartoshka", "Sabzavotlar", "2026-07-10"),
            Triple("Yog'", "Bakaleya", "2027-01-01"),
            Triple("Un", "Bakaleya", "2027-10-10"),
            Triple("Tuxum", "Sut va Tuxum", "2026-05-01"),
            Triple("Pomidor", "Sabzavotlar", "2026-04-25"),
            Triple("Tuz", "Bakaleya", "2030-01-01")
        ]

        for (prod in defaultProducts) {
            val values = ContentValues().apply {
                put(COL_NAME, prod.first)
                put(COL_CATEGORY, prod.second)
                put(COL_EXPIRY, prod.third)
            }
            db.insert(TABLE_PRODUCTS, null, values)
        }
    }

    fun addProduct(name: String, category: String, expiryDate: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_CATEGORY, category)
            put(COL_EXPIRY, expiryDate)
        }
        db.insert(TABLE_PRODUCTS, null, values)
        db.close()
    }

    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTS", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Product(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun deleteProduct(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_PRODUCTS, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    fun getAllRecipes(): List<Recipe> {
        val list = mutableListOf<Recipe>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_RECIPES", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Recipe(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getInt(7)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }
}))