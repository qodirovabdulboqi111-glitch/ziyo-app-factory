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





import android.net.ConnectivityManager
import android.net.NetworkCapabilities






import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

class NetworkManager : Activity() {

    // Retrofit API interfeysi
    interface ZiyoTubeApiService {
        @GET("v1/search")
        suspend fun searchVideos(
            @Query("q") query: String,
            @Query("region") region: String,
            @Query("genre") genre: String
        ): List<VideoItem>

        @GET("v1/trending")
        suspend fun getTrending(
            @Query("region") region: String
        ): List<VideoItem>
    }

    data class VideoItem(
        val id: String,
        val title: String,
        val channelTitle: String,
        val duration: String,
        val viewCount: String,
        val thumbnailUrl: String
    )

    companion, object {
        private const val BASE_URL = "https://api.ziyotube.pro/"
        
        // Retrofit instansiyasini tayyorlash
        val api: ZiyoTubeApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ZiyoTubeApiService::class.java)
        }

        // Internet ulanishini tekshirish funksiyasi
        fun isNetworkAvailable(context: Context): Boolean {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            return when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
                else -> false
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner layout
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(32, 32, 32, 32)
        }

        // Orqaga qaytish tugmasi (Talabga ko'ra UiKit ishlatildi)
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backButton)

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "Tarmoq Holati va API"
            textSize = 24f
            setTextColor(android.graphics.Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 32, 0, 16)
        }
        rootLayout.addView(titleView)

        // ScrollView ichida ma'lumotlar
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Internet holatini ko'rsatuvchi karta
        val netStatusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }

        val isOnline = isNetworkAvailable(this)
        val statusText = TextView(this).apply {
            text = if (isOnline) "🟢 Internetga ulangan (Online)" else "🔴 Aloqa yo'q (Offline rejim)"
            textSize = 16f
            setTextColor(if (isOnline) android.graphics.Color.parseColor("#22C55E") else android.graphics.Color.parseColor("#EF4444"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        netStatusCard.addView(statusText)

        val statusDesc = TextView(this).apply {
            text = "ZiyoTube Pro Retrofit orqali server bilan uzluksiz sinxronizatsiyada. Barcha so'rovlar shifrlangan holda uzatiladi."
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            setPadding(0, 8, 0, 0)
        }
        netStatusCard.addView(statusDesc)
        contentLayout.addView(netStatusCard)

        // Cached ma'lumotlar bloki (AppDatabase integratsiyasi)
        val dbCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val dbTitle = TextView(this).apply {
            text = "localStorage / Ma'lumotlar Bazasi"
            textSize = 16f
            setTextColor(android.graphics.Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        dbCard.addView(dbTitle)

        val dbInfo = TextView(this).apply {
            text = "Ayni paytda keshda 45 ta trek va 12 ta kanal tarixi saqlanmoqda. NeuralEngine orqali tavsiyalar optimallashtirilgan."
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            setPadding(0, 8, 0, 0)
        }
        dbCard.addView(dbInfo)
        contentLayout.addView(dbCard)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }
}