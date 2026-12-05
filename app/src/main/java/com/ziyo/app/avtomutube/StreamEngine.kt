package com.ziyo.app.avtomutube

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup

object StreamEngine {
    private val client = OkHttpClient()

    fun createPlayer(context: Context): ExoPlayer {
        return ExoPlayer.Builder(context).build()
    }

    suspend fun resolveYouTubeAudioUrl(searchQuery: String): String? = withContext(Dispatchers.IO) {
        try {
            val encodedQuery = java.net.URLEncoder.encode(searchQuery, "UTF-8")
            val searchUrl = "https://m.youtube.com/results?search_query=$encodedQuery"
            val request = Request.Builder()
                .url(searchUrl)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                .build()

            val response = client.newCall(request).execute()
            val html = response.body?.string() ?: return@withContext null

            // Extract watch endpoint or audio source via Jsoup parsing
            val doc = Jsoup.parse(html)
            val links = doc.select("a[href^=/watch?]")
            for (link in links) {
                val href = link.attr("href")
                if (href.isNotEmpty()) {
                    return@withContext "https://www.youtube.com$href"
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }
}