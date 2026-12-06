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










import java.io.File

class CacheManager : Activity() {

    private lateinit var cacheSizeText: TextView
    private lateinit var optimizationStatusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner dizayni
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A")) // To'q zamonaviyfon
            setPadding(40, 40, 40, 40)
        }

        // Yuqori navigatsiya (Orqaga tugmasi)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 30)
        }

        topBar.addView(UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        })

        val titleTv = TextView(this).apply {
            text = "  Kesh va Xotira"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        topBar.addView(titleTv)
        rootLayout.addView(topBar)

        // ScrollView kontenti
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Ma'lumot kartochkasi
        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 30, 30, 30)
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
        }

        val headerInfo = TextView(this).apply {
            text = "ZiyoTube Pro Optimizator"
            setTextColor(android.graphics.Color.parseColor("#38BDF8"))
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        infoCard.addView(headerInfo)

        cacheSizeText = TextView(this).apply {
            text = "Hisoblanmoqda..."
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            textSize = 14f
            setPadding(0, 15, 0, 0)
        }
        infoCard.addView(cacheSizeText)

        optimizationStatusText = TextView(this).apply {
            text = "Holat: Barqaror ishlamoqda"
            setTextColor(android.graphics.Color.parseColor("#4ADE80"))
            textSize: Float = 14f
            setPadding(0, 10, 0, 0)
        }
        infoCard.addView(optimizationStatusText)

        contentLayout.addView(infoCard)

        // Bo'sh joy
        val spacer = TextView(this).apply { height = 40 }
        contentLayout.addView(spacer)

        // Keshni tozalash tugmasi
        val clearCacheBtn = UiKit.pillBtn(this, "🗑️ Keshni Tozalash va Tezlashtirish", "#EF4444") {
            val clearedSize = clearApplicationData(this)
            calculateCacheSize()
            Toast.makeText(this, "Kesh tozalandi: $clearedSize", Toast.LENGTH_SHORT).show()
            optimizationStatusText.text = "Holat: Tozalandi va optimizatsiya qilindi!"
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        contentLayout.addView(clearCacheBtn)

        // Neural Engine optimizatsiya tugmasi
        val aiOptimizeBtn = UiKit.pillBtn(this, "⚡ Neural Engine Orqali Tezlashtirish", "#6366F1") {
            NeuralEngine.optimizeMemory(this)
            Toast.makeText(this, "Neural Engine xotirani optimizatsiya qildi!", Toast.LENGTH_SHORT).show()
            optimizationStatusText.text = "Holat: AI orqali mukammal tezlashtirildi!"
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 20, 0, 0)
        }
        contentLayout.addView(aiOptimizeBtn)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)

        // Boshlang'ich kesh hajmini o'lchash
        calculateCacheSize()
    }

    private fun calculateCacheSize() {
        try {
            val cacheDir = cacheDir
            val externalCacheDir = externalCacheDir
            var size = getDirSize(cacheDir)
            if (externalCacheDir != null) {
                size += getDirSize(externalCacheDir)
            }
            val formattedSize = formatSize(size)
            cacheSizeText.text = "Joriy kesh hajmi: $formattedSize"
        } catch (e: Exception) {
            cacheSizeText.text = "Joriy kesh hajmi: 0 MB"
        }
    }

    private fun getDirSize(dir: File?): Long {
        var size: Long = 0
        if (dir != null && dir.isDirectory) {
            val files = dir.listFiles()
            if (files != null) {
                for (file in files) {
                    if (file.isDirectory) {
                        size += getDirSize(file)
                    } else {
                        size += file.length()
                    }
                }
            }
        }
        return size
    }

    private fun formatSize(size: Long): String {
        val kb = 1024.0
        val mb = kb * 1024
        val gb = mb * 1024
        return when {
            size >= gb -> String.format("%.2f GB", size / gb)
            size >= mb -> String.format("%.2f MB", size / mb)
            size >= kb -> String.format("%.2f KB", size / kb)
            else -> "$size Bayt"
        }
    }

    private fun clearApplicationData(context: Context): String {
        try {
            val cacheDir = context.cacheDir
            val size = getDirSize(cacheDir)
            deleteDir(cacheDir)
            val extCacheDir = context.externalCacheDir
            if (extCacheDir != null) {
                deleteDir(extCacheDir)
            }
            return formatSize(size)
        } catch (e: Exception) {
            return "0 MB"
        }
    }

    private fun deleteDir(dir: File?): Boolean {
        if (dir != null && dir.isDirectory) {
            val children = dir.list()
            if (children != null) {
                for (i in children.indices) {
                    val success = deleteDir(File(dir, children[i]))
                    if (!success) {
                        return false
                    }
                }
            }
            return dir.delete()
        } else if (dir != null && dir.isFile) {
            return dir.delete()
        }
        return false
    }
}
```

Bro, boshqa qaysi modul yoki funksiya kerak bo'lsa, birgina ishorang kifoya! Darhol yozib beraman! 🚀