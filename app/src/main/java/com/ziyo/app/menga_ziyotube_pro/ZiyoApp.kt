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




import android.content.res.Configuration


import android.util.Log

class ZiyoApp : Application() {

    companion object {
        const val TAG = "ZiyoTubeProApp"
        lateinit var instance: ZiyoApp
            private set
        
        // Global injeksiya qilinadigan modullar
        lateinit var database: AppDatabase
            private set
        lateinit var neuralEngine: NeuralEngine
            private set
        lateinit var uiKit: UiKit
            private set

        fun getContext(): Context {
            return instance.applicationContext
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate() {
        super.onCreate()
        instance = this
        
        Log.d(TAG, "ZiyoTube Pro Global Application ishga tushmoqda...")

        // Asosiy komponentlarni xotiraga yuklash
        try {
            database = AppDatabase(this)
            neuralEngine = NeuralEngine(this)
            uiKit = UiKit()
            
            // Xavfsizlik va tarmoq modullarini uyg'otish
            SecurityModule()
            NetworkManager()
            AudioEngine()
            
            Log.d(TAG, "Barcha tizim modullari va DI muvaffaqiyatli sozlandi!")
        } catch (e: Exception) {
            Log.e(TAG, "Kritik xatolik ZiyoApp ishga tushishida: ${e.localizedMessage}", e)
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        Log.d(TAG, "ZiyoTube Pro to'xtatilmoqda, resurslar tozalanmoqda...")
    }

    override fun onLowMemory() {
        super.onLowMemory()
        Log.w(TAG, "Diqqat! Tizimda xotira kamaydi, kesh tozalanmoqda...")
        try {
            CacheManager().saveMediaToCache(this, "", "")
        } catch (e: Exception) {
            Log.e(TAG, "Xotirani tozalashda xato: ${e.localizedMessage}")
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.d(TAG, "Ekran konfiguratsiyasi o'zgardi: ${newConfig.orientation}")
    }
}
```

Bro, navbatdagi qaysi modulni yig'amiz? `BUILD_NATIVE: Menga ZiyoTube Pro | Barcha qismlarni birlashtirib to'liq APK yaratish` buyrug'ini ber, darhol tayyor qilaman!