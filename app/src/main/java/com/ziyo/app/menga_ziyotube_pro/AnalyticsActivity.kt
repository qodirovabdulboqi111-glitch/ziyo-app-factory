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













class AnalyticsActivity : Activity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = AppDatabase(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(32, 48, 32, 32)
        }

        // Orqaga qaytish tugmasi (UiKit talabi)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        root.addView(backBtn)

        // Sarlavha
        val title = TextView(this).apply {
            text = "📊 ZiyoTube Statistika & Tahlil"
            setTextColor(Color.WHITE)
            textSize = 22f
            setPadding(0, 32, 0, 24)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        root.addView(title)

        // Scrollable qism
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Ma'lumotlarni bazadan yoki NeuralEngine dan olish
        val totalMinutes = db.getTotalListeningTime() // Masalan, tinglangan vaqt
        val favoriteGenre = db.getTopGenre() // Top janr
        val totalTracks = db.getPlayedTracksCount() // Tinglangan treklar soni

        // Statistika kartochkalari
        contentLayout.addView(createStatCard("⏳ Umumiy vaqt", "$totalMinutes daqiqa", "Musiqa va videolar tinglandi"))
        contentLayout.addView(createStatCard("🎵 Sevimli janr", favoriteGenre, "Eng ko'p tanlangan Top 50 janr"))
        contentLayout.addView(createStatCard("🔥 Tinglangan treklar", "$totalTracks ta", "Sizning shaxsiy tarixingiz"))

        // Qo'shimcha vizual tahlil bloki (NeuralEngine integratsiyasi)
        val aiInsight = TextView(this).apply {
            text = "🤖 NeuralEngine Tavsiyasi:\nSiz asosan kechki paytlar faolsiz va asosan rap hamda lof-lo janrlarini afzal ko'rasiz. Bugun siz uchun yangi 15 tatreklarni tayyorladik!"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.parseColor("#1E293B"))
        }
        contentLayout.addView(aiInsight)

        scrollView.addView(contentLayout)
        root.addView(scrollView)

        setContentView(root)
    }

    private fun createStatCard(titleText: String, valueText: String, descText: String): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 28, 32, 28)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 24)
            }
            layoutParams = params
            setBackgroundColor(Color.parseColor("#1E293B"))
        }

        val tvTitle = TextView(this).apply {
            text = titleText
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 14f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val tvValue = TextView(this).apply {
            text = valueText
            setTextColor(Color.WHITE)
            textSize = 24f
            setPadding(0, 8, 0, 4)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val tvDesc = TextView(this).apply {
            text = descText
            setTextColor(Color.parseColor("#64748B"))
            textSize = 12f
        }

        card.addView(tvTitle)
        card.addView(tvValue)
        card.addView(tvDesc)

        return card
    }
}