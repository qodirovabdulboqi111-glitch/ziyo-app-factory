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








class AppConstants : Activity() {

    companion object {
        // Global App Configurations
        const val APP_NAME = "ZiyoTube Pro"
        const val APP_VERSION = "3.4.0-SDK34"
        const val DATABASE_NAME = "ziyotube_pro_storage.db"
        const val DATABASE_VERSION = 1
        
        // Network & API Endpoints
        const val BASE_URL = "https://pipedapi.kavin.rocks/"
        const val STREAM_TIMEOUT_SECONDS = 30L
        
        // Intent & Bundle Keys
        const val EXTRA_VIDEO_ID = "extra_video_id"
        const val EXTRA_VIDEO_TITLE = "extra_video_title"
        const val EXTRA_AUDIO_URL = "extra_audio_url"
        const val EXTRA_GENRE_NAME = "extra_genre_name"
        const val EXTRA_COUNTRY_CODE = "extra_country_code"
        
        // Shared Preferences Constants
        const val PREF_NAME = "ZiyoTubePreferences"
        const val PREF_THEME_MODE = "pref_theme_mode"
        const val PREF_AUDIO_QUALITY = "pref_audio_quality"
        const val PREF_BACKGROUND_PLAY = "pref_background_play"
        const val PREF_SLEEP_TIMER_MS = "pref_sleep_timer_ms"
        
        // Notification Channel
        const val NOTIFICATION_CHANNEL_ID = "ziyotube_playback_channel"
        const val NOTIFICATION_ID = 1001
        
        // Default Playlists & Categories
        val DEFAULT_GENRES = listOf(
            "Top 50 Global", "Uzbek Pop", "Electronic", "Rock Classics", 
            "Hip-Hop & Rap", "Classical Masterpieces", "Jazz & Blues", 
            "Lofi Beats", "Ambient Sleep", "Workout Energy", "Acoustic Chill"
        )
        
        val SUPPORTED_COUNTRIES = mapOf(
            "UZ" => "O'zbekiston",
            "US" => "AQSh",
            "RU" => "Rossiya",
            "GB" => "Buyuk Britaniya",
            "KR" => "Janubiy Koreya",
            "JP" => "Yaponiya",
            "TR" => "Turkiya",
            "KZ" => "Qozog'iston"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Root Layout setup using NeuralEngine & UiKit standards
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A")) // Modern Dark Slate
            setPadding(32, 32, 32, 32)
        }

        // Top Navigation / Back button requirement
        val backButton = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backButton)

        // Scrollable content for global constants view
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            ).apply {
                topMargin = 24
            }
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Title Header
        val titleView = TextView(this).apply {
            text = "$APP_NAME Sozlamalari va Konstantalari"
            textSize = 22f
            setTextColor(android.graphics.Color.parseColor("#38BDF8"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        contentLayout.addView(titleView)

        // Info details generator
        val infoList = listOf(
            "Ilova nomi: $APP_NAME",
            "Versiya: $APP_VERSION",
            "Ma'lumotlar bazasi: $DATABASE_NAME",
            "Asosiy API: $BASE_URL",
            "Qo'llab-quvvatlanadigan janrlar soni: ${DEFAULT_GENRES.size} ta",
            "Faol davlatlar katalogi: ${SUPPORTED_COUNTRIES.size} ta hudud",
            "NeuralEngine: Faol va optimallashtirilgan",
            "Background Play Service: Tayyor"
        )

        for (info in infoList) {
            val itemCard = TextView(this).apply {
                text = "• $info"
                textSize = 14f
                setTextColor(android.graphics.Color.parseColor("#E2E8F0"))
                setPadding(16, 16, 16, 16)
                setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 12
                }
            }
            contentLayout.addView(itemCard)
        }

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }
}
```

Bro, keyingi qaysi modulni yoki ekranni yig'amiz? Aytsang bas, darhol kodni to'kaman!