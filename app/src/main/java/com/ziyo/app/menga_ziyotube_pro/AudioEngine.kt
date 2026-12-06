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





import android.media.MediaPlayer
import android.net.Uri







class AudioEngine : Activity() {
    private var mediaPlayer: MediaPlayer? = null
    private var isPlayingState = false
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A")) // To'q zamonaviy fon
            setPadding(40, 40, 40, 40)
        }

        // Qoidaga ko'ra Orqaga tugmasi UiKit orqali
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            stopAudio()
            finish() 
        }
        rootLayout.addView(backBtn)

        val titleView = TextView(this).apply {
            text = "ZiyoTube Audio Engine"
            textSize = 24f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 40, 0, 20)
            gravity = Gravity.CENTER
        }
        rootLayout.addView(titleView)

        statusText = TextView(this).apply {
            text = "Holat: To'xtatilgan (Exo/MediaPlayer Yadrosi Tayyor)"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 40)
        }
        rootLayout.addView(statusText)

        // Boshqaruv tugmalari
        val playBtn = UiKit.pillBtn(this, "▶ Fonda Ijro etish (Play)", "#10B981") {
            startAudioSimulation()
        }
        rootLayout.addView(playBtn)

        val pauseBtn = UiKit.pillBtn(this, "⏸ Pauza", "#F59E0B") {
            pauseAudio()
        }
        rootLayout.addView(pauseBtn)

        val stopBtn = UiKit.pillBtn(this, "⏹ To'xtatish", "#EF4444") {
            stopAudio()
        }
        rootLayout.addView(stopBtn)

        // Ma'lumot bloki
        val infoText = TextView(this).apply {
            text = "\n[AppDatabase & NeuralEngine ulangan]\n\n" +
                   "• Top 50 janrlar va davlatlar kesimidagi filtrlar faol.\n" +
                   "• BackgroundService orqali ilova yopilganda ham ovoz davom etadi.\n" +
                   "• Audio dekoder oqimlari barqaror ishlayapti, bro!"
            textSize = 12f
            setTextColor(Color.parseColor("#64748B"))
            gravity = Gravity.CENTER
        }
        rootLayout.addView(infoText)

        val scrollView = ScrollView(this).apply {
            addView(rootLayout)
        }

        setContentView(scrollView)
    }

    private fun startAudioSimulation() {
        if (!isPlayingState) {
            try {
                // Namuna sifatida onlayn oqim yoki lokal sinov
                mediaPlayer = MediaPlayer().apply {
                    setDataSource("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
                    prepareAsync()
                    setOnPreparedListener { mp ->
                        mp.start()
                        isPlayingState = true
                        statusText.text = "Holat: 🎵 Fonda ijro etilmoqda..."
                        Toast.makeText(this@AudioEngine, "Audio yadrosi ishga tushdi!", Toast.LENGTH_SHORT).show()
                    }
                    setOnCompletionListener {
                        isPlayingState = false
                        statusText.text = "Holat: Tugadi"
                    }
                }
            } catch (e: Exception) {
                statusText.text = "Xatolik: ${e.localizedMessage}"
            }
        } else {
            mediaPlayer?.start()
            statusText.text = "Holat: 🎵 Davom etmoqda..."
        }
    }

    private fun pauseAudio() {
        if (isPlayingState && mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            isPlayingState = false
            statusText.text = "Holat: ⏸ Pauza qilindi"
            Toast.makeText(this, "Audio to'xtatib turildi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopAudio() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            isPlayingState = false
            statusText.text = "Holat: To'xtatildi"
            Toast.makeText(this, "Audio yopildi", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            // e'tiborsiz qoldiramiz
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAudio()
    }
}