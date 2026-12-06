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












import androidx.recyclerview.widget.RecyclerView

class PlaylistAdapter(
    private val activity: Activity,
    private val playlists: List<PlaylistModel>,
    private val onItemClick: (PlaylistModel) -> Unit,
    private val onDeleteClick: (PlaylistModel) -> Unit
) : RecyclerView.Adapter<PlaylistAdapter.ViewHolder>() {

    data class PlaylistModel(
        val id: String,
        val title: String,
        val itemCount: Int,
        val thumbnailColor: String
    )


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val itemLayout = LinearLayout(context).apply {
            id = 1001
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(16, 8, 16, 8)
            }
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.parseColor("#1E293B"))
            elevation = 4f
        }

        // Playlist Thumbnail Icon
        val icon = TextView(context).apply {
            id = 1002
            layoutParams = LinearLayout.LayoutParams(56, 56).apply {
                gravity = Gravity.CENTER_VERTICAL
                marginEnd = 16
            }
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            textSize = 18f
            setBackgroundColor(Color.parseColor("#334155"))
        }

        // Texts container
        val textLayout = LinearLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                gravity = Gravity.CENTER_VERTICAL
            }
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(context).apply {
            id = 1003
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }

        val count = TextView(context).apply {
            id = 1004
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 4, 0, 0)
        }

        textLayout.addView(title)
        textLayout.addView(count)

        // Delete / Action button
        val delete = ImageView(context).apply {
            id = 1005
            layoutParams = LinearLayout.LayoutParams(40, 40).apply {
                gravity = Gravity.CENTER_VERTICAL
                marginStart = 8
            }
            setImageResource(android.R.drawable.ic_menu_delete)
            setColorFilter(Color.parseColor("#EF4444"))
            setPadding(8, 8, 8, 8)
        }

        itemLayout.addView(icon)
        itemLayout.addView(textLayout)
        itemLayout.addView(delete)

        return ViewHolder(itemLayout)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val playlist = playlists[position]
        
        holder.titleView.text = playlist.title
        holder.countView.text = "${playlist.itemCount} ta trek / video"
        holder.iconView.text = playlist.title.take(1).uppercase()
        
        try {
            holder.iconView.setBackgroundColor(Color.parseColor(playlist.thumbnailColor))
        } catch (e: Exception) {
            holder.iconView.setBackgroundColor(Color.parseColor("#3B82F6"))
        }

        holder.rootLayout.setOnClickListener {
            onItemClick(playlist)
        }

        holder.deleteBtn.setOnClickListener {
            onDeleteClick(playlist)
        }
    }

    override fun getItemCount(): Int = playlists.size
}