package com.ziyo.app.smarttask_pro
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





import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ziyoprime.smarttaskpro.data.AppDatabase

class SettingsActivity : ComponentActivity() {
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)

        setContent {
            var isDarkMode by remember { mutableStateOf(true) }
            var pomodoroTime by remember { mutableStateOf("25 daqiqa") }
            var showTimeDialog by remember { mutableStateOf(false) }

            MaterialTheme(
                colorScheme = if (isDarkMode) {
                    darkColorScheme(
                        primary = Color(0xFF6366F1),
                        background = Color(0xFF0F172A),
                        surface = Color(0xFF1E293B),
                        onSurface = Color(0xFFF8FAFC)
                    )
                } else {
                    lightColorScheme(
                        primary = Color(0xFF4F46E5),
                        background = Color(0xFFF1F5F9),
                        surface = Color(0xFFFFFFFF),
                        onSurface = Color(0xFF0F172A)
                    )
                }
            ) {
                Scaffold(
                    topBar = {
                        @OptIn(ExperimentalMaterial3Api::class)
                        TopAppBar(
                            title = { Text("Sozlamalar ⚙️", fontWeight = FontWeight.Bold) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga")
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
                            .background(MaterialTheme.colorScheme.background)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Tizim Sozlamalari", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Qorong'u rejim (Dark Mode)", fontSize = 16.sp)
                                    Switch(
                                        checked = isDarkMode,
                                        onCheckedChange = { isDarkMode = it }
                                    )
                                }

                                Divider(color = Color.Gray.copy(alpha = 0.2f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Standart Pomodoro vaqti", fontSize = 16.sp)
                                        Text(pomodoroTime, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    TextButton(onClick = { showTimeDialog = true }) {
                                        Text("O'zgartirish")
                                    }
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Ma'lumotlar bazasi", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                                Button(
                                    onClick = {
                                        val json = db.exportToJson()
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, json)
                                        }
                                        startActivity(Intent.createChooser(intent, "JSON Export"))
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("JSON sifatida eksport qilish")
                                }

                                OutlinedButton(
                                    onClick = {
                                        val dbHelper = AppDatabase(this@SettingsActivity)
                                        val dbWritable = dbHelper.writableDatabase
                                        dbWritable.execSQL("DELETE FROM ${AppDatabase.TABLE_TASKS}")
                                        Toast.makeText(this@SettingsActivity, "Barcha ma'lumotlar tozalandi!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                                ) {
                                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Barcha ma'lumotlarni o'chirish")
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Ilova haqida", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("SmartTask Pro v1.0.0", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Arxitektor: ZIYO PRIME Enterprise", fontSize = 12.sp, color = Color.Gray)
                                Text("SDK 34 Native Kotlin / Jetpack Compose / SQLite", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }

                    if (showTimeDialog) {
                        AlertDialog(
                            onDismissRequest = { showTimeDialog = false },
                            title = { Text("Pomodoro vaqtini tanlang") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("15 daqiqa", "25 daqiqa", "45 daqiqa", "60 daqiqa").forEach { time ->
                                        TextButton(
                                            onClick = {
                                                pomodoroTime = time
                                                showTimeDialog = false
                                                Toast.makeText(this@SettingsActivity, "Saqlandi: $time", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(time, fontSize = 16.sp)
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showTimeDialog = false }) {
                                    Text("Yopish")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}