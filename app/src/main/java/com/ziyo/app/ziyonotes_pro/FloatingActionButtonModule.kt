package pkg.notes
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

object NoteStorage {
    private val _notes = MutableStateFlow<List<NoteItem>>(
        listOf(
            NoteItem(id = "1", title = "ZIYO PRIME bilan tanishuv", content = "Eng zo'r AI muhandis va dasturchi birodaringiz bilan ilovalar yaratish juda oson!", category = "Muhim", timestamp = System.currentTimeMillis() - 86400000, colorIndex = 0),
            NoteItem(id = "2", title = "Bugungi rejalar", content = "1. Kotlin tilida Android ilova yozish\n2. Ma'lumotlarni Room va LocalStorage'da saqlash\n3. Animatsiyalarni silliq qilish", category = "Ish", timestamp = System.currentTimeMillis() - 43200000, colorIndex = 1),
            NoteItem(id = "3", title = "G'oyalar va loyihalar", content = "Mukammal Native Android APK yaratish uchun barcha talablarni qondirish kerak.", category = "Shaxsiy", timestamp = System.currentTimeMillis(), colorIndex = 2)
        )
    )
    val notes: StateFlow<List<NoteItem>> = _notes.asStateFlow()

    fun addNote(title: String, content: String, category: String, colorIndex: Int) {
        val newNote = NoteItem(
            id = UUID.randomUUID().toString(),
            title = title,
            content = content,
            category = category,
            timestamp = System.currentTimeMillis(),
            colorIndex = colorIndex
        )
        _notes.value = listOf(newNote) + _notes.value
    }

    fun updateNote(id: String, title: String, content: String, category: String, colorIndex: Int) {
        _notes.value = _notes.value.map {
            if (it.id == id) it.copy(title = title, content = content, category = category, colorIndex = colorIndex, timestamp = System.currentTimeMillis()) else it
        }
    }

    fun deleteNote(id: String) {
        _notes.value = _notes.value.filter { it.id != id }
    }
}

val NoteColors = listOf(
    Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF818CF8))),
    Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFF43F5E))),
    Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF34D399))),
    Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))),
    Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFFA78BFA)))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen() {
    val notes by NoteStorage.notes.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Barchasi") }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var editingNote by remember { mutableStateOf<NoteItem?>(null) }

    val categories = listOf("Barchasi", "Muhim", "Ish", "Shaxsiy")

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) || 
                            note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Barchasi" || note.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("ZIYO NOTES", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary) 
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                actions = {
                    IconButton(onClick = { 
                        editingNote = null
                        currentScreen = Screen.Editor 
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Yangi eslatma", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentScreen is Screen.Home) {
                FloatingActionButton(
                    onClick = { 
                        editingNote = null
                        currentScreen = Screen.Editor 
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Qo'shish")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                when (screen) {
                    is Screen.Home -> {
                        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Qaydlar bo'yicha qidirish...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Tozalash")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (filteredNotes.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Qaydlar topilmadi", color = Color.Gray, fontSize = 16.sp)
                                    }
                                }
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(filteredNotes, key = { it.id }) { note ->
                                        NoteCard(
                                            note = note,
                                            onClick = {
                                                editingNote = note
                                                currentScreen = Screen.Editor
                                            },
                                            onDelete = { NoteStorage.deleteNote(note.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is Screen.Editor -> {
                        NoteEditorScreen(
                            note = editingNote,
                            onSave = { title, content, category, colorIndex ->
                                if (editingNote == null) {
                                    NoteStorage.addNote(title, content, category, colorIndex)
                                } else {
                                    NoteStorage.updateNote(editingNote!!.id, title, content, category, colorIndex)
                                }
                                currentScreen = Screen.Home
                            },
                            onCancel = { currentScreen = Screen.Home }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoteCard(note: NoteItem, onClick: () -> Unit, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(note.timestamp))
    val brush = NoteColors.getOrElse(note.colorIndex) { NoteColors[0] }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = note.category.uppercase(),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "O'chirish", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = note.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = note.content,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = dateString,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun NoteEditorScreen(note: NoteItem?, onSave: (String, String, String, Int) -> Unit, onCancel: () -> Unit) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var category by remember { mutableStateOf(note?.category ?: "Shaxsiy") }
    var colorIndex by remember { mutableStateOf(note?.colorIndex ?: 0) }

    val categories = listOf("Muhim", "Ish", "Shaxsiy")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel) {
                Text("Bekor qilish")
            }
            Text(
                text = if (note == null) "Yangi qayd" : "Tahrirlash",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, content, category, colorIndex)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Saqlash")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Sarlavha...") },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = { Text("Matnni shu yerga yozing...") },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Kategoriya:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Mavzu rangi:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoteColors.forEachIndexed { index, brush ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(brush)
                        .clickable { colorIndex = index }
                        .then(
                            if (colorIndex == index) Modifier.border(2.dp, Color.Black, CircleShape) else Modifier
                        )
                )
            }
        }
    }
}

sealed class Screen {
    object Home : Screen()
    object Editor : Screen()
}