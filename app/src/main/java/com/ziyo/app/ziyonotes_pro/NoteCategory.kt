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
import androidx.compose.foundation.*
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

class NotesStorage(context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_notes_prefs", Context.TYPE_PRIVATE)

    fun saveNotes(notes: List<NoteItem>) {
        val jsonArray = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("category", note.category)
                put("timestamp", note.timestamp)
                put("color", note.color)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("notes_data", jsonArray.toString()).apply()
    }

    fun loadNotes(): List<NoteItem> {
        val jsonStr = prefs.getString("notes_data", null) ?: return getInitialNotes()
        val list = mutableListOf<NoteItem>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    NoteItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        content = obj.getString("content"),
                        category = obj.getString("category"),
                        timestamp = obj.getLong("timestamp"),
                        color = obj.getInt("color")
                    )
                )
            }
        } catch (e: Exception) {
            return getInitialNotes()
        }
        return list
    }

    private fun getInitialNotes(): List<NoteItem> {
        val now = System.currentTimeMillis()
        return listOf(
            NoteItem("1", "Ziyo Prime bilan Salom!", "Bu sizning shaxsiy va abadiy eslatmalar ilovangiz. Istalgancha qaydlar yarating!", "Shaxsiy", now - 3600000, 0xFF6200EE.toInt()),
            NoteItem("2", "Dasturlash rejalari", "Kotlin va Jetpack Compose yordamida mukammal ilovalar yasash sirini o'rganish.", "Ish", now - 7200000, 0xFF03DAC5.toInt()),
            NoteItem("3", "Xaridlar ro'yxati", "Sut, non, mevalar, shokolad va sifatli qahva xarid qilish esdan chiqmasin.", "Xarid", now - 10800000, 0xFFFFB74D.toInt())
        )
    }
}

class NotesViewModel(context: Context) {
    private val storage = NotesStorage(context)
    private val _notes = MutableStateFlow(storage.loadNotes())
    val notes: StateFlow<List<NoteItem>> = _notes.asStateFlow()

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

    fun addOrUpdateNote(id: String?, title: String, content: String, category: String, color: Int) {
        val currentList = _notes.value.toMutableList()
        if (id == null) {
            val newNote = NoteItem(
                id = UUID.randomUUID().toString(),
                title = title.ifEmpty { "Nomsiz eslatma" },
                content = content,
                category = category,
                timestamp = System.currentTimeMillis(),
                color = color
            )
            currentList.add(0, newNote)
        } else {
            val index = currentList.indexOfFirst { it.id == id }
            if (index != -1) {
                currentList[index] = currentList[index].copy(
                    title = title,
                    content = content,
                    category = category,
                    timestamp = System.currentTimeMillis(),
                    color = color
                )
            }
        }
        _notes.value = currentList
        storage.saveNotes(currentList)
    }

    fun deleteNote(id: String) {
        val currentList = _notes.value.filter { it.id != id }
        _notes.value = currentList
        storage.saveNotes(currentList)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppRoot() {
    val context = LocalContext.current
    val viewModel = remember { NotesViewModel(context) }
    val notes by viewModel.notes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var editingNote by remember { mutableStateOf<NoteItem?>(null) }

    val categories = listOf("Barchasi", "Shaxsiy", "Ish", "Xarid", "Muhim")

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Barchasi" || note.category == selectedCategory
        matchesSearch && matchesCategory
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF6200EE),
            secondary = Color(0xFF03DAC5),
            background = Color(0xFFF5F5F7),
            surface = Color.White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val screen = currentScreen) {
                is Screen.Home -> {
                    Scaffold(
                        topBar = {
                            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                                TopAppBar(
                                    title = {
                                        Text(
                                            "Ziyo Notes",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    actions = {
                                        IconButton(onClick = {
                                            editingNote = null
                                            currentScreen = Screen.Editor
                                        }) {
                                            Icon(Icons.Default.AddCircle, contentDescription = "Yangi", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                                )

                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { viewModel.setSearchQuery(it) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    placeholder = { Text("Qaydlar ichidan qidirish...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                                Icon(Icons.Default.Clear, contentDescription = null)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = Color.LightGray
                                    )
                                )

                                ScrollableTabRow(
                                    selectedTabIndex = categories.indexOf(selectedCategory),
                                    edgePadding = 16.dp,
                                    containerColor = Color.Transparent,
                                    indicator = {},
                                    divider = {}
                                ) {
                                    categories.forEach { cat ->
                                        val isSelected = selectedCategory == cat
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.setSelectedCategory(cat) },
                                            label = { Text(cat) },
                                            modifier = Modifier.padding(end = 8.dp, bottom = 8.dp),
                                            shape = RoundedCornerShape(20.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            FloatingActionButton(
                                onClick = {
                                    editingNote = null
                                    currentScreen = Screen.Editor
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                                shape = CircleShape
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Qo'shish", modifier = Modifier.size(28.dp))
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
                                    Text("Qaydlar topilmadi", color = Color.Gray, fontSize = 16.sp)
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    item { Spacer(modifier = Modifier.height(4.dp)) }
                                    items(filteredNotes, key = { it.id }) { note ->
                                        NoteCard(
                                            note = note,
                                            onClick = {
                                                editingNote = note
                                                currentScreen = Screen.Editor
                                            },
                                            onDelete = { viewModel.deleteNote(note.id) }
                                        )
                                    }
                                    item { Spacer(modifier = Modifier.height(80.dp)) }
                                }
                            }
                        }
                    }
                }
                is Screen.Editor -> {
                    NoteEditorScreen(
                        note = editingNote,
                        categories = categories.filter { it != "Barchasi" },
                        onSave = { title, content, cat, color ->
                            viewModel.addOrUpdateNote(editingNote?.id, title, content, cat, color)
                            currentScreen = Screen.Home
                        },
                        onBack = { currentScreen = Screen.Home }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteCard(note: NoteItem, onClick: () -> Unit, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateStr = dateFormat.format(Date(note.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(note.color))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = note.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Black,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "O'chirish", tint = Color.LightGray)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.content,
                fontSize = 14.sp,
                color = Color.DarkGray,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = note.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = dateStr,
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    note: NoteItem?,
    categories: List<String>,
    onSave: (String, String, String, Int) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var selectedCategory by remember { mutableStateOf(note?.category ?: categories.firstOrNull() ?: "Shaxsiy") }

    val colors = listOf(
        0xFF6200EE.toInt(),
        0xFF03DAC5.toInt(),
        0xFFFFB74D.toInt(),
        0xFFEF5350.toInt(),
        0xFF66BB6A.toInt(),
        0xFFAB47BC.toInt()
    )
    var selectedColor by remember { mutableStateOf(note?.color ?: colors[0]) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (note == null) "Yangi qayd" : else "Tahrirlash", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                actions = {
                    IconButton(onClick = { onSave(title, content, selectedCategory, selectedColor) }) {
                        Icon(Icons.Default.Check, contentDescription = "Saqlash", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Sarlavha...") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.LightGray
                )
            )

            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                indicator = {},
                divider = {}
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        modifier = Modifier.padding(end = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Rang:", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                colors.forEach { colorInt ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(colorInt))
                            .clickable { selectedColor = colorInt }
                            .then(
                                if (selectedColor == colorInt) Modifier.border(2.dp, Color.Black, CircleShape)
                                else Modifier
                            )
                    )
                }
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                placeholder = { Text("Eslatmat matnini shu yerga yozing...") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.LightGray
                )
            )

            Button(
                onClick = { onSave(title, content, selectedCategory, selectedColor) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Saqlash", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

sealed class Screen {
    object Home : Screen()
    object Editor : Screen()
}