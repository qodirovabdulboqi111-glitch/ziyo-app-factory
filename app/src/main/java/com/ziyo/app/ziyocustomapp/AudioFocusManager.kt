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



import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager







class AudioFocusManager : Activity() {

    private lateinit var audioManager: AudioManager
    private var audioFocusRequest: AudioFocusRequest? = null
    private var isPlayingState = false
    private lateinit var statusText: TextView

    private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                isPlayingState = true
                statusText.text = "Holat: Audio Fokus olindi 🔊 (Ijro etilmoqda)"
                NeuralEngine.log("AudioFocus: GAIN - Play resumed/volume restored")
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                isPlayingState = false
                statusText.text = "Holat: Audio Fokus yo'qoldi ⏹️ (To'xtatildi)"
                NeuralEngine.log("AudioFocus: LOSS - Stopped playback")
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                isPlayingState = false
                statusText.text = "Holat: Vaqtinchalik fokus yo'qoldi ⏸️ (Pauza)"
                NeuralEngine.log("AudioFocus: LOSS_TRANSIENT - Pausing playback")
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                statusText.text = "Holat: Ovoz pasaytirildi (Duck) 🔉"
                NeuralEngine.log("AudioFocus: LOSS_TRANSIENT_CAN_DUCK - Lowering volume")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Baza va muhitni tekshirish
        val db = AppDatabase(this)
        db.openReadable()

        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        // UI qismi - Mukammal dizayn
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0F172A"))
            setPadding(40, 40, 40, 40)
        }

        // Orqaga qaytish tugmasi (UiKit orqali)
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") {
            finish()
        }
        rootLayout.addView(backBtn)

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

        val titleView = TextView(this).apply {
            text = "🎧 ZiyoTube Audio Focus Manager"
            textSize = 22f
            setTextColor(android.graphics.Color.parseColor("#38BDF8"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 20)
        }
        contentLayout.addView(titleView)

        val descView = TextView(this).apply {
            text = "Ushbu modul fon rejimidagi vaqtinchalik audio mojarolarni (qo'ng'iroqlar, bildirishnomalar) avtomatik boshqaradi va pleyer xavfsizligini ta'minlaydi."
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 40)
        }
        contentLayout.addView(descView)

        statusText = TextView(this).apply {
            text = "Holat: Fokus so'ralmagan"
            textSize = 16f
            setTextColor(android.graphics.Color.parseColor("#F8FAFC"))
            setPadding(20, 20, 20, 20)
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
        }
        contentLayout.addView(statusText)

        // Fokusni talab qilish tugmasi
        val requestBtn = UiKit.pillBtn(this, "Audio Fokusni So'rash", "#0284C7") {
            requestAudioFocus()
        }
        val pParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 40, 0, 20) }
        requestBtn.layoutParams = pParams
        contentLayout.addView(requestBtn)

        // Fokusni bo'shatish tugmasi
        val abandonBtn = UiKit.pillBtn(this, "Audio Fokusni Bo'shatish", "#475569") {
            abandonAudioFocus()
        }
        abandonBtn.layoutParams = pParams
        contentLayout.addView(abandonBtn)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }

    private fun requestAudioFocus() {
        val result: Int
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val playbackAttributes = AudioAttributes.Builder().apply {
                setUsage(AudioAttributes.USAGE_MEDIA)
                setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            }.build()

            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).apply {
                setAudioAttributes(playbackAttributes)
                setAcceptsDelayedFocusGain(true)
                setOnAudioFocusChangeListener(audioFocusChangeListener)
            }.build()

            result = audioManager.requestAudioFocus(audioFocusRequest!!)
        } else {
            @Suppress("DEPRECATION")
            result = audioManager.requestAudioFocus(
                audioFocusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }

        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            statusText.text = "Holat: Audio Fokus MUVAFFAQIYATLI olindi! ✅"
            NeuralEngine.log("AudioFocusManager: Focus granted successfully.")
        } else {
            statusText.text = "Holat: Audio Fokus RAD ETILDI ❌"
            NeuralEngine.log("AudioFocusManager: Focus request denied.")
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let {
                audioManager.abandonAudioFocusRequest(it)
            }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(audioFocusChangeListener)
        }
        statusText.text = "Holat: Audio Fokus bo'shatildi ⏹️"
        NeuralEngine.log("AudioFocusManager: Focus abandoned.")
    }

    override fun onDestroy() {
        super.onDestroy()
        abandonAudioFocus()
    }
}
```

Bro, navbatdagi qaysi modulni yozamiz? Darhol ayt, to'xtamaymiz!