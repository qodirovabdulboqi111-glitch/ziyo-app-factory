```kotlin
package com.ziyo.app.ziyostreampro

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StreamEngine {
    private val client = OkHttpClient()
    private val instances = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://inv.nadeko.net",
        "https://vid.puffyan.us"
    )

    suspend fun getStreamUrl(videoId: String): String? = withContext(Dispatchers.IO) {
        for (instance in instances) {
            try {
                val request = Request.Builder().url("$instance/streams/$videoId").build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val json = JSONObject(response.body?.string() ?: "")
                    val audioStreams = json.getJSONArray("audioStreams")
                    return@withContext audioStreams.getJSONObject(0).getString("url")
                }
            } catch (e: Exception) { continue }
        }
        null
    }

    suspend fun getTop50(country: String): List<JSONObject> = withContext(Dispatchers.IO) {
        val list = mutableListOf<JSONObject>()
        try {
            val request = Request.Builder().url("${instances[0]}/trending?region=$country").build()
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val array = JSONObject(response.body?.string() ?: "").getJSONArray("videos")
                for (i in 0 until array.length()) list.add(array.getJSONObject(i))
            }
        } catch (e: Exception) { }
        list
    }
}
```