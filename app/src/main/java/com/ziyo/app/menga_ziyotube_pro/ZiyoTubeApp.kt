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
import android.content.res.Configuration
import android.util.Log

class ZiyoTubeApp : Application() {

    companion object {
        private const val TAG = "ZiyoTubeApp"
        lateinit var instance: ZiyoTubeApp
            private set

        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        Log.d(TAG, "ZiyoTube Pro ishga tushmoqda... Barcha tizimlar joyida!")

        try {
            database = AppDatabase(applicationContext)
            database.seedIfEmpty()
            NeuralEngine.initVoice(applicationContext)

            Log.d(TAG, "ZiyoTube Pro muvaffaqiyatli ishga tushdi va to'liq tayyor!")
        } catch (e: Exception) {
            Log.e(TAG, "Ilovani ishga tushirishda xatolik: ${e.localizedMessage}", e)
            try {
                AnalyticsTracker().logCrash(applicationContext, e.localizedMessage ?: "Noma'lum xatolik")
            } catch (ex: Exception) {
                // Ignore
            }
        }
    }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        try {
            val themeManager = ThemeManager(MainActivity())
            if (themeManager.isCurrentDark()) {
                Log.d(TAG, "Tungi rejim faol holatda saqlandi.")
            } else {
                Log.d(TAG, "Kunduzgi rejim faol holatda saqlandi.")
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        Log.w(TAG, "Diqqat: Xotira yetishmayapti! Cache tozalanmoqda...")
        System.gc()
    }
}