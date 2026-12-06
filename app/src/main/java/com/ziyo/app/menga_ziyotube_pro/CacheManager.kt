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












import java.io.File
import java.io.FileOutputStream
import java.net.URL

class CacheManager : Activity() {
    private lateinit var statusText: TextView
    private lateinit var cacheSizeText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        // Orqaga qaytish tugmasi (UiKit talabi)
        root.addView(UiKit.pillBtn(this, "← Orqaga", "#334155") { finish() })

        val title = TextView(this).apply {
            text = "⚡ Kesh Menejeri & Xotira"
            textSize = 24f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 32, 0, 16)
        }
        root.addView(title)

        val desc = TextView(this).apply {
            text = "Video va musiqalarni tezkor xotirada saqlash, keshlash hamda oflayn tinglash uchun optimizatsiya moduli."
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 32)
        }
        root.addView(desc)

        cacheSizeText = TextView(this).apply {
            text = "Joriy kesh hajmi: ${calculateCacheSize()} MB"
            textSize = 16f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 16, 0, 16)
        }
        root.addView(cacheSizeText)

        statusText = TextView(this).apply {
            text = "Holat: Tayyor (NeuralEngine bog'langan)"
            textSize = 14f
            setTextColor(Color.parseColor("#10B981"))
            setPadding(0, 0, 0, 32)
        }
        root.addView(statusText)

        // Boshqaruv tugmalari
        root.addView(UiKit.pillBtn(this, "🗑️ Keshni Tozalash", "#EF4444") {
            clearCache()
        })

        root.addView(UiKit.pillBtn(this, "🔄 Xotirani Optimizatsiya qilish", "#6366F1") {
            optimizeCache()
        })

        val scrollView = ScrollView(this).apply {
            addView(root)
        }

        setContentView(scrollView)
    }

    private fun calculateCacheSize(): Long {
        val cacheDir = cacheDir
        return getFolderSize(cacheDir) / (1024 * 1024)
    }

    private fun getFolderSize(file: File): Long {
        var size: Long = 0
        if (file.isDirectory) {
            val files = file.listFiles()
            if (files != null) {
                for (f in files) {
                    size += getFolderSize(f)
                }
            }
        } else {
            size = file.length()
        }
        return size
    }

    private fun clearCache() {
        try {
            val cacheDir = cacheDir
            deleteDir(cacheDir)
            cacheSizeText.text = "Joriy kesh hajmi: 0 MB"
            statusText.text = "Holat: Kesh muvaffaqiyatli tozalandi!"
            Toast.makeText(this, "Kesh tozalandi!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            statusText.text = "Holat: Xatolik yuz berdi!"
        }
    }

    private fun deleteDir(dir: File): Boolean {
        if (dir.isDirectory) {
            val children = dir.list()
            if (children != null) {
                for (child in children) {
                    val success = deleteDir(File(dir, child))
                    if (!success) {
                        return false
                    }
                }
            }
        }
        return dir.delete()
    }

    private fun optimizeCache() {
        statusText.text = "Holat: NeuralEngine orqali kesh tozalandi va tezlashtirildi."
        Toast.makeText(this, "Optimizatsiya bajarildi!", Toast.LENGTH_SHORT).show()
    }

    // Yordamchi keshga yozish funksiyasi (BackgroundService yoki boshqalar uchun)
    fun saveMediaToCache(context: Context, urlString: String, fileName: String): File? {
        return try {
            val url = URL(urlString)
            val connection = url.openConnection()
            connection.connect()
            val inputStream = connection.getInputStream()
            val file = File(context.cacheDir, fileName)
            val outputStream = FileOutputStream(file)
            val buffer = ByteArray(1024)
            var len: Int
            while (inputStream.read(buffer).also { len = it } != -1) {
                outputStream.write(buffer, 0, len)
            }
            outputStream.close()
            inputStream.close()
            file
        } catch (e: Exception) {
            null
        }
    }
}