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











class ShareHelper : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(32, 48, 32, 48)
        }

        // UiKit orqaga qaytish tugmasi
        val backBtn = UiKit.pillBtn(this, "← Orqaga", "#334155") { 
            finish() 
        }
        rootLayout.addView(backBtn)

        val titleView = TextView(this).apply {
            text = "ZiyoTube Pro - ShareHelper"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(0, 32, 0, 16)
        }
        rootLayout.addView(titleView)

        val scrollView = ScrollView(this)
        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val descView = TextView(this).apply {
            text = "Ushbu yordamchi modul kontentni ijtimoiy tarmoqlarga (Telegram, Instagram, WhatsApp va boshqalar) tezkor va xavfsiz ulashishni ta'minlaydi. ZiyoTube Pro ekotizimi bilan mukammal integratsiyalangan."
            textSize = 15f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 32)
        }
        contentLayout.addView(descView)

        // Ijtimoiy tarmoqlarga ulashish tugmalari
        val shareChannels = listOf("Telegram", "Instagram Stories", "WhatsApp", "Twitter / X", "Linkni nusxalash")
        for (channel in shareChannels) {
            val btn = UiKit.pillBtn(this, "Ulashish: $channel", "#3B82F6") {
                shareContent(channel)
            }
            // LinearLayout.LayoutParams yaratish
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 12, 0, 12)
            }
            btn.layoutParams = params
            contentLayout.addView(btn)
        }

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
    }

    private fun shareContent(platform: String) {
        val shareText = "ZiyoTube Pro orqali tinglayapman va tomosha qilyapman! Eng zo'r kontent faqat bizda."
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ZiyoTube Pro Tavsiya")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        
        try {
            startActivity(Intent.createChooser(intent, "$platform orqali ulashish"))
            Toast.makeText(this, "$platform ga yuborildi!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik yuz berdi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}