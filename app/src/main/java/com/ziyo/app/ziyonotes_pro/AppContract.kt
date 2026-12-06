package dev.ziyoprime.app
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

// --- DATA & STATE ---
data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String,
    val isCompleted: Boolean = false,
    val date: String = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
)

class TaskViewModel {
    private val _tasks = MutableStateFlow(
        listOf(
            TaskItem(title = "Ziyo Prime bilan Android APK yig'ish", category = "Dasturlash", isCompleted = true),
            TaskItem(title = "Kotlin Compose UI modullarini sinovdan o'tkazish", category = "Dasturlash"),
            TaskItem(title = "10,000 qadam yurish va suv ichish", category = "Salomatlik"),
            TaskItem(title = "AI arxitekturasi bo'yicha kitob o'qish", category = "Shaxsiy"),
            TaskItem(title = "Yangi loyiha uchun dizayn konseptini tuzish", category = "Dizayn")
        )
    )
    val tasks: StateFlow<List<TaskItem>> = _tasks.asStateFlow()

    private val _filter = MutableStateFlow("Hammasi")
    val filter: StateFlow<String> = _filter.asStateFlow()

    fun addTask(title: String, category: String) {
        if (title.isBlank()) return
        val newTask = TaskItem(title = title, category = category)
        _tasks.value = listOf(newTask) + _tasks.value
    }

    fun toggleTask(id: String) {
        _tasks.value = _tasks.value.map {
            if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it
        }
    }

    fun deleteTask(id: String) {
        _tasks.value = _tasks.value.filter { it.id != id }
    }

    fun setFilter(category: String) {
        _filter.value = category
    }
}

// --- UI COMPONENTS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZiyoTaskApp() {
    val viewModel = remember { TaskViewModel() }
    val tasks by viewModel.tasks.collectAsState()
    val filter by viewModel.filter.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Dasturlash") }

    val categories = listOf("Hammasi", "Dasturlash", "Salomatlik", "Shaxsiy", "Dizayn")

    val filteredTasks = remember(tasks, filter) {
        if (filter == "Hammasi") tasks else tasks.filter { it.category == filter }
    }

    val primaryGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6), Color(0xFFEC4899))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(primaryGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("ZIYO PRIME TASK", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                            Text("Senior AI Assistant", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Color(0xFF6366F1),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Yangi vazifa")
            }
        },
        containerColor = Color(0xFF0B0F19)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF0B0F19))
        ) {
            // Filter Chips
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(filter),
                edgePadding = 16.dp,
                containerColor = Color.Transparent,
                divider = {}
            ) {
                categories.forEach { cat ->
                    val selected = filter == cat
                    Tab(
                        selected = selected,
                        onClick = { viewModel.setFilter(cat) },
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (selected) Color(0xFF6366F1) else Color(0xFF1E293B))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (selected) Color.White else Color.Gray,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Task List
            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Vazifalar topilmadi, bro!", color = Color.Gray, fontSize = 16.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskCard(task = task, onToggle = { viewModel.toggleTask(task.id) }, onDelete = { viewModel.deleteTask(task.id) })
                    }
                }
            }
        }

        // Add Task Dialog
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                containerColor = Color(0xFF1E293B),
                title = { Text("Yangi vazifa qo'shish", color = Color.White) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            placeholder = { Text("Vazifa nomi...", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366F1),
                                unfocusedBorderColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Kategoriya:", color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("Dasturlash", "Salomatlik", "Shaxsiy").forEach { cat ->
                                val isSel = newCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) Color(0xFF6366F1) else Color(0xFF0F172A))
                                        .clickable { newCategory = cat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(cat, color = if (isSel) Color.White else Color.Gray, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.addTask(newTitle, newCategory)
                            newTitle = ""
                            showDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                    ) {
                        Text("Qo'shish", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Bekor qilish", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
fun TaskCard(task: TaskItem, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF6366F1),
                    uncheckedColor = Color.Gray
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    color = if (task.isCompleted) Color.Gray else Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0F172A))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(task.category, color = Color(0xFF8B5CF6), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(task.date, color = Color.Gray, fontSize = 10.sp)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "O'chirish", tint = Color.Gray.copy(alpha = 0.6f))
            }
        }
    }
}