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

















class NotificationHelper : Activity() {

    companion object {
        const val CHANNEL_ID = "ziyotube_media_channel"
        const val NOTIFICATION_ID = 777

        fun createNotification(context: Context, title: String, artist: String, isPlaying: Boolean): Notification {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val name = "ZiyoTube Media Player"
                val descriptionText = "Fondagi ijro va media boshqaruvi"
                val importance = NotificationManager.IMPORTANCE_LOW
                val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                    description = descriptionText
                    enableLights(false)
                    enableVibration(false)
                }
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            }

            val intent = Intent(context, SovereignModule2::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            // Play/Pause action
            val playPauseIntent = Intent(context, BackgroundService::class.java).apply {
                action = if (isPlaying) "ACTION_PAUSE" else "ACTION_PLAY"
            }
            val playPausePendingIntent = PendingIntent.getService(
                context, 1, playPauseIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            // Stop action
            val stopIntent = Intent(context, BackgroundService::class.java).apply {
                action = "ACTION_STOP"
            }
            val stopPendingIntent = PendingIntent.getService(
                context, 2, stopIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(context, CHANNEL_ID)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(context)
            }

            return builder
                .setContentTitle(title)
                .setContentText(artist)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(pendingIntent)
                .setOngoing(isPlaying)
                .addAction(
                    android.R.drawable.ic_media_previous,
                    "Oldingi",
                    null
                )
                .addAction(
                    if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                    if (isPlaying) "Pauza" else "Ijro",
                    playPausePendingIntent
                )
                .addAction(
                    android.R.drawable.ic_media_next,
                    "Keyingi",
                    null
                )
                .setStyle(
                    Notification.MediaStyle()
                        .setShowActionsInCompactView(0, 1, 2)
                )
                .build()
        }

        fun showNotification(context: Context, title: String, artist: String, isPlaying: Boolean) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID, createNotification(context, title, artist, isPlaying))
        }

        fun cancelNotification(context: Context) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // UIKit asosida zamonaviy qora dizayn va silliq interfeys
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(40, 40, 40, 40)
        }

        // Orqaga qaytish tugmasi talabga ko'ra
        val topBar = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(topBar)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 30, 0, 30)
        }

        // Sarlavha
        val titleView = TextView(this).apply {
            text = "ZiyoTube Media Boshqaruvi"
            textSize = 22f
            setTextColor(Color.parseColor("#FFFFFF"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 20)
        }
        contentLayout.addView(titleView)

        // Izoh / Holat
        val descView = TextView(this).apply {
            text = "Ushbu modul fondagi ijro va bildirishnomalarni mukammal boshqarish uchun javobgar. ZiyoTube Pro xizmatlari fon rejimida ham uzluksiz ishlaydi."
            textSize = 15f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 40)
        }
        contentLayout.addView(descView)

        // Sinov bildirishnomasini chiqarish tugmasi
        val testBtn = UiKit.pillBtn(this, "🔔 Sinov Bildirishnomasini Yoqish", "#0284C7") {
            showNotification(this, "ZiyoTube Pro", "Musiqa yoki video fonda ijro etilmoqda...", true)
            UiKit.toast(this, "Bildirishnoma yuborildi!")
        }
        contentLayout.addView(testBtn)

        // Bildirishnomani o'chirish tugmasi
        val cancelBtn = UiKit.pillBtn(this, "🛑 Bildirishnomani To'xtatish", "#DC2626") {
            cancelNotification(this)
            UiKit.toast(this, "Bildirishnoma yopildi!")
        }
        val cancelParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 20
        }
        cancelBtn.layoutParams = cancelParams
        contentLayout.addView(cancelBtn)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }
}