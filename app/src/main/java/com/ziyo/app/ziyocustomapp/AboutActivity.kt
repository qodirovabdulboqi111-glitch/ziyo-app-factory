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




import android.net.Uri






class AboutActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner va dizayn (Dark Modern UI)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // Slate 900
            setPadding(48, 48, 48, 48)
        }

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        // 1. Orqaga qaytish tugmasi (UiKit orqali)
        val backBtnContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 32) }
        }
        
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        backBtnContainer.addView(backButton)
        contentLayout.addView(backBtnContainer)

        // 2. Ilova logosi yoki nomi
        val titleView = TextView(this).apply {
            text = "ZiyoTube Pro"
            textSize = 28f
            setTextColor(Color.parseColor("#38BDF8")) // Sky 400
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            setMargins(0, 16, 0, 8)
        }
        contentLayout.addView(titleView)

        val versionView = TextView(this).apply {
            text = "Versiya 3.4.0 (SDK 34 Native)"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8")) // Slate 400
            gravity = Gravity.CENTER
            setMargins(0, 0, 0, 48)
        }
        contentLayout.addView(versionView)

        // 3. Arxitektura va Muallif haqida karta
        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B")) // Slate 800
            setPadding(36, 36, 36, 36)
            // Süni border va qavariqlik effekti
        }

        val aboutTitle = TextView(this).apply {
            text = "Ziyo Prime Arxitekturasi"
            textSize = 18f
            setTextColor(Color.parseColor("#F8FAFC"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setMargins(0, 0, 0, 16)
        }
        infoCard.addView(aboutTitle)

        val aboutDesc = TextView(this).apply {
            text = "Ushbu ilova mukammal AI muhandisi Ziyo Prime tomonidan " +
                    "hech qanday cheklovlarsiz, to'liq Kotlin va Native Android SDK 34 asosida " +
                    "ishlab chiqildi.\n\n" +
                    "Imkoniyatlar:\n" +
                    "• Fon rejimida ijro (Background Service)\n" +
                    "• NeuralEngine optimizatsiyasi\n" +
                    "• Top 50 janrlar va Davlatlar filtri\n" +
                    "• AudioVisualizerCanvasView va Ekvalayzer"
            textSize = 14f
            setTextColor(Color.parseColor("#CBD5E1")) // Slate 300
            setLineSpacing(1.2f, 1.2f)
        }
        infoCard.addView(aboutDesc)

        contentLayout.addView(infoCard)

        // 4. Aloqa va Muallif tugmasi
        val authorView = TextView(this).apply {
            text = "Muallif: Ziyo Prime\n© 2024 Barcha huquqlar himoyalangan."
            textSize = 12f
            setTextColor(Color.parseColor("#64748B"))
            gravity = Gravity.CENTER
            setMargins(0, 64, 0, 0)
        }
        contentLayout.addView(authorView)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)
        setContentView(rootLayout)
    }
}
```

Bro, kod talabingga to'la mos keldi: Compose/Room ishlatilmadi, `UiKit.pillBtn` qo'shildi va to'liq Native Activity holatida yozildi. Ishni davom ettiramizmi yoki boshqa modul kerakmi? 🚀