package com.ziyo.app.ziyostream_pro
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("ziyostream_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(24, 28, 24, 24)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 24)
        }

        val titleTv = TextView(this).apply {
            text = "Sozlamalar"
            textSize = 22f
            paint.isFakeBoldText = true
            setTextColor(Color.parseColor("#F8FAFC"))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val closeBtn = MaterialButton(this).apply {
            text = "✕"
            textSize = 16f
            setTextColor(Color.parseColor("#94A3B8"))
            setBackgroundColor(Color.parseColor("#131B2E"))
            cornerRadius = 30
            setOnClickListener { finish() }
        }
        header.addView(titleTv)
        header.addView(closeBtn)
        root.addView(header)

        // 1. Fon ijrosi (Doimiy bildirishnoma sozlamasi)
        val bgPlaySwitch = createSwitchItem(
            title = "Doimiy Fon Ijrosi",
            desc = "Ilovadan chiqqanda musiqa to'xtamay davom etadi",
            checked = prefs.getBoolean("bg_playback", true)
        ) { isChecked ->
            prefs.edit().putBoolean("bg_playback", isChecked).apply()
        }
        root.addView(bgPlaySwitch)

        // 2. Hardware Acceleration Holati
        val hwSwitch = createSwitchItem(
            title = "Tezlatkich (Hardware Acceleration)",
            desc = "Qora ekran hosil bo'lishining oldini oluvchi GPU quvvati",
            checked = prefs.getBoolean("hw_accel", true)
        ) { isChecked ->
            prefs.edit().putBoolean("hw_accel", isChecked).apply()
        }
        root.addView(hwSwitch)

        // 3. Cookie & Kesh Tozalash Blok
        val clearCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#131B2E"))
                cornerRadius = 16f
            }
        }

        val clearTitle = TextView(this).apply {
            text = "Xotira va Seanslar"
            textSize = 16f
            paint.isFakeBoldText = true
            setTextColor(Color.parseColor("#F8FAFC"))
        }

        val clearDesc = TextView(this).apply {
            text = "WebView keshini, saqlangan cookie'lar va DOM omborini tozalash"
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 4, 0, 16)
        }

        val clearBtn = MaterialButton(this).apply {
            text = "Kesh va Cookielarni Tozalash"
            setTextColor(Color.parseColor("#EF4444"))
            setBackgroundColor(Color.parseColor("#1E293B"))
            cornerRadius = 12
            setOnClickListener {
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
                WebStorage.getInstance().deleteAllData()
                Toast.makeText(this@SettingsActivity, "Kesh va Cookie'lar tozalandi!", Toast.LENGTH_SHORT).show()
            }
        }

        clearCard.addView(clearTitle)
        clearCard.addView(clearDesc)
        clearCard.addView(clearBtn)
        root.addView(clearCard)

        // 4. Dastur haqida ma'lumot
        val infoTv = TextView(this).apply {
            text = "ZiyoStream Pro v2.0 • Ultra Engine\nMavzu: Tungi Safir | YouTube Stream Yadrosi"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#475569"))
            setPadding(0, 32, 0, 0)
        }
        root.addView(infoTv)

        setContentView(root)
    }

    private fun createSwitchItem(
        title: String,
        desc: String,
        checked: Boolean,
        onChecked: (Boolean) -> Unit
    ): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 18, 20, 18)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 14 }
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#131B2E"))
                cornerRadius = 16f
            }

            val textLayout = LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tView = TextView(this@SettingsActivity).apply {
                text = title
                textSize = 15f
                paint.isFakeBoldText = true
                setTextColor(Color.parseColor("#F8FAFC"))
            }

            val dView = TextView(this@SettingsActivity).apply {
                text = desc
                textSize = 12f
                setTextColor(Color.parseColor("#94A3B8"))
            }

            textLayout.addView(tView)
            textLayout.addView(dView)

            val switch = SwitchMaterial(this@SettingsActivity).apply {
                isChecked = checked
                setOnCheckedChangeListener { _, b -> onChecked(b) }
            }

            addView(textLayout)
            addView(switch)
        }
    }
}