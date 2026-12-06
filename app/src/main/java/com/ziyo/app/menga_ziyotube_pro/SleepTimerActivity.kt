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















class SleepTimerActivity : Activity() {

    private var activeTimer: CountDownTimer? = null
    private lateinit var statusTextView: TextView
    private lateinit var timerOptionsLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon (Slate 900)
            setPadding(40, 40, 40, 40)
        }

        // 1. Orqaga qaytish tugmasi (UiKit talabi bo'yicha)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        rootLayout.addView(backBtn)

        // Bo'sh joy
        rootLayout.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 40
            )
        })

        // 2. Sarlavha
        val titleView = TextView(this).apply {
            text = "💤 Uyqu Taymeri"
            textSize = 26f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        rootLayout.addView(titleView)

        // Subtitle
        val subtitleView = TextView(this).apply {
            text = "Belgilangan vaqt o'tgach, pleer va fon xizmati avtomatik to'xtatiladi."
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8")) // Slate 400
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 16, 0, 40)
        }
        rootLayout.addView(subtitleView)

        // 3. Joriy holat (Status)
        statusTextView = TextView(this).apply {
            text = "Taymer o'chiq"
            textSize = 20f
            setTextColor(Color.parseColor("#38BDF8")) // Sky 400
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 0, 0, 40)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        rootLayout.addView(statusTextView)

        // 4. Taymer tugmalari uchun ScrollView va Layout
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        timerOptionsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        // Taymer variantlari (Daqiqalar)
        val timerMinutes = listOf(5, 10, 15, 30, 45, 60, 90, 120)

        for (mins in timerMinutes) {
            val btn = Button(this).apply {
                text = "$mins daqiqa"
                textSize = 16f
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#1E293B")) // Slate 800
                setPadding(0, 30, 0, 30)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 12, 0, 12)
                }
                setOnClickListener {
                    startSleepTimer(mins * 60 * 1000L)
                }
            }
            timerOptionsLayout.addView(btn)
        }

        // To'xtatish tugmasi
        val stopBtn = Button(this).apply {
            text = "Taymerni bekor qilish"
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#EF4444")) // Red 500
            setPadding(0, 30, 0, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 30, 0, 12)
            }
            setOnClickListener {
                cancelSleepTimer()
            }
        }
        timerOptionsLayout.addView(stopBtn)

        scrollView.addView(timerOptionsLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }

    private fun startSleepTimer(durationMillis: Long) {
        // Eski taymerni o'chirish
        activeTimer?.cancel()

        activeTimer = object : CountDownTimer(durationMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutesLeft = millisUntilFinished / 1000 / 60
                val secondsLeft = (millisUntilFinished / 1000) % 60
                statusTextView.text = String.format("Qolgan vaqt: %02d:%02d", minutesLeft, secondsLeft)
            }

            override fun onFinish() {
                statusTextView.text = "Vaqt tugadi! Pleer to'xtatildi."
                Toast.makeText(this@SleepTimerActivity, "ZiyoTube Pro: Uyqu rejimi faollashdi, ijro to'xtatildi.", Toast.LENGTH_LONG).show()

                // BackgroundService ni to'xtatish signali
                try {
                    val serviceIntent = Intent(this@SleepTimerActivity, BackgroundService::class.java)
                    stopService(serviceIntent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                // Ma'lumotlarni saqlash (NeuralEngine / AppDatabase orqali)
                try {
                    val db = AppDatabase(this@SleepTimerActivity)
                    // Oxirgi holatni saqlash logikasi
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }.start()

        Toast.makeText(this, "Uyqu taymeri o'rnatildi!", Toast.LENGTH_SHORT).show()
    }

    private fun cancelSleepTimer() {
        activeTimer?.cancel()
        activeTimer = null
        statusTextView.text = "Taymer o'chiq"
        Toast.makeText(this, "Taymer bekor qilindi", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Faol taymerni tozalash (Memory leak oldini olish uchun)
        activeTimer?.cancel()
    }
}