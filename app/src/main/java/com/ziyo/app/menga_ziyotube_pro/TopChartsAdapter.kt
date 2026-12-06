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











import androidx.recyclerview.widget.RecyclerView

class TopChartsAdapter : Activity() {

    class Adapter(
        private val context: Context,
        private val items: List<VideoItem>,
        private val onItemClick: (VideoItem) -> Unit
    ) : RecyclerView.Adapter<Adapter.ViewHolder>() {



        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val rootLayout = LinearLayout(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                orientation = LinearLayout.VERTICAL
                setPadding(16, 12, 16, 12)
            }

            val card = LinearLayout(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 4, 0, 4)
                }
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(14, 14, 14, 14)
                setBackgroundColor(Color.parseColor("#1E293B"))
            }

            // Rank Number
            val rank = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(36, LinearLayout.LayoutParams.WRAP_CONTENT)
                setTextColor(Color.parseColor("#38BDF8"))
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = Gravity.CENTER
            }
            card.addView(rank)

            // Thumbnail placeholder
            val thumb = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(64, 48).apply {
                    setMargins(10, 0, 10, 0)
                }
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = 8f
                }
            }
            card.addView(thumb)

            // Texts container
            val textLayout = LinearLayout(context).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(8, 0, 8, 0)
                }
                orientation = LinearLayout.VERTICAL
            }

            val title = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setTextColor(Color.WHITE)
                textSize = 14f
                maxLines = 1
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            textLayout.addView(title)

            val subtitle = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 4, 0, 0) }
                setTextColor(Color.parseColor("#94A3B8"))
                textSize = 12f
                maxLines = 1
            }
            textLayout.addView(subtitle)
            card.addView(textLayout)

            // Action Button / Play icon
            val action = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(36, 36)
                gravity = Gravity.CENTER
                text = "▶"
                setTextColor(Color.WHITE)
                textSize = 14f
                background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(Color.parseColor("#0284C7"))
                }
            }
            card.addView(action)

            rootLayout.addView(card)
            return ViewHolder(rootLayout)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.rankText.text = "#${position + 1}"
            holder.titleText.text = item.title
            holder.subtitleText.text = "${item.artist} • ${item.views} ko'rishlar"
            
            val bg = holder.thumbView.background as? android.graphics.drawable.GradientDrawable
            bg?.setColor(item.thumbColor)

            holder.container.setOnClickListener {
                onItemClick(item)
            }
        }

        override fun getItemCount(): Int = items.size
    }

    override fun onCreate(savedInstanceState: android.os.Bundle?): android.view.View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(16, 16, 16, 16)
        }

        // ZiyoTube Pro Universal Header with Back Button
        val header = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        root.addView(header)

        val titleView = TextView(this).apply {
            text = "🔥 ZiyoTube Top 50 Chart"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 16, 0, 16)
        }
        root.addView(titleView)

        val recyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@TopChartsAdapter)
        }

        val dummyList = mutableListOf<Adapter.VideoItem>()
        val colors = listOf(Color.parseColor("#EF4444"), Color.parseColor("#3B82F6"), Color.parseColor("#10B981"), Color.parseColor("#F59E0B"), Color.parseColor("#8B5CF6"))
        
        for (i in 1..50) {
            dummyList.add(
                Adapter.VideoItem(
                    title = "ZiyoTube Pro Max Exclusive Hit Track $i",
                    artist = "Super Star Ziyo $i",
                    duration = "3:45",
                    views = "${i * 125}K",
                    thumbColor = colors[i % colors.size]
                )
            )
        }

        recyclerView.adapter = Adapter(this, dummyList) { selectedItem ->
            val intent = android.content.Intent(this, PlayerActivity::class.java)
            intent.putExtra("video_title", selectedItem.title)
            startActivity(intent)
        }

        root.addView(recyclerView)
        setContentView(root)
        return root
    }
}