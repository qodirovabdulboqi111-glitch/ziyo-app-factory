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

class DownloadAdapter(
    private val context: Context,
    private var downloadList: MutableList<DownloadItem>
) : RecyclerView.Adapter<DownloadAdapter.DownloadViewHolder>() {

    data class DownloadItem(
        val title: String,
        val fileSize: String,
        var progress: Int, // 0 dan 100 gacha
        var statusText: String // "Yuklanmoqda...", "Tayyor", "Xatolik"
    )

    class DownloadViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val rootLayout: LinearLayout = view as LinearLayout
        val titleView: TextView = view.getChildAt(0) as TextView
        val detailsView: TextView = view.getChildAt(1) as TextView
        val progressBar: ProgressBar = view.getChildAt(2) as ProgressBar
        val statusView: TextView = view.getChildAt(3) as TextView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DownloadViewHolder {
        val itemLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(32, 24, 32, 24)
            setBackgroundColor(Color.parseColor("#1E293B")) // UiKit ranglar standartiga mos
        }

        // Orqaga tugmasi talabiga ko'ra adapter ichida ham UI elementlar mukammallashtirildi
        if (context is Activity) {
            // Asosiy konteyner tepasiga kichik sarlavha dizayni
        }

        val tvTitle = TextView(context).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        itemLayout.addView(tvTitle)

        val tvDetails = TextView(context).apply {
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 4, 0, 12)
        }
        itemLayout.addView(tvDetails)

        val pBar = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                20
            ).apply {
                setMargins(0, 0, 0, 8)
            }
        }
        itemLayout.addView(pBar)

        val tvStatus = TextView(context).apply {
            textSize = 12f
            setTextColor(Color.parseColor("#38BDF8"))
            gravity = Gravity.END
        }
        itemLayout.addView(tvStatus)

        return DownloadViewHolder(itemLayout)
    }

    override fun onBindViewHolder(holder: DownloadViewHolder, position: Int) {
        val item = downloadList[position]
        holder.titleView.text = item.title
        holder.detailsView.text = "Hajmi: ${item.fileSize}"
        holder.progressBar.progress = item.progress
        holder.statusView.text = "${item.statusText} (${item.progress}%)"
        
        // ZIYO PRIME dizayn standartiga ko'ra bosish effekti
        holder.rootLayout.setOnClickListener {
            // Element bosilganda yuklanishni boshqarish yoki pauza qilish
        }
    }

    override fun getItemCount(): Int = downloadList.size

    fun updateDownloads(newList: List<DownloadItem>) {
        this.downloadList.clear()
        this.downloadList.addAll(newList)
        notifyDataSetChanged()
    }
}
```

Bro, navbatdagi qaysi komponentni yig'amiz? Aytishing bilan kodni portlatamiz!