package com.ziyo.app.ziyosuperapp

import android.net.Uri
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object StreamEngine {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val apiServers = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://inv.nadeko.net",
        "https://vid.puffyan.us"
    )

    data class MediaObject(val id: String, val title: String, val artist: String, val thumbnail: String, val duration: Long)

    fun search(query: String): List<MediaObject> {
        for (server in apiServers) {
            try {
                val request = Request.Builder()
                    .url("$server/search?q=${Uri.encode(query)}")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: return@use
                        val json = JSONObject(body)
                        val items = json.getJSONArray("items")
                        val list = mutableListOf<MediaObject>()
                        for (i in 0 until items.length()) {
                            val item = items.getJSONObject(i)
                            if (item.optString("type") == "video") {
                                val urlPath = item.optString("url")
                                val id = if (urlPath.contains("?v=")) urlPath.substringAfter("?v=") else urlPath.replace("/watch?v=", "")
                                val title = item.optString("title", "No Title")
                                val artist = item.optString("uploaderName", "Ziyo Artist")
                                val thumb = item.optString("thumbnail", "")
                                val duration = item.optLong("duration", 0L)
                                list.add(MediaObject(id, title, artist, thumb, duration))
                            }
                        }
                        if (list.isNotEmpty()) return list
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return emptyList()
    }

    fun getDirectStreamUrl(videoId: String): String? {
        for (server in apiServers) {
            try {
                val request = Request.Builder()
                    .url("$server/streams/$videoId")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: return@use
                        val json = JSONObject(body)
                        val audioStreams = json.getJSONArray("audioStreams")
                        for (i in 0 until audioStreams.length()) {
                            val stream = audioStreams.getJSONObject(i)
                            val codec = stream.optString("codec", "")
                            val url = stream.optString("url", "")
                            if ((codec.contains("mp4") || codec.contains("opus") || codec.contains("m4a")) && url.isNotEmpty()) {
                                return url
                            }
                        }
                        if (audioStreams.length() > 0) {
                            val url = audioStreams.getJSONObject(0).optString("url", "")
                            if (url.isNotEmpty()) return url
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return null
    }
}