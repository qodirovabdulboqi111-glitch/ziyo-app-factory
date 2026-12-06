package com.ziyo.app.ziyonotes_pro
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



import androidx.compose.runtime.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

// --- DATA MODELS ---
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String = "Umumiy",
    val colorIndex: Int = 0,
    val isPinned: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("uz"))
        return sdf.format(Date(timestamp))
    }
}

enum class NoteCategory(val displayName: String) {
    ALL("Barchasi"),
    IMPORTANT("Muhim"),
    WORK("Ish"),
    PERSONAL("Shaxsiy"),
    IDEAS("G'oyalar")
}

// --- LOCAL STORAGE MANAGER (SharedPreferences) ---
class NotesRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_notes_prefs", Context.MODE_PRIVATE)
    private val KEY_NOTES = "saved_notes_json"

    fun loadNotes(): List<Note> {
        val jsonString = prefs.getString(KEY_NOTES, null) ?: return getInitialNotes()
        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<Note>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    Note(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        content = obj.getString("content"),
                        category = obj.getString("category"),
                        colorIndex = obj.getInt("colorIndex"),
                        isPinned = obj.getBoolean("isPinned"),
                        timestamp = obj.getLong("timestamp")
                    )
                )
            }
            list.sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.timestamp })
        } catch (e: Exception) {
            getInitialNotes()
        }
    }

    fun saveNotes(notes: List<Note>) {
        val jsonArray = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("category", note.category)
                put("colorIndex", note.colorIndex)
                put("isPinned", note.isPinned)
                put("timestamp", note.timestamp)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_NOTES, jsonArray.toString()).apply()
    }

    private fun getInitialNotes(): List<Note> {
        return listOf(
            Note(
                title = "ZiyoNotes Pro'ga xush kelibsiz! 🔥",
                content = "Bu sizning eng zo'r yordamchingiz. Qaydlar yozing, ularni pin qiling va ranglar bilan bezang!",
                category = "Muhim",
                colorIndex = 0,
                isPinned = true
            ),
            Note(
                title = "Loyihalar ro'yxati 🚀",
                content = "1. Android ilovalar yaratish\n2. AI muhandisligi\n3. Startapni rivojlantirish",
                category = "Ish",
                colorIndex = 1,
                isPinned = true
            ),
            Note(
                title = "Bugungi xaridlar 🛒",
                content = "- Sut\n- Non\n- Mevalar\n- Qahva donachalari",
                category = "Shaxsiy",
                colorIndex = 2,
                isPinned = false
            ),
            Note(
                title = "Yangi g'oya 💡",
                content = "O'zbek tilida ishlaydigan mukammal ovozli yordamchi bot yaratish.",
                category = "G'oyalar",
                colorIndex = 3,
                isPinned = false
            )
        )
    }
}

// --- CENTRAL VIEWMODEL ---
class NotesViewModel(context: Context) {
    private val repository = NotesRepository(context)
    
    private val _notes = MutableStateFlow<List<Note>>(repository.loadNotes())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(NoteCategory.ALL)
    val selectedCategory: StateFlow<NoteCategory> = _selectedCategory.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategory(category: NoteCategory) {
        _selectedCategory.value = category
    }

    fun addNote(title: String, content: String, category: String, colorIndex: Int) {
        val newNote = Note(
            title = title.ifBlank { "Nomsiz qayd" },
            content = content,
            category = category,
            colorIndex = colorIndex
        )
        val updated = listOf(newNote) + _notes.value
        updateAndSave(updated)
    }

    fun updateNote(id: String, title: String, content: String, category: String, colorIndex: Int) {
        val updated = _notes.value.map { note ->
            if (note.id == id) {
                note.copy(
                    title = title.ifBlank { "Nomsiz qayd" },
                    content = content,
                    category = category,
                    colorIndex = colorIndex,
                    timestamp = System.currentTimeMillis()
                )
            } else note
        }
        updateAndSave(updated)
    }

    fun deleteNote(id: String) {
        val updated = _notes.value.filter { it.id != id }
        updateAndSave(updated)
    }

    fun togglePin(id: String) {
        val updated = _notes.value.map { note ->
            if (note.id == id) note.copy(isPinned = !note.isPinned) else note
        }.sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.timestamp })
        updateAndSave(updated)
    }

    private fun updateAndSave(newList: List<Note>) {
        val sorted = newList.sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.timestamp })
        _notes.value = sorted
        repository.saveNotes(sorted)
    }
}
```

Bro, poydevor qurib bo'lindi. Hozir esa ushbu arxitekturaga asoslangan to'liq **Native Android APK** yaratish jarayonini boshlayman! 

BUILD_NATIVE: ZiyoNotes Pro | Zamonaviy va mukammal eslatmalar ilovasi, qidiruv, kategoriyalar, rangli kartochkalar va localStorage abadiy xotira bilan.