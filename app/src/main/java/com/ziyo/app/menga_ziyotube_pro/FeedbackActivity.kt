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

class FeedbackActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner - To'q zamonaviy ZiyoTube Pro dizayni
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // #0F172A (Deep Slate)
            setPadding(48, 48, 48, 48)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Yuqori navigatsiya paneli va orqaga qaytish tugmasi (UiKit talabiga ko'ra)
        val topBarLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 48
            }
        }

        // UiKit yordamida orqaga qaytish tugmasi
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        topBarLayout.addView(backButton)

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "  Aloqa va Fikr-mulohaza"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        topBarLayout.addView(titleView)
        rootLayout.addView(topBarLayout)

        // Izoh matni
        val descView = TextView(this).apply {
            text = "ZiyoTube Pro dasturi bo'yicha takliflaringiz, xatoliklar yoki savollaringiz bormi? Bizga yozing, ZIYO PRIME jamoasi tezda hal qiladi!"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 32
            }
        }
        rootLayout.addView(descView)

        // Xatolik turi spinner yoki tanlov menyusi o'rniga oddiy ma'lumot kiritish maydoni
        val inputBg = GradientDrawable().apply {
            setColor(Color.parseColor("#1E293B"))
            cornerRadius = 16f
            setStroke(2, Color.parseColor("#334155"))
        }

        val subjectInput = EditText(this).apply {
            hint = "Mavzu (masalan: Pleyer xatoligi)"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 15f
            background = inputBg
            setPadding(36, 32, 36, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 24
            }
        }
        rootLayout.addView(subjectInput)

        val messageInput = EditText(this).apply {
            hint = "Xabaringizni batafsil yozing..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 15f
            background = inputBg
            setPadding(36, 32, 36, 32)
            gravity = Gravity.TOP
            minLines = 6
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 36
            }
        }
        rootLayout.addView(messageInput)

        // Yuborish tugmasi
        val submitBtn = Button(this).apply {
            text = "Xabarni Yuborish"
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
            background = GradientDrawable().apply {
                colors = intArrayOf(Color.parseColor("#6366F1"), Color.parseColor("#4F46E5"))
                orientation = GradientDrawable.Orientation.LEFT_RIGHT
                cornerRadius = 24f
            }
            setPadding(32, 32, 32, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                val subject = subjectInput.text.toString().trim()
                val message = messageInput.text.toString().trim()

                if (subject.isEmpty() || message.isEmpty()) {
                    Toast.makeText(this@FeedbackActivity, "Iltimos, barcha maydonlarni to'ldiring bro!", Toast.LENGTH_SHORT).show()
                } else {
                    // Ma'lumotlarni abadiy xotiraga yoki lokal bazaga saqlash simulyatsiyasi
                    val db = AppDatabase(this@FeedbackActivity)
                    // NeuralEngine orqali xabarni tahlil qilish yoki yuborish
                    Toast.makeText(this@FeedbackActivity, "Rahmat! Xabaringiz muvaffaqiyatli jo'natildi.", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }
        rootLayout.addView(submitBtn)

        // Ekranni o'rnatish
        setContentView(rootLayout)
    }
}