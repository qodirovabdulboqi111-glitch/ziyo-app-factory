package com.ziyo.app.ziyosuperapp

import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class VideoAdapter(
    private val items: List<StreamEngine.MediaInfo>,
    private val onClick: (StreamEngine.MediaInfo) -> Unit
) : RecyclerView.Adapter<VideoAdapter.ViewHolder>() {

    class ViewHolder(val layout: LinearLayout, val thumbImage: ImageView, val titleView: TextView, val artistView: TextView) : RecyclerView.ViewHolder(layout)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 16, 24, 16)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#181818"))
            layoutParams = ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(12, 6, 12, 6)
            }
        }

        val thumbImage = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(160, 100)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        val textLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val titleView = TextView(context).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            maxLines = 2
        }

        val artistView = TextView(context).apply {
            setTextColor(Color.parseColor("#AAAAAA"))
            textSize = 12f
            setPadding(0, 4, 0, 0)
        }

        textLayout.addView(titleView)
        textLayout.addView(artistView)

        layout.addView(thumbImage)
        layout.addView(textLayout)

        return ViewHolder(layout, thumbImage, titleView, artistView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.titleView.text = item.title
        holder.artistView.text = item.artist
        
        Glide.with(holder.thumbImage.context)
            .load(item.thumbnail)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.thumbImage)

        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
}