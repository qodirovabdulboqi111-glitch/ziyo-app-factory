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








import android.widget.*

class PlaylistActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var container: LinearLayout
    private lateinit var emptyView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)
        
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 48, 32, 32)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Yuqori panel va orqaga tugmasi (UiKit orqali)
        val topLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 32 }
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        
        val titleView = TextView(this).apply {
            text = "Shaxsiy Pleylist va Sevimlilar"
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(32, 0, 0, 0)
        }

        topLayout.addView(backBtn)
        topLayout.addView(titleView)
        root.addView(topLayout)

        // Bo'sh holat uchun matn
        emptyView = TextView(this).apply {
            text = "Hozircha pleylistda videolar yo'q.\nKatalogdan sevimlilarga qo'shing!"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 100, 0, 0)
            visibility = View.GONE
        }

        // ScrollView va elementlar konteyneri
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        scrollView.addView(container)
        root.addView(scrollView)
        root.addView(emptyView)

        setContentView(root)
        loadPlaylist()
    }

    override fun onResume() {
        super.onResume()
        loadPlaylist()
    }

    private fun loadPlaylist() {
        container.removeAllViews()
        val favorites = db.getFavorites() // AppDatabase'dan sevimlilarni olish

        if (favorites.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            return
        } else {
            emptyView.visibility = View.GONE
        }

        for (item in favorites) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(Color.parseColor("#1E293B"))
                setPadding(24, 24, 24, 24)
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 20 }
            }

            val infoLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val title = TextView(this).apply {
                text = item["title"] ?: "Noma'lum video"
                setTextColor(Color.parseColor("#FFFFFF"))
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val subtitle = TextView(this).apply {
                text = "ZiyoTube Pro • ${item["duration"] ?: "3:45"}"
                setTextColor(Color.parseColor("#94A3B8"))
                textSize = 12f
                setPadding(0, 8, 0, 0)
            }

            infoLayout.addView(title)
            infoLayout.addView(subtitle)

            // Ijro etish tugmasi
            val playBtn = UiKit.pillBtn(this, "▶ Tinglash", "#3B82F6") {
                val intent = Intent(this@PlaylistActivity, PlayerActivity::class.java).apply {
                    putExtra("VIDEO_TITLE", item["title"])
                    putExtra("VIDEO_ID", item["id"])
                }
                startActivity(intent)
            }

            // O'chirish tugmasi
            val removeBtn = UiKit.pillBtn(this, "✕", "#EF4444") {
                db.removeFavorite(item["id"] ?: "")
                NeuralEngine.logAction("Removed from playlist: ${item["title"]}")
                loadPlaylist()
            }

            card.addView(infoLayout)
            card.addView(playBtn)
            card.addView(removeBtn)
            
            container.addView(card)
        }
    }
}