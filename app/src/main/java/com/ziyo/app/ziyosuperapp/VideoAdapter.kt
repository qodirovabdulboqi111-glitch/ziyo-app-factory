package com.ziyo.app.ziyosuperapp

import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VideoAdapter(
    private val videos: List<VideoItem>,
    private val onVideoClick: (VideoItem) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    class VideoViewHolder(val layout: LinearLayout, val titleView: TextView, val artistView: TextView, val thumbnailView: ImageView) : RecyclerView.ViewHolder(layout)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val context = parent.context
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 16, 16, 16)
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val thumbnail = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(200, 120)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        val textLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val title = TextView(context).apply {
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
            maxLines = 2
        }

        val artist = TextView(context).apply {
            setTextColor(0xFF888888.toInt())
            textSize = 14f
            maxLines = 1
        }

        textLayout.addView(title)
        textLayout.addView(artist)
        layout.addView(thumbnail)
        layout.addView(textLayout)

        return VideoViewHolder(layout, title, artist, thumbnail)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val video = videos[position]
        holder.titleView.text = video.title
        holder.artistView.text = video.artist
        holder.layout.setOnClickListener { onVideoClick(video) }
    }

    override fun getItemCount(): Int = videos.size
}