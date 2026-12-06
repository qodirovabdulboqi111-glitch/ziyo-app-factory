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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject

class CommentSectionActivity : Activity() {

    private lateinit var themeManager: ThemeManager
    private lateinit var dbHelper: DatabaseHelper.LocalDatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CommentAdapter
    private val commentsList = mutableListOf<CommentItem>()

    data class CommentItem(
        val id: String,
        val author: String,
        val text: String,
        val timestamp: String,
        var likes: Int,
        var isLiked: Boolean
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        themeManager = ThemeManager(this)
        dbHelper = DatabaseHelper.LocalDatabaseHelper(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(if (themeManager.isCurrentDark()) Color.parseColor("#0F172A") else Color.parseColor("#F8FAFC"))
            setPadding(24, 24, 24, 24)
        }

        // Top Bar & Back Button using UiKit
        val topBarLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER_VERTICAL
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        topBarLayout.addView(backBtn)

        val titleTv = TextView(this).apply {
            text = " Muhokama va Fikrlar"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (themeManager.isCurrentDark()) Color.WHITE else Color.parseColor("#1E293B"))
            setPadding(24, 0, 0, 0)
        }
        topBarLayout.addView(titleTv)
        rootLayout.addView(topBarLayout)

        // Subtitle / Info
        val infoTv = TextView(this).apply {
            text = "ZiyoTube Pro hamjamiyati bilan fikr almashing"
            textSize = 13f
            setTextColor(if (themeManager.isCurrentDark()) Color.parseColor("#94A3B8") else Color.parseColor("#64748B"))
            setPadding(0, 16, 0, 24)
        }
        rootLayout.addView(infoTv)

        // RecyclerView for Comments
        recyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            layoutManager = LinearLayoutManager(this@CommentSectionActivity)
        }
        
        loadInitialComments()
        adapter = CommentAdapter(commentsList) { item ->
            // Like click listener
            item.likes = if (item.isLiked) item.likes - 1 else item.likes + 1
            item.isLiked = !item.isLiked
            adapter.notifyDataSetChanged()
        }
        recyclerView.adapter = adapter
        rootLayout.addView(recyclerView)

        // Comment Input Area
        val inputContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
            }
            gravity = Gravity.CENTER_VERTICAL
        }

        val commentInput = EditText(this).apply {
            hint = "Fikringizni yozing..."
            textSize = 14f
            setPadding(24, 24, 24, 24)
            setBackgroundColor(if (themeManager.isCurrentDark()) Color.parseColor("#1E293B") else Color.parseColor("#FFFFFF"))
            setTextColor(if (themeManager.isCurrentDark()) Color.WHITE else Color.parseColor("#0F172A"))
            setHintTextColor(Color.parseColor("#94A3B8"))
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        inputContainer.addView(commentInput)

        val sendBtn = UiKit.pillBtn(this, "Yuborish", "#3B82F6") {
            val text = commentInput.text.toString().trim()
            if (text.isNotEmpty()) {
                val newComment = CommentItem(
                    id = System.currentTimeMillis().toString(),
                    author = "Siz (ZiyoUser)",
                    text = text,
                    timestamp = "Hozirgina",
                    likes = 0,
                    isLiked = false
                )
                commentsList.add(0, newComment)
                adapter.notifyItemInserted(0)
                recyclerView.scrollToPosition(0)
                commentInput.setText("")
                
                // Save history/action to local DB if needed
                dbHelper.addHistory("Izoh yozildi", text)
                Toast.makeText(this, "Fikringiz qo'shildi!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Iltimos, matn kiriting!", Toast.LENGTH_SHORT).show()
            }
        }.apply {
            (layoutParams as LinearLayout.LayoutParams).marginStart = 16
        }
        inputContainer.addView(sendBtn)

        rootLayout.addView(inputContainer)
        setContentView(rootLayout)
    }

    private fun loadInitialComments() {
        val sampleComments = listOf(
            CommentItem("1", "Alisher Umirov", "ZiyoTube Pro haqiqatan ham mukammal chiqibdi! Reklamasiz va fonda ishlayotgani daxshat 🔥", "10 daqiqa oldin", 45, false),
            CommentItem("2", "Madina Karimova", "Eng zo'r pleer! O'zbekcha qo'shiqlar va davlatlar filtri juda qulay ishlangan.", "1 soat oldin", 28, true),
            CommentItem("3", "Jasurbek Programmer", "Kotlin va Android SDK 34 arxitekturasi juda zo'r chiqqan. Kodlar toza.", "3 soat oldin", 19, false),
            CommentItem("4", "Zarnigor Rahimova", "Musiqa vizualizatsiyasi va ekvalayzer mukammal ishlayapti, rahmat!", "5 soat oldin", 12, false),
            CommentItem("5", "Sardorbek Toshmatov", "Eng yaxshi YouTube va musiqa ilovasi!", "Kecha", 64, false)
        )
        commentsList.addAll(sampleComments)
    }

    // RecyclerView Adapter for Comments
    class CommentAdapter(
        private val items: List<CommentItem>,
        private val onLikeClick: (CommentItem) -> Unit
    ) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

        class CommentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val authorTv: TextView = view.findViewById(101)
            val timeTv: TextView = view.findViewById(102)
            val contentTv: TextView = view.findViewById(103)
            val likeBtn: Button = view.findViewById(104)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
            val context = parent.context
            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 16
                }
                setPadding(24, 20, 24, 20)
                setBackgroundColor(Color.parseColor("#1E293B"))
            }

            val headerLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                gravity = Gravity.CENTER_VERTICAL
            }

            val author = TextView(context).apply {
                id = 101
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#38BDF8"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            headerLayout.addView(author)

            val time = TextView(context).apply {
                id = 102
                textSize = 11f
                setTextColor(Color.parseColor("#94A3B8"))
            }
            headerLayout.addView(time)
            card.addView(headerLayout)

            val content = TextView(context).apply {
                id = 103
                textSize = 13f
                setTextColor(Color.WHITE)
                setPadding(0, 8, 0, 12)
            }
            card.addView(content)

            val likeButton = Button(context).apply {
                id = 104
                textSize = 12f
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#334155"))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    80
                )
            }
            card.addView(likeButton)

            return CommentViewHolder(card)
        }

        override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
            val item = items[position]
            holder.authorTv.text = item.author
            holder.timeTv.text = item.timestamp
            holder.contentTv.text = item.text
            holder.likeBtn.text = "❤️ ${item.likes}" + if (item.isLiked) " (Liked)" else ""
            holder.likeBtn.setOnClickListener {
                onLikeClick(item)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}