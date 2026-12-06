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


import android.animation.ObjectAnimator





import android.widget.*
import com.ziyo.app.menga_ziyotube_pro.AppDatabase
import com.ziyo.app.menga_ziyotube_pro.UiKit
import com.ziyo.app.menga_ziyotube_pro.NeuralEngine

class DownloadManagerActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var storageInfoText: TextView
    private lateinit var progressBarStorage: ProgressBar
    private lateinit var downloadsContainer: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var filterSpinner: Spinner

    // Mock yuklangan videolar ro'yxati (Real loyihada AppDatabase dan olinadi)
    private val downloadedList = mutableListOf<DownloadItem>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteynerni yaratamiz
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'qzamonaviy fon (Slate 900)
            setPadding(32, 48, 32, 32)
        }

        // 1. Yuqori navigatsiya paneli va Orqaga tugmasi
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        
        val titleText = TextView(this).apply {
            text = "Yuklab olishlar"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(24, 0, 0, 0)
        }

        topBar.addView(backBtn)
        topBar.addView(titleText)
        rootLayout.addView(topBar)

        // 2. Xotira holati (Storage info)
        val storageCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(32, 32, 32, 32)
            // Margins
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.topMargin = 32
            layoutParams = params
        }

        storageInfoText = TextView(this).apply {
            text = "Telefon xotirasi: 42 GB / 128 GB bo'sh"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
        }

        progressBarStorage = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 128
            progress = 86
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                24
            ).apply { topMargin = 16 }
            // Rang berish
            progressDrawable.setColorFilter(Color.parseColor("#3B82F6"), android.graphics.PorterDuff.Mode.SRC_IN)
        }

        storageCard.addView(storageInfoText)
        storageCard.addView(progressBarStorage)
        rootLayout.addView(storageCard)

        // 3. Qidiruv va Filtr satri
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
        }

        searchInput = EditText(this).apply {
            hint = "Yuklanganlarni qidirish..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            setPadding(24, 20, 24, 20)
            setBackgroundColor(Color.parseColor("#1E293B"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        searchRow.addView(searchInput)
        rootLayout.addView(searchRow)

        // 4. Dinamik ro'yxat konteyneri (ScrollView ichida)
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f
            ).apply { topMargin = 24 }
        }

        downloadsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(downloadsContainer)
        rootLayout.addView(scrollView)

        // Ma'lumotlarni to'ldirish
        loadMockData()
        renderDownloadList(downloadedList)

        // O'rnatish
        setContentView(rootLayout)
    }

    private fun loadMockData() {
        downloadedList.clear()
        downloadedList.add(DownloadItem("1", "ZiyoTube Pro - To'liq Kurs 2024", "Ziyo Academy", "450 MB", "45:20", 100, "Video"))
        downloadedList.add(DownloadItem("2", "Lo-Fi Chill Beats to Code & Relax", "Neural Radio", "85 MB", "03:15:00", 100, "Musiqa"))
        downloadedList.add(DownloadItem("3", "Kotlin Multiplatform Masterclass", "JetBrains Official", "1.2 GB", "1:20:10", 74, "Video"))
        downloadedList.add(DownloadItem("4", "Cyberpunk 2077 OST - Samurai", "CD Projekt Red", "42 MB", "04:12", 100, "Musiqa"))
        downloadedList.add(DownloadItem("5", "AI Injiniringi Sirlari", "Ziyo PRIME", "310 MB", "28:40", 100, "Video"))
    }

    private fun renderDownloadList(items: List<DownloadItem>) {
        downloadsContainer.removeAllViews()

        if (items.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "Hozircha yuklab olinganlar yo'q."
                setTextColor(Color.parseColor("#64748B"))
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(0, 64, 0, 0)
            }
            downloadsContainer.addView(emptyText)
            return
        }

        for (item in items) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(Color.parseColor("#1E293B"))
                setPadding(24, 24, 24, 24)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 16 }
            }

            // Icon yoki Thumbnail o'rnida turuvchi element
            val typeIndicator = TextView(this).apply {
                text = if (item.type == "Video") "🎬" else "🎵"
                textSize = 24f
                setPadding(0, 0, 24, 0)
            }
            card.addView(typeIndicator)

            // Ma'lumotlar
            val infoLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val titleTv = TextView(this).apply {
                text = item.title
                setTextColor(Color.WHITE)
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val detailsTv = TextView(this).apply {
                text = "${item.channel} • ${item.fileSize} • ${item.duration}"
                setTextColor(Color.parseColor("#94A3B8"))
                textSize = 12f
                setPadding(0, 4, 0, 0)
            }

            infoLayout.addView(titleTv)
            infoLayout.addView(detailsTv)

            // Agar to'liq yuklanmagan bo'lsa progress ko'rsatamiz
            if (item.progress < 100) {
                val progressTv = TextView(this).apply {
                    text = "Yuklanmoqda: ${item.progress}%"
                    setTextColor(Color.parseColor("#F59E0B"))
                    textSize = 12f
                }
                infoLayout.addView(progressTv)
            }

            card.addView(infoLayout)

            // O'chirish yoki O'ynatish tugmasi
            val actionBtn = UiKit.pillBtn(this, if(item.progress == 100) "▶ O'ynat" else "To'xtat", if(item.progress == 100) "#10B981" else "#EF4444") {
                if (item.progress == 100) {
                    // Pleyerga o'tish
                    val intent = Intent(this@DownloadManagerActivity, PlayerActivity::class.java)
                    intent.putExtra("video_title", item.title)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@DownloadManagerActivity, "${item.title} yuklanishi to'xtatildi", Toast.LENGTH_SHORT).show()
                }
            }
            card.addView(actionBtn)

            downloadsContainer.addView(card)
        }
    }
}
```

Bro, keyingi qaysi oynani (`Activity`) yig'ib beray? Aytsang bas, darhol ishga tushaman!