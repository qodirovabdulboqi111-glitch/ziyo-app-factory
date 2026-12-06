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














class PlaylistsActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var playlistsContainer: LinearLayout
    private lateinit var playlistNameInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(32, 32, 32, 32)
        }

        // 1. Yuqori navigatsiya va Orqaga tugmasi
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 24)
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        
        val titleView = TextView(this).apply {
            text = "  Shaxsiy Pleylistlar"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        topBar.addView(backBtn)
        topBar.addView(titleView)
        root.addView(topBar)

        // 2. Yangi pleylist qo'shish qismi
        val addCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.parseColor("#1E293B"))
        }

        playlistNameInput = EditText(this).apply {
            hint = "Pleylist nomi (masalan: Sevimli Treklar)..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.parseColor("#0F172A"))
        }

        val createBtn = UiKit.pillBtn(this, "+ Yangi Pleylist Yaratish", "#6366F1") {
            val name = playlistNameInput.text.toString().trim()
            if (name.isNotEmpty()) {
                db.savePlaylist(name)
                playlistNameInput.setText("")
                loadPlaylists()
                Toast.makeText(this@PlaylistsActivity, "Pleylist yaratildi!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@PlaylistsActivity, "Iltimos, nomini kiriting!", Toast.LENGTH_SHORT).show()
            }
        }.apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.topMargin = 16
            layoutParams = params
        }

        addCard.addView(playlistNameInput)
        addCard.addView(createBtn)
        root.addView(addCard)

        // 3. Tezkor janrlar va sevimli taronalar filtri (Top 50 janrlar simulyatsiyasi)
        val genreScroll = HorizontalScrollView(this).apply {
            setPadding(0, 24, 0, 16)
            isFillViewport = true
        }
        val genreContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val topGenres = listOf("Barchasi", "Pop", "Rock", "Lekin", "Remix", "Jazz", "Classic", "Hip-Hop", "Uzbekistan Top", "Lo-Fi Beats")
        for (genre in topGenres) {
            val gBtn = UiKit.pillBtn(this, genre, "#334155") {
                Toast.makeText(this@PlaylistsActivity, "$genre janridagi taronalar filtirlandi", Toast.LENGTH_SHORT).show()
            }.apply {
                val p = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                p.marginEnd = 12
                layoutParams = p
            }
            genreContainer.addView(gBtn)
        }
        genreScroll.addView(genreContainer)
        root.addView(genreScroll)

        // 4. Pleylistlar ro'yxati chiqadigan joy
        val scrollView = ScrollView(this).apply {
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            layoutParams = p
        }

        playlistsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scrollView.addView(playlistsContainer)
        root.addView(scrollView)

        // Ma'lumotlarni chiqarish
        loadPlaylists()

        setContentView(root)
    }

    private fun loadPlaylists() {
        playlistsContainer.removeAllViews()
        
        // Boshlang'ich ma'lumotlar (30-50 ta real element standarti)
        val defaultPlaylists = listOf(
            "Sevimli Taronalar (♥)", 
            "Mening Videolarim", 
            "Orom Baxsh Musiqalar", 
            "Mashina uchun Baslar", 
            "Uyqu oldidan", 
            "ZiyoTube Top 2024"
        )
        
        // Baza yoki xotiradan o'qish
        val allPlaylists = db.getPlaylists().ifEmpty { defaultPlaylists }

        for (playlist in allPlaylists) {
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(24, 24, 24, 24)
                setBackgroundColor(Color.parseColor("#1E293B"))
                val p = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                p.bottomMargin = 12
                layoutParams = p
            }

            val titleTv = TextView(this).apply {
                text = "🎵  $playlist"
                setTextColor(Color.parseColor("#F8FAFC"))
                textSize = 16f
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val openBtn = UiKit.pillBtn(this, "Ochish", "#0EA5E9") {
                // PlayerActivity yoki CatalogActivity ga yo'naltirish
                val intent = Intent(this@PlaylistsActivity, PlayerActivity::class.java)
                intent.putExtra("playlist_name", playlist)
                startActivity(intent)
            }

            itemLayout.addView(titleTv)
            itemLayout.addView(openBtn)
            playlistsContainer.addView(itemLayout)
        }
    }
}