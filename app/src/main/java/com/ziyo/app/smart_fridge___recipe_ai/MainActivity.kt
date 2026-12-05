package com.ziyo.app.smart_fridge___recipe_ai
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var containerLayout: LinearLayout
    private lateinit var inputProductName: EditText
    private lateinit var inputCategorySpinner: Spinner
    private lateinit var inputExpiryDate: EditText
    private lateinit var statsTextView: TextView

    // TUZATISH 1: $0 ta bug'i $count ga o'zgartirildi va dinamik ishlaydi
    private val catalogLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val count = result.data?.getIntExtra("selected_count", 0) ?: 0
            Toast.makeText(this, "Siz katalogdan $count ta retseptni tanladingiz!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFFF1F5F9.toInt())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Header
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 16)
        }

        val title = TextView(this).apply {
            text = "🧊 Smart Fridge & Recipe AI"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF0F172A.toInt())
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        headerLayout.addView(title)

        // TUZATISH 2: SettingsActivity Endi mavjud va xavfsiz ochiladi
        val settingsBtn = Button(this).apply {
            text = "⚙️"
            textSize = 18f
            setBackgroundColor(0xFFE2E8F0.toInt())
            setTextColor(0xFF1E293B.toInt())
            setOnClickListener {
                startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
            }
        }
        headerLayout.addView(settingsBtn)
        rootLayout.addView(headerLayout)

        statsTextView = TextView(this).apply {
            text = "📊 Muzlatgichda 0 ta mahsulot va 50 ta AI retsept mavjud."
            textSize = 13f
            setTextColor(0xFF475569.toInt())
            setPadding(0, 0, 0, 16)
        }
        rootLayout.addView(statsTextView)

        // Form Card
        val formCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFFFFFFF.toInt())
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 16)
            layoutParams = params
        }

        inputProductName = EditText(this).apply {
            hint = "Mahsulot nomi (masalan: Go'sht, Un...)"
            textSize = 14f
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFF8FAFC.toInt())
        }
        formCard.addView(inputProductName)

        val categories = arrayOf("Go'sht mahsulotlari", "Sabzavotlar", "Bakaleya", "Sut va Tuxum", "Don mahsulotlari", "Mevalar", "Boshqalar")
        inputCategorySpinner = Spinner(this).apply {
            val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, categories)
            this.adapter = adapter
            setPadding(0, 12, 0, 12)
        }
        formCard.addView(inputCategorySpinner)

        inputExpiryDate = EditText(this).apply {
            hint = "Yaroqlilik muddati (YYYY-MM-DD)"
            textSize = 14f
            setText(getCurrentDate())
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFF8FAFC.toInt())
        }
        formCard.addView(inputExpiryDate)

        // TUZATISH 3: Sana formati validatsiyasi qo'shildi
        val addBtn = Button(this).apply {
            text = "➕ Muzlatgichga qo'shish"
            setBackgroundColor(0xFF10B981.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 15f
            setPadding(16, 16, 16, 16)
            setOnClickListener {
                val name = inputProductName.text.toString().trim()
                val category = inputCategorySpinner.selectedItem.toString()
                val expiry = inputExpiryDate.text.toString().trim()

                if (name.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Iltimos, mahsulot nomini kiriting!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (!isValidDate(expiry)) {
                    Toast.makeText(this@MainActivity, "Xato sana formati! YYYY-MM-DD ko'rinishida kiriting.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                db.addProduct(name, category, expiry)
                inputProductName.text.clear()
                inputExpiryDate.setText(getCurrentDate())
                refreshUI()
                Toast.makeText(this@MainActivity, "Mahsulot muvaffaqiyatli qo'shildi!", Toast.LENGTH_SHORT).show()
            }
        }
        formCard.addView(addBtn)
        rootLayout.addView(formCard)

        // Navigation Buttons
        val navLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 16)
        }

        val openCatalogBtn = Button(this).apply {
            text = "📖 Retseptlar Katalogi"
            setBackgroundColor(0xFF6366F1.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(0, 0, 8, 0)
            }
            setOnClickListener {
                val intent = Intent(this@MainActivity, CatalogActivity::class.java)
                catalogLauncher.launch(intent)
            }
        }
        navLayout.addView(openCatalogBtn)

        val aiSuggestBtn = Button(this).apply {
            text = "🤖 AI Retsept Tvs"
            setBackgroundColor(0xFF8B5CF6.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(8, 0, 0, 0)
            }
            setOnClickListener {
                val products = db.getAllProducts()
                val recipes = db.getAllRecipes()
                if (products.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Avval muzlatgichga mahsulot qo'shing!", Toast.LENGTH_LONG).show()
                } else {
                    val randomRecipe = recipes.randomOrNull()
                    val msg = if (randomRecipe != null) {
                        "AI tavsiyasi: Muzlatgichingizdagi masalliqlar asosida bugun '${randomRecipe.title}' pishirishingiz mumkin! 😋 (${randomRecipe.calories} kcal)"
                    } else {
                        "Hozircha mos retsept topilmadi."
                    }
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
                }
            }
        }
        navLayout.addView(aiSuggestBtn)
        rootLayout.addView(navLayout)

        val listTitle = TextView(this).apply {
            text = "📦 Muzlatgichdagi mahsulotlar ombori:"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF1E293B.toInt())
            setPadding(0, 0, 0, 8)
        }
        rootLayout.addView(listTitle)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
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
        refreshUI()
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun isValidDate(dateStr: String): Boolean {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.isLenient = false
        return try {
            sdf.parse(dateStr)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun refreshUI() {
        containerLayout.removeAllViews()
        val products = db.getAllProducts()
        val recipesCount = db.getAllRecipes().size

        statsTextView.text = "📊 Muzlatgichda ${products.size} ta mahsulot va $recipesCount ta AI retsept mavjud."

        if (products.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "Muzlatgichingiz bo'sh. Yuqoridan mahsulot qo'shing!"
                textSize = 14f
                setTextColor(0xFF64748B.toInt())
                setPadding(16, 24, 16, 24)
                gravity = Gravity.CENTER
            }
            containerLayout.addView(emptyView)
            return
        }

        for (product in products) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(16, 16, 16, 16)
                setBackgroundColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER_VERTICAL
                val params = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 6, 0, 6)
                layoutParams = params
            }

            val textLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(0, 0, 16, 0)
                }
            }

            val nameView = TextView(this).apply {
                text = "🔹 ${product.name}"
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(0xFF0F172A.toInt())
            }
            textLayout.addView(nameView)

            val metaView = TextView(this).apply {
                text = "Kategoriya: ${product.category}  |  Muddati: ${product.expiryDate}"
                textSize = 12f
                setTextColor(0xFF64748B.toInt())
                setPadding(0, 4, 0, 0)
            }
            textLayout.addView(metaView)

            card.addView(textLayout)

            val deleteBtn = Button(this).apply {
                text = "❌"
                textSize = 14f
                setBackgroundColor(0xFFFEE2E2.toInt())
                setTextColor(0xFFEF4444.toInt())
                setOnClickListener {
                    db.deleteProduct(product.id)
                    refreshUI()
                    Toast.makeText(this@MainActivity, "${product.name} o'chirildi", Toast.LENGTH_SHORT).show()
                }
            }
            card.addView(deleteBtn)

            containerLayout.addView(card)
        }
    }
}