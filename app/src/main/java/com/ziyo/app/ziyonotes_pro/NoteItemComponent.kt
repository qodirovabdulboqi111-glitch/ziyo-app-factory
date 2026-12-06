package com.ziyoprime.app
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*




import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

import org.json.JSONArray
import org.json.JSONObject

// --- DATA & STORAGE ---
data class TaskItem(
    val id: String,
    val title: String,
    val category: String,
    val isCompleted: Boolean,
    val priority: String // "Muhim", "O'rta", "Past"
)

class TaskRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_prime_tasks", Context.MODE_PRIVATE)
    
    fun loadTasks(): List<TaskItem> {
        val jsonStr = prefs.getString("tasks_data", null) ?: return getDefaultTasks()
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<TaskItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    TaskItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        category = obj.getString("category"),
                        isCompleted = obj.getBoolean("isCompleted"),
                        priority = obj.getString("priority")
                    )
                )
            }
            list
        } catch (e: Exception) {
            getDefaultTasks()
        }
    }

    fun saveTasks(tasks: List<TaskItem>) {
        val arr = JSONArray()
        for (t in tasks) {
            val obj = JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("category", t.category)
                put("isCompleted", t.isCompleted)
                put("priority", t.priority)
            }
            arr.put(obj)
        }
        prefs.edit().putString("tasks_data", arr.toString()).apply()
    }

    private fun getDefaultTasks(): List<TaskItem> {
        return listOf(
            TaskItem("1", "Ziyo Prime bilan Android ilova yaratish", "Ish", true, "Muhim"),
            TaskItem("2", "Kotlin va Jetpack Compose o'rganish", "O'qish", false, "Muhim"),
            TaskItem("3", "ertalabki yugurish va badantarbiya", "Salomatlik", false, "O'rta"),
            TaskItem("4", "Dasturlash bo'yicha maqola o'qish", "O'qish", false, "Past"),
            TaskItem("5", "Do'stlar bilan futbol o'ynash", "Shaxsiy", false, "O'rta")
        )
    }
}

// --- VIEWMODEL ---
class TaskViewModel(context: Context) {
    private val repo = TaskRepository(context)
    private val _tasks = MutableStateFlow(repo.loadTasks())
    val tasks: StateFlow<List<TaskItem>> = _tasks.asStateFlow()

    private val _filter = MutableStateFlow("Barchasi")
    val filter: StateFlow<String> = _filter.asStateFlow()

    fun addTask(title: String, category: String, priority: String) {
        val newItem = TaskItem(
            id = System.currentTimeMillis().toString(),
            title = title,
            category = category,
            isCompleted = false,
            priority = priority
        )
        val updated = listOf(newItem) + _tasks.value
        _tasks.value = updated
        repo.saveTasks(updated)
    }

    fun toggleTask(id: String) {
        val updated = _tasks.value.map {
            if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it
        }
        _tasks.value = updated
        repo.saveTasks(updated)
    }

    fun deleteTask(id: String) {
        val updated = _tasks.value.filter { it.id != id }
        _tasks.value = updated
        repo.saveTasks(updated)
    }

    fun setFilter(newFilter: String) {
        _filter.value = newFilter
    }
}

// --- UI THEME & COMPONENTS ---