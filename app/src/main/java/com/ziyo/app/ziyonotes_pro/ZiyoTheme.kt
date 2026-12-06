package com.ziyoprime.app
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*



import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ZiyoPrimeApp() {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(loadNotes(context)) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory bdar = remember { mutableStateOf("Barchasi") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteItem?>(null) }
    
    val categories = listOf("Barchasi", "Muhim", "Shaxsiy", "Ish", "G'oyalar")

    val filteredNotes = notes.filter { note ->
        val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) || 
                            note.content.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory.value == "Barchasi" || note.category == selectedCategory.value
        matchesSearch && matchesCategory
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("ZIYO NOTES", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Abadiy xotira tizimi", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { 
                            notes = generateInitialNotes()
                            saveNotes(context, notes)
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Qayta yuklash")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                
                // Qidiruv satri
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Eslatmalarni qidirish...") },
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
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                )

                // Kategoriyalar filtri
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        val isSelected = selectedCategory.value == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory.value = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    editingNote = null
                    showAddDialog = true 
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Qo'shish", modifier = Modifier.size(28.dp))
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (filteredNotes.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Info, 
                        contentDescription = null, 
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Eslatmalar topilmadi", color = MaterialTheme.colorScheme.outline, fontSize = 16.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredNotes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            onClick = {
                                editingNote = note
                                showAddDialog = true
                            },
                            onDelete = {
                                notes = notes.filter { it.id != note.id }
                                saveNotes(context, notes)
                            },
                            onPin = {
                                notes = notes.map { if (it.id == note.id) it.copy(isPinned = !it.isPinned) else it }
                                saveNotes(context, notes)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        NoteEditDialog(
            note = editingNote,
            onDismiss = { showAddDialog = false },
            onSave = { title, content, category, colorIndex ->
                if (editingNote == null) {
                    val newNote = NoteItem(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        content = content,
                        category = category,
                        date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()),
                        colorIndex = colorIndex,
                        isPinned = false
                    )
                    notes = listOf(newNote) + notes
                } else {
                    notes = notes.map { 
                        if (it.id == editingNote!!.id) {
                            it.copy(title = title, content = content, category = category, colorIndex = colorIndex)
                        } else it 
                    }
                }
                saveNotes(context, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun NoteCard(
    note: NoteItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onPin: () -> Unit
) {
    val cardColors = listOf(
        Color(0xFFFFF9C4), // Sariq
        Color(0xFFE1F5FE), // Havorang
        Color(0xFFE8F5E9), // Yashil
        Color(0xFFFCE4EC), // Pushti
        Color(0xFFF3E5F5)  // Binafsha
    )
    val cardColor = cardColors.getOrElse(note.colorIndex) { cardColors[0] }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.category,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray.copy(alpha = 0.7f),
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Row {
                    IconButton(onClick = onPin, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Muhim",
                            tint = if (note.isPinned) Color(0xFFFFB300) else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "O'chirish",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = note.title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.Black,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = note.content,
                fontSize = 13.sp,
                color = Color.DarkGray,
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = note.date,
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun NoteEditDialog(
    note: NoteItem?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var category by remember { mutableStateOf(note?.category ?: "Shaxsiy") }
    var colorIndex by remember { mutableStateOf(note?.colorIndex ?: 0) }

    val categories = listOf("Muhim", "Shaxsiy", "Ish", "G'oyalar")
    val colors = listOf(
        Color(0xFFFFF9C4),
        Color(0xFFE1F5FE),
        Color(0xFFE8F5E9),
        Color(0xFFFCE4EC),
        Color(0xFFF3E5F5)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (note == null) "Yangi eslatma" t="Tahrirlash" else "Tahrirlash") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Sarlavha") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Matn") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Kategoriya:", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Rang:", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.forEachIndexed { index, color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(color, CircleShape)
                                .border(
                                    width = if (colorIndex == index) 2.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                                .clickable { colorIndex = index }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, content, category, colorIndex) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}

data class NoteItem(
    val id: String,
    val title: String,
    val content: String,
    val category: String,
    val date: String,
    val colorIndex: Int,
    val isPinned: Boolean
)

fun loadNotes(context: Context): List<NoteItem> {
    val prefs = context.getSharedPreferences("ziyoprime_notes_prefs", Context.MODE_PRIVATE)
    val jsonString = prefs.getString("notes_list", null) ?: return generateInitialNotes()
    try {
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
                    date = obj.getString("date"),
                    colorIndex = obj.getInt("colorIndex"),
                    isPinned = obj.getBoolean("isPinned")
                )
            )
        }
        return list
    } catch (e: Exception) {
        return generateInitialNotes()
    }
}

fun saveNotes(context: Context, notes: List<NoteItem>) {
    val prefs = context.getSharedPreferences("ziyoprime_notes_prefs", Context.MODE_PRIVATE)
    val jsonArray = JSONArray()
    for (note in notes) {
        val obj = JSONObject().apply {
            put("id", note.id)
            put("title", note.title)
            put("content", note.content)
            put("category", note.category)
            put("date", note.date)
            put("colorIndex", note.colorIndex)
            put("isPinned", note.isPinned)
        }
        jsonArray.put(obj)
    }
    prefs.edit().putString("notes_list", jsonArray.toString()).apply()
}

fun generateInitialNotes(): List<NoteItem> {
    return listOf(
        NoteItem(
            id = "1",
            title = "Ziyo Prime bilan tanishuv",
            content = "Bu mukammal Android ilovasi bo'lib, barcha ma'lumotlar localStorage (SharedPreferences) da abadiy saqlanadi.",
            category = "Muhim",
            date = "12.05.2024 14:30",
            colorIndex = 0,
            isPinned = true
        ),
        NoteItem(
            id = "2",
            title = "Bugungi rejalar",
            content = "1. Jetpack Compose animatsiyalarini o'rganish\n2. Kotlin SDK 34 da ilova tuzish\n3. Kodni optimizatsiya qilish.",
            category = "Ish",
            date = "12.05.2024 10:15",
            colorIndex = 1,
            isPinned = false
        ),
        NoteItem(
            id = "3",
            title = "Yangi loyiha g'oyasi",
            content = "Sun'iy intellekt yordamida avtomatik ravishda mobil ilovalar yaratuvchi ekotizim yaratish.",
            category = "G'oyalar",
            date = "11.05.2024 22:40",
            colorIndex = 2,
            isPinned = true
        ),
        NoteItem(
            id = "4",
            title = "Kitob o'qish ro'yxati",
            content = "1. 'Clean Code' - Robert Martin\n2. 'Atomic Habits' - James Clear",
            category = "Shaxsiy",
            date = "10.05.2024 09:00",
            colorIndex = 3,
            isPinned = false
        )
    )
}