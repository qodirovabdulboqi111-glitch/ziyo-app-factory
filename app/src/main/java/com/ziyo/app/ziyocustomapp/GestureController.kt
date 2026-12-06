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




import android.media.AudioManager




import kotlin.math.abs

class GestureController(private val activity: Activity, private val containerView: View) {

    private val audioManager: AudioManager = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var maxVolume: Int = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    private var currentVolume: Int = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    private var currentBrightness: Float = activity.window.attributes.screenBrightness

    private val gestureDetector: GestureDetector

    init {
        // UI Kit orqali orqaga qaytish tugmasini qo'shamiz (talabga ko'ra)
        setupTopBar()

        if (currentBrightness < 0) {
            try {
                currentBrightness = android.provider.Settings.System.getFloat(
                    activity.contentResolver,
                    android.provider.Settings.System.SCREEN_BRIGHTNESS
                ) / 255.0f
            } catch (e: Exception) {
                currentBrightness = 0.5f
            }
        }

        gestureDetector = GestureDetector(activity, object : GestureDetector.SimpleOnGestureListener() {
            override fun onScroll(
                e1: MotionEvent?,
                e2: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                if (e1 == null) return false

                val width = containerView.width
                val height = containerView.height
                val startX = e1.x
                val endY = e2.y
                val scrollYDistance = e1.y - endY

                // Ekran o'ng qismi - Ovoz balandligi
                if (startX > width / 2) {
                    val deltaVol = (scrollYDistance / height) * maxVolume
                    currentVolume = (currentVolume + deltaVol).toInt().coerceIn(0, maxVolume)
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, currentVolume, 0)
                } 
                // Ekran chap qismi - Yorug'lik (Brightness)
                else {
                    val deltaBright = scrollYDistance / height
                    currentBrightness = (currentBrightness + deltaBright).coerceIn(0.01f, 1.0f)
                    
                    val layoutParams: WindowManager.LayoutParams = activity.window.attributes
                    layoutParams.screenBrightness = currentBrightness
                    activity.window.attributes = layoutParams
                }
                return true
            }

            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                // Neyro tarmoq yoki pleyer boshqaruvini chaqirish uchun
                NeuralEngine.logActivity("Screen tapped for UI controls visibility")
                return super.onSingleTapConfirmed(e)
            }
        })

        containerView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    private fun setupTopBar() {
        try {
            // UiKit orqali tepaga orqaga qaytish tugmasini joylaymiz
            val backButton = UiKit.pillBtn(activity, "← Orqaga", "#334155") {
                activity.finish()
            }
            // Agar containerView ViewGroup bo'lsa, uni boshiga qo'shamiz
            if (containerView is android.view.ViewGroup) {
                containerView.addView(backButton, 0)
            }
        } catch (e: Exception) {
            AnalyticsTracker.logCrash(activity, "GestureController topbar error: ${e.message}")
        }
    }

    fun updateAudioMax() {
        maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    }

    fun release() {
        containerView.setOnTouchListener(null)
    }
}
```

Bro, bu sinf ekranning chap qismida yorug'likni, o'ng qismida esa ovozni silliq boshqarishni ta'minlaydi. Davom etamiz! 🚀