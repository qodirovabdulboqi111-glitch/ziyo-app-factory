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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppRoot() {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(listOf<NoteItem>()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Barchasi") }
    
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var editingNote by remember { mutableStateOf<NoteItem?>(null) }

    // Ma'lumotlarni yuklash va saqlash
    LaunchedEffect(Unit) {
        notes = loadNotes(context)
        if (notes.isEmpty()) {
            notes = getInitialNotes()
            saveNotes(context, notes)
        }
    }

    fun saveAndRefresh(newNotes: List<NoteItem>) {
        notes = newNotes
        kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
            saveNotes(context, notes)
        }
    }

    val categories = listOf("Barchasi", "Shaxsiy", "Ish", "Muhim", "G'oyalar")

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Barchasi" || note.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                is Screen.Home -> {
                    Scaffold(
                        topBar = {
                            LargeTopAppBar(
                                title = { 
                                    Column {
                                        Text("ZIYO Qaydlar", fontWeight = FontWeight.Bold, fontSize = 28.sp)
                                        Text("Sizning barcha fikrlaringiz bir joyda", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                colors = TopAppBarDefaults.largeTopAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        },
                        floatingActionButton = {
                            FloatingActionButton(
                                onClick = {
                                    editingNote = null
                                    currentScreen = Screen.Editor
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                shape = CircleShape,
                                modifier = Modifier.size(68.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Yangi eslatma", modifier = Modifier.size(32.dp), tint = Color.White)
                            }
                        }
                    ) { padding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .padding(horizontal = 16.dp)
                        ) {
                            // Qidiruv paneli
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Qaydlarni qidirish...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = null)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                shape = RoundedCornerShape(24.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            )

                            // Kategoriyalar
                            ScrollableTabRow(
                                selectedTabIndex = categories.indexOf(selectedCategory),
                                edgePadding = 0.dp,
                                containerColor = Color.Transparent,
                                indicator = {},
                                divider = {},
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                categories.forEach { cat ->
                                    val isSelected = selectedCategory == cat
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) },
                                        modifier = Modifier.padding(end = 8.dp),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Ro'yxat
                            if (filteredNotes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.EditNote,
                                            contentDescription = null,
                                            modifier = Modifier.size(80.dp),
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            "Qaydlar topilmadi",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(filteredNotes, key = { it.id }) { note ->
                                        NoteCard(
                                            note = note,
                                            onClick = {
                                                editingNote = note
                                                currentScreen = Screen.Editor
                                            },
                                            onDelete = {
                                                val updated = notes.filter { it.id != note.id }
                                                saveAndRefresh(updated)
                                            },
                                            onFavoriteToggle = {
                                                val updated = notes.map {
                                                    if (it.id == note.id) it.copy(isFavorite = !it.isFavorite) else it
                                                }
                                                saveAndRefresh(updated)
                                            }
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
                        initialNote = editingNote,
                        onBack = { currentScreen = Screen.Home },
                        onSave = { title, content, category ->
                            val currentTime = System.currentTimeMillis()
                            val updated = if (editingNote != null) {
                                notes.map {
                                    if (it.id == editingNote!!.id) {
                                        it.copy(title = title, content = content, category = category, date = currentTime)
                                    } else it
                                }
                            } else {
                                listOf(
                                    NoteItem(
                                        id = UUID.randomUUID().toString(),
                                        title = title,
                                        content = content,
                                        category = category,
                                        date = currentTime,
                                        isFavorite = false
                                    )
                                ) + notes
                            }
                            saveAndRefresh(updated)
                            currentScreen = Screen.Home
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteCard(
    note: NoteItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale("uz"))
    val dateString = dateFormat.format(Date(note.date))

    val categoryColor = when (note.category) {
        "Shaxsiy" -> Color(0xFF4CAF50)
        "Ish" -> Color(0xFF2196F3)
        "Muhim" -> Color(0xFFF44336)
        else -> Color(0xFFFF9800)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(categoryColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = note.category,
                        fontSize = 12.sp,
                        color = categoryColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = dateString,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                IconButton(onClick = onFavoriteToggle, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = if (note.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (note.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.title.ifEmpty { "Nomsiz qayd" },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = note.content,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "O'chirish",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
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
    initialNote: NoteItem?,
    onBack: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    var category by remember { mutableStateOf(initialNote?.category ?: "Shaxsiy") }

    val categories = listOf("Shaxsiy", "Ish", "Muhim", "G'oyalar")
    var showCategoryMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (initialNote == null) "Yangi eslatma" else "Tahrirlash") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (title.isNotBlank() || content.isNotBlank()) {
                                onSave(title, content, category)
                            } else {
                                onBack()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Saqlash", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Kategoriya tanlash tugmasi
            Box {
                OutlinedButton(
                    onClick = { showCategoryMenu = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Label, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(category)
                }
                DropdownMenu(
                    expanded = showCategoryMenu,
                    onDismissRequest = { showCategoryMenu = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                showCategoryMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Sarlavha...", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true
            )

            Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("Matnni shu yerga yozing...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )
        }
    }
}

// Data va xotira funksiyalari
data class NoteItem(
    val id: String,
    val title: String,
    val content: String,
    val category: String,
    val date: Long,
    val isFavorite: Boolean
)

sealed class Screen {
    object Home : Screen()
    object Editor : Screen()
}

private const val PREFS_NAME = "ziyo_notes_prefs"
private const val KEY_NOTES = "notes_json"

fun saveNotes(context: Context, notes: List<NoteItem>) {
    try {
        val jsonArray = JSONArray()
        for (note in notes) {
            val obj = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("category", note.category)
                put("date", note.date)
                put("isFavorite", note.isFavorite)
            }
            jsonArray.put(obj)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_NOTES, jsonArray.toString()).apply()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun loadNotes(context: Context): List<NoteItem> {
    return try {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonString = prefs.getString(KEY_NOTES, null) ?: return emptyList()
        val jsonArray = JSONArray(jsonString)
        val list = mutableListOf<NoteItem>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                NoteItem(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    content = obj.getString("content"),
                    category = obj.getString("category"),
                    date = obj.getLong("date"),
                    isFavorite = obj.optBoolean("isFavorite", false)
                )
            )
        }
        list
    } catch (e: Exception) {
        emptyList()
    }
}

fun getInitialNotes(): List<NoteItem> {
    val now = System.currentTimeMillis()
    return listOf(
        NoteItem(
            id = "1",
            title = "Ziyo Prime bilan tanishuv",
            content = "Bu mukammal eslatmalar ilovasi bo'lib, barcha ma'lumotlaringizni xavfsiz va abadiy saqlaydi.",
            category = "Muhim",
            date = now,
            isFavorite = true
        ),
        NoteItem(
            id = "2",
            title = "Bugungi rejalar",
            content = "1. Kotlin dasturlash tilini o'rganish\n2. Yangi ilova yaratish\n3. Sport bilan shug'ullanish",
            category = "Ish",
            date = now - 3600000,
            isFavorite = false
        ),
        NoteItem(
            id = "3",
            title = "G'oyalar",
            content = "Sun'iy intellekt yordamida ovozli eslatmalarni matnga o'girish funksiyasini qo'shish.",
            category = "G'oyalar",
            date = now - 7200000,
            isFavorite = true
        )
    )
}