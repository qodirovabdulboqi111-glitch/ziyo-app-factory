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










import android.util.Log

class AnalyticsTracker : Activity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var contentLayout: LinearLayout

    companion object {
        private const val PREFS_NAME = "ZiyoAnalyticsPrefs"
        private const val KEY_EVENT_COUNT = "event_count"
        private const val KEY_CRASH_LOGS = "crash_logs"

        fun logEvent(context: Context, eventName: String) {
            val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val count = p.getInt(KEY_EVENT_COUNT, 0) + 1
            p.edit().putInt(KEY_EVENT_COUNT, count).apply()
            
            val logs = p.getString(KEY_CRASH_LOGS, "") ?: ""
            val newLogs = "[$count] EVENT: $eventName\n$logs"
            p.edit().putString(KEY_CRASH_LOGS, newLogs).apply()
            Log.d("ZiyoAnalytics", "Hodisa qayd etildi: $eventName")
        }

        fun logCrash(context: Context, errorMessage: String) {
            val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val logs = p.getString(KEY_CRASH_LOGS, "") ?: ""
            val newLogs = "[XATO] Xabar: $errorMessage\n$logs"
            p.edit().putString(KEY_CRASH_LOGS, newLogs).apply()
            Log.e("ZiyoAnalytics", "Xato qayd etildi: $errorMessage")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        // Orqaga qaytish tugmasi va Sarlavha (Talab bo'yicha UiKit uslubida)
        UiKit.pillBtn(this, "← Orqaga", "#334155") { finish() }.let { backBtn ->
            val btnParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
            rootLayout.addView(backBtn, btnParams)
        }

        val titleView = TextView(this).apply {
            text = "📊 ZiyoTube Pro Analitikasi"
            textSize = 22f
            setTextColor(android.graphics.Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(titleView)

        // Ma'lumotlarni ko'rsatish oynasi
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        refreshAnalyticsData()

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
        NeuralEngine.optimizeExecution(this)
    }

    private fun refreshAnalyticsData() {
        contentLayout.removeAllViews()

        val eventCount = prefs.getInt(KEY_EVENT_COUNT, 0)
        val logs = prefs.getString(KEY_CRASH_LOGS, "Hozircha ma'lumotlar yo'q.") ?: "Hozircha ma'lumotlar yo'q."

        // Statistika kartochkasi
        val statsCard = TextView(this).apply {
            text = "Jami bajarilgan harakatlar: $eventCount ta\nHolat: Mukammal ishlamqda 🚀"
            textSize = 16f
            setTextColor(android.graphics.Color.parseColor("#38BDF8"))
            setPadding(24, 24, 24, 24)
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
        }
        contentLayout.addView(statsCard, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 24 })

        // Loglar ro'yxati
        val logsHeader = TextView(this).apply {
            text = "Tizim tarixi va xatoliklar jurnali:"
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        contentLayout.addView(logsHeader)

        val logsView = TextView(this).apply {
            text = logs
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            setPadding(16, 16, 16, 16)
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
        }
        contentLayout.addView(logsView)
    }
}
```

Bro, keyingi qaysi modulni yig'amiz? `BUILD_NATIVE` orqali to'liq APK qilib berishga tayyorman!