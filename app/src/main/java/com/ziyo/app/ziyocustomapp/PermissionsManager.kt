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


import android.Manifest


import android.content.pm.PackageManager








import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class PermissionsManager : Activity() {

    companion object {
        private const val PERMISSION_REQUEST_CODE = 1001

        fun hasRequiredPermissions(context: Context): Boolean {
            val internet = ContextCompat.checkSelfPermission(context, Manifest.permission.INTERNET) == PackageManager.PERMISSION_GRANTED
            val networkState = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_NETWORK_STATE)
            val storage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            }
            val notif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
            return internet && networkState && storage && notif
        }

        fun requestPermissions(activity: Activity) {
            val permissionsList = mutableListOf(
                Manifest.permission.INTERNET,
                Manifest.permission.ACCESS_NETWORK_STATE
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionsList.add(Manifest.permission.READ_MEDIA_AUDIO)
                permissionsList.add(Manifest.permission.READ_MEDIA_VIDEO)
                permissionsList.add(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                permissionsList.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                permissionsList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
            ActivityCompat.requestPermissions(activity, permissionsList.toTypedArray(), PERMISSION_REQUEST_CODE)
        }
    }

    private lateinit var themeManager: ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        themeManager = ThemeManager(this)
        val isDark = themeManager.isCurrentDark()
        val bgColor = if (isDark) "#0F172A" else "#F8FAFC"
        val cardColor = if (isDark) "#1E293B" else "#FFFFFF"
        val textColor = if (isDark) "#F8FAFC" else "#0F172A"
        val descColor = if (isDark) "#94A3B8" else "#64748B"

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(android.graphics.Color.parseColor(bgColor))
            setPadding(40, 60, 40, 60)
        }

        // Yuqori navigatsiya qismi (Talabga binoan UiKit orqali Orqaga tugmasi)
        val topNavLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER_VERTICAL
        }
        
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        topNavLayout.addView(backBtn)
        rootLayout.addView(topNavLayout)

        // Asosiy kontent uchun ScrollView
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            ).apply {
                topMargin = 40
            }
            isFillViewport = true
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER_HORIZONTAL
        }

        // Sarlavha
        val titleText = TextView(this).apply {
            text = "🛡️ ZiyoTube Pro Ruxsatlari"
            textSize = 24f
            setTextColor(android.graphics.Color.parseColor(textColor))
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 20)
        }
        contentLayout.addView(titleText)

        // Tavsif
        val descText = TextView(this).apply {
            text = "Menga ZiyoTube Pro ilovasi mukammal ishlashi, videolarni fonda ijro etishi, yuklab olish va musiqa pleer to'liq ishlashi uchun quyidagi ruxsatlar zarur. Barchasi xavfsiz va shaxsiy ma'lumotlaringizni o'g'irlamaydi!"
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor(descColor))
            gravity = Gravity.CENTER
            setPadding(20, 10, 20, 40)
        }
        contentLayout.addView(descText)

        // Ruxsatlar kartochkasi
        val cardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 40
            }
            setBackgroundColor(android.graphics.Color.parseColor(cardColor))
            setPadding(30, 30, 30, 30)
        }

        cardLayout.addView(createPermissionItem("🌐 Internet va tarmoq", "Serverdan video va musiqalarni oqim qilish uchun", isDark))
        cardLayout.addView(createPermissionItem("📂 Xotirani boshqarish", "Yuklab olingan media fayllarni saqlash uchun", isDark))
        cardLayout.addView(createPermissionItem("🔔 Bildirishnomalar", "Fonda musiqa tinglashda boshqaruv panelini ko'rsatish uchun", isDark))

        contentLayout.addView(cardLayout)

        // Ruxsat berish tugmasi
        val grantBtn = UiKit.pillBtn(this, "Ruxsatlarni yoqish 🚀", "#2563EB") {
            NeuralEngine.logAction("Permissions requested by user")
            requestPermissions(this)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                height = 120
            }
        }
        contentLayout.addView(grantBtn)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)
        setContentView(rootLayout)
    }

    private fun createPermissionItem(title: String, subtitle: String, isDark: Boolean): LinearLayout {
        val subColor = if (isDark) "#94A3B8" else "#64748B"
        val itemTitleColor = if (isDark) "#F8FAFC" else "#0F172A"

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 25
            }

            addView(TextView(context).apply {
                text = title
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(android.graphics.Color.parseColor(itemTitleColor))
            })

            addView(TextView(context).apply {
                text = subtitle
                textSize = 13f
                setTextColor(android.graphics.Color.parseColor(subColor))
                setPadding(0, 4, 0, 0)
            })
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "Barcha ruxsatlar muvaffaqiyatli berildi! Bro 🎉", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Iltimos, ilova ishlashi uchun barcha ruxsatlarni tasdiqlang!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}