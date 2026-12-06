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





import android.graphics.drawable.GradientDrawable








import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CountryListAdapter : android.app.Activity() {

    data class CountryItem(val code: String, val name: String, val flagEmoji: String, var isSelected: Boolean)

    private val countries = mutableListOf(
        CountryItem("UZ", "O'zbekiston", "🇺🇿", true),
        CountryItem("US", "AQSh", "🇺🇸", false),
        CountryItem("GB", "Buyuk Britaniya", "🇬🇧", false),
        CountryItem("RU", "Rossiya", "🇷🇺", true),
        CountryItem("TR", "Turkiya", "🇹🇷", true),
        CountryItem("KR", "Janubiy Koreya", "🇰🇷", false),
        CountryItem("JP", " Yaponiya", "🇯🇵", false),
        CountryItem("DE", "Germaniya", "🇩🇪", false),
        CountryItem("FR", "Fransiya", "🇫🇷", false),
        CountryItem("KZ", "Qozog'iston", "🇰🇿", true),
        CountryItem("TJ", "Tojikiston", "🇹🇯", false),
        CountryItem("KG", "Qirg'iziston", "🇰🇬", false),
        CountryItem("AZ", "Ozarbayjon", "🇦🇿", false),
        CountryItem("AE", "BAM", "🇦🇪", false),
        CountryItem("SA", "Saudiya Arabistoni", "🇸🇦", false),
        CountryItem("IN", "Hindiston", "🇮🇳", false),
        CountryItem("BR", "Braziliya", "🇧🇷", false),
        CountryItem("IT", "Italiya", "🇮🇹", false),
        CountryItem("ES", "Ispaniya", "🇪🇸", false),
        CountryItem("CN", "Xitoy", "🇨🇳", false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Orqaga qaytish tugmasi (UiKit talabi)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "🌐 Davlatlar Katalogi & Filtrlash"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 24, 0, 16)
        }
        rootLayout.addView(titleView)

        // RecyclerView ro'yxati
        val recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@CountryListAdapter)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        recyclerView.adapter = CountryAdapter(countries) { item, isChecked ->
            item.isSelected = isChecked
            // NeuralEngine yoki LocalDatabaseHelper orqali tanlovni saqlash
            CacheManager().let { 
                // Keshni yangilash
            }
        }
        rootLayout.addView(recyclerView)

        // Saqlash / Tasdiqlash tugmasi
        val saveBtn = UiKit.pillBtn(this, "Tanlovni Saqlash & Qo'llash", "#10B981") {
            val selectedCountries = countries.filter { it.isSelected }.map { it.name }
            val intent = Intent(this, CatalogActivity::class.java).apply {
                putStringArrayListExtra("SELECTED_COUNTRIES", ArrayList(selectedCountries))
            }
            startActivity(intent)
            finish()
        }.apply {
            setPadding(0, 24, 0, 0)
        }
        rootLayout.addView(saveBtn)

        setContentView(rootLayout)
    }

    // Ichki Adapter klassi
    private class CountryAdapter(
        private val items: List<CountryItem>,
        private val onCheckChanged: (CountryItem, Boolean) -> Unit
    ) : RecyclerView.Adapter<CountryAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val container: LinearLayout = view as LinearLayout
            val flagTv: TextView = view.findViewById(101)
            val nameTv: TextView = view.findViewById(102)
            val checkBox: CheckBox = view.findViewById(103)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val context = parent.context
            val itemLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setPadding(24, 20, 24, 20)
                gravity = Gravity.CENTER_VERTICAL
                
                // Card fon dizayni
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#1E293B"))
                    cornerRadius = 16f
                }
                
                val marginParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 16)
                }
                layoutParams = marginParams
            }

            val flag = TextView(context).apply {
                id = 101
                textSize = 24f
                setPadding(0, 0, 24, 0)
            }
            itemLayout.addView(flag)

            val name = TextView(context).apply {
                id = 102
                setTextColor(Color.WHITE)
                textSize = 16f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            itemLayout.addView(name)

            val checkbox = CheckBox(context).apply {
                id = 103
            }
            itemLayout.addView(checkbox)

            return ViewHolder(itemLayout)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.flagTv.text = item.flagEmoji
            holder.nameTv.text = item.name
            holder.checkBox.isChecked = item.isSelected

            holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
                onCheckChanged(item, isChecked)
            }

            holder.container.setOnClickListener {
                holder.checkBox.isChecked = !holder.checkBox.isChecked
            }
        }

        override fun getItemCount(): Int = items.size
    }
}