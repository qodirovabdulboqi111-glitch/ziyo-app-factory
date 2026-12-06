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













class SearchFilterAdapter : Activity() {

    private lateinit var dbHelper: DatabaseHelper.LocalDatabaseHelper

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)

        // To'liq ekranli zamonaviy UI konteyneri
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon (Dark Slate)
            setPadding(32, 32, 32, 32)
        }

        // 1. Orqaga qaytish tugmasi (UiKit talabiga ko'ra)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

        // 2. Sarlavha
        val titleText = TextView(this).apply {
            text = "🔍 Qidiruv va Filtrlar"
            setTextColor(Color.WHITE)
            textSize = 22f
            setPadding(0, 32, 0, 24)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        rootLayout.addView(titleText)

        // 3. CheckBox Filtrlar bloki (Davlatlar va Janrlar uchun)
        val filterContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.parseColor("#1E293B"))
        }

        val categories = listOf("O'zbekiston Top", "AQSh Billboard", "Yevropa Pop", "K-Pop Hit", "Lo-Fi Beats")
        val checkBoxes = mutableListOf<CheckBox>()

        for (cat in categories) {
            val checkBox = CheckBox(this).apply {
                text = cat
                setTextColor(Color.parseColor("#E2E8F0"))
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#38BDF8"))
                setPadding(8, 12, 8, 12)
                setOnCheckedChangeListener { _, isChecked ->
                    Toast.makeText(context, "$cat ${if (isChecked) "tanlandi" else "olib tashlandi"}", Toast.LENGTH_SHORT).show()
                }
            }
            checkBoxes.add(checkBox)
            filterContainer.addView(checkBox)
        }

        rootLayout.addView(filterContainer)

        // 4. Qidiruv va Filtrni saqlash tugmasi
        val applyBtn = UiKit.pillBtn(this, "Filtrni qo'llash va Saqlash", "#0284C7") {
            // Ma'lumotlar bazasiga tarix sifatida yozish
            try {
                dbHelper = DatabaseHelper.LocalDatabaseHelper(this)
                dbHelper.addHistory("Filtr qo'llanildi", "ziyotube://filter/active")
                Toast.makeText(this, "Filtrlar muvaffaqiyatli saqlandi!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }.apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.topMargin = 32
            layoutParams = params
        }
        rootLayout.addView(applyBtn)

        setContentView(rootLayout)
    }
}
```

Bro, keyingi qaysi modulni yozamiz? `VideoRepository` yoki `PlayerActivity`ga o'tamizmi? Aytsang bas, darhol kodni portlatamiz!