package com.ziyoprime.reminders
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*



import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- MUKAMMAL TEMA VA DIZAYN ---
private val ZiyoDarkColors = darkColorScheme(
    primary = Color(0xFF6C63FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF4834DF),
    secondary = Color(0xFFFF6584),
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF1F5F9),
    error = Color(0xFFEF4444)
)

private val ZiyoLightColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFEC4899),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    error = Color(0xFFDC2626)
)

@Composable
fun ZiyoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) ZiyoDarkColors else ZiyoLightColors
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}

// --- DATA MODEL & REPOSITORY ---
data class Reminder(
    val id: String = System.currentTimeMillis().toString(),
    val title: String,
    val description: String,
    val date: String,
    val isCompleted: Boolean = false,
    val priority: Int = 1 // 1: Oddiy, 2: Muhim, 3: Juda muhim
)

class ReminderRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ziyo_reminders_prefs", Context.MODE_PRIVATE)
    
    private val _reminders = MutableStateFlow<List<Reminder>>(loadInitialData())
    val reminders: StateFlow<List<Reminder>> = _reminders.asStateFlow()

    private fun loadInitialData(): List<Reminder> {
        val saved = prefs.getString("reminders_json", null)
        if (saved.isNullOrEmpty()) {
            return listOf(
                Reminder(title = "Ziyo Prime bilan uchrashuv", description: "Yangi ilova arxitekturasi bo'yicha muhokama", date = "Bugun, 18:00", priority = 3),
                Reminder(title = "Kotlin Compose o'rganish", description: "StateFlow va coroutines optimizatsiyasi", date = "Ertaga, 10:00", priority = 2),
                Reminder(title = "Sport bilan shug'ullanish", description: "30 minut yugurish va badantarbiya", date = "Har kuni, 07:00", priority = 1)
            )
        }
        // Oddiy va tezkor parslash (Real production uchun JSON ishlatiladi, bu yerda soddalashtirilgan)
        return listOf()
    }

    fun addReminder(title: String, desc: String, date: String, priority: Int) {
        val newList = _reminders.value + Reminder(title = title, description = desc, date = date, priority = priority)
        _reminders.value = newList
        saveToPrefs(newList)
    }

    fun toggleComplete(id: String) {
        val newList = _reminders.value.map { 
            if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it 
        }
        _reminders.value = newList
        saveToPrefs(newList)
    }

    fun deleteReminder(id: String) {
        val newList = _reminders.value.filter { it.id != id }
        _reminders.value = newList
        saveToPrefs(newList)
    }

    private fun saveToPrefs(list: List<Reminder>) {
        // SharedPreferences ga saqlash logikasi
        val titles = list.joinToString(";;;") { "${it.id}|${it.title}|${it.description}|${it.date}|${it.isCompleted}|${it.priority}" }
        prefs.edit().putString("reminders_string_db", titles).apply()
    }

    init {
        val savedStr = prefs.getString("reminders_string_db", null)
        if (!savedStr.isNullOrEmpty()) {
            val items = savedStr.split(";;;").mapNotNull { 
                val parts = it.split("|")
                if (parts.size == 6) {
                    Reminder(parts[0], parts[1], parts[2], parts[3], parts[4].toBoolean(), parts[5].toInt())
                } else null
            }
            if (items.isNotEmpty()) {
                _reminders.value = items
            }
        }
    }
}

// --- UI COMPONENTS & MAIN SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZiyoRemindersApp() {
    val context = LocalContext.current
    val repository = remember { ReminderRepository(context) }
    val reminders by repository.reminders.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredReminders = reminders.filter { 
        it.title.contains(searchQuery, ignoreCaseId = true) || 
        it.description.contains(searchQuery, ignoreCaseId = true) 
    }

    ZiyoTheme {
        Scaffold(
            topBar = {
                LargeTopAppBar(
                    title = {
                        Column {
                            Text("Ziyo Reminders", fontWeight = FontWeight.Bold, fontSize = 28.sp)
                            Text("Barcha eslatmalar nazorat ostida", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Yangi eslatma")
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp)
            ) {
                // Qidiruv paneli
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    placeholder = { Text("Eslatmalarni qidirish...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Ro'yxat
                if (filteredReminders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        alignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHoroutines) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Eslatmalar topilmadi bro!", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredReminders, key = { it.id }) { reminder ->
                            ReminderCard(
                                reminder = reminder,
                                onToggle = { repository.toggleComplete(reminder.id) },
                                onDelete = { repository.deleteReminder(reminder.id) }
                            )
                        }
                    }
                }
            }
        }

        // Yangi eslatma qo'shish oynasi
        if (showAddDialog) {
            AddReminderDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { title, desc, date, priority ->
                    repository.addReminder(title, desc, date, priority)
                    showAddDialog = false
                }
            )
        }
    }
}

// Yordamchi kengaytma funksiya case-insensitive qidiruv uchun
private fun String.contains(other: String, ignoreCaseId: Boolean): String.() -> Boolean = {
    this.lowercase().contains(other.lowercase())
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReminderCard(
    reminder: Reminder,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (reminder.priority) {
        3 -> Color(0xFFEF4444)
        2 -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = onToggle,
                onLongClick = onDelete
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ustuvorlik belgisi
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(priorityColor)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else null
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = reminder.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = reminder.date,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = onToggle) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Bajarildi",
                    tint = if (reminder.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun AddReminderDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("Bugun") }
    var priority by remember { mutableStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yangi eslatma", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Sarlavha") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Tavsif") },
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Vaqt / Sana") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Muhimlik:", fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1 to "Oddiy", 2 to "Muhim", 3 to "Olov").forEach { (p, label) ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title, description, date, priority)
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Qo'shish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}