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


















import androidx.core.app.NotificationCompat

// ZIYO PRIME — Android Kotlin SDK 34 Mukammal Arxitekturasi
// MediaPlaybackService.kt — Fonda uzluksiz ishlaydigan va bildirishnoma orqali boshqariladigan Media Service

class MediaPlaybackService : Service() {

    private lateinit var appDb: AppDatabase
    private lateinit var neuralEngine: NeuralEngine
    private var isPlaying: Boolean = false
    private var currentTitle: String = "ZiyoTube Pro — Audio Stream"

    companion object {
        const val ACTION_PLAY = "com.ziyo.app.menga_ziyotube_pro.ACTION_PLAY"
        const val ACTION_PAUSE = "com.ziyo.app.menga_ziyotube_pro.ACTION_PAUSE"
        const val ACTION_STOP = "com.ziyo.app.menga_ziyotube_pro.ACTION_STOP"
        const val CHANNEL_ID = "ziyotube_media_channel"
        const val NOTIFICATION_ID = 999
    }

    override fun onCreate() {
        super.onCreate()
        appDb = AppDatabase(this)
        neuralEngine = NeuralEngine()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val titleParam = intent?.getStringExtra("MEDIA_TITLE")
        if (titleParam != null) {
            currentTitle = titleParam
        }

        when (action) {
            ACTION_PLAY -> {
                isPlaying = true
                startForeground(NOTIFICATION_ID, buildNotification(currentTitle, "Ijro etilmoqda..."))
                appDb.saveData("last_media_state", "PLAYING")
                neuralEngine.optimizeAppMemory(this)
            }
            ACTION_PAUSE -> {
                isPlaying = false
                startForeground(NOTIFICATION_ID, buildNotification(currentTitle, "To'xtatib turilibdi"))
                appDb.saveData("last_media_state", "PAUSED")
            }
            ACTION_STOP -> {
                isPlaying = false
                appDb.saveData("last_media_state", "STOPPED")
                stopForeground(true)
                stopSelf()
            }
            else -> {
                // Standart holatda fon xizmatini boshlash
                startForeground(NOTIFICATION_ID, buildNotification(currentTitle, "Tayyor holatda"))
            }
        }

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "ZiyoTube Media Playback"
            val descriptionText = "Fonda musiqa va videolarni boshqarish xizmati"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, status: String): android.app.Notification {
        val notificationIntent = Intent(this, SovereignModule1::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val playPauseIntent = Intent(this, MediaPlaybackService::class.java).apply {
            action = if (isPlaying) ACTION_PAUSE else ACTION_PLAY
        }
        val playPausePendingIntent = PendingIntent.getService(
            this, 1, playPauseIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = Intent(this, MediaPlaybackService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 2, stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val actionTitle = if (isPlaying) "Pauza" else "Ijro"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(status)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_media_play, actionTitle, playPausePendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Chiqish", stopPendingIntent)
            .setStyle(androidx.media.app.NotificationCompat.MediaStyle())
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        isPlaying = false
    }
}

// QO'SHIMCHA: Agarda foydalanuvchi interfeys orqali MediaPlaybackService'ni boshqarish ekranini ochishni talab qilsa:
class MediaPlaybackActivity : Activity() {
    private lateinit var appDb: AppDatabase
    private lateinit var neuralEngine: NeuralEngine

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        appDb = AppDatabase(this)
        neuralEngine = NeuralEngine()

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.parseColor("#0F172A"))
        }

        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

        val titleView = TextView(this).apply {
            text = "ZiyoTube Pro — Background Media Hub"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 22f
            setPadding(0, 32, 0, 16)
        }
        rootLayout.addView(titleView)

        val descView = TextView(this).apply {
            text = "Ushbu ekran fondagi pleerni boshqaradi. Ilovani yopsangiz ham musiqa va videolaringiz bildirishnoma orqali to'xtovsiz ishlayveradi."
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            setPadding(0, 0, 0, 32)
        }
        rootLayout.addView(descView)

        val startPlayBtn = UiKit.pillBtn(this, "▶ Fonda Ijroni Boshlash", "#10B981") {
            val serviceIntent = Intent(this, MediaPlaybackService::class.java).apply {
                action = MediaPlaybackService.ACTION_PLAY
                putExtra("MEDIA_TITLE", "ZiyoTube Pro Master Stream")
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            neuralEngine.optimizeAppMemory(this)
        }
        rootLayout.addView(startPlayBtn)

        val stopPlayBtn = UiKit.pillBtn(this, "⏹ Fon Xizmatini To'xtatish", "#EF4444") {
            val serviceIntent = Intent(this, MediaPlaybackService::class.java).apply {
                action = MediaPlaybackService.ACTION_STOP
            }
            startService(serviceIntent)
        }
        rootLayout.addView(stopPlayBtn)

        val scrollView = ScrollView(this).apply {
            addView(rootLayout)
        }

        setContentView(scrollView)
    }
}
```

BUILD_NATIVE: Menga ZiyoTube Pro | Ko'p ekranli YouTube video va musiqa pleyeri ilovasi: fonda ijro (MediaPlaybackService), Davlatlar CheckBox katalogi, Top 50 janrlar va mukammal UI.