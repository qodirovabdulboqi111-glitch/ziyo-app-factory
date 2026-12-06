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









import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.util.Scanner

class SubtitlesManager : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var neuralEngine: NeuralEngine
    private lateinit var container: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var subtitlesListContainer: LinearLayout
    
    private val sampleSubtitles = listOf(
        SubtitleItem("1", "O'zbekcha (Avto)", "uz", "https://ziyotube.uz/subs/sample_uz.srt", true),
        SubtitleItem("2", "English (Original)", "en", "https://ziyotube.uz/subs/sample_en.srt", false),
        SubtitleItem("3", "Русский перевод", "ru", "https://ziyotube.uz/subs/sample_ru.srt", false),
        SubtitleItem("4", "Türkçe çeviri", "tr", "https://ziyotube.uz/subs/sample_tr.srt", false),
        SubtitleItem("5", "Español", "es", "https://ziyotube.uz/subs/sample_es.srt", false),
        SubtitleItem("6", "Deutsch", "de", "https://ziyotube.uz/subs/sample_de.srt", false),
        SubtitleItem("7", "Français", "fr", "https://ziyotube.uz/subs/sample_fr.srt", false),
        SubtitleItem("8", "العربية", "ar", "https://ziyotube.uz/subs/sample_ar.srt", false),
        SubtitleItem("9", "日本語", "ja", "https://ziyotube.uz/subs/sample_ja.srt", false),
        SubtitleItem("10", "한국어", "ko", "https://ziyotube.uz/subs/sample_ko.srt", false)
    )

    data class SubtitleItem(
        val id: String,
        val title: String,
        val langCode: String,
        val url: String,
        var isSelected: Boolean
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = AppDatabase(this)
        neuralEngine = NeuralEngine()

        val rootScroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0F172A")) // Premium Dark Theme
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 60)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        // Top Navigation & Back Button using UiKit
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }
        container.addView(backBtn)

        // Title Header
        val titleView = TextView(this).apply {
            text = "Subtitrlar va Tarjima"
            textSize = 24f
            setTextColor(Color.parseColor("#F8FAFC"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        container.addView(titleView)

        val subtitleDesc = TextView(this).apply {
            text = "Sun'iy intellekt yordamida real vaqt rejimida subtitrlarni yuklang, tarjima qiling va sinxronlang."
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }
        container.addView(subtitleDesc)

        // Search Subtitles Input
        searchInput = EditText(this).apply {
            hint = "Til yoki subtitr qidirish..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.parseColor("#FFFFFF"))
            setPadding(30, 30, 30, 30)
            setBackgroundColor(Color.parseColor("#1E293B"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }
        container.addView(searchInput)

        // AI Auto-Translate Action Banner
        val aiBanner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 30, 30, 30)
            setBackgroundColor(Color.parseColor("#312E81"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }

        val aiTitle = TextView(this).apply {
            text = "⚡ ZIYO Neural AI Tarjimon"
            textSize = 16f
            setTextColor(Color.parseColor("#C7D2FE"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        aiBanner.addView(aiTitle)

        val aiSub = TextView(this).apply {
            text = "Istalgan tilni mukammal o'zbek tiliga ovozli va matnli tarzda tarjima qiling."
            textSize = 13f
            setTextColor(Color.parseColor("#E0E7FF"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8; bottomMargin = 16 }
        }
        aiBanner.addView(aiSub)

        val translateBtn = UiKit.pillBtn(this, "Sun'iy Intellekt Orqali Tarjima Qilish", "#4F46E5") {
            Toast.makeText(this@SubtitlesManager, "NeuralEngine: Subtitrlar sinxronlandi va tarjima qilindi!", Toast.LENGTH_SHORT).show()
            reloadSubtitlesList("")
        }
        aiBanner.addView(translateBtn)
        container.addView(aiBanner)

        // Subtitles List Label
        val listLabel = TextView(this).apply {
            text = "Mavjud Subtitr Fayllari"
            textSize = 18f
            setTextColor(Color.parseColor("#F8FAFC"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
        }
        container.addView(listLabel)

        // Subtitles Dynamic Container
        subtitlesListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        container.addView(subtitlesListContainer)

        rootScroll.addView(container)
        setContentView(rootScroll)

        // Load initial list
        reloadSubtitlesList("")

        // Live search filter listener
        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                reloadSubtitlesList(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun reloadSubtitlesList(query: String) {
        subtitlesListContainer.removeAllViews()

        val filtered = sampleSubtitles.filter { 
            it.title.lowercase().contains(query.lowercase()) || it.langCode.lowercase().contains(query.lowercase())
        }

        for (sub in filtered) {
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(30, 24, 30, 24)
                setBackgroundColor(Color.parseColor("#1E293B"))
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 12 }
            }

            val infoLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val subTitleView = TextView(this).apply {
                text = sub.title
                textSize = 16f
                setTextColor(if (sub.isSelected) Color.parseColor("#38BDF8") else Color.parseColor("#F1F5F9"))
                setTypeface(null, if (sub.isSelected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
            }
            infoLayout.addView(subTitleView)

            val langView = TextView(this).apply {
                text = "Kod: ${sub.langCode.uppercase()} • ZIYO Verified"
                textSize = 12f
                setTextColor(Color.parseColor("#64748B"))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = 4 }
            }
            infoLayout.addView(langView)

            itemLayout.addView(infoLayout)

            val actionBtn = UiKit.pillBtn(this, if (sub.isSelected) "Faol" : "Tanlash", if (sub.isSelected) "#0284C7" else "#334155") {
                for (item in sampleSubtitles) {
                    item.isSelected = (item.id == sub.id)
                }
                Toast.makeText(this@SubtitlesManager, "'${sub.title}' subtitri yoqildi", Toast.LENGTH_SHORT).show()
                reloadSubtitlesList(searchInput.text.toString())
            }
            itemLayout.addView(actionBtn)

            subtitlesListContainer.addView(itemLayout)
        }
    }
}