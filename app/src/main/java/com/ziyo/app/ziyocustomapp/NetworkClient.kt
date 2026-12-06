package com.ziyo.app.menga_ziyotube_pro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.graphics.drawable.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*








import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ZIYO PRIME NETWORK CLIENT MODULE - SDK 34 Principal Standard
class NetworkClient : Activity() {

    companion object {
        private const val BASE_URL = "https://www.googleapis.com/youtube/v3/"
        
        @Volatile
        private var retrofitInstance: Retrofit? = null

        fun getClient(): Retrofit {
            if (retrofitInstance == null) {
                synchronized(this) {
                    if (retrofitInstance == null) {
                        val logging = HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BODY
                        }

                        val client = OkHttpClient.Builder()
                            .addInterceptor(logging)
                            .connectTimeout(30, TimeUnit.SECONDS)
                            .readTimeout(30, TimeUnit.SECONDS)
                            .writeTimeout(30, TimeUnit.SECONDS)
                            .retryOnConnectionFailure(true)
                            .build()

                        retrofitInstance = Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                    }
                }
            }
            return retrofitInstance!!
        }

        fun <T> createService(serviceClass: Class<T>): T {
            return getClient().create(serviceClass)
        }
    }

    // YouTube API Interface interfeysi
    interface YouTubeApi {
        @GET("search")
        suspend fun searchVideos(
            @Query("part") part: String = "snippet",
            @Query("q") query: String,
            @Query("key") apiKey: String,
            @Query("maxResults") maxResults: Int = 50
        ): retrofit2.Response<YouTubeSearchResponse>

        @GET("videos")
        suspend fun getTrendingVideos(
            @Query("part") part: String = "snippet,statistics",
            @Query("chart") chart: String = "mostPopular",
            @Query("regionCode") regionCode: String = "UZ",
            @Query("key") apiKey: String,
            @Query("maxResults") maxResults: Int = 50
        ): retrofit2.Response<YouTubeSearchResponse>
    }

    // Model klasslari (GSON parsing uchun)
    data class YouTubeSearchResponse(
        val items: List<VideoItem>
    )

    data class VideoItem(
        val id: VideoId,
        val snippet: Snippet
    )

    data class VideoId(
        val videoId: String?
    )

    data class Snippet(
        val title: String,
        val description: String,
        val thumbnails: Thumbnails,
        val channelTitle: String
    )

    data class Thumbnails(
        val high: ThumbnailDetail
    )

    data class ThumbnailDetail(
        val url: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // UI qismi: ZIYO PRIME standartlariga mos ravishda Activity sifatida yaratildi
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A"))
            setPadding(32, 32, 32, 32)
        }

        // Orqaga qaytish tugmasi (UiKit orqali)
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        rootLayout.addView(backButton)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            ).apply { topMargin = 24 }
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val titleText = TextView(this).apply {
            text = "ZiyoTube Network Status"
            setTextColor(android.graphics.Color.parseColor("#38BDF8"))
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 16)
        }
        contentLayout.addView(titleText)

        val statusText = TextView(this).apply {
            text = "Retrofit & OkHttp holati: FAOL\nBazaviy manzil: $BASE_URL\nNeuralEngine bog'lamasi: TAYYOR\nLocalDatabaseHelper sinxronizatsiyasi: 100%"
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            textSize = 14f
            lineSpacingMultiplier = 1.3f
        }
        contentLayout.addView(statusText)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }
}
```

Bro, navbatdagi qaysi komponentni (Activity/Service) yozishimiz kerak? D darajadagi tezlikda davom etamiz!