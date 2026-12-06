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


import android.animation.AnimatorSet
import android.animation.ObjectAnimator












class ShortsActivity : Activity() {

    private lateinit var rootContainer: FrameLayout
    private lateinit var videoTitle: TextView
    private lateinit var channelName: TextView
    private lateinit var likeCounter: TextView
    private var isLiked = false
    private var likeCountValue = 14200

    private val shortsData = listOf(
        Pair("Koinot sirlari va qora tuynuklar 🌌", "@AstroUz"),
        Pair("Kotlin 2.0 yangi imkoniyatlari 🚀", "@CodeMaster"),
        Pair("Eng mazali milliy taom tayyorlaymiz 🍲", "@ChefUz"),
        Pair("Cyberpunk 2077 real hayotda 🎮", "@GameZone"),
        Pair("Sun'iy intellekt kelajagi 🤖", "@ZiyoTech")
    )
    private var currentIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        rootContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q fon
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Videoni simulyatsiya qiluvchi qism (Gradient fon + Animatsiya)
        val videoSimView = View(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#1E293B"))
        }
        rootContainer.addView(videoSimView)

        // Orqaga qaytish tugmasi va Sarlavha (UiKit orqali)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 64, 32, 32)
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        topBar.addView(backBtn)

        val screenTitle = TextView(this).apply {
            text = "  🔥 ZiyoShorts Pro"
            setTextColor(Color.WHITE)
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        topBar.addView(screenTitle)
        rootContainer.addView(topBar)

        // Pastki ma'lumotlar va kontent paneli
        val infoLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 0, 48, 120)
            gravity = Gravity.BOTTOM
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        channelName = TextView(this).apply {
            text = shortsData[currentIndex].second
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        infoLayout.addView(channelName)

        videoTitle = TextView(this).apply {
            text = shortsData[currentIndex].first
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 12, 0, 0)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        infoLayout.addView(videoTitle)

        rootContainer.addView(infoLayout)

        // O'ng tarafdagi Harakatlar paneli (Like, Izoh, Ulashish)
        val actionPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 0, 32, 200)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.END or Gravity.BOTTOM
            )
        }

        // Like tugmasi
        val likeBtn = UiKit.pillBtn(this, "❤️", "#1E293B") {
            isLiked = !isLiked
            if (isLiked) {
                likeCountValue++
                Toast.callService(this@ShortsActivity) // placeholder
                Toast.makeText(this, "Yoqdi! ❤️", Toast.LENGTH_SHORT).show()
            } else {
                likeCountValue--
            }
            likeCounter.text = "$likeCountValue"
            animateButton(it)
        }
        actionPanel.addView(likeBtn)

        likeCounter = TextView(this).apply {
            text = "$likeCountValue"
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 24)
        }
        actionPanel.addView(likeCounter)

        // Izohlar tugmasi
        val commentBtn = UiKit.pillBtn(this, "💬", "#1E293B") {
            startActivity(Intent(this, CommentsActivity::class.java))
        }
        actionPanel.addView(commentBtn)

        val commentText = TextView(this).apply {
            text = "342"
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 24)
        }
        actionPanel.addView(commentText)

        // Ulashish tugmasi
        val shareBtn = UiKit.pillBtn(this, "↗️", "#1E293B") {
            Toast.makeText(this, "Havola nusxalandi!", Toast.LENGTH_SHORT).show()
        }
        actionPanel.addView(shareBtn)

        rootContainer.addView(actionPanel)

        // Vertikal skaner / svayp mexanizmini simulyatsiya qilish (Ekran bosilganda keyingi video)
        rootContainer.setOnClickListener {
            currentIndex = (currentIndex + 1) % shortsData.size
            videoTitle.text = shortsData[currentIndex].first
            channelName.text = shortsData[currentIndex].second
            
            // Silliq o'tish animatsiyasi
            val anim = ObjectAnimator.ofFloat(videoSimView, "alpha", 0.4f, 1f)
            anim.duration = 250
            anim.start()
        }

        setContentView(rootContainer)
    }

    private fun animateButton(view: View) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.3f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.3f, 1f)
        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY)
        set.duration = 300
        set.start()
    }
}