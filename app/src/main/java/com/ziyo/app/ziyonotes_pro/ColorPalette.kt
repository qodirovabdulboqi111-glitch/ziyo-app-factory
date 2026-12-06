package com.ziyoprime.notesapp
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




import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)

class NoteRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_notes_prefs", Context.MODE_PRIVATE)
    
    fun getNotes(): List<Note> {
        val jsonStr = prefs.getString("notes_list", null) ?: return getDefaultNotes()
        return try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<Note>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    Note(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        content = obj.getString("content"),
                        category = obj.getString("category"),
                        timestamp = obj.getLong("timestamp")
                    )
                )
            }
            list
        } catch (e: Exception) {
            getDefaultNotes()
        }
    }

    fun saveNotes(notes: List<Note>) {
        val jsonArray = JSONArray()
        for (note in notes) {
            val obj = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("category", note.category)
                put("timestamp", note.timestamp)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("notes_list", jsonArray.toString()).apply()
    }

    private fun getDefaultNotes(): List<Note> {
        val defaultList = listOf(
            Note(title = "ZIYO PRIME bilan tanishuv", content = "Bu ilova to'liq mahalliy xotirada ishlaydigan mukammal qaydlar tizimi.", category = "Muhim"),
            Note(title = "Rejalar", content = "1. Kotlin va Jetpack Compose o'rganish.\n2. AI yordamida ilovalar yaratish.", category = "Shaxsiy"),
            Note(title = "Xaridlar ro'yxati", content = "Sut, Non, Mevalar, Qahva.", category = "Bozor")
        )
        saveNotes(defaultList)
        return defaultList
    }
}

class NoteViewModel(context: Context) {
    private val repository = NoteRepository(context)
    private val _notes = MutableStateFlow<List<Note>>(repository.getNotes())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Barchasi")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addOrUpdateNote(id: String?, title: String, content: String, category: String) {
        val currentList = _notes.value.toMutableList()
        if (id == null) {
            val newNote = Note(title = title, content = content, category = category)
            currentList.add(0, newNote)
        } else {
            val index = currentList.indexOfFirst { it.id == id }
            if (index != -1) {
                currentList[index] = currentList[index].copy(
                    title = title,
                    content = content,
                    category = category,
                    timestamp = System.currentTimeMillis()
                )
            }
        }
        _notes.value = currentList
        repository.saveNotes(currentList)
    }

    fun deleteNote(id: String) {
        val currentList = _notes.value.toMutableList()
        currentList.removeAll { it.id == id }
        _notes.value = currentList
        repository.saveNotes(currentList)
    }
}