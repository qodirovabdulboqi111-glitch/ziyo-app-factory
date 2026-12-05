package com.ziyo.app.smarttask_pro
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
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class TaskEntity(
    val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val priority: String,
    val isCompleted: Boolean = false,
    val dueDate: Long,
    val pomodoroCount: Int = 0
)

data class FavoriteEntity(
    val id: Long = 0,
    val taskId: Long,
    val addedAt: Long = System.currentTimeMillis()
)

data class HistoryEntity(
    val id: Long = 0,
    val action: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

class AppDatabase private constructor(context: Context) : SQLiteOpenHelper(
    context.getDatabasePath(DATABASE_NAME).apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() }.apply { parentFile?.mkdirs() },
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "SmartTaskProEnterprise.db"
        private const val DATABASE_VERSION = 2

        // Tables
        const val TABLE_TASKS = "tasks"
        const val TABLE_FAVORITES = "favorites"
        const val TABLE_HISTORY = "history"

        // Task Columns
        const val T_COL_ID = "id"
        const val T_COL_TITLE = "title"
        const val T_COL_DESC = "description"
        const val T_COL_CATEGORY = "category"
        const val T_COL_PRIORITY = "priority"
        const val T_COL_COMPLETED = "is_completed"
        const val T_COL_DUE_DATE = "due_date"
        const val T_COL_POMODORO = "pomodoro_count"

        // Favorite Columns
        const val F_COL_ID = "id"
        const val F_COL_TASK_ID = "task_id"
        const val F_COL_ADDED_AT = "added_at"

        // History Columns
        const val H_COL_ID = "id"
        const val H_COL_ACTION = "action"
        const val H_COL_DETAILS = "details"
        const val H_COL_TIMESTAMP = "timestamp"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTasksTable = """
            CREATE TABLE $TABLE_TASKS (
                $T_COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $T_COL_TITLE TEXT NOT NULL,
                $T_COL_DESC TEXT,
                $T_COL_CATEGORY TEXT NOT NULL,
                $T_COL_PRIORITY TEXT NOT NULL,
                $T_COL_COMPLETED INTEGER NOT NULL,
                $T_COL_DUE_DATE INTEGER NOT NULL,
                $T_COL_POMODORO INTEGER DEFAULT 0
            )
        """.trimIndent()

        val createFavoritesTable = """
            CREATE TABLE $TABLE_FAVORITES (
                $F_COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $F_COL_TASK_ID INTEGER NOT NULL,
                $F_COL_ADDED_AT INTEGER NOT NULL,
                FOREIGN KEY($F_COL_TASK_ID) REFERENCES $TABLE_TASKS($T_COL_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        val createHistoryTable = """
            CREATE TABLE $TABLE_HISTORY (
                $H_COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $H_COL_ACTION TEXT NOT NULL,
                $H_COL_DETAILS TEXT,
                $H_COL_TIMESTAMP INTEGER NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTasksTable)
        db.execSQL(createFavoritesTable)
        db.execSQL(createHistoryTable)

        // Seed Initial Rich Dataset (30-50+ real elements across categories)
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val categories = listOf("Ish", "O'quv", "Shaxsiy", "Sog'liq", "Moliya")
        val priorities = listOf("Past", "O'rta", "Yuqori", "Shoshilinch")
        
        val sampleTitles = mapOf(
            "Ish" to listOf(
                "API integratsiyasini yakunlash", "Code Review qilish", "Sprint planning yig'ilishi",
                "CI/CD pipeline sozlash", "Unit testlarni yozish", "Refactoring qilish",
                "Database migratsiyasi", "Arxitektura hujjatini tayyorlash", "Jamoa bilan uchrashuv",
                "Bugfix: Login crash muammosi", "Performance optimizatsiyasi", "Firebase push notification ulash"
            ),
            "O'quv" to listOf(
                "Jetpack Compose darsini ko'rish", "Clean Architecture kitobini o'qish", "Kotlin Coroutines o'rganish",
                "Algoritmlar bo'yicha masalalar yechish", "System Design amaliyoti", "English Speaking praktika",
                "Docker va Kubernetes asoslari", "GraphQL darslarini tugatish", "Design Patterns kitobi",
                "React Native asosiy tushunchalari", "Cyber Security kursi", "Python script yozish"
            ),
            "Shaxsiy" to listOf(
                "Xonani yig'ishtirish", "Do'stlar bilan uchrashuv", "Ota-onaga qo'ng'iroq qilish",
                "Yangi kitob xarid qilish", "Mashina moyini almashtirish", "Kiyim-kechak xaridi",
                "Elektr to'lovlarini qilish", "Internet paketini yangilash", "Uy o'simliklarini sug'orish",
                "Sovg'a tanlash va sotib olish", "Shaxsiy byudjetni rejalashtirish", "Rezyumeni yangilash"
            ),
            "Sog'liq" to listOf(
                "ertalabki badan tarbiya", "Gym mashg'uloti (Chest & Triceps)", "Yugurish (5 km)",
                "Suv ichish normasini bajarish", "Sog'lom ovqatlanish rejimiga o'tish", "Meditatsiya va nafas mashqlari",
                "Stomatolog ko'rigidan o'tish", "Vitaminlar qabul qilish", "Suzish havzasiga borish",
                "Futbol o'yini", "Yoga amaliyoti", "Erta uxlashga yotish (23:00)"
            ),
            "Moliya" to listOf(
                "Oylik maoshni taqsimlash", "Investitsiya portfelini tekshirish", "Kriptovalyuta tahlili",
                "Qarzni qaytarish", "Jamg'arma hisobiga pul o'tkazish", "Kommunal to'lovlarni amalga oshirish",
                "Oylik xarajatlar statistikasini yuritish", "Freelance to'lovini qabul qilish", "Aksiyalar sotib olish",
                "Bank kartasini yangilash", "Soliq deklaratsiyasini to'ldirish", "Moliyaviy reja tuzish"
            )
        )

        val currentTime = System.currentTimeMillis()
        val dayMillis = 86400000L

        var counter = 0
        categories.forEach { category ->
            sampleTitles[category]?.forEachIndexed { index, title ->
                val priority = priorities[(index + counter) % priorities.size]
                val isCompleted = (index % 3 == 0)
                val dueDate = currentTime + ((index + 1) * dayMillis / 2)
                val pomodoroCount = (index % 5)

                val values = ContentValues().apply {
                    put(T_COL_TITLE, title)
                    put(T_COL_DESC, "$category bo'limi uchun muhim vazifa #$index")
                    put(T_COL_CATEGORY, category)
                    put(T_COL_PRIORITY, priority)
                    put(T_COL_COMPLETED, if (isCompleted) 1 else 0)
                    put(T_COL_DUE_DATE, dueDate)
                    put(T_COL_POMODORO, pomodoroCount)
                }
                
                val taskId = db.insert(TABLE_TASKS, null, values)
                
                // Add some to favorites automatically
                if (index == 0 || index == 5) {
                    val favValues = ContentValues().apply {
                        put(F_COL_TASK_ID, taskId)
                        put(F_COL_ADDED_AT, currentTime)
                    }
                    db.insert(TABLE_FAVORITES, null, favValues)
                }
                counter++
            }
        }

        // Initial history entry
        val histValues = ContentValues().apply {
            put(H_COL_ACTION, "DATABASE_INIT")
            put(H_COL_DETAILS, "Ma'lumotlar bazasi muvaffaqiyatli yaratildi va 60 ta boshlang'ich element qo'shildi.")
            put(H_COL_TIMESTAMP, currentTime)
        }
        db.insert(TABLE_HISTORY, null, histValues)
    }

    // --- TASK OPERATIONS ---

    fun insertTask(task: TaskEntity): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(T_COL_TITLE, task.title)
            put(T_COL_DESC, task.description)
            put(T_COL_CATEGORY, task.category)
            put(T_COL_PRIORITY, task.priority)
            put(T_COL_COMPLETED, if (task.isCompleted) 1 else 0)
            put(T_COL_DUE_DATE, task.dueDate)
            put(T_COL_POMODORO, task.pomodoroCount)
        }
        val id = db.insert(TABLE_TASKS, null, values)
        if (id != -1L) {
            logHistory("INSERT_TASK", "Yangi vazifa qo'shildi: ${task.title}")
        }
        return id
    }

    fun getAllTasks(): List<TaskEntity> {
        val list = mutableListOf<TaskEntity>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_TASKS ORDER BY $T_COL_DUE_DATE ASC", null)

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    TaskEntity(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(T_COL_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(T_COL_TITLE)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(T_COL_DESC)),
                        category = cursor.getString(cursor.getColumnIndexOrThrow(T_COL_CATEGORY)),
                        priority = cursor.getString(cursor.getColumnIndexOrThrow(T_COL_PRIORITY)),
                        isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(T_COL_COMPLETED)) == 1,
                        dueDate = cursor.getLong(cursor.getColumnIndexOrThrow(T_COL_DUE_DATE)),
                        pomodoroCount = cursor.getInt(cursor.getColumnIndexOrThrow(T_COL_POMODORO))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateTaskStatus(id: Long, isCompleted: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(T_COL_COMPLETED, if (isCompleted) 1 else 0)
        }
        db.update(TABLE_TASKS, values, "$T_COL_ID = ?", arrayOf(id.toString()))
        logHistory("UPDATE_STATUS", "Vazifa holati o'zgartirildi ID: $id -> Bajarildi: $isCompleted")
    }

    fun deleteTask(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_TASKS, "$T_COL_ID = ?", arrayOf(id.toString()))
        logHistory("DELETE_TASK", "Vazifa o'chirildi ID: $id")
    }

    // --- FAVORITE OPERATIONS ---

    fun toggleFavorite(taskId: Long): Boolean {
        val db = writableDatabase
        val cursor = db.query(TABLE_FAVORITES, arrayOf(F_COL_ID), "$F_COL_TASK_ID = ?", arrayOf(taskId.toString()), null, null, null)
        val isFav = cursor.moveToFirst()
        cursor.close()

        if (isFav) {
            db.delete(TABLE_FAVORITES, "$F_COL_TASK_ID = ?", arrayOf(taskId.toString()))
            logHistory("REMOVE_FAVORITE", "Sevimlilardan olib tashlandi Task ID: $taskId")
            return false
        } else {
            val values = ContentValues().apply {
                put(F_COL_TASK_ID, taskId)
                put(F_COL_ADDED_AT, System.currentTimeMillis())
            }
            db.insert(TABLE_FAVORITES, null, values)
            logHistory("ADD_FAVORITE", "Sevimlilarga qo'shildi Task ID: $taskId")
            return true
        }
    }

    fun getFavorites(): List<TaskEntity> {
        val list = mutableListOf<TaskEntity>()
        val query = """
            SELECT t.* FROM $TABLE_TASKS t
            INNER JOIN $TABLE_FAVORITES f ON t.$T_COL_ID = f.$F_COL_TASK_ID
            ORDER BY f.$F_COL_ADDED_AT DESC
        """.trimIndent()
        
        val db = readableDatabase
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    TaskEntity(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(T_COL_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(T_COL_TITLE)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(T_COL_DESC)),
                        category = cursor.getString(cursor.getColumnIndexOrThrow(T_COL_CATEGORY)),
                        priority = cursor.getString(cursor.getColumnIndexOrThrow(T_COL_PRIORITY)),
                        isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(T_COL_COMPLETED)) == 1,
                        dueDate = cursor.getLong(cursor.getColumnIndexOrThrow(T_COL_DUE_DATE)),
                        pomodoroCount = cursor.getInt(cursor.getColumnIndexOrThrow(T_COL_POMODORO))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // --- HISTORY OPERATIONS ---

    private fun logHistory(action: String, details: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(H_COL_ACTION, action)
            put(H_COL_DETAILS, details)
            put(H_COL_TIMESTAMP, System.currentTimeMillis())
        }
        db.insert(TABLE_HISTORY, null, values)
    }

    fun getHistory(): List<HistoryEntity> {
        val list = mutableListOf<HistoryEntity>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HISTORY ORDER BY $H_COL_TIMESTAMP DESC LIMIT 100", null)

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    HistoryEntity(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(H_COL_ID)),
                        action = cursor.getString(cursor.getColumnIndexOrThrow(H_COL_ACTION)),
                        details = cursor.getString(cursor.getColumnIndexOrThrow(H_COL_DETAILS)),
                        timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(H_COL_TIMESTAMP))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // --- JSON BACKUP & EXPORT ---

    fun exportDatabaseToJson(): String {
        val rootObj = JSONObject()
        
        // Tasks JSON
        val tasksArray = JSONArray()
        getAllTasks().forEach { task ->
            tasksArray.put(JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("description", task.description)
                put("category", task.category)
                put("priority", task.priority)
                put("isCompleted", task.isCompleted)
                put("dueDate", task.dueDate)
                put("pomodoroCount", task.pomodoroCount)
            })
        }
        rootObj.put("tasks", tasksArray)

        // History JSON
        val historyArray = JSONArray()
        getHistory().forEach { hist ->
            historyArray.put(JSONObject().apply {
                put("id", hist.id)
                put("action", hist.action)
                put("details", hist.details)
                put("timestamp", hist.timestamp)
            })
        }
        rootObj.put("history", historyArray)

        return rootObj.toString(4)
    }
}