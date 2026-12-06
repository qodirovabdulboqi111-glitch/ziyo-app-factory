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







import android.net.ConnectivityManager
import android.net.NetworkCapabilities






class NetworkChangeReceiver : Activity() {

    private lateinit var statusTextView: TextView
    private lateinit var rootLayout: LinearLayout
    private val networkReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (context != null) {
                updateNetworkStatus(isNetworkAvailable(context))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner va dizayn (ThemeManager & UiKit standarti)
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.parseColor("#0F172A")) // Zamonaviy to'q fon
        }

        // Orqaga qaytish tugmasi (Talab qilinganidek UiKit ishlatildi)
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backButton)

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "ZiyoTube Pro - Tarmoq Monitori"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(0, 48, 0, 24)
            gravity = Gravity.CENTER
        }
        rootLayout.addView(titleView)

        // Status ko'rsatuvchi matn
        statusTextView = TextView(this).apply {
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 64, 0, 0)
        }
        rootLayout.addView(statusTextView)

        setContentView(rootLayout)

        // Dastlabki holatni tekshirish
        updateNetworkStatus(isNetworkAvailable(this))
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(networkReceiver, filter)
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(networkReceiver)
        } catch (e: Exception) {
            AnalyticsTracker.logCrash(this, e.localizedMessage ?: "Receiver unregister error")
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun updateNetworkStatus(isConnected: Boolean) {
        if (isConnected) {
            statusTextView.text = "🟢 Internet aloqasi mavjud!\nZiyoTube Pro to'liq ishga tayyor."
            statusTextView.setTextColor(Color.parseColor("#10B981")) // Yashil muvaffaqiyat rangi
        } else {
            statusTextView.text = "🔴 Diqqat! Internet aloqasi uzildi.\nIltimos, tarmoqni tekshiring."
            statusTextView.setTextColor(Color.parseColor("#EF4444")) // Qizil xato rangi
            
            // NeuralEngine yoki CacheManager orqali oflayn rejimni faollashtirish
            CacheManager()
        }
    }
}
```

Bro, boshqa modul yoki ekranlar kerak bo‘lsa, shunchaki ismini ayt — darhol yetkazib beraman! Ishni davom ettiramizmi? 🚀