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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
            Note(title = "ZIYO PRIME bilan tanishuv", content = "Bu eslatmalar ilovasi sizning barcha fikrlaringizni xavfsiz va qulay tarzda saqlaydi, bro!", category = "Muhim", colorIndex = 0),
            Note(title = "Bugungi vazifalar", content = "1. Kotlin kodini yozish\n2. UI dizaynni mukammal qilish\n3. Test qilish", category = "Ish", colorIndex = 1),
            Note(title = "Oziq-ovqat ro'yxati", content = "Non, sut, mevalar, shokolad va qahva.", category = "Shaxsiy", colorIndex = 2)
        )
    )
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

    fun saveNote(id: String?, title: String, content: String, category: String, colorIndex: Int) {
        if (title.isBlank() && content.isBlank()) return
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
    Color(0xFFFFF59D), // Yellow
    Color(0xFFCE93D8), // Purple
    Color(0xFF80CBC4), // Teal
    Color(0xFFFFCC80), // Orange
    Color(0xFF9FA8DA)  // Indigo
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppRoot() {
    val viewModel = remember { NotesViewModel() }
    val notes by viewModel.notes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var currentScreen = remember { mutableStateOf("home") }
    var activeNoteToEdit = remember { mutableStateOf<Note?>(null) }

    val categories = listOf("Barchasi", "Muhim", "Ish", "Shaxsiy")

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) || 
                            note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Barchasi" || note.category == selectedCategory
        matchesSearch && matchesCategory
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF6200EE),
            secondary = Color(0xFF03DAC6),
            background = Color(0xFFF8F9FA),
            surface = Color.White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen.value) {
                "home" -> {
                    Scaffold(
                        topBar = {
                            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                                TopAppBar(
                                    title = { Text("ZIYO Notes", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                                    actions = {
                                        IconButton(onClick = { 
                                            activeNoteToEdit.value = null
                                            currentScreen.value = "editor"
                                        }) {
                                            Icon(Icons.Default.Add, contentDescription = "Yangi eslatma")
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                                }
                                
                                // Qidiruv satri
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { viewModel.setSearchQuery(it) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    placeholder = { Text("Qaydlar bo'yicha qidirish...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                                Icon(Icons.Default.Clear, contentDescription = null)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )

                                // Filtrlar
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    categories.forEach { cat ->
                                        FilterChip(
                                            selected = selectedCategory == cat,
                                            onClick = { viewModel.setSelectedCategory(cat) },
                                            label = { Text(cat) }
                                        )
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            FloatingActionButton(
                                onClick = {
                                    activeNoteToEdit.value = null
                                    currentScreen.value = "editor"
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                                shape = CircleShape
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Qo'shish")
                            }
                        }
                    ) { padding ->
                        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                            if (filteredNotes.isEmpty()) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Eslatmalar topilmadi, bro!", color = Color.Gray, fontSize = 16.sp)
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(vertical = 12.dp)
                                ) {
                                    items(filteredNotes, key = { it.id }) { note ->
                                        NoteItemCard(
                                            note = note,
                                            onClick = {
                                                activeNoteToEdit.value = note
                                                currentScreen.value = "editor"
                                            },
                                            onDelete = { viewModel.deleteNote(note.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "editor" -> {
                    NoteEditorScreen(
                        noteToEdit = activeNoteToEdit.value,
                        categories = categories.filter { it != "Barchasi" },
                        onSave = { title, content, category, colorIndex ->
                            viewModel.saveNote(activeNoteToEdit.value?.id, title, content, category, colorIndex)
                            currentScreen.value = "home"
                        },
                        onBack = { currentScreen.value = "home" }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteItemCard(note: Note, onClick: () -> Unit, onDelete: () -> Unit) {
    val cardColor = noteColors.getOrElse(note.colorIndex) { noteColors[0] }
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(note.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title.ifEmpty { "Nomsiz qayd" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.DarkGray,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = note.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.DarkGray
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = note.content,
                fontSize = 14.sp,
                color = Color.DarkGray.copy(alpha = 0.8f),
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateString,
                    fontSize = 11.sp,
                    color = Color.DarkGray.copy(alpha = 0.6f)
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "O'chirish", tint = Color.DarkGray.copy(alpha = 0.7f))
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
    onSave: (String, String, String, Int) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(noteToEdit?.title ?: "") }
    var content by remember { mutableStateOf(noteToEdit?.content ?: "") }
    var selectedCategory by remember { mutableStateOf(noteToEdit?.category ?: categories.first()) }
    var selectedColorIndex by remember { mutableStateOf(noteToEdit?.colorIndex ?: 0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (noteToEdit == null) "Yangi eslatma" else "Tahrirlash") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                actions = {
                    IconButton(onClick = { onSave(title, content, selectedCategory, selectedColorIndex) }) {
                        Icon(Icons.Default.Check, contentDescription = "Saqlash")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(noteColors[selectedColorIndex].copy(alpha = 0.3f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Rang tanlash
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Kategoriya tanlash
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

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Sarlavha...") },
                textStyle = LocalTextStyle.current.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                placeholder = { Text("Fikrlaringizni shu yerga yozing, bro...") },
                textStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )
        }
    }
})