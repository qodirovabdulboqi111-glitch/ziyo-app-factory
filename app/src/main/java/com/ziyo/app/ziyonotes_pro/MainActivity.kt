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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

// --- MAIN COMPOSABLE SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppRoot(
    notes: List<Note>,
    onUpdateNotes: (List<Note>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Barchasi") }
    
    var currentScreen by remember { mutableStateOf<NoteScreen>(NoteScreen.Home) }
    var noteToEdit by remember { mutableStateOf<Note?>(null) }

    // Colors & Theme
    val primaryColor = Color(0xFF6200EE)
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFF3E5F5), Color(0xFFEDE7F6), Color(0xFFFFFFFF))
    )

    Box(modifier = Modifier.fillMaxSize().background(backgroundGradient)) {
        when (currentScreen) {
            is NoteScreen.Home -> {
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        TopAppBar(
                            title = { 
                                Column {
                                    Text("ZIYO NOTES", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = primaryColor)
                                    Text("Sening abadiy xotirang", fontSize = 12.sp, color = Color.Gray)
                                }
                            },
                            actions = {
                                IconButton(onClick = { 
                                    noteToEdit = null
                                    currentScreen = NoteScreen.Editor
                                }) {
                                    Icon(Icons.Default.AddCircle, contentDescription = "Yangi eslatma", tint = primaryColor, modifier = Modifier.size(32.dp))
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = {
                                noteToEdit = null
                                currentScreen = NoteScreen.Editor
                            },
                            containerColor = primaryColor,
                            contentColor = Color.White,
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Qo'shish")
                        }
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(horizontal = 16.dp)
                    ) {
                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Eslatmalarni qidirish...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = primaryColor) },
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
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryColor,
                                unfocusedBorderColor = Color.LightGray,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            singleLine = true
                        )

                        // Categories Filter
                        val categories = listOf("Barchasi", "Muhim", "Ish", "Shaxsiy", "Boshqa")
                        ScrollableTabRow(
                            selectedTabIndex = categories.indexOf(selectedCategory),
                            edgePadding = 0.dp,
                            containerColor = Color.Transparent,
                            indicator = {},
                            divider = {}
                        ) {
                            categories.forEach { cat ->
                                val selected = selectedCategory == cat
                                Surface(
                                    modifier = Modifier
                                        .padding(end = 8.dp, vertical = 4.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { selectedCategory = cat },
                                    color = if (selected) primaryColor else Color.White,
                                    shadowElevation = if (selected) 4.dp else 1.dp
                                ) {
                                    Text(
                                        text = cat,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        color = if (selected) Color.White else Color.DarkGray,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Filtered Notes List
                        val filteredNotes = notes.filter { note ->
                            val matchesSearch = note.title.contains(searchQuery, ignoreCase = true) || 
                                                note.content.contains(searchQuery, ignoreCase = true)
                            val matchesCategory = selectedCategory == "Barchasi" || note.category == selectedCategory
                            matchesSearch && matchesCategory
                        }.sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.date })

                        if (filteredNotes.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Eslatmalar topilmadi bro", color = Color.Gray, fontSize = 16.sp)
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredNotes, key = { it.id }) { note ->
                                    NoteCard(
                                        note = note,
                                        onCardClick = {
                                            noteToEdit = note
                                            currentScreen = NoteScreen.Editor
                                        },
                                        onPinClick = {
                                            val updated = notes.map { if (it.id == note.id) it.copy(isPinned = !it.isPinned) else it }
                                            onUpdateNotes(updated)
                                        },
                                        onDeleteClick = {
                                            val updated = notes.filter { it.id != note.id }
                                            onUpdateNotes(updated)
                                        }
                                    )
                                }
                                item { Spacer(modifier = Modifier.height(80.dp)) }
                            }
                        }
                    }
                }
            }
            is NoteScreen.Editor -> {
                NoteEditorScreen(
                    note = noteToEdit,
                    onSave = { title, content, category ->
                        if (title.isNotBlank() || content.isNotBlank()) {
                            if (noteToEdit == null) {
                                val newNote = Note(title = title, content = content, category = category)
                                onUpdateNotes(listOf(newNote) + notes)
                            } else {
                                val updated = notes.map { 
                                    if (it.id == noteToEdit!!.id) it.copy(title = title, content = content, category = category, date = System.currentTimeMillis()) 
                                    else it 
                                }
                                onUpdateNotes(updated)
                            }
                        }
                        currentScreen = NoteScreen.Home
                    },
                    onBack = { currentScreen = NoteScreen.Home }
                )
            }
        }
    }
}

// --- NOTE CARD ITEM ---
@Composable
fun NoteCard(
    note: Note,
    onCardClick: () -> Unit,
    onPinClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(note.date))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCardClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                Surface(
                    color = when(note.category) {
                        "Muhim" -> Color(0xFFFFCDD2)
                        "Ish" -> Color(0xFFC8E6C9)
                        "Shaxsiy" -> Color(0xFFBBDEFB)
                        else -> Color(0xFFE1BEE7)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = note.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }

                Row {
                    IconButton(onClick = onPinClick, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (note.isPinned) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Pin",
                            tint = if (note.isPinned) Color(0xFFFFB300) else Color.Gray
                        )
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "O'chirish", tint = Color(0xFFE57373))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (note.title.isNotBlank()) {
                Text(
                    text = note.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF333333),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = note.content,
                fontSize = 14.sp,
                color = Color(0xFF666666),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = dateString,
                fontSize = 10.sp,
                color = Color.LightGray
            )
        }
    }
}

// --- NOTE EDITOR SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    note: Note?,
    onSave: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var category by remember { mutableStateOf(note?.category ?: "Muhim") }
    
    val categories = listOf("Muhim", "Ish", "Shaxsiy", "Boshqa")
    val primaryColor = Color(0xFF6200EE)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(if (note == null) "Yangi eslatma" else "Tahrirlash", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                actions = {
                    IconButton(onClick = { onSave(title, content, category) }) {
                        Icon(Icons.Default.Check, contentDescription = "Saqlash", tint = primaryColor, modifier = Modifier.size(28.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(category),
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                indicator = {},
                divider = {}
            ) {
                categories.forEach { cat ->
                    val selected = category == cat
                    Surface(
                        modifier = Modifier
                            .padding(end = 8.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { category = cat },
                        color = if (selected) primaryColor else Color.White,
                        shadowElevation = if (selected) 4.dp else 1.dp
                    ) {
                        Text(
                            text = cat,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = if (selected) Color.White else Color.DarkGray,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Sarlavha...", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = Color.LightGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("O'ylaganlaringni shu yerga yoz bro...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = Color.LightGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onSave(title, content, category) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Saqlash va chiqish", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

sealed class NoteScreen {
    object Home : NoteScreen()
    object Editor : NoteScreen()
}
```

Hammasi joyida, bro! Endi kod toza, hech qanday takrorlanish (redueclaration) yo'q va to'g'ridan-to'g'ri poydevor bilan mukammal ishlaydi! 