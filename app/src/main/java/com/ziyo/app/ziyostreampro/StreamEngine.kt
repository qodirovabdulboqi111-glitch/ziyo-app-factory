package com.ziyo.app.ziyostreampro

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object StreamEngine {
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private val servers = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://inv.nadeko.net",
        "https://vid.puffyan.us"
    )

    private var activeServerIndex = 0

    private fun executeRequest(endpoint: String): String? {
        for (i in servers.indices) {
            val server = servers[(activeServerIndex + i) % servers.size]
            val url = "$server$endpoint"
            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    activeServerIndex = (activeServerIndex + i) % servers.size
                    return response.body?.string()
                }
            } catch (e: Exception) {
                // Keyingi serverga o'tish
            }
        }
        return null
    }

    fun searchVideos(query: String): List<Map<String, String>> {
        val results = mutableListOf<Map<String, String>>()
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val responseStr = executeRequest("/search?q=$encoded&filter=videos") ?: return results
            val json = JSONObject(responseStr)
            val items = json.optJSONArray("items") ?: JSONArray()
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val videoId = item.optString("url", "").replace("/watch?v=", "")
                if (videoId.isNotEmpty()) {
                    results.add(
                        mapOf(
                            "video_id" to videoId,
                            "title" to item.optString("title", "Noma'lum"),
                            "artist" to item.optString("uploaderName", "ZiyoStream"),
                            "duration" to formatDuration(item.optLong("duration", 0)),
                            "thumbnail_url" to item.optString("thumbnail", "")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return results
    }

    fun getTopTracks(country: String): List<Map<String, String>> {
        val query = when (country) {
            "UZ" -> "Uzbekistan top hits 2024"
            "TR" -> "Turkish pop hits"
            "RU" -> "Russian pop music 2024"
            else -> "Global top music hits"
        }
        return searchVideos(query)
    }

    fun getStreamUrl(videoId: String): String? {
        try {
            val responseStr = executeRequest("/streams/$videoId") ?: return null
            val json = JSONObject(responseStr)
            val audioStreams = json.optJSONArray("audioStreams")
            if (audioStreams != null && audioStreams.length() > 0) {
                // Eng yaxshi audio sifatini tanlash
                var bestUrl: String? = null
                var maxBitrate = 0
                for (i in 0 until audioStreams.length()) {
                    val stream = audioStreams.getJSONObject(i)
                    val bitrate = stream.optInt("bitrate", 0)
                    if (bitrate >= maxBitrate) {
                        maxBitrate = bitrate
                        bestUrl = stream.optString("url")
                    }
                }
                if (!bestUrl.isNullOrEmpty()) return bestUrl
            }

            val videoStreams = json.optJSONArray("videoStreams")
            if (videoStreams != null && videoStreams.length() > 0) {
                return videoStreams.getJSONObject(0).optString("url")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun formatDuration(seconds: Long): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format("%d:%02d", m, s)
    }
}