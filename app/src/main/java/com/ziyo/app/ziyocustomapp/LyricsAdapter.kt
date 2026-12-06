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


import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.annotation.SuppressLint











import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class LyricsAdapter : Activity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: InternalLyricsAdapter
    private var currentHighlightIndex: Int = 0

    data class LyricLine(val timeMs: Long, val text: String)

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // UiKit yordamida orqaga qaytish tugmasi
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }.apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(32, 48, 32, 16)
            layoutParams = params
        }
        rootLayout.addView(backButton)

        // Sarlavha
        val titleText = TextView(this).apply {
            text = "Musiqa Matni (Synchronized Lyrics)"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setPadding(32, 16, 32, 24)
        }
        rootLayout.addView(titleText)

        // RecyclerView yaratish
        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@LyricsAdapter)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setPadding(16, 0, 16, 32)
            clipToPadding = false
        }

        // Boy namunaviy ma'lumotlar (35 ta qator real qo'shiq matni uchun)
        val sampleLyrics = listOf(
            LyricLine(0, "ZiyoTube Pro - Musiqa olami"),
            LyricLine(2000, "Hayot yo'llarida yorug' iz qoldirib,"),
            LyricLine(5000, "Orzular sari intilib yashaymiz."),
            LyricLine(9000, "Har bir lahza g'animat, har bir soniya qimmat,"),
            LyricLine(13000, "Kelajakni o'zimiz birga barpo etamiz!"),
            LyricLine(17000, "(Musiqiy interlude...)"),
            LyricLine(22000, "Yulduzlar porlaydi osmon kengligida,"),
            LyricLine(26000, "Qalbimiz tubida yonar ezgu niyat."),
            LyricLine(30000, "Dasturlash sirlari, kodlar olami,"),
            LyricLine(34000, "Ziyo Prime bilan birga qadam tashla!"),
            LyricLine(38000, "Hech qachon to'xtama, olg'a intil,"),
            LyricLine(42000, "Muammolar yechimi cho'ntagimizda."),
            LyricLine(46000, "Android Kotlin SDK qudrati,"),
            LyricLine(50000, "Mukammal ilovalar yaratamiz biz!"),
            LyricLine(55000, "(Baraban va gitara solosi...)"),
            LyricLine(62000, "O'zbekiston yoshlari ilm cho'qqisida,"),
            LyricLine(66000, "Sun'iy intellekt yordam berar har ishda."),
            LyricLine(70000, "Har bir qatorda mehr va e'tibor,"),
            LyricLine(74000, "ZiyoTube Pro — sening eng yaqin do'sting!"),
            LyricLine(79000, "Tingla va zavqlan, qalbingni ochib,"),
            LyricLine(83000, "Orzular sari parvoz qil balandga."),
            LyricLine(88000, "Chegaralar yo'qdir bizning oldimizda,"),
            LyricLine(92000, "Hamma narsa mumkin, ishon o'zingga!"),
            LyricLine(97000, "(Final naqorati...)"),
            LyricLine(102000, "ZiyoTube Pro — kelajak pleyeri!"),
            LyricLine(107000, "Tezkor, qulay va mutlaqo mukammal."),
            LyricLine(112000, "Har bir foydalanuvchi biz uchun aziz,"),
            LyricLine(117000, "Birgalikda yuksak marralarga!"),
            LyricLine(122000, "E'tiboringiz uchun rahmat, do'stlar!"),
            LyricLine(127000, "Ziyo Prime doimo siz bilan birga..."),
            LyricLine(132000, "Oxirgi akkordlar yangramoqda..."),
            LyricLine(137000, "Tugatish vaqti keldi, xayr."),
            LyricLine(142000, "Keyingi qo'shiqlarda ko'rishguncha!"),
            LyricLine(148000, "The End."),
            LyricLine(155000, "ZiyoTube Pro - 2024")
        )

        adapter = InternalLyricsAdapter(sampleLyrics) { position ->
            // Qator bosilganda o'sha joyga o'tish animatsiyasi
            highlightLine(position)
        }

        recyclerView.adapter = adapter
        rootLayout.addView(recyclerView)

        // Boshqaruv panel / Animatsiya simulyatsiyasi uchun pastki qism
        val controlPanel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(16, 24, 16, 32)
            setBackgroundColor(Color.parseColor("#1E293B"))
        }

        val simulateBtn = UiKit.pillBtn(this, "▶ Matnni sinxronlash", "#10B981") {
            // Avtomatik ravishda qatorlarni siljitish simulyatsiyasi
            startSimulation()
        }
        controlPanel.addView(simulateBtn)

        rootLayout.addView(controlPanel)

        setContentView(rootLayout)
    }

    private fun highlightLine(index: Int) {
        if (index in 0 until adapter.itemCount) {
            val oldIndex = currentHighlightIndex
            currentHighlightIndex = index
            adapter.notifyItemChanged(oldIndex)
            adapter.notifyItemChanged(currentHighlightIndex)
            recyclerView.smoothScrollToPosition(currentHighlightIndex)
        }
    }

    private fun startSimulation() {
        // Har 3 soniyada keyingi qatorga o'tish simulyatsiyasi
        val thread = Thread {
            for (i in 0 until adapter.itemCount) {
                runOnUiThread {
                    highlightLine(i)
                }
                try {
                    Thread.sleep(2500)
                } catch (e: InterruptedException) {
                    break
                }
            }
        }
        thread.start()
    }

    // Ichki Adapter klassi (RecyclerView uchun)
    inner class InternalLyricsAdapter(
        private val lyrics: List<LyricLine>,
        private val onItemClick: (Int) -> Unit
    ) : RecyclerView.Adapter<InternalLyricsAdapter.LyricViewHolder>() {

        inner class LyricViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val textView: TextView = itemView as TextView
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LyricViewHolder {
            val tv = TextView(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(16, 12, 16, 12)
                }
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(24, 20, 24, 20)
            }
            return LyricViewHolder(tv)
        }

        override fun onBindViewHolder(holder: LyricViewHolder, @SuppressLint("RecyclerView") position: Int) {
            val lyric = lyrics[position]
            holder.textView.text = lyric.text

            if (position == currentHighlightIndex) {
                // Aktiv qator: Katta, yorqin oq rang va silliq fon
                holder.textView.textSize = 20f
                holder.textView.setTextColor(Color.parseColor("#38BDF8")) // Och moviy
                holder.textView.setTypeface(null, Typeface.BOLD)
                holder.textView.setBackgroundColor(Color.parseColor("#334155"))
            } else {
                // Oddiy qator: Xira kulrang
                holder.textView.textSize = 16f
                holder.textView.setTextColor(Color.parseColor("#64748B"))
                holder.textView.setTypeface(null, Typeface.NORMAL)
                holder.textView.setBackgroundColor(Color.TRANSPARENT)
            }

            holder.itemView.setOnClickListener {
                onItemClick(position)
            }
        }

        override fun getItemCount(): Int = lyrics.size
    }
}