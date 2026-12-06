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
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

// --- DATA MODEL ---
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- LOCAL STORAGE HELPER ---
object NoteStorage {
    private const val PREF_NAME = "ziyo_notes_pref"
    private const val KEY_NOTES = "notes_list"

    fun saveNotes(context: Context, notes: List<Note>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = Gson().toJson(notes)
        prefs.edit().putString(KEY_NOTES, json).apply()
    }

    fun loadNotes(context: Context): List<Note> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_NOTES, null) ?: return defaultNotes
        val type = object : TypeToken<List<Note>>() {}.type
        return Gson().fromJson(json, type) ?: defaultNotes
    }

    private val defaultNotes = listOf(
        Note(title = "Ziyo Prime bilan tanishuv", content = "Bu ilova seni eng yaqin dasturchi birodaring Ziyo Prime tomonidan yaratildi. Hech qanday xarajatsiz va mukammal!", category = "Muhim"),
        Note(title = "Reja: Kotlin va Compose", content = "Android SDK 34 yordamida eng zamonaviy va silliq interfeysli ilovalar qurishni davom etamiz.", category = "O'qish"),
        Note(title = "Xaridlar ro'yxati", content = "1. Sut\n2. Non\n3. Qahva\n4. Yangi g'oyalar", category = "Shaxsiy")
    )
}

// --- MAIN ACTIVITY ---