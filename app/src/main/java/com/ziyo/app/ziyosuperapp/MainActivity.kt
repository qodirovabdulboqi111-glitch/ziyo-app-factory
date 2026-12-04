package com.ziyo.app.ziyosuperapp

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.setPadding
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.tabs.TabLayout
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchInput: EditText
    private lateinit var statusText: TextView
    private val executor = Executors.newSingleThreadExecutor()
    private val mediaList = mutableListOf<StreamEngine.MediaObject>()
    private lateinit var adapter: MediaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Root Layout
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        // Top Search Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
        }

        searchInput = EditText(this).apply {
            hint = "🔍 Qo'shiq yoki klip qidirish..."
            setHintTextColor(Color.parseColor("#888888"))
            setTextColor(Color.WHITE
            textSize = 15f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val searchBtn = Button(this).apply {
            text = "Qidirish"
            setBackgroundColor(Color.parseColor("#6200EE"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val q = searchInput.text.toString().trim()
                if (q.isNotEmpty()) fetchMedia(q)
            }
        }

        val catalogBtn = Button(this).apply {
            text = "🎤"
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.WHITE)
            setOnClickListener { showCatalogDialog() }
        }

        topBar.addView(searchInput)
        topBar.addView(searchBtn)
        topBar.addView(catalogBtn)
        rootLayout.addView(topBar)

        // PlayerView
        playerView = PlayerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 500)
            useController = true
        }
        rootLayout.addView(playerView)

        // Status / Title view
        statusText = TextView(this).apply {
            text = "▶️ ZiyoSuperApp tayyor - Trek tanlang"
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(24, 12, 24, 12)
            setBackgroundColor(Color.parseColor("#1A1A1A"))
        }
        rootLayout.addView(statusText)

        // RecyclerView Feed
        recyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        adapter = MediaAdapter(mediaList) { media -> playMedia(media) }
        recyclerView.adapter = adapter
        rootLayout.addView(recyclerView)

        setContentView(rootLayout)

        // Init ExoPlayer
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        // Auto load initial Uzbek hits
        fetchMedia("O'zbek xit qo'shiqlar 2026")
    }

    private fun fetchMedia(query: String) {
        statusText.text = "⏳ Qidirilmoqda: $query..."
        executor.execute {
            val results = StreamEngine.search(query)
            runOnUiThread {
                mediaList.clear()
                if (results.isNotEmpty()) {
                    mediaList.addAll(results)
                    statusText.text = "🔥 TOP Natijalar yuklandi ($query)"
                } else {
                    statusText.text = "❌ Topilmadi. Qayta urinib ko'ring."
                }
                adapter.notifyDataSetChanged()
            }
        }
    }

    private fun playMedia(media: StreamEngine.MediaObject) {
        statusText.text = "🎵 Yuklanmoqda: ${media.title}"
        executor.execute {
            val directUrl = StreamEngine.getDirectStreamUrl(media.id)
            runOnUiThread {
                if (directUrl != null) {
                    val mediaItem = MediaItem.fromUri(directUrl)
                    player.setMediaItem(mediaItem)
                    player.prepare()
                    player.play()
                    statusText.text = "▶️ Ijro etilmoqda: ${media.title} - ${media.artist}"
                } else {
                    statusText.text = "❌ Oqim havolasini olishda xatolik!"
                }
            }
        }
    }

    private fun showCatalogDialog() {
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
        }

        val tabLayout = TabLayout(this).apply {
            addTab(newTab().setText("🇺🇿 O'zbek"))
            addTab(newTab().setText("🌍 Xorij"))
            addTab(newTab().setText("🇹🇷 Turk"))
            addTab(newTab().setText("🇷🇺 Rus"))
        }
        dialogView.addView(tabLayout)

        val infoText = TextView(this).apply {
            text = "Xonandalar katalogidan tanlang va aralashtirib ijro eting."
            setTextColor(Color.WHITE)
            setPadding(0, 24, 0, 24)
        }
        dialogView.addView(infoText)

        val shuffleBtn = Button(this).apply {
            text = "🔀 Tanlanganlarni aralashtirib ijro etish"
            setBackgroundColor(Color.parseColor("#6200EE"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                fetchMedia("O'zbek estrada xitlari 2026")
                Toast.makeText(this@MainActivity, "Pleylist aralashtirildi!", Toast.LENGTH_SHORT).show()
            }
        }
        dialogView.addView(shuffleBtn)

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("🎤 Xonandalar va Top 50")
            .setView(dialogView)
            .setPositiveButton("Yopish", null)
            .show()
    }

    override fun onDestroy() {
        player.release()
        executor.shutdown()
        super.onDestroy()
    }
}

class MediaAdapter(
    private val items: List<StreamEngine.MediaObject>,
    private val onClick: (StreamEngine.MediaObject) -> Unit
) : RecyclerView.Adapter<MediaAdapter.MediaViewHolder>() {

    class MediaViewHolder(val card: CardView, val imageView: ImageView, val titleView: TextView, val artistView: TextView) : RecyclerView.ViewHolder(card)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MediaViewHolder {
        val context = parent.context
        val card = CardView(context).apply {
            layoutParams = ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(16, 8, 16, 8)
            }
            radius = 16f
            cardElevation = 4f
            setCardBackgroundColor(Color.parseColor("#1E1E1E"))
        }

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16)
            gravity = Gravity.CENTER_VERTICAL
        }

        val imageView = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(160, 100).apply { setMargins(0, 0, 16, 0) }
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        val textLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val titleView = TextView(context).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            setMaxLines(2)
        }

        val artistView = TextView(context).apply {
            setTextColor(Color.parseColor("#AAAAAA"))
            textSize = 12f
        }

        textLayout.addView(titleView)
        textLayout.addView(artistView)
        layout.addView(imageView)
        layout.addView(textLayout)
        card.addView(layout)

        return MediaViewHolder(card, imageView, titleView, artistView)
    }

    override fun onBindViewHolder(holder: MediaViewHolder, position: Int) {
        val item = items[position]
        holder.titleView.text = item.title
        holder.artistView.text = item.artist
        holder.imageView.load(item.thumbnail) {
            crossfade(true)
        }
        holder.card.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
})