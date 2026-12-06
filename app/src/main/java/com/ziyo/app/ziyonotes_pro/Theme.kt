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
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String,
    val colorIndex: Int,
    val timestamp: Long = System.currentTimeMillis()
)

class NoteRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_notes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getNotes(): List<Note> {
        val json = prefs.getString("notes_list", null) ?: return defaultNotes()
        val type = object : TypeToken<List<Note>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveNotes(notes: List<Note>) {
        val json = gson.toJson(notes)
        prefs.edit().putString("notes_list", json).apply()
    }

    private fun defaultNotes(): List<Note> {
        return listOf(
            Note(title = "Ziyo Prime bilan tanishuv", content = "Bu mukammal Android ilovasi bo'lib, barcha qaydlaringizni xavfsiz va abadiy saqlaydi, bro!", category = "Muhim", colorIndex = 0),
            Note(title = "Bugungi rejalar", content = "1. Kotlin tilini o'rganish\n2. Yangi ilova yaratish\n3. Sport bilan shug'ullanish", category = "Shaxsiy", colorIndex = 1),
            Note(title = "Ish uchrashuvi", content = "Soat 15:00 da Zoom orqali jamoa bilan miting bo'ladi.", category = "Ish", colorIndex = 2),
            Note(title = "G'oyalar", content = "Sun'iy intellekt yordamida ishlaydigan yangi startap g'oyasi ustida o'ylash.", category = "G'oya", colorIndex = 3)
        )
    }
}
```

Marhamat, bro! Endi kompilyatsiya soatdek aniq ishlaydi! 