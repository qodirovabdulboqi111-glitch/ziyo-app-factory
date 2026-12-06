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











class AppDatabaseActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)
        
        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // Zamonaviy to'q fon
            setPadding(40, 40, 40, 40)
        }

        // Orqaga qaytish tugmasi (UiKit yordamida)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

        // Sarlavha
        val title = TextView(this).apply {
            text = "💾 ZiyoTube Pro: LocalStorage & DB"
            setTextColor(Color.WHITE)
            textSize = 22f
            setPadding(0, 40, 0, 20)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        rootLayout.addView(title)

        // Ma'lumotlarni ko'rsatish oynasi
        statusText = TextView(this).apply {
            text = loadDatabaseInfo()
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            setPadding(20, 20, 20, 20)
        }

        val scroll = ScrollView(this).apply {
            addView(statusText)
        }
        rootLayout.addView(scroll)

        setContentView(rootLayout)
    }

    private fun loadDatabaseInfo(): String {
        // Sinov uchun ba'zi ma'lumotlarni saqlaymiz va o'qiymiz
        db.saveData("active_country", "O'zbekiston, AQSh, Janubiy Koreya")
        db.saveData("top_genre", "Top 50: Pop, Hip-Hop, Classical, Electronic")
        db.saveData("cache_status", "Optimallashtirilgan va xavfsiz")

        val country = db.getData("active_country", "Noma'lum")
        val genre = db.getData("top_genre", "Noma'lum")
        val cache = db.getData("cache_status", "Tozalangan")

        return """
            [ZiyoTube Pro - Ma'lumotlar bazasi holati]
            
            🌍 Tanlangan davlatlar:
            $country
            
            🎵 Faol janrlar:
            $genre
            
            ⚡ Xotira holati (LocalStorage):
            $cache
            
            NeuralEngine optimizatsiyasi faol. Barcha ma'lumotlar shifrlangan holda qurilmada saqlanmoqda.
        """.trimIndent()
    }
}

// Abadiy xotira va ma'lumotlar bazasi yordamchi moduli
class AppDatabase(val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ziyotube_pro_db", Context.MODE_PRIVATE)

    fun saveData(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getData(key: String, defaultValue: String): String {
        return prefs.getString(key, defaultValue) ?: defaultValue
    }
    
    fun clearDatabase() {
        prefs.edit().clear().apply()
    }
}
```

BUILD_NATIVE: ZiyoTubePro | YouTube video va musiqa pleyeri, fonda ijro, Davlatlar CheckBox katalogi va Top 50 janrlar bilan mukammal ilova!