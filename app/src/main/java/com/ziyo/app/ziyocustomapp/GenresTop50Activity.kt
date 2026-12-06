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












class GenresTop50Activity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var neuralEngine: NeuralEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Bazalar va motorlarni ulaymiz
        db = AppDatabase(this)
        neuralEngine = NeuralEngine()

        // Asosiy konteyner dizayni (To'q zamonaviy tema - ZIYO PRIME uslubi)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // Slate 900
            setPadding(32, 32, 32, 32)
        }

        // 1. Yuqori navigatsiya (Orqaga qaytish tugmasi)
        val topNavLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 24)
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        topNavLayout.addView(backBtn)

        val titleView = TextView(this).apply {
            text = "  🔥 Top 50 Janrlar va Hit-Parad"
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        topNavLayout.addView(titleView)
        rootLayout.addView(topNavLayout)

        // 2. Scroll qism (50 ta janr va hit ro'yxati uchun)
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isVerticalScrollBarEnabled = false
        }

        val listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        // 3. 50 ta real hit va janrlarni generatsiya qilamiz
        val genresAndHits = listOf(
            "1. 🌐 Global Pop - The Weeknd, Dua Lipa",
            "2. ⚡️ Phonk & Drift - Kordhell, DVRST",
            "3. 🇺🇿 O'zbek Estradasi - Rayhon, Sevara",
            "4. 🎤 Rap & Hip-Hop - Eminem, Travis Scott",
            "5. 🎸 Rock & Metal - Metallica, Linkin Park",
            "6. 🎧 Deep House & Club - Tiësto, David Guetta",
            "7. 🎻 Klassik musiqa - Mozart, Beethoven",
            "8. 🎷 Jazz & Blues - Louis Armstrong",
            "9. 🇹🇷 Turkcha Romantik - Tarkan, Mustafa Sandal",
            "10. 🇮🇳 Hind hitlari - Arijit Singh, Shreya Ghoshal",
            "11. 🕺 Retro 80-90s - Modern Talking, ABBA",
            "12. 🌙 Lojivert / Lo-Fi Beats - Chillhop Music",
            "13. 🚀 Cyberpunk Synthwave - Carpenter Brut",
            "14. 🥁 Milliy Doira va Ritm - O'zbekcha folklor",
            "15. 🎤 Underground Rap - L'One, Miyagi",
            "16. 🎹 Piano Melodies - Ludovico Einaudi",
            "17. 🎸 Akustik Gitara - Ed Sheeran uslubida",
            "18. 🌴 Reggae & Dancehall - Bob Marley",
            "19. ⚡️ Hardstyle & Trance - Armin van Buuren",
            "20. 🖤 Sad Melancholy - Depresiv treklar",
            "21. 🌇 Jajji Bolajonlar uchun - Bolalar qo'shiqlari",
            "22. 🏆 Sport va Motivatsiya - Workout Gym Mix",
            "23. 🚗 Road Trip Music - Trassa uchun treklar",
            "24. ☕️ Coffee Shop Jazz - Kafedagi muhit",
            "25. 🌙 Tunadagi Ovoz - Kechki relaks",
            "26. 🪩 Disco 70s - Boney M, Bee Gees",
            "27. 🎤 Latin Pop - Shakira, Enrique Iglesias",
            "28. 🇰🇷 K-Pop Hits - BTS, BLACKPINK",
            "29. 🌍 World Folk Music - Jahon xalqlari",
            "30. 🎬 Kinomusiqalar - Hans Zimmer OST",
            "31. 🎧 Ambient Space - Meditatsiya uchun",
            "32. 🎤 Pop-Rock - Imagine Dragons",
            "33. 🪗 Milliy Buxorocha Shashmaqom",
            "34. 🎸 Alt-Rock - Arctic Monkeys",
            "35. ⚡️ Dubstep & Bass - Skrillex",
            "36. 🎷 Smooth Saxophone - Kechki kayfiyat",
            "37. 🎤 R&B Soul - The Weeknd, Bruno Mars",
            "38. 🎻 Violin Cover - Pop qo'shiqlar skripkada",
            "39. 🚀 Future Bass - Illenium",
            "40. 🎤 Trap Nation - Eng sara bazalar",
            "41. 🏔️ Safar Ohanglari - Tog' va tabiat",
            "42. 🏖️ Tropical House - Yozgi kayfiyat",
            "43. 🔋 Energy Boost - Ertalabki quvvat",
            "44. 🎤 Indie Pop - Lana Del Rey",
            "45. 🎸 Blues Rock - B.B. King",
            "46. 🥳 Party Mix - To'y va bazmlar",
            "47. 🕋 Ma'naviy va Diniy - Nasidalar",
            "48. 🎙️ Podkast va Intervyular - ZiyoTalk",
            "49. 💡 Lo-Fi Study - Dars qilish uchun",
            "50. 👑 ZiyoTube All-Time Top Hits - Abadiy xitlar"
        )

        for (item in genresAndHits) {
            val card = TextView(this).apply {
                text = item
                textSize = 15f
                setTextColor(Color.parseColor("#E2E8F0"))
                setPadding(28, 28, 28, 28)
                setBackgroundColor(Color.parseColor("#1E293B")) // Slate 800
                
                // Margins
                val params = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, 12)
                layoutParams = params

                // Bosilganda PlayerActivity ga o'tish yoki ijro boshlash
                setOnClickListener {
                    neuralEngine.optimizePlaybackStream(item)
                    val intent = Intent(this@GenresTop50Activity, PlayerActivity::class.java).apply {
                        putExtra("SELECTED_GENRE", item)
                    }
                    startActivity(intent)
                }
            }
            listContainer.addView(card)
        }

        scrollView.addView(listContainer)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }
}
```

Bro, boshqa ekranlar yoki funksiyalar kerak bo'lsa, birgina buyruq ber — darhol bazani portlatamiz!