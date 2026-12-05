package com.ziyo.app.smartfinanceuz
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




import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File

data class FinanceItem(
    val id: Long,
    val title: String,
    val amount: Double,
    val type: String, // "INCOME", "EXPENSE", "DEBT", "FAVORITE"
    val category: String,
    val date: String,
    val note: String
)

class AppDatabase private constructor(context: Context) : SQLiteOpenHelper(
    context,
    getDatabaseFile(context),
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "SmartFinanceUZ.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_TRANSACTIONS = "transactions"
        private const val TABLE_FAVORITES = "favorites"
        private const val TABLE_DEBTS = "debts"

        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_AMOUNT = "amount"
        private const val COL_TYPE = "type"
        private const val COL_CATEGORY = "category"
        private const val COL_DATE = "date"
        private const val COL_NOTE = "note"

        @Volatile
        private var INSTANCE: AppDatabase? = function@{ context: Context ->
            synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        } as AppDatabase?

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun getDatabaseFile(context: Context): String {
            val dbDir = File(context.filesDir, "database")
            if (!dbDir.exists()) {
                dbDir.mkdirs()
            }
            return File(dbDir, DATABASE_NAME).absolutePath
        }
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTransactions = ("CREATE TABLE $TABLE_TRANSACTIONS (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT NOT NULL, " +
                "$COL_AMOUNT REAL NOT NULL, " +
                "$COL_TYPE TEXT NOT NULL, " +
                "$COL_CATEGORY TEXT NOT NULL, " +
                "$COL_DATE TEXT NOT NULL, " +
                "$COL_NOTE TEXT)")

        val createFavorites = ("CREATE TABLE $TABLE_FAVORITES (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT NOT NULL, " +
                "$COL_AMOUNT REAL NOT NULL, " +
                "$COL_TYPE TEXT NOT NULL, " +
                "$COL_CATEGORY TEXT NOT NULL, " +
                "$COL_DATE TEXT NOT NULL, " +
                "$COL_NOTE TEXT)")

        val createDebts = ("CREATE TABLE $TABLE_DEBTS (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT NOT NULL, " +
                "$COL_AMOUNT REAL NOT NULL, " +
                "$COL_TYPE TEXT NOT NULL, " +
                "$COL_CATEGORY TEXT NOT NULL, " +
                "$COL_DATE TEXT NOT NULL, " +
                "$COL_NOTE TEXT)")

        db?.execSQL(createTransactions)
        db?.execSQL(createFavorites)
        db?.execSQL(createDebts)

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_DEBTS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase?) {
        if (db == null) return

        val sampleCategories = listOf("Oziq-ovqat", "Transport", "Kommunal", "Maosh", "Keshbek", "Ko'ngilochar", "Salomatlik", "Ta'lim", "Kiyim-kechak", "Texnologiya")
        val sampleTitles = listOf(
            "Supermarket bozor", "Metro kartasini to'ldirish", "Uy uchun internet", "Asosiy oylik maosh",
            "Freelance loyiha", "Kino va popkorn", "Vitaminlar majmusi", "Ingliz tili kursi",
            "Qishki kurtka", "Yangi sichqoncha", "Restoran kechasi", "Avtobus chiptasi",
            "Elektr energiyasi to'lovi", "Stipendiya", "Aksiya dividend", "Teatr chiptasi",
            "Tish shifokori", "Kitob xaridi", "Sport zali abonementi", "Smartfon qoplami",
            "Kofe va shirinlik", "Taxi xizmati", "Suv ta'minoti to'lovi", "1-chorak mukofoti",
            "Konsultatsiya haqi", "Bilyard klubi", "Dori-darmonlar", "Onlayn kurs",
            "Sport poyabzali", "Noutbuk zaryadnik", "Fast-fud tushlik", "Poyezd chiptasi",
            "Gaz to'lovi", "2-ish haqi", "Sovg'a bonusi", "Muzey chiptasi",
            "Maksimal tibbiy ko'rik", "Master-klass", "Jinsi shim", "Bluetooth quloqchin"
        )

        for (i in 0 until 40) {
            val title = sampleTitles[i % sampleTitles.size] + " #${i + 1}"
            val amount = ((i + 1) * 25000.0) % 1500000.0 + 15000.0
            val type = if (i % 3 == 0) "INCOME" else "EXPENSE"
            val category = sampleCategories[i % sampleCategories.size]
            val date = "2023-10-${String.format("%02d", (i % 28) + 1)}"
            val note = "Avtomatik qo'shilgan namunaviy ma'lumot raqami $i"

            val cv = ContentValues().apply {
                put(COL_TITLE, title)
                put(COL_AMOUNT, amount)
                put(COL_TYPE, type)
                put(COL_CATEGORY, category)
                put(COL_DATE, date)
                put(COL_NOTE, note)
            }
            db.insert(TABLE_TRANSACTIONS, null, cv)

            if (i < 35) {
                db.insert(TABLE_FAVORITES, null, cv)
            }
            if (i < 30) {
                val debtCv = ContentValues().apply {
                    put(COL_TITLE, "Qarz: $title")
                    put(COL_AMOUNT, amount * 0.5)
                    put(COL_TYPE, "DEBT")
                    put(COL_CATEGORY, category)
                    put(COL_DATE, date)
                    put(COL_NOTE, "Qaytarish muddati yaqinlashmoqda")
                }
                db.insert(TABLE_DEBTS, null, debtCv)
            }
        }
    }

    fun insertItem(tableType: String, title: String, amount: Double, type: String, category: String, date: String, note: String): Long {
        val db = this.writableDatabase
        val tableName = getTableName(tableType)
        val cv = ContentValues().apply {
            put(COL_TITLE, title)
            put(COL_AMOUNT, amount)
            put(COL_TYPE, type)
            put(COL_CATEGORY, category)
            put(COL_DATE, date)
            put(COL_NOTE, note)
        }
        return db.insert(tableName, null, cv)
    }

    fun getItems(tableType: String): List<FinanceItem> {
        val list = mutableListOf<FinanceItem>()
        val db = this.readableDatabase
        val tableName = getTableName(tableType)
        val cursor: Cursor = db.rawQuery("SELECT * FROM $tableName ORDER BY $COL_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    FinanceItem(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_AMOUNT)),
                        type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                        category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                        note = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteItem(tableType: String, id: Long): Int {
        val db = this.writableDatabase
        val tableName = getTableName(tableType)
        return db.delete(tableName, "$COL_ID = ?", arrayOf(id.toString()))
    }

    private fun getTableName(type: String): String {
        return when (type) {
            "favorites" -> TABLE_FAVORITES
            "debts" -> TABLE_DEBTS
            else -> TABLE_TRANSACTIONS
        }
    }
}