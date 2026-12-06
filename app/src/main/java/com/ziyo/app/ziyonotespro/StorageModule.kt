package com.ziyo.app.ziyonotespro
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




import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class StorageModule(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("ZiyoNotesProStorage", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_NOTES_LIST = "key_notes_json_data"
        private const val KEY_USER_SETTINGS = "key_user_settings_data"
    }

    data class NoteModel(
        val id: String,
        val title: String,
        val content: String,
        val timestamp: Long,
        val category: String,
        val isPinned: Boolean,
        val colorCode: Int
    )

    fun saveNotes(notes: List<NoteModel>) {
        try {
            val jsonString = gson.toJson(notes)
            prefs.edit().putString(KEY_NOTES_LIST, jsonString).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadNotes(): MutableList<NoteModel> {
        return try {
            val jsonString = prefs.getString(KEY_NOTES_LIST, null)
            if (jsonString.isNullOrEmpty()) {
                mutableListOf()
            } else {
                val type = object : TypeToken<MutableList<NoteModel>>() {}.type
                gson.fromJson(jsonString, type) ?: mutableListOf()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            mutableListOf()
        }
    }

    fun addNote(note: NoteModel): MutableList<NoteModel> {
        val currentNotes = loadNotes()
        currentNotes.add(0, note)
        saveNotes(currentNotes)
        return currentNotes
    }

    fun updateNote(updatedNote: NoteModel): MutableList<NoteModel> {
        val currentNotes = loadNotes()
        val index = currentNotes.indexOfFirst { it.id == updatedNote.id }
        if (index != -1) {
            currentNotes[index] = updatedNote
            saveNotes(currentNotes)
        }
        return currentNotes
    }

    fun deleteNote(noteId: String): MutableList<NoteModel> {
        val currentNotes = loadNotes()
        currentNotes.removeAll { it.id == noteId }
        saveNotes(currentNotes)
        return currentNotes
    }

    fun clearAllNotes() {
        prefs.edit().remove(KEY_NOTES_LIST).apply()
    }

    fun saveThemePreference(isDarkMode: Boolean) {
        prefs.edit().putBoolean(KEY_USER_SETTINGS, isDarkMode).apply()
    }

    fun loadThemePreference(): Boolean {
        return prefs.getBoolean(KEY_USER_SETTINGS, true)
    }
}