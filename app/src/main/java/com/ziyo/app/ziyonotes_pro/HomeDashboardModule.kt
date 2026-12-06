package uz.ziyoprime.notesapp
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

// --- Data Model ---
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val colorIndex: Int = 0
)

// --- Storage Helper ---
class NoteStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ziyo_notes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getNotes(): MutableList<Note> {
        val json = prefs.getString("notes_list", null) ?: return getDefaultNotes()
        val type = object : TypeToken<MutableList<Note>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveNotes(notes: List<Note>) {
        val json = gson.toJson(notes)
        prefs.edit().putString("notes_list", json).apply()
    }

    private fun getDefaultNotes(): MutableList<Note> {
        val defaultList = mutableListOf(
            Note(title = "Ziyo Prime bilan Salom!", content = "Bu sizning shaxsiy va mukammal eslatmalar ilovangiz. Barcha ma'lumotlar avtomatik ravishda saqlanadi.", category = "Muhim", colorIndex = 0),
            Note(title = "Bugungi rejalar", content = "1. Kotlin dasturlashni o'rganish\n2. Yangi ilova yaratish\n3. Sport bilan shug'ullanish", category = "Shaxsiy", colorIndex = 1),
            Note(title = "G'oyalar", content = "Sun'iy intellekt yordamida super ilovalar yasash va foydalanuvchilarga ulashish.", categoryIsh = "Ish", category = "Ish", colorIndex = 2)
        )
        saveNotes(defaultList)
        return defaultList
    }
}

// --- Main UI Component ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZiyoNotesApp() {
    val context = LocalContext.current
    val storage = remember { NoteStorage(context) }
    var notes by remember { mutableStateOf(storage.getNotes()) }
    
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Barchasi") }
    
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var editingNote by remember { mutableStateOf<Note?>(null) }

    val categories = listOf("Barchasi", "Muhim", "Shaxsiy", "Ish", "G'oya")

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) || 
                            note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Barchasi" || note.category == selectedCategory
        matchesSearch && matchesCategory
    }.sortedByDescending { it.timestamp }

    val noteColors = listOf(
        Color(0xFFE3F2FD), // Soft Blue
        Color(0xFFF3E5F5), // Soft Purple
        Color(0xFFE8F5E9), // Soft Green
        Color(0xFFFFFDE7), // Soft Yellow
        Color(0xFFFFEBEE)  // Soft Red
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("Ziyo Notes", fontWeight = FontWeight.Bold, fontSize = 22.sp) 
                },
                actions = {
                    IconButton(onClick = { 
                        editingNote = null
                        currentScreen = Screen.Editor
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Yangi eslatma", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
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
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Qo'shish")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            AnimatedContent(targetState = currentScreen, label = "ScreenTransition") { screen ->
                when (screen) {
                    is Screen.Home -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(16.dp)
                        ) {
                            // Search Bar
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Eslatmalarni qidirish...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Tozalash")
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.LightGray
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Category Filter Chips
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(categories) { category ->
                                    FilterChip(
                                        selected = selectedCategory == category,
                                        onClick = { selectedCategory = category },
                                        label = { Text(category) },
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Notes List
                            if (filteredNotes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = null,
                                            modifier = Modifier.size(64.dp),
                                            tint = Color.Gray
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Eslatmalar topilmadi", color = Color.Gray, fontSize = 16.sp)
                                    }
                                }
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .weight(1f)
                                ) {
                                    items(filteredNotes, key = { it.id }) { note ->
                                        NoteCard(
                                            note = note,
                                            cardColor = noteColors[note.colorIndex % noteColors.size],
                                            onClick = {
                                                editingNote = note
                                                currentScreen = Screen.Editor
                                            },
                                            onDelete = {
                                                notes = notes.toMutableList().apply { remove(note) }
                                                storage.saveNotes(notes)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is Screen.Editor -> {
                        NoteEditorScreen(
                            noteToEdit = editingNote,
                            categories = categories.filter { it != "Barchasi" },
                            noteColors = noteColors,
                            onSave = { title, content, category, colorIndex ->
                                val trimmedTitle = title.trim()
                                val trimmedContent = content.trim()
                                if (trimmedTitle.isNotEmpty() || trimmedContent.isNotEmpty()) {
                                    val updatedList = notes.toMutableList()
                                    if (editingNote != null) {
                                        val index = updatedList.indexOfFirst { it.id == editingNote!!.id }
                                        if (index != -1) {
                                            updatedList[index] = editingNote!!.copy(
                                                title = if (trimmedTitle.isEmpty()) "Nomsiz eslatma" else trimmedTitle,
                                                content = trimmedContent,
                                                category = category,
                                                colorIndex = colorIndex,
                                                timestamp = System.currentTimeMillis()
                                            )
                                        }
                                    } else {
                                        val newNote = Note(
                                            title = if (trimmedTitle.isEmpty()) "Nomsiz eslatma" else trimmedTitle,
                                            content = trimmedContent,
                                            category = category,
                                            colorIndex = colorIndex
                                        )
                                        updatedList.add(0, newNote)
                                    }
                                    notes = updatedList
                                    storage.saveNotes(notes)
                                }
                                currentScreen = Screen.Home
                            },
                            onCancel = {
                                currentScreen = Screen.Home
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoteCard(
    note: Note,
    cardColor: Color,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(note.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = note.category,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.content,
                fontSize = 14.sp,
                color = Color.DarkGray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateString,
                    fontSize = 10.sp,
                    color = Color.Gray
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "O'chirish",
                        tint = Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteToEdit: Note?,
    categories: List<String>,
    noteColors: List<Color>,
    onSave: (String, String, String, Int) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(noteToEdit?.title ?: "") }
    var content by remember { mutableStateOf(noteToEdit?.content ?: "") }
    var selectedCategory by remember { mutableStateOf(noteToEdit?.category ?: categories.firstOrNull() ?: "Muhim") }
    var selectedColorIndex by remember { mutableStateOf(noteToEdit?.colorIndex ?: 0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Top Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel) {
                Text("Bekor qilish", fontSize = 16.sp)
            }
            
            Button(
                onClick = { onSave(title, content, selectedCategory, selectedColorIndex) },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Saqlash")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title Input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("Sarlavha...") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.LightGray
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Category selection
        Text("Kategoriya:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Color selection
        Text("Mavzu rangi:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            noteColors.forEachIndexed { index, color ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(color)
                        .clickable { selectedColorIndex = index },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedColorIndex == index) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.Black.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Content Input
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            placeholder = { Text("Eslatmat matnini shu yerga yozing...") },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.LightGray
            )
        )
    }
}

// --- Navigation helper sealed class ---
sealed class Screen {
    object Home : Screen()
    object Editor : Screen()
}