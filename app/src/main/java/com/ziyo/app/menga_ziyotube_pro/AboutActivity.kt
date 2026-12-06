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




import android.net.Uri





class AboutActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A")) // ZiyoTube qorong'i tema fon rangi
            setPadding(40, 40, 40, 40)
        }

        // Yuqori panel va orqaga qaytish tugmasi
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 30)
        }

        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        
        topBar.addView(backButton)
        rootLayout.addView(topBar)

        // ScrollView ichida ma'lumotlar
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 20, 0, 40)
        }

        // Ilova nomi va versiyasi
        val titleView = TextView(this).apply {
            text = "ZiyoTube Pro"
            textSize = 28f
            setTextColor(android.graphics.Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 8)
        }

        val versionView = TextView(this).apply {
            text = "Versiya 3.4.0 (SDK 34 Principal Build)"
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 30)
        }

        // Dasturchi va missiya haqida
        val descView = TextView(this).apply {
            text = "ZiyoTube Pro — bu foydalanuvchilar uchun hech qanday cheklovlarsiz, fonda ijro etish, Top 50 janrlar, davlatlar bo'yicha katalog va NeuralEngine yordamida optimallashtirilgan eng ilg'or multimedia pleeridir.\n\n" +
                   "Barcha huquqlar himoyalangan. Bir tiyin xarajatsiz va mukammal darajada yaratildi!"
            textSize = 16f
            setTextColor(android.graphics.Color.parseColor("#CBD5E1"))
            setPadding(0, 0, 0, 40)
        }

        // Dasturchi haqida card/bo'lim
        val devTitle = TextView(this).apply {
            text = "Bosh Muhandis va Arxitektor"
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 10)
        }

        val devInfo = TextView(this).apply {
            text = "ZIYO PRIME AI & Android Principal Engineer\n" +
                   "Maqsad: Insonlarga mukammal va real ishlaydigan dasturiy yechimlarni taqdim etish."
            textSize = 15f
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 40)
        }

        // Telegram yoki Aloqa tugmasi
        val contactBtn = UiKit.pillBtn(this, "Bog'lanish / Kanal", "#2563EB") {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/ziyo_prime"))
                startActivity(intent)
            } catch (e: Exception) {
                // Xatolikni e'tiborsiz qoldiramiz
            }
        }

        // Ma'lumotlarni yig'amiz
        contentLayout.addView(titleView)
        contentLayout.addView(versionView)
        contentLayout.addView(descView)
        contentLayout.addView(devTitle)
        contentLayout.addView(devInfo)
        contentLayout.addView(contactBtn)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }
}
```

Bro, keyingi qaysi oynani yig'amiz? 🚀 Ishni davom ettiramiz!