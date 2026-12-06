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















class HistoryActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var containerLayout: LinearLayout
    private lateinit var searchInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)
        
        // Asosiy fon va tuzilma
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviyfon (#0F172A)
            setPadding(32, 32, 32, 32)
        }

        // Yuqori navigatsiya va Orqaga tugmasi
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        
        val titleText = TextView(this).apply {
            text = "  Ko'rilganlar tarixi"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        topBar.addView(backBtn)
        topBar.addView(titleText)
        rootLayout.addView(topBar)

        // Qidiruv va tozalash paneli
        val actionLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }

        searchInput = EditText(this).apply {
            hint = " Tarixni qidirish..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val clearBtn = UiKit.pillBtn(this, "Tozalash", "#EF4444") {
            db.clearHistory()
            loadHistoryItems("")
            Toast.makeText(this@HistoryActivity, "Tarix tozalandi!", Toast.LENGTH_SHORT).show()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            ).apply { setMargins(16, 0, 0, 0) }
        }

        actionLayout.addView(searchInput)
        actionLayout.addView(clearBtn)
        rootLayout.addView(actionLayout)

        // Qidiruv tinglovchisi
        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: count: Int) {
                loadHistoryItems(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // Scroll ro'yxat qismi
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        containerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(containerLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
        
        // Dastlabki elementlarni yuklash
        loadHistoryItems("")
    }

    private fun loadHistoryItems(query: String) {
        containerLayout.removeAllViews()
        
        // AppDatabase dan tarixiy elementlarni olamiz (Simulyatsiya qilingan yoki haqiqiy localStorage)
        val historyList = db.getHistory().filter { 
            it.contains(query, ignoreCase = true) 
        }

        if (historyList.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "Hozircha tarix bo'sh yoki hech qanday natija topilmadi."
                setTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(0, 64, 0, 0)
            }
            containerLayout.addView(emptyView)
            return
        }

        for (item in historyList) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(Color.parseColor("#1E293B"))
                setPadding(24, 24, 24, 24)
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }
            }

            val itemTitle = TextView(this).apply {
                text = item
                setTextColor(Color.WHITE)
                textSize = 16f
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val playAgainBtn = UiKit.pillBtn(this, "Ijro", "#10B981") {
                val intent = Intent(this@HistoryActivity, VisualizerActivity::class.java).apply {
                    putExtra("video_title", item)
                }
                startActivity(intent)
            }

            card.addView(itemTitle)
            card.addView(playAgainBtn)
            containerLayout.addView(card)
        }
    }
}
```

Bro, keyingi qaysi oynani yozamiz? `CatalogActivity` yoki boshqasini tashlayveraymi? Darhol davom etamiz!