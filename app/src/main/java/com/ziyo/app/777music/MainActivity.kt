package com.ziyo.app.777music

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var containerLayout: LinearLayout
    private lateinit var navSearch: Button
    private lateinit var navPlayer: Button
    private lateinit var navDownloads: Button

    private var mediaPlayer: MediaPlayer? = null
    private var currentPlayingPath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        checkAndRequestPermissions()

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams()
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0xFF121212.toInt())
        }

        containerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        rootLayout.addView(containerLayout)

        val bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams()
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(0xFF1F1F1F.toInt())
            gravity = Gravity.CENTER
        }

        navSearch = createNavButton("Qidiruv") { showSearchScreen() }
        navPlayer = createNavButton("Pleyer") { showPlayerScreen() }
        navDownloads = createNavButton("Yuklamalar") { showDownloadsScreen() }

        bottomNav.addView(navSearch)
        bottomNav.addView(navPlayer)
        bottomNav.addView(navDownloads)
        rootLayout.addView(bottomNav)

        setContentView(rootLayout)
        showSearchScreen()
    }

    private fun createNavButton(title: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, 120, 1f).apply {
                setMargins(4, 4, 4, 4)
            }
            text = title
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF2C2C2C.toInt())
            setOnClickListener { onClick() }
        }
    }

    private fun updateNavSelection(selected: Button) {
        navSearch.setBackgroundColor(0xFF2C2C2C.toInt())
        navPlayer.setBackgroundColor(0xFF2C2C2C.toInt())
        navDownloads.setBackgroundColor(0xFF2C2C2C.toInt())
        selected.setBackgroundColor(0xFF03DAC5.toInt())
    }

    private fun showSearchScreen() {
        updateNavSelection(navSearch)
        containerLayout.removeAllViews()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(16, 16, 16, 16)
        }

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        val input = EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            hint = "Qo'shiq yoki klip qidirish..."
            setHintTextColor(0xFFAAAAAA.toInt())
            setTextColor(0xFFFFFFFF.toInt())
        }

        val btn = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            text = "Qidirish"
            setTextColor(0xFF000000.toInt())
            setBackgroundColor(0xFF03DAC5.toInt())
        }

        searchBox.addView(input)
        searchBox.addView(btn)
        layout.addView(searchBox)

        val webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
        }
        webView.loadUrl("https://m.youtube.com")
        layout.addView(webView)

        btn.setOnClickListener {
            val query = input.text.toString().trim()
            if (query.isNotEmpty()) {
                webView.loadUrl("https://m.youtube.com/results?search_query=" + Uri.encode(query))
            }
        }

        containerLayout.addView(layout)
    }

    private fun showPlayerScreen() {
        updateNavSelection(navPlayer)
        containerLayout.removeAllViews()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val titleText = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            text = if (currentPlayingPath != null) File(currentPlayingPath!!).name else "Trek tanlanmagan"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 18f
            gravity = Gravity.CENTER
        }
        layout.addView(titleText)

        val playBtn = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            text = if (mediaPlayer?.isPlaying == true) "Pauza" else "Ijro etish"
            setTextColor(0xFF000000.toInt())
            setBackgroundColor(0xFF03DAC5.toInt())
            setOnClickListener {
                if (mediaPlayer != null) {
                    if (mediaPlayer!!.isPlaying) {
                        mediaPlayer!!.pause()
                        text = "Ijro etish"
                    } else {
                        mediaPlayer!!.start()
                        text = "Pauza"
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Avval yuklamalardan trek tanlang", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(playBtn)

        val stopBtn = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            text = "To'xtatish"
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFFCF6679.toInt())
            setOnClickListener {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                currentPlayingPath = null
                titleText.text = "Trek tanlanmagan"
                playBtn.text = "Ijro etish"
            }
        }
        layout.addView(stopBtn)

        containerLayout.addView(layout)
    }

    private fun showDownloadsScreen() {
        updateNavSelection(navDownloads)
        containerLayout.removeAllViews()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(16, 16, 16, 16)
        }

        val header = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            text = "Mening yuklamalarim"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 20f
            setPadding(0, 0, 0, 16)
        }
        layout.addView(header)

        val listView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }
        layout.addView(listView)

        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (!musicDir.exists()) musicDir.mkdirs()

        val files = musicDir.listFiles()?.filter { it.isFile }?.toMutableList() ?: mutableListOf()
        
        val adapter = object : ArrayAdapter<File>(this, android.R.layout.simple_list_item_1, files) {
            override fun getView(position: Int, convertView: android.view.View?, parent: ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent) as TextView
                val file = getItem(position)
                if (file != null) {
                    val sizeMb = file.length() / (1024.0 * 1024.0)
                    val formattedSize = DecimalFormat("#.#").format(sizeMb)
                    view.text = "${file.name}  ($formattedSize MB)"
                    view.setTextColor(0xFFFFFFFF.toInt())
                    view.setBackgroundColor(0xFF121212.toInt())
                }
                return view
            }
        }

        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedFile = files[position]
            val builder = android.app.AlertDialog.Builder(this)
            builder.setTitle(selectedFile.name)
            builder.setMessage("Amalni tanlang:")
            builder.setPositiveButton("Tinglash") { _, _ ->
                try {
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer.create(this, Uri.fromFile(selectedFile))
                    mediaPlayer?.start()
                    currentPlayingPath = selectedFile.absolutePath
                    Toast.makeText(this, "Ijro boshlandi", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Xatolik yuz berdi", Toast.LENGTH_SHORT).show()
                }
            }
            builder.setNegativeButton("O'chirish") { _, _ ->
                if (selectedFile.delete()) {
                    files.removeAt(position)
                    adapter.notifyDataSetChanged()
                    Toast.makeText(this, "O'chirildi", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "O'chirib bo'lmadi", Toast.LENGTH_SHORT).show()
                }
            }
            builder.setNeutralButton("Yopish", null)
            builder.show()
        }

        containerLayout.addView(layout)
    }

    private fun checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE), 100)
            }
        }
    }
}