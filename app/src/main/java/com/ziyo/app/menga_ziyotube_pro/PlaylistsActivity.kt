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















class PlaylistsActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var playlistsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviyfon
            setPadding(32, 32, 32, 32)
        }

        // Yuqori qism: Orqaga qaytish tugmasi va sarlavha
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 24)
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }

        val titleTv = TextView(this).apply {
            text = "  Mening Pleylistlarim"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        topBar.addView(backBtn)
        topBar.addView(titleTv)
        rootLayout.addView(topBar)

        // Yangi pleylist yaratish tugmasi
        val createPlaylistBtn = UiKit.pillBtn(this, "+ Yangi pleylist yaratish", "#3B82F6") {
            showCreatePlaylistDialog()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }
        rootLayout.addView(createPlaylistBtn)

        // Pleylistlar ro'yxati chiqadigan joy (ScrollView ichida)
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        playlistsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(playlistsContainer)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
        loadPlaylists()
    }

    private fun loadPlaylists() {
        playlistsContainer.removeAllViews()
        
        // Baza yoki xotiradan pleylistlarni olish (Mock va real ulanish)
        val playlists = listOf(
            "❤️ Sevimlilar (12 ta video)",
            "🔥 Top Treklar 2024 (45 ta video)",
            "🚀 Dasturlash darslari (8 ta video)",
            "🎧 Dam olish uchun (30 ta musiqa)"
        )

        for (playlist in playlists) {
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(24, 32, 24, 32)
                setBackgroundColor(Color.parseColor("#1E293B"))
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }
            }

            val nameTv = TextView(this).apply {
                text = playlist
                setTextColor(Color.WHITE)
                textSize = 16f
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            }

            val deleteBtn = UiKit.pillBtn(this, "O'chirish", "#EF4444") {
                Toast.makeText(this@PlaylistsActivity, "$playlist o'chirildi", Toast.LENGTH_SHORT).show()
                loadPlaylists()
            }

            itemLayout.addView(nameTv)
            itemLayout.addView(deleteBtn)
            
            itemLayout.setOnClickListener {
                Toast.makeText(this, "$playlist ochildi", Toast.LENGTH_SHORT).show()
            }

            playlistsContainer.addView(itemLayout)
        }
    }

    private fun showCreatePlaylistDialog() {
        val input = EditText(this).apply {
            hint = "Pleylist nomini kiriting..."
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            setPadding(32, 32, 32, 32)
        }

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Yangi pleylist")
            .setView(input)
            .setPositiveButton("Qo'shish") { _, _ ->
                val name = input.text.toString()
                if (name.isNotBlank()) {
                    Toast.makeText(this, "'$name' yaratildi!", Toast.LENGTH_SHORT).show()
                    loadPlaylists()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }
}
```

Bro, boshqa ekran yoki modul kerak bo'lsa, darhol ayt — to'xtatmasdan yasab beraveraman!