package com.ziyo.app.menga_ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*









import androidx.appcompat.app.AppCompatDelegate

class ThemeManager(private val activity: Activity) {

    private val prefs: SharedPreferences = 
        activity.getSharedPreferences("ziyotube_theme_prefs", Context.MODE_PRIVATE)

    companion object {
        const val THEME_DARK = "dark"
        const val THEME_LIGHT = "light"
        const val THEME_SYSTEM = "system"
        
        // ZiyoTube Pro Dinamik Ranglar Palitrasi (Material 3 Dark & Light)
        object Colors {
            val DarkPrimary = Color.parseColor("#FF0033")      // YouTube Red / Ziyo Red
            val DarkSurface = Color.parseColor("#121212")      // Deep Dark Background
            val DarkCard = Color.parseColor("#1E1E1E")         // Card Surface
            val DarkTextPrimary = Color.parseColor("#FFFFFF")  // Pure White
            val DarkTextSecondary = Color.parseColor("#AAAAAA")// Gray

            val LightPrimary = Color.parseColor("#CC0000")     // Classic Red
            val LightSurface = Color.parseColor("#F8F9FA")     // Clean Light Background
            val LightCard = Color.parseColor("#FFFFFF")        // White Card
            val LightTextPrimary = Color.parseColor("#212121") // Dark Gray Text
            val LightTextSecondary = Color.parseColor("#666666")// Medium Gray
        }
    }

    init {
        applySavedTheme()
    }

    /**
     * Joriy rejimni saqlash va darhol qo'llash
     */
    fun setTheme(themeMode: String) {
        prefs.edit().putString("app_theme", themeMode).apply()
        applySavedTheme()
    }

    /**
     * Saqlangan rejimni aniqlash va aktivlashtirish
     */
    private fun applySavedTheme() {
        val currentTheme = prefs.getString("app_theme", THEME_SYSTEM) ?: THEME_SYSTEM
        
        when (currentTheme) {
            THEME_DARK -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                applyCustomThemeColors(true)
            }
            THEME_LIGHT -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                applyCustomThemeColors(false)
            }
            else -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                val isDarkMode = (activity.resources.configuration.uiMode and 
                        android.content.res.Configuration.UI_MODE_NIGHT_MASK) == 
                        android.content.res.Configuration.UI_MODE_NIGHT_YES
                applyCustomThemeColors(isDarkMode)
            }
        }
    }

    /**
     * Activity oynasiga ranglar va talab qilingan standart Header (Orqaga tugmasi) ni qo'shish
     */
    private fun applyCustomThemeColors(isDark: Boolean) {
        val rootView = activity.findViewById<ViewGroup>(android.R.id.content)?.getChildAt(0)
        
        if (rootView != null) {
            // Orqa fonni sozlash
            rootView.setBackgroundColor(if (isDark) Colors.DarkSurface else Colors.LightSurface)

            // Agar LinearLayout bo'lsa, tepasiga qoidaga ko'ra UiKit orqaga tugmasini joylaymiz
            if (rootView is LinearLayout) {
                // Dublikat qo'shilmasligi uchun tekshiramiz
                var hasBackBtn = false
                for (i in 0 until rootView.childCount) {
                    if (rootView.getChildAt(i).tag == "ziyo_auto_back_btn") {
                        hasBackBtn = true
                        break
                    }
                }

                if (!hasBackBtn && activity::class.java.simpleName != "SplashActivity" && 
                    activity::class.java.simpleName != "SovereignModule1") {
                    
                    val backButtonContainer = UiKit.pillBtn(
                        activity, 
                        "← Orqaga", 
                        if (isDark) "#334155" else "#E2E8F0"
                    ) {
                        activity.finish()
                    }
                    backButtonContainer.tag = "ziyo_auto_back_btn"
                    
                    // Eng tepaga (1-o'ringa) joylash
                    rootView.addView(backButtonContainer, 0)
                }
            }
        }
    }

    /**
     * Hozirgi holat qorong'i rejimdami yoki yo'q tekshirish
     */
    fun isCurrentDark(): Boolean {
        val currentTheme = prefs.getString("app_theme", THEME_SYSTEM) ?: THEME_SYSTEM
        return when (currentTheme) {
            THEME_DARK -> true
            THEME_LIGHT -> false
            else -> {
                (activity.resources.configuration.uiMode and 
                        android.content.res.Configuration.UI_MODE_NIGHT_MASK) == 
                        android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
        }
    }
}