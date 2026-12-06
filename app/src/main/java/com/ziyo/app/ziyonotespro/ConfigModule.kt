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





import org.json.JSONArray
import org.json.JSONObject

class ConfigModule(private val context: Context) {

    private val prefsName = "ziyo_notes_secure_config"
    private val preferences: SharedPreferences = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_THEME_MODE = "key_theme_dark_mode"
        private const val KEY_USER_SETTINGS = "key_user_global_settings"
        private const val KEY_SYNC_TIMESTAMP = "key_last_sync_time"
        private const val KEY_APP_VERSION = "key_current_app_version"
    }

    init {
        initializeDefaultConfigs()
    }

    private fun initializeDefaultConfigs() {
        if (!preferences.contains(KEY_APP_VERSION)) {
            val editor = preferences.edit()
            editor.putString(KEY_APP_VERSION, "1.0.0-PRO")
            editor.putBoolean(KEY_THEME_MODE, true)
            editor.putLong(KEY_SYNC_TIMESTAMP, System.currentTimeMillis())
            editor.apply()
        }
    }

    fun setDarkModeEnabled(isEnabled: Boolean) {
        preferences.edit().putBoolean(KEY_THEME_MODE, isEnabled).apply()
    }

    fun isDarkModeEnabled(): Boolean {
        return preferences.getBoolean(KEY_THEME_MODE, true)
    }

    fun getThemeBackgroundColor(): Int {
        return if (isDarkModeEnabled()) {
            Color.parseColor("#121212")
        } else {
            Color.parseColor("#FFFFFF")
        }
    }

    fun getThemeTextColor(): Int {
        return if (isDarkModeEnabled()) {
            Color.parseColor("#FFFFFF")
        } else {
            Color.parseColor("#212121")
        }
    }

    fun saveCustomSetting(key: String, value: String) {
        val jsonString = preferences.getString(KEY_USER_SETTINGS, "{}")
        val jsonObject = JSONObject(jsonString ?: "{}")
        jsonObject.put(key, value)
        preferences.edit().putString(KEY_USER_SETTINGS, jsonObject.toString()).apply()
    }

    fun getCustomSetting(key: String, defaultValue: String): String {
        val jsonString = preferences.getString(KEY_USER_SETTINGS, "{}")
        val jsonObject = JSONObject(jsonString ?: "{}")
        return jsonObject.optString(key, defaultValue)
    }

    fun updateSyncTimestamp() {
        preferences.edit().putLong(KEY_SYNC_TIMESTAMP, System.currentTimeMillis()).apply()
    }

    fun getLastSyncTimestamp(): Long {
        return preferences.getLong(KEY_SYNC_TIMESTAMP, 0L)
    }

    fun exportConfigAsJson(): String {
        val root = JSONObject()
        root.put("app_version", preferences.getString(KEY_APP_VERSION, "1.0.0"))
        root.put("dark_mode", isDarkModeEnabled())
        root.put("last_sync", getLastSyncTimestamp())
        
        val customSettingsStr = preferences.getString(KEY_USER_SETTINGS, "{}")
        root.put("custom_settings", JSONObject(customSettingsStr ?: "{}"))
        
        return root.toString(4)
    }

    fun clearAllConfigs() {
        preferences.edit().clear().apply()
        initializeDefaultConfigs()
    }
}