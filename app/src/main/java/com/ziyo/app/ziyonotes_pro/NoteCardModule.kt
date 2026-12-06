package uz.ziyoprime.notes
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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

class NotesViewModel {
    private val _notes = MutableStateFlow<List<Note>>(
        listOf(
            Note(title = "Ziyo Prime bilan reja", content = "Kelgusi loyihalar uchun Android Kotlin SDK 34 asosida mukammal arxitektura qurish.", category = "Ish", colorIndex = 0),
            Note(title = "Oziq-ovqat ro'yxati", content = "Sut, tuxum, qora non, olma, banan va maxsus shokolad.", category = "Shaxsiy", colorIndex = 1),
            Note(title = "G'oyalar va startap", content = "Sun'iy intellekt yordamida avtomatik ravishda mobil ilovalar yaratish platformasi.", category = "G'oya", colorIndex = 2)
        )
    )
    val notes: StateFlow<List<Note>> = _notes

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("Barchasi")
    val selectedCategory: StateFlow<String> = _selectedCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun saveNote(id: String?, title: String, content: String, category: String, colorIndex: Int) {
        val currentList = _notes.value.toMutableList()
        if (id == null) {
            currentList.add(0, Note(title = title, content = content, category = category, colorIndex = colorIndex))
        } else {
            val index = currentList.indexOfFirst { it.id == id }
            if (index != -1) {
                currentList[index] = currentList[index].copy(
                    title = title,
                    content = content,
                    category = category,
                    colorIndex = colorIndex,
                    timestamp = System.currentTimeMillis()
                )
            }
        }
        _notes.value = currentList
    }

    fun deleteNote(id: String) {
        _notes.value = _notes.value.filter { it.id != id }
    }
}

val noteColors = listOf(
    Color(0xFFFFF9C4), // Sariq
    Color(0xFFC8E6C9), // Yashil
    Color(0xFFBBDEFB), // Ko'k
    Color(0xFFF8BBD0), // Pushti
    Color(0xFFE1BEE7)  // Binafsha
)

val categories = listOf("Barchasi", "Ish", "Shaxsiy", "G'oya", "Muhim")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppScreen() {
    val viewModel = remember { NotesViewModel() }
    val notes by viewModel.notes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var currentScreen by remember { mutableStateOf("list") }
    var editingNote by remember { mutableStateOf<Note?>(null) }

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Barchasi" || note.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Scaffold(
        topBar = {
            if (currentScreen == "list") {
                TopAppBar(
                    title = { Text("Ziyo Notes 🚀", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                )
            }
        },
        floatingActionButton = {
            if (currentScreen == "list") {
                FloatingActionButton(
                    onClick = {
                        editingNote = null
                        currentScreen = "editor"
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Yangi eslatma", tint = Color.White)
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (currentScreen == "list") {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Eslatmalarni qidirish...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { viewModel.setSelectedCategory(cat) },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (filteredNotes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Eslatmalar topilmadi 📭", color = Color.Gray, fontSize = 16.sp)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(filteredNotes, key = { it.id }) { note ->
                                NoteItem(
                                    note = note,
                                    onClick = {
                                        editingNote = note
                                        currentScreen = "editor"
                                    },
                                    onDelete = { viewModel.deleteNote(note.id) }
                                )
                            }
                        }
                    }
                }
            } else {
                NoteEditorScreen(
                    note = editingNote,
                    onSave = { title, content, category, colorIndex ->
                        viewModel.saveNote(editingNote?.id, title, content, category, colorIndex)
                        currentScreen = "list"
                    },
                    onBack = { currentScreen = "list" }
                )
            }
        }
    }
}

@Composable
fun NoteItem(note: Note, onClick: () -> Unit, onDelete: () -> Unit) {
    val cardColor = noteColors.getOrElse(note.colorIndex) { noteColors[0] }
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateStr = sdf.format(Date(note.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "O'chirish", tint = Color.DarkGray)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = note.content,
                fontSize = 14.sp,
                color = Color.DarkGray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = note.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.DarkGray
                    )
                }
                Text(text = dateStr, fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(note: Note?, onSave: (String, String, String, Int) -> Unit, onBack: () -> Unit) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var category by remember { mutableStateOf(note?.category ?: "Ish") }
    var colorIndex by remember { mutableStateOf(note?.colorIndex ?: 0) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val availableCategories = listOf("Ish", "Shaxsiy", "G'oya", "Muhim")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (note == null) "Yangi eslatma" else "Tahrirlash") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (title.isNotBlank() || content.isNotBlank()) {
                            onSave(title, if (title.isBlank()) "Eslatma" else title, content, category, colorIndex)
                        }
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Saqlash")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(noteColors[colorIndex])
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Sarlavha...") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(onClick = { categoryExpanded = true }) {
                        Text("Kategoriya: $category")
                    }
                    DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        availableCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                noteColors.forEachIndexed { index, color ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { colorIndex = index },
                        contentAlignment = Alignment.Center
                    ) {
                        if (colorIndex == index) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier.fillMaxWidth().weight(1f),
                placeholder = { Text("Matn yozing...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )
        }
    }
}