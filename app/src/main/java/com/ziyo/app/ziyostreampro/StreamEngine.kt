package com.ziyo.app.ziyostreampro

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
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

    fun fetchTop50(query: String): List<SongModel> {
        for (server in servers) {
            try {
                val url = "$server/search?q=${java.net.URLEncoder.encode(query, "UTF-8")}&filter=music_songs"
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: return@use
                        val json = JSONObject(body)
                        val items = json.optJSONArray("items") ?: JSONArray()
                        val list = mutableListOf<SongModel>()
                        for (i in 0 until items.length()) {
                            val item = items.optJSONObject(i) ?: continue
                            val urlId = item.optString("url", "")
                            val videoId = if (urlId.contains("watch?v=")) urlId.substringAfter("watch?v=") else urlId.substringAfterLast("/")
                            val title = item.optString("title", "Noma'lum trek")
                            val artist = item.optString("uploaderName", "ZiyoStream Artist")
                            val durationSec = item.optLong("duration", 180)
                            val durationStr = String.format("%02d:%02d", durationSec / 60, durationSec % 60)
                            val thumbnail = item.optString("thumbnail", "")

                            if (videoId.isNotEmpty()) {
                                list.add(SongModel(videoId, title, artist, durationStr, thumbnail))
                            }
                            if (list.size >= 50) break
                        }
                        if (list.isNotEmpty()) return list
                    }
                }
            } catch (e: Exception) {
                Log.e("StreamEngine", "Server xatosi: $server -> ${e.localizedMessage}")
            }
        }
        return emptyList()
    }

    fun getAudioStreamUrl(videoId: String): String? {
        for (server in servers) {
            try {
                val url = "$server/streams/$videoId"
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: return@use
                        val json = JSONObject(body)
                        val audioStreams = json.optJSONArray("audioStreams")
                        if (audioStreams != null && audioStreams.length() > 0) {
                            // Eng yaxshi audio sifatini tanlash
                            for (i in 0 until audioStreams.length()) {
                                val stream = audioStreams.getJSONObject(i)
                                val streamUrl = stream.optString("url", "")
                                if (streamUrl.isNotEmpty()) return streamUrl
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("StreamEngine", "Stream xatosi: $server -> ${e.localizedMessage}")
            }
        }
        return null
    }
}