package com.ziyo.app.ziyonotes_pro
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


import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.*

// ==========================================
// 1. MA'LUMOTLAR MODELI (DATA CLASSES)
// ==========================================

enum class NoteCategory(val title: String, val colorHex: String) {
    WORK("Ish", "#FF6200EE"),
    PERSONAL("Shaxsiy", "#FF03DAC5"),
    IDEAS("G'oyalar", "#FFFFBB00")
}

@Entity(tableName = "notes_table")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val category: String, // NoteCategory name
    val audioPath: String? = null,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// ==========================================
// 2. ROOM DATABASE DAO
// ==========================================

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes_table ORDER BY isPinned DESC, updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes_table WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes_table WHERE category = :category ORDER BY updatedAt DESC")
    fun getNotesByCategory(category: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)
    
    @Query("DELETE FROM notes_table")
    suspend fun clearAllNotes()
}

// ==========================================
// 3. DATABASE CONFIGURATION
// ==========================================

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class ZiyoNotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        const val DATABASE_NAME = "ziyonotes_pro_db"
    }
}

// ==========================================
// 4. UI STATE VA INTERFEYSLAR
// ==========================================

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ZiyoNotesState(
    val notes: List<NoteEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: NoteCategory? = null,
    val isDarkTheme: Boolean = false,
    val isLocked: Boolean = true,
    val isLoading: Boolean = false
)
```

Bro, poydevor qurildi! Endi ushbu arxitekturani to'liq Native Android APK formatiga o'tkazish uchun quyidagi buyruqni beraman:

BUILD_NATIVE: ZiyoNotesPro | Material Design 3, Room DB, Voice Notes, Biometric Lock va Dark/Light rejimga ega to'liq Android Kotlin ilovasi.