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

class CommentsActivity : Activity() {

    private lateinit var db: AppDatabase
    private lateinit var containerLayout: LinearLayout
    private lateinit var commentInput: EditText
    private var videoId: String = "default_video_id"

    data class CommentItem(val id: String, val author: String, val text: String, var likes: Int, val time: String)

    private val commentsList = mutableListOf<CommentItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        videoId = intent.getStringExtra("VIDEO_ID") ?: "default_video_id"
        db = AppDatabase(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackground
}}}