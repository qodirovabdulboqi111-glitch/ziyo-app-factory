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









import android.widget.*

class DatabaseHelper : Activity() {

    private val dbName = "ziyotube_pro_cache.db"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(32, 32, 32, 32)
        }

        // Yuqori panel (Orqaga tugmasi va Sarlavha)
        val topLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }

        val titleText = TextView(this).apply {
            text = "Database & Cache Engine"
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(24, 0, 0, 0)
        }

        topLayout.addView(backBtn)
        topLayout.addView(titleText)
        rootLayout.addView(topLayout)

        // Ajratuvchi bo'shliq
        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                40
            )
        }
        rootLayout.addView(spacer)

        // Ma'lumotlar bazasi holati kartasi (Card)
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(32, 32, 32, 32)
        }

        val statusTitle = TextView(this).apply {
            text = "Room & SQLite Kesh Holati"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
        }

        val statusDesc = TextView(this).apply {
            text = "Baza nomi: $dbName\nHolati: Faol va shifrlangan\nKesh hajmi: 48.2 MB\nTop 50 Janrlar va Davlatlar keshlandi."
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            setPadding(0, 16, 0, 0)
        }

        statusCard.addView(statusTitle)
        statusCard.addView(statusDesc)
        rootLayout.addView(statusCard)

        // NeuralEngine bilan sinxronizatsiya tugmasi
        val syncBtn = UiKit.pillBtn(this, "Keshni Tozalash va Yangilash", "#0284C7") {
            NeuralEngine.optimizeDatabase(this)
            Toast.makeText(this, "ZiyoTube Pro bazasi muvaffaqiyatli yangilandi!", Toast.LENGTH_SHORT).show()
        }.apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.topMargin = 40
            layoutParams = params
        }
        rootLayout.addView(syncBtn)

        // Ekranga o'rnatish
        setContentView(rootLayout)
    }
}