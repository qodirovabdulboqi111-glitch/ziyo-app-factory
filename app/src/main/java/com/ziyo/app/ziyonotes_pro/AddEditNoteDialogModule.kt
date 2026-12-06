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
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String,
    val colorIndex: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// --- LOCAL STORAGE MANAGER ---
class NotesRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ziyo_notes_prefs", Context.MODE_PRIVATE)

    fun getNotes(): List<Note> {
        val jsonStr = prefs.getString("saved_notes", null) ?: return getDefaultNotes()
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
                        colorIndex = obj.getInt("colorIndex"),
                        timestamp = obj.getLong("timestamp")
                    )
                )
            }
            list.sortedByDescending { it.timestamp }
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
                put("colorIndex", note.colorIndex)
                put("timestamp", note.timestamp)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("saved_notes", jsonArray.toString()).apply()
    }

    private fun getDefaultNotes(): List<Note> {
        return listOf(
            Note(title = "ZIYO PRIME bilan salom!", content = "Bu sizning shaxsiy va zamonaviy eslatmalar ilovangiz. Barcha ma'lumotlar avtomatik saqlanadi.", category = "Muhim", colorIndex = 0),
            Note(title = "Rejalar va G'oyalar", content = "1. Mobil ilova yaratish\n2. Kotlin va Jetpack Compose o'rganish\n3. AI yordamidan foydalanish", category = "Shaxsiy", colorIndex = 1),
            Note(title = "Xaridlar ro'yxati", content = "- Sut\n- Non\n- Qahva\n- Mevalar", category = "Ish", colorIndex = 2)
        )
    }
}

// --- VIEWMODEL ---
class NotesViewModel(context: Context) {
    private val repository = NotesRepository(context)
    private val _notes = MutableStateFlow<List<Note>>(repository.getNotes())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Barchasi")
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
            val newNote = Note(title = title, content = content, category = category, colorIndex = colorIndex)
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
        _notes.value = currentList.sortedByDescending { it.timestamp }
        repository.saveNotes(_notes.value)
    }

    fun deleteNote(id: String) {
        val currentList = _notes.value.filter { it.id != id }
        _notes.value = currentList
        repository.saveNotes(currentList)
    }
}

// --- UI THEME & COLORS ---
val NoteColors = listOf(
    Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))), // Indigo/Purple
    Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))), // Blue
    Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857))), // Emerald
    Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706))), // Amber
    Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C)))  // Red
)

val NoteBackgroundColors = listOf(
    Color(0xFFEEF2FF),
    Color(0xFFEFF6FF),
    Color(0xFFECFDF5),
    Color(0xFFFFFBEB),
    Color(0xFFFEF2F2)
)

// --- MAIN COMPOSABLE ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppScreen() {
    val context = LocalContext.current
    val viewModel = remember { NotesViewModel(context) }
    
    val notes by viewModel.notes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var selectedNoteForEdit by remember { mutableStateOf<Note?>(null) }

    val categories = listOf("Barchasi", "Muhim", "Shaxsiy", "Ish", "G'oya")

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) || 
                            note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Barchasi" || note.category == selectedCategory
        matchesSearch && matchesCategory
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF6366F1),
            onPrimary = Color.White,
            background = Color(0xFFF8FAFC),
            surface = Color.White,
            onSurface = Color(0xFF1E293B)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) + slideInHorizontally(initialOffsetX = { it }) togetherWith
                        fadeOut(animationSpec = tween(300)) + slideOutHorizontally(targetOffsetX = { -it })
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        is Screen.Home -> {
                            HomeScreen(
                                notes = filteredNotes,
                                searchQuery = searchQuery,
                                categories = categories,
                                selectedCategory = selectedCategory,
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                onCategorySelect = { viewModel.setCategory(it) },
                                onNoteClick = { note ->
                                    selectedNoteForEdit = note
                                    currentScreen = Screen.AddEdit
                                },
                                onAddClick = {
                                    selectedNoteForEdit = null
                                    currentScreen = Screen.AddEdit
                                },
                                onDeleteNote = { viewModel.deleteNote(it) }
                            )
                        }
                        is Screen.AddEdit -> {
                            AddEditScreen(
                                note = selectedNoteForEdit,
                                categories = categories.filter { it != "Barchasi" },
                                onSave = { title, content, category, colorIndex ->
                                    viewModel.addOrUpdateNote(
                                        id = selectedNoteForEdit?.id,
                                        title = title,
                                        content = content,
                                        category = category,
                                        colorIndex = colorIndex
                                    )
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
}

sealed class Screen {
    object Home : Screen()
    object AddEdit : Screen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    notes: List<Note>,
    searchQuery: String,
    categories: List<String>,
    selectedCategory: String,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onNoteClick: (Note) -> Unit,
    onAddClick: () -> Unit,
    onDeleteNote: (String) -> Unit
) {
    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    alignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ZIYO NOTES",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Fikrlaringiz va rejalaringiz",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                    FloatingActionButton(
                        onClick = onAddClick,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Yangi eslatma")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Qidiruv paneli
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Qaydlar bo'yicha qidirish...", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = null, tint = Color.Gray)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC)
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Filtrlar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { onCategorySelect(category) },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFF1F5F9),
                                labelColor = Color(0xFF475569)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (notes.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Create,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Eslatmalar topilmadi",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notes, key = { it.id }) { note ->
                        NoteItem(
                            note = note,
                            onClick = { onNoteClick(note) },
                            onDelete = { onDeleteNote(note.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoteItem(
    note: Note,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(note.timestamp))
    val bgCardColor = NoteBackgroundColors.getOrElse(note.colorIndex) { Color(0xFFEEF2FF) }
    val accentBrush = NoteColors.getOrElse(note.colorIndex) { NoteColors[0] }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgCardColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Chap tarafdagi rangli chiziq
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(110.dp)
                    .background(accentBrush)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    alignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = note.category,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "O'chirish",
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = note.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = note.content,
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = dateString,
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    note: Note?,
    categories: List<String>,
    onSave: (String, String, String, Int) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var selectedCategory by remember { mutableStateOf(note?.category ?: categories.firstOrNull() ?: "Muhim") }
    var selectedColorIndex by remember { mutableStateOf(note?.colorIndex ?: 0) }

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
                    IconButton(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                onSave(title, content, selectedCategory, selectedColorIndex)
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Saqlash", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Kategoriyalar
            Text(text = "Kategoriya", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Rang tanlash
            Text(text = "Mavzu rangi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NoteBackgroundColors.forEachIndexed { index, color ->
                    val isSelected = selectedColorIndex == index
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                            .clickable { selectedColorIndex = index },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Sarlavha
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Sarlavha...") },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            // Matn
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                placeholder = { Text("Eslatma matnini kiriting...") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            // Saqlash tugmasi
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        onSave(title, content, selectedCategory, selectedColorIndex)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(text = "Saqlash", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}