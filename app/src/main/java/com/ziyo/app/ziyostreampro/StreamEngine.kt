```kotlin
package com.ziyo.app.ziyostreampro

import android.net.Uri
import org.json.JSONObject
import java.net.URL
import java.util.concurrent.Executors

class StreamEngine {
    private val servers = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://inv.nadeko.net",
        "https://vid.puffyan.us"
    )

    fun search(query: String, callback: (List<VideoItem>) -> Unit) {
        Executors.newSingleThreadExecutor().execute {
            for (server in servers) {
                try {
                    val resp = URL("$server/search?q=${Uri.encode(query)}&filter=videos").readText()
                    val items = JSONObject(resp).getJSONArray("items")
                    val list = mutableListOf<VideoItem>()
                    for (i in 0 until items.length()) {
                        val obj = items.getJSONObject(i)
                        list.add(VideoItem(
                            obj.getString("url").split("=").last(),
                            obj.getString("title"),
                            obj.optString("uploaderName", "ZiyoStream"),
                            obj.getString("thumbnail")
                        ))
                    }
                    callback(list)
                    return@execute
                } catch (e: Exception) { continue }
            }
        }
    }

    fun getStreamUrl(videoId: String, callback: (String) -> Unit) {
        Executors.newSingleThreadExecutor().execute {
            for (server in servers) {
                try {
                    val resp = URL("$server/streams/$videoId").readText()
                    val streams = JSONObject(resp).getJSONArray("audioStreams")
                    // Eng sifatli audio oqimni olish
                    callback(streams.getJSONObject(0).getString("url"))
                    return@execute
                } catch (e: Exception) { continue }
            }
        }
    }
}
```

---

###