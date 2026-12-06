package uz.ziyoprime.notes.module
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

// --- DATA MODEL ---
data class NoteItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String,
    val colorIndex: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// --- LOCAL STORAGE MANAGER ---
class NotesStorage(context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_notes_prefs", Context.MODE_PRIVATE)

    fun saveNotes(notes: List<NoteItem>) {
        val jsonArray = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("category", note.category)
                put("colorIndex", note.colorIndex)
                put("timestamp", note.timestamp)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("notes_data", jsonArray.toString()).apply()
    }

    fun loadNotes(): List<NoteItem> {
        val jsonStr = prefs.getString("notes_data", null) ?: return getDefaultNotes()
        return try {
            val list = mutableListOf<NoteItem>()
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    NoteItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        content = obj.getString("content"),
                        category = obj.getString("category"),
                        colorIndex = obj.getInt("colorIndex"),
                        timestamp = obj.getLong("timestamp")
                    )
                )
            }
            list
        } catch (e: Exception) {
            getDefaultNotes()
        }
    }

    private fun getDefaultNotes(): List<NoteItem> {
        return listOf(
            NoteItem(title = "Ziyo Prime bilan tanishuv", content = "Bu ilova sening barcha g'oyalaring va muhim eslatmalaringni abadiy saqlaydi, bro!", category = "Muhim", colorIndex = 0),
            NoteItem(title = "Dasturlash rejalari", content = "Kotlin va Jetpack Compose yordamida eng zamonaviy ilovalarni yaratishni o'rganish.", category = "O'qish", colorIndex = 1),
            NoteItem(title = "Bugungi xaridlar", content = "1. Sut\n2. Non\n3. Qahva donachalari\n4. Yangi klaviatura", category = "Shaxsiy", colorIndex = 2)
        )
    }
}

// --- VIEWMODEL ---
class NotesViewModel(context: Context) {
    private val storage = NotesStorage(context)
    
    private val _notes = MutableStateFlow<List<NoteItem>>(storage.loadNotes())
    val notes: StateFlow<List<NoteItem>> = _notes.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Hammasi")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addOrUpdateNote(id: String?, title: String, content: String, category: String, colorIndex: Int) {
        val currentList = _notes.value.toMutableList()
        if (id == null) {
            val newNote = NoteItem(title = title, content = content, category = category, colorIndex = colorIndex)
            currentList.add(0, newNote)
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
        storage.saveNotes(currentList)
    }

    fun deleteNote(id: String) {
        val currentList = _notes.value.filter { it.id != id }
        _notes.value = currentList
        storage.saveNotes(currentList)
    }
}

// --- UI COMPONENTS ---
val NoteColors = listOf(
    Brush.linearGradient(listOf(Color(0xFF6A11CB), Color(0xFF2575FC))), // Deep Purple-Blue
    Brush.linearGradient(listOf(Color(0xFFFF416C), Color(0xFFFF4B2B))), // Vibrant Sunset
    Brush.linearGradient(listOf(Color(0xFF11998E), Color(0xFF38EF7D))), // Fresh Mint
    Brush.linearGradient(listOf(Color(0xFFF7971E), Color(0xFFFFD200))), // Sunny Gold
    Brush.linearGradient(listOf(Color(0xFF232526), Color(0xFF414345)))  // Dark Space
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppModule() {
    val context = LocalContext.current
    val viewModel = remember { NotesViewModel(context) }

    val notes by viewModel.notes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var editingNote by remember { mutableStateOf<NoteItem?>(null) }

    val categories = listOf("Hammasi", "Muhim", "Shaxsiy", "O'qish", "Ish")

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Hammasi" || note.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Scaffold(
        containerColor = Color(0xFF0F172A),
        floatingActionButton = {
            if (currentScreen is Screen.Home) {
                FloatingActionButton(
                    onClick = {
                        editingNote = null
                        currentScreen = Screen.Editor
                    },
                    containerColor = Color(0xFF3B82F6),
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Yangi eslatma")
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            AnimatedContent(targetState = currentScreen, label = "ScreenTransition") { screen ->
                when (screen) {
                    is Screen.Home -> {
                        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            // Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                alignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Ziyo Qaydlar",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Barcha fikrlaring bir joyda",
                                        fontSize = 14.sp,
                                        color = Color.Gray
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF1E293B),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Search Bar
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Eslatmalarni qidirish...", color = Color.Gray) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF3B82F6),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedContainerColor = Color(0xFF1E293B),
                                    unfocusedContainerColor = Color(0xFF1E293B),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Categories Filter
                            Row(modifier = Modifier.fillMaxWidth()) {
                                categories.forEach { cat ->
                                    val isSelected = selectedCategory == cat
                                    Surface(
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { viewModel.setCategory(cat) },
                                        color = if (isSelected) Color(0xFF3B82F6) else Color(0xFF1E293B)
                                    ) {
                                        Text(
                                            text = cat,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            color = if (isSelected) Color.White else Color.Gray,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Notes List
                            if (filteredNotes.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Eslatmalar topilmadi", color = Color.Gray, fontSize = 16.sp)
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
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
                                }
                            }
                        }
                    }
                    is Screen.Editor -> {
                        NoteEditorScreen(
                            note = editingNote,
                            categories = categories.filter { it != "Hammasi" },
                            onSave = { title, content, category, colorIndex ->
                                viewModel.addOrUpdateNote(editingNote?.id, title, content, category, colorIndex)
                                currentScreen = Screen.Home
                            },
                            onBack = { currentScreen = Screen.Home }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoteCard(note: NoteItem, onClick: () -> Unit, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val dateStr = dateFormat.format(Date(note.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NoteColors[note.colorIndex % NoteColors.size])
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    alignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = note.category.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "O'chirish", tint = Color.White.copy(alpha = 0.8f))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = note.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = note.content,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = dateStr,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.6f)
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
    var selectedCategory by remember { mutableStateOf(note?.category ?: categories.firstOrNull() ?: "Muhim") }
    var selectedColorIndex by remember { mutableStateOf(note?.colorIndex ?: 0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(16.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            alignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga", tint = Color.White)
            }
            Text(
                text = if (note == null) "Yangi eslatma" else "Tahrirlash",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            IconButton(
                onClick = {
                    if (title.isNotBlank() || content.isNotBlank()) {
                        onSave(title, content.ifBlank { "Matnsiz eslatma" }, selectedCategory, selectedColorIndex)
                    }
                }
            ) {
                Icon(Icons.Default.Check, contentDescription = "Saqlash", tint = Color(0xFF3B82F6))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title Input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Sarlavha...", color = Color.Gray) },
            textStyle = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )

        // Categories Selection
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Surface(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedCategory = cat },
                    color = if (isSelected) Color(0xFF3B82F6) else Color(0xFF1E293B)
                ) {
                    Text(
                        text = cat,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = if (isSelected) Color.White else Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Color Picker
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            NoteColors.forEachIndexed { index, brush ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .padding(end = 8.dp)
                        .clip(CircleShape)
                        .background(brush)
                        .clickable { selectedColorIndex = index },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedColorIndex == index) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Content Input
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            modifier = Modifier.fillMaxWidth().weight(1f),
            placeholder = { Text("Eslatma matnini shu yerga yozing...", color = Color.Gray) },
            textStyle = TextStyle(fontSize = 16.sp, color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )
    }
}

sealed class Screen {
    object Home : Screen()
    object Editor : Screen()
}