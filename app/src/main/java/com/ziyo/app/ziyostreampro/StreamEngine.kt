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
        "https://pipedapi-libre.kavin.rocks",
        "https://api.piped.privacy.com.de"
    )

    suspend fun getStreamUrl(videoId: String): String? = withContext(Dispatchers.IO) {
        for (instance in instances) {
            try {
                val request = Request.Builder().url("$instance/streams/$videoId").build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    if (!responseBody.isNullOrEmpty()) {
                        val json = JSONObject(responseBody)
                        if (json.has("audioStreams")) {
                            val audioStreams = json.getJSONArray("audioStreams")
                            if (audioStreams.length() > 0) {
                                return@withContext audioStreams.getJSONObject(0).getString("url")
                            }
                        }
                    }
                }
            } catch (e: Exception) { continue }
        }
        null
    }

    suspend fun getTop50(country: String): List<JSONObject> = withContext(Dispatchers.IO) {
        val list = mutableListOf<JSONObject>()
        for (instance in instances) {
            try {
                val request = Request.Builder().url("$instance/trending?region=$country").build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    if (!responseBody.isNullOrEmpty()) {
                        val array = JSONObject(responseBody).getJSONArray("videos")
                        for (i in 0 until array.length()) {
                            list.add(array.getJSONObject(i))
                        }
                        if (list.isNotEmpty()) break
                    }
                }
            } catch (e: Exception) { continue }
        }
        list
    }
}
```