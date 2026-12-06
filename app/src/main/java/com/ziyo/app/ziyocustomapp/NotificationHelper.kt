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













import androidx.core.app.NotificationCompat

class NotificationHelper : Activity() {

    private lateinit var notificationManager: NotificationManager
    private val CHANNEL_ID = "ziyotube_media_channel"
    private val NOTIFICATION_ID = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // UI Kit orqali asosiy konteyner va orqaga qaytish tugmasi
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
        }

        // Qoida bo'yicha UiKit orqali orqaga qaytish tugmasi
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        rootLayout.addView(backBtn)

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "Bildirishnoma Boshqaruvi (NotificationHelper)"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 32, 0, 16)
        }
        rootLayout.addView(titleView)

        // Tavsif
        val descView = TextView(this).apply {
            text = "Ushbu modul fon rejimida ishlayotgan media pleerni Notification Bar'dan (Oldingi, Play/Pause, Keyingi) boshqarish imkonini beradi va tizim bilan uzluksiz sinxronlashadi."
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 14f
            setPadding(0, 0, 0, 32)
        }
        rootLayout.addView(descView)

        // Sinov uchun bildirishnoma chiqarish tugmasi
        val testNotifBtn = UiKit.pillBtn(this, "Bildirishnomani Ko'rsatish", "#0284C7") {
            showMediaNotification("ZiyoTube Pro - Fon rejimi", "Sevimli musiqa ijro etilmoqda...")
        }
        rootLayout.addView(testNotifBtn)

        setContentView(rootLayout)

        // Notification Manager ni sozlash
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "ZiyoTube Media Playback"
            val descriptionText = "Media pleyerni bildirishnoma panelidan boshqarish"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableLights(false)
                enableVibration(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showMediaNotification(title: String, artist: String) {
        // PlayerActivity'ni ochish uchun Intent
        val intent = Intent(this, PlayerActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Harakatlar uchun Intent'lar (Play/Pause, Next, Prev)
        val playPauseIntent = PendingIntent.getBroadcast(
            this, 1, Intent("ACTION_PLAY_PAUSE"), PendingIntent.FLAG_IMMUTABLE
        )
        val nextIntent = PendingIntent.getBroadcast(
            this, 2, Intent("ACTION_NEXT"), PendingIntent.FLAG_IMMUTABLE
        )
        val prevIntent = PendingIntent.getBroadcast(
            this, 3, Intent("ACTION_PREV"), PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(title)
            .setContentText(artist)
            .setOngoing(true) // Foydalanuvchi o'chira olmaydigan qilish (fon rejimi uchun)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(
                androidx.mediaapp.notification.MediaStyleCompat()
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .addAction(android.R.drawable.ic_media_previous, "Oldingi", prevIntent)
            .addAction(android.R.drawable.ic_media_play, "Play/Pause", playPauseIntent)
            .addAction(android.R.drawable.ic_media_next, "Keyingi", nextIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun hideNotification() {
        notificationManager.cancel(NOTIFICATION_ID)
    }
}
```

Bro, keyingi qaysi modulni yozamiz? Buyurtma ber, darhol hal qilamiz! 🚀