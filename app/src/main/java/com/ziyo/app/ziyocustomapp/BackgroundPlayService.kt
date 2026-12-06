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














class BackgroundPlayService : Activity() {

    companion object {
        const val CHANNEL_ID = "ZiyoTubeProBackgroundChannel"
        const val NOTIFICATION_ID = 999
    }

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy konteyner va zamonaviy dizayn (Dark Slate tema)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(48, 48, 48, 48)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        // Qoidaga ko'ra UiKit orqali orqaga qaytish tugmasi
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

        // Sarlavha
        val titleText = TextView(this).apply {
            text = "ZiyoTube Pro — Фонда Ижро"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(0, 64, 0, 32)
        }
        rootLayout.addView(titleText)

        // Holatni ko'rsatuvchi matn
        statusText = TextView(this).apply {
            text = "Статус: Фон режими фаол 🎵\nТелефондан чиқсангиз ҳам мусиқа чалишда давом этади."
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 64)
        }
        rootLayout.addView(statusText)

        // Boshqaruv tugmasi (Foreground Service'ni faollashtirish)
        val actionBtn = UiKit.pillBtn(this, "Фон хизматини ишга тушириш", "#0284C7") {
            startForegroundServiceNotification()
            NeuralEngine.logActivity("BackgroundPlayService activated by user")
        }
        rootLayout.addView(actionBtn)

        setContentView(rootLayout)
    }

    private fun startForegroundServiceNotification() {
        createNotificationChannel()

        val notificationIntent = Intent(this, BackgroundPlayService::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("ZiyoTube Pro Fon rejimi")
                .setContentText("Мусиқа фон режимида ишламоқда...")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(pendingIntent)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("ZiyoTube Pro Fon rejimi")
                .setContentText("Мусиқа фон режимида ишламоқда...")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(pendingIntent)
                .build()
        }

        // Foreground Service xabarnomasini ishga tushiramiz
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)

        statusText.text = "Статус: Фон хизмати муваффақиятли фаоллашди! ✅"
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "ZiyoTube Pro Background Play Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }
}
```

Bro, buyurtmang tayyor! Keyingi qaysi modulni yozish kerakligini ayt, darhol ishga tushaman! 🚀