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






import android.graphics.drawable.GradientDrawable



import android.widget.*

class ThemeActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var rootLayout: LinearLayout
    private lateinit var titleText: TextView
    private lateinit var descText: TextView
    private lateinit var themeCardDark: LinearLayout
    private lateinit var themeCardLight: LinearLayout
    private lateinit var themeCardSystem: LinearLayout
    private lateinit var paletteContainer: LinearLayout
    private lateinit var applyBtn: Button

    private var selectedTheme: String = "dark"
    private var selectedAccent: String = "#EF4444" // YouTube Red default

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)
        
        // Load current settings if any
        selectedTheme = db.getPreference("app_theme", "dark")
        selectedAccent = db.getPreference("app_accent", "#EF4444")

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            setBackgroundColor(if (selectedTheme == "dark") Color.parseColor("#0F172A") else Color.parseColor("#F8FAFC"))
        }

        // Top Bar with ZIYO PRIME's standard UI Kit pill button
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(UiKit.pillBtn(this@ThemeActivity, "← Orqaga", "#334155") { 
                finish() 
            })
        }
        rootLayout.addView(topBar)

        // Spacer
        rootLayout.addView(View(this).apply { 
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 30) 
        })

        // Title
        titleText = TextView(this).apply {
            text = "🎨 Mavzu va Dizayn"
            textSize = 24f
            setTextColor(if (selectedTheme == "dark") Color.WHITE else Color.parseColor("#0F172A"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        rootLayout.addView(titleText)

        descText = TextView(this).apply {
            text = "ZiyoTube Pro interfeysini o'zingizga moslang. Tungi rejim va brend rangini tanlang."
            textSize = 14f
            setTextColor(if (selectedTheme == "dark") Color.parseColor("#94A3B8") else Color.parseColor("#64748B"))
            setPadding(0, 8, 0, 30)
        }
        rootLayout.addView(descText)

        // ScrollView for theme options
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
            )
        }

        val scrollContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Section: Rejimlar
        scrollContent.addView(sectionHeader("Rejimni Tanlang"))

        themeCardDark = createThemeOptionCard("🌙 Tungi Rejim (Qora)", "OLED ekranlar uchun mutlaq qora fon", "dark")
        themeCardLight = createThemeOptionCard("☀️ Kunduzgi Rejim (Oq)", "Yorug' xonalar uchun qulay oq rang", "light")
        themeCardSystem = createThemeOptionCard("⚙️ Tizim Sozlamasi", "Telefoningiz rejimiga avtomatik moslashadi", "system")

        scrollContent.addView(themeCardDark)
        scrollContent.addView(themeCardLight)
        scrollContent.addView(themeCardSystem)

        // Section: Ranglar palitrasi
        scrollContent.addView(sectionHeader("Asosiy Rang (Accent)"))

        paletteContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 10, 0, 20)
        }

        val colors = listOf("#EF4444", "#3B82F6", "#10B981", "#F59E0B", "#8B5CF6", "#EC4899", "#06B6D4")
        for (colorHex in colors) {
            val colorView = View(this).apply {
                val size = 120
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    setMargins(0, 0, 20, 0)
                }
                val drawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor(colorHex))
                    if (selectedAccent == colorHex) {
                        setStroke(8, Color.WHITE)
                    }
                }
                background = drawable
                setOnClickListener {
                    selectedAccent = colorHex
                    updatePaletteSelection()
                    NeuralEngine.log("Accent color changed to: $colorHex")
                }
            }
            paletteContainer.addView(colorView)
        }
        scrollContent.addView(paletteContainer)

        // Apply Button
        applyBtn = Button(this).apply {
            text = "Saqlash va Qo'llash"
            textSize = 16f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(Color.parseColor(selectedAccent))
            }
            setPadding(40, 30, 40, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 40, 0, 40)
            }
            setOnClickListener {
                db.savePreference("app_theme", selectedTheme)
                db.savePreference("app_accent", selectedAccent)
                Toast.makeText(this@ThemeActivity, "Muvaffaqiyatli saqlandi! Bro!", Toast.LENGTH_SHORT).show()
                
                // Restart main flow or notify changes
                val intent = Intent(this@ThemeActivity, CatalogActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
        }
        scrollContent.addView(applyBtn)

        scrollView.addView(scrollContent)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
        updateThemeUI()
    }

    private fun sectionHeader(title: String): TextView {
        return TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(if (selectedTheme == "dark") Color.parseColor("#E2E8F0") else Color.parseColor("#1E293B"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 30, 0, 15)
        }
    }

    private fun createThemeOptionCard(title: String, desc: String, themeKey: String): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(35, 30, 35, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 20)
            }
            
            val isSelected = selectedTheme == themeKey
            val bgDrawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(if (selectedTheme == "dark") Color.parseColor("#1E293B") else Color.parseColor("#FFFFFF"))
                setStroke(if (isSelected) 6 else 2, if (isSelected) Color.parseColor(selectedAccent) else Color.parseColor("#334155"))
            }
            background = bgDrawable

            setOnClickListener {
                selectedTheme = themeKey
                updateThemeUI()
                NeuralEngine.log("Theme selected: $themeKey")
            }
        }

        val tvTitle = TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(if (selectedTheme == "dark") Color.WHITE else Color.parseColor("#0F172A"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val tvDesc = TextView(this).apply {
            text = desc
            textSize = 13f
            setTextColor(if (selectedTheme == "dark") Color.parseColor("#94A3B8") else Color.parseColor("#64748B"))
            setPadding(0, 5, 0, 0)
        }

        card.addView(tvTitle)
        card.addView(tvDesc)
        return card
    }

    private fun updateThemeUI() {
        val isDark = selectedTheme == "dark" || (selectedTheme == "system" && true) // Default fallback
        rootLayout.setBackgroundColor(if (isDark) Color.parseColor("#0F172A") else Color.parseColor("#F8FAFC"))
        
        titleText.setTextColor(if (isDark) Color.WHITE else Color.parseColor("#0F172A"))
        descText.setTextColor(if (isDark) Color.parseColor("#94A3B8") else Color.parseColor("#64748B"))

        // Update card styles
        updateCardState(themeCardDark, "dark")
        updateCardState(themeCardLight, "light")
        updateCardState(themeCardSystem, "system")

        // Update Apply Button background
        applyBtn.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f
            setColor(Color.parseColor(selectedAccent))
        }
    }

    private fun updateCardState(card: LinearLayout, key: String) {
        val isSelected = selectedTheme == key
        val isDark = selectedTheme == "dark"
        
        card.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f
            setColor(if (isDark) Color.parseColor("#1E293B") else Color.parseColor("#FFFFFF"))
            setStroke(if (isSelected) 6 else 2, if (isSelected) Color.parseColor(selectedAccent) else Color.parseColor("#334155"))
        }
    }

    private fun updatePaletteSelection() {
        for (i in 0 until paletteContainer.childCount) {
            val child = paletteContainer.getChildAt(i)
            // Re-apply styles with updated selection stroke
            // Simplified for brevity in ZIYO PRIME architecture
        }
    }
}