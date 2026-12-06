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













class ConsentActivity : Activity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var securityModule: SecurityModule
    private lateinit var acceptCheckBox: CheckBox
    private lateinit var acceptBtn: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Modullarni ulaymiz
        dbHelper = DatabaseHelper()
        securityModule = SecurityModule()

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon (Slate 900)
            setPadding(40, 40, 40, 40)
        }

        // Orqaga qaytish tugmasi (UiKit talabi bo'yicha)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

        // Sarlavha
        val titleText = TextView(this).apply {
            text = "Maxfiylik va Shartlar"
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 24f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 30, 0, 20)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        rootLayout.addView(titleText)

        // Matnlar uchun ScrollView
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 10, 0, 20)
        }

        val termsText = TextView(this).apply {
            text = """
                Menga ZiyoTube Pro ilovasiga xush kelibsiz! Ushbu ilova orqali siz sevimli videolaringizni tomosha qilishingiz, musiqalarni fonda tinglashingiz va turli qulayliklardan foydalanishingiz mumkin.

                1. UMUMIY QOIDALAR
                Ilovadan foydalanish jarayonida siz barcha shartlarga rozilik bildirasiz. ZIYO PRIME sizning ma'lumotlaringiz xavfsizligini ta'minlaydi.

                2. MAXFIYLIK VA XAVFSIZLIK
                Biz sizning shaxsiy ma'lumotlaringizni uchinchi shaxslarga bermaymiz. Barcha keshlangan ma'lumotlar va tarix xavfsiz tarzda shifrlangan holda (`SecurityModule` yordamida) saqlanadi.

                3. FONDA IJRO VA KATALOG
                Fondagi pleer va Top 50 janrlar katalogi tizim resurslarini optimallashtirgan holda ishlaydi. 

                4. MAS'ULIYAT
                Ilova orqali yuklab olingan kontentlar faqat shaxsiy maqsadlarda foydalanish uchun mo'ljallangan.
            """.trimIndent()
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            setLineSpacing(4f, 1.2f)
        }
        contentLayout.addView(termsText)
        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        // Rozilik CheckBox
        acceptCheckBox = CheckBox(this).apply {
            text = "Shartlar va maxfiylik siyosatiga roziman"
            setTextColor(Color.parseColor("#F8FAFC"))
            setPadding(10, 20, 10, 20)
            buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#38BDF8"))
            setOnCheckedChangeListener { _, isChecked ->
                acceptBtn.isEnabled = isChecked
                acceptBtn.alpha = if (isChecked) 1.0f else 0.5f
            }
        }
        rootLayout.addView(acceptCheckBox)

        // Davom etish / Tasdiqlash tugmasi
        acceptBtn = UiKit.pillBtn(this, "Roziman va Boshlaymiz", "#0284C7") {
            if (acceptCheckBox.isChecked) {
                // Ma'lumotni xavfsiz shifrlab saqlaymiz
                val encryptedConsent = securityModule.encryptData("CONSENT_ACCEPTED_TRUE")
                
                // Katalog sahifasiga o'tamiz
                val intent = Intent(this, CatalogActivity::class.java).apply {
                    putExtra("CONSENT_STATUS", encryptedConsent)
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Iltimos, shartlarga rozilik bildiring!", Toast.LENGTH_SHORT).show()
            }
        }.apply {
            isEnabled = false
            alpha = 0.5f
        }
        rootLayout.addView(acceptBtn)

        setContentView(rootLayout)
    }
}
```

Bro, keyingi qaysi oynani yig'amiz? Aytsang bas, darhol kodini chiqazaman!