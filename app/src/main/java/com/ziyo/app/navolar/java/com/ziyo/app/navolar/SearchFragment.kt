package com.ziyo.app.navolar

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.fragment.app.Fragment
import java.io.File

class SearchFragment : Fragment() {
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var webView: WebView
    private lateinit var listSearch: ListView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)
        etSearch = view.findViewById(R.id.et_search)
        btnSearch = view.findViewById(R.id.btn_search)
        webView = view.findViewById(R.id.web_view)
        listSearch = view.findViewById(R.id.list_search)
        dbHelper = DatabaseHelper(requireContext())

        webView.webViewClient = WebViewClient()
        webView.settings.javaScriptEnabled = true

        val sampleResults = arrayOf()
            "ZiyoMusic - Sevimli Navolar 1",
            "ZiyoMusic - Milliy Kuylar 2",
            "ZiyoMusic - MP3 Audio 3",
            "ZiyoMusic - Video Klip 4"
        }

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, sampleResults)
        listSearch.adapter = adapter

        btnSearch.setOnClickListener {
            val query = etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                if (query.startsWith("http://") || query.startsWith("https://")) {
                    webView.visibility = View.VISIBLE
                    listSearch.visibility = View.GONE
                    webView.loadUrl(query)
                } else {
                    webView.visibility = View.GONE
                    listSearch.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), "Qidirildi: $query", Toast.LENGTH_SHORT).show()
                }
            }
        }

        listSearch.setOnItemClickListener { _, _, position, _ ->
            val selectedTitle = sampleResults[position]
            val sampleUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
            downloadFile(selectedTitle, sampleUrl)
        }

        return view
    }

    private fun downloadFile(title: String, url: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(title)
                .setDescription("Yuklab olinmoqda...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, "$title.mp3")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadManager = requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)

            val fileDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
            val file = File(fileDir, "$title.mp3")
            val sizeMb = "4.2 MB"
            dbHelper.addTrack(title, file.absolutePath, sizeMb)

            Toast.makeText(requireContext(), "Yuklab olish boshlandi: $title", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Xatolik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}