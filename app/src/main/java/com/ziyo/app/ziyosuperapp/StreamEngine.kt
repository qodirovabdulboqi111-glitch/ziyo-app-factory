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
        "https://inv.nadeko.net"
    )

    data class MediaInfo(val id: String, val title: String, val artist: String, val thumbnail: String, val streamUrl: String)

    fun searchAndResolve(query: String): List<MediaInfo> {
        val list = mutableListOf<MediaInfo>()
        for (server in apiServers) {
            try {
                val req = Request.Builder().url("$server/search?q=${Uri.encode(query)}").build()
                val resp = client.newCall(req).execute()
                val body = resp.body?.string() ?: continue
                val json = JSONObject(body)
                val items = json.getJSONArray("items")

                for (i in 0 until items.length()) {
                    val item = items.getJSONObject(i)
                    if (item.getString("type") == "video") {
                        val id = item.getString("url").replace("/watch?v=", "")
                        val title = item.getString("title")
                        val uploader = item.optString("uploaderName", "Ziyo Artist")
                        val thumb = item.optString("thumbnail", "")
                        
                        val streamUrl = getDirectStream(server, id)
                        if (streamUrl.isNotEmpty()) {
                            list.add(MediaInfo(id, title, uploader, thumb, streamUrl))
                        }
                    }
                }
                if (list.isNotEmpty()) break
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return list
    }

    private fun getDirectStream(server: String, videoId: String): String {
        try {
            val req = Request.Builder().url("$server/streams/$videoId").build()
            val resp = client.newCall(req).execute()
            val body = resp.body?.string() ?: return ""
            val json = JSONObject(body)
            val audioStreams = json.getJSONArray("audioStreams")
            for (i in 0 until audioStreams.length()) {
                val stream = audioStreams.getJSONObject(i)
                val codec = stream.optString("codec", "")
                if (codec.contains("mp4") || codec.contains("opus") || codec.contains("webm")) {
                    return stream.getString("url")
                }
            }
            if (audioStreams.length() > 0) {
                return audioStreams.getJSONObject(0).getString("url")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""
    }
}