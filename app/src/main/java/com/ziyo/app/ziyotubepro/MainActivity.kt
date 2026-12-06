package com.ziyo.app.ziyotubepro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*

import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*
import java.net.URLEncoder

class MainActivity : Activity() {
    private lateinit var db: AppDatabase
    private lateinit var wv: WebView
    private lateinit var inp: EditText
    private lateinit var box: LinearLayout
    private val countries = linkedSetOf("O'zbekiston", "Rossiya", "AQSH", "Turkiya")
    private var cur = "O'zbekiston Top 50 qo'shiqlar"

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        db = AppDatabase(this)
        db.seedIfEmpty()

        val root = LinearLayout(this).apply { 
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0F19")) 
        }

        val top = LinearLayout(this).apply { 
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 14, 16, 12)
            setBackgroundColor(Color.parseColor("#111827")) 
        }
        
        top.addView(TextView(this).apply { 
            text = "▶ ZiyoTube Pro"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f) 
        })
        
        top.addView(btn("🌍 Davlat", "#2563EB") { pickCountries() })
        top.addView(btn("❤️ Saqlash", "#E11D48") { 
            db.addRecord(cur, "Sevimli", "Top")
            loadList()
            Toast.makeText(this, "Saqlandi!", Toast.LENGTH_SHORT).show() 
        })
        root.addView(top)

        wv = object : WebView(this) { 
            override fun onWindowVisibilityChanged(v: Int) { 
                if (v != View.GONE) super.onWindowVisibilityChanged(v) 
            } 
        }.apply {
            layoutParams = LinearLayout.LayoutParams(-1, 580)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
        }
        root.addView(wv)

        val sRow = LinearLayout(this).apply { 
            orientation = LinearLayout.HORIZONTAL
            setPadding(14, 8, 14, 8) 
        }
        
        inp = EditText(this).apply { 
            hint = "Qo'shiq yoki klip..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f) 
        }
        
        sRow.addView(inp)
        sRow.addView(btn("🔍", "#10B981") { 
            val q = inp.text.toString().trim()
            if (q.isNotEmpty()) play(q) 
        })
        root.addView(sRow)

        val sc = ScrollView(this).apply { 
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) 
        }
        
        box = LinearLayout(this).apply { 
            orientation = LinearLayout.VERTICAL
            setPadding(14, 6, 14, 20) 
        }
        sc.addView(box)
        root.addView(sc)

        setContentView(root)
        loadList()
        play(cur)
    }

    private fun play(q: String) { 
        cur = q
        wv.loadUrl("https://www.youtube.com/results?search_query=" + URLEncoder.encode(q, "UTF-8")) 
    }

    private fun pickCountries() {
        val all = arrayOf("O'zbekiston", "Rossiya", "AQSH", "Turkiya", "Koreya", "Hindiston", "Qozog'iston")
        val chk = BooleanArray(all.size) { countries.contains(all[it]) }
        AlertDialog.Builder(this)
            .setTitle("🌍 Davlatlar")
            .setMultiChoiceItems(all, chk) { _, w, c -> 
                if (c) countries.add(all[w]) else countries.remove(all[w]) 
            }
            .setPositiveButton("OK") { _, _ -> 
                play((countries.firstOrNull() ?: "O'zbekiston") + " Top 50 music") 
            }
            .show()
    }

    private fun loadList() {
        box.removeAllViews()
        for (i in db.getAllRecords()) {
            val r = LinearLayout(this).apply { 
                orientation = LinearLayout.HORIZONTAL
                setPadding(18, 16, 18, 16)
                setBackgroundColor(Color.parseColor("#161F30"))
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 10) } 
            }
            
            val t = TextView(this).apply { 
                text = "▶ ${i.title}\n${i.subtitle}"
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                setOnClickListener { play(i.title) } 
            }
            
            r.addView(t)
            r.addView(btn("✕", "#7F1D1D") { 
                db.deleteRecord(i.id)
                loadList() 
            })
            box.addView(r)
        }
    }

    private fun btn(l: String, c: String, f: () -> Unit) = Button(this).apply { 
        text = l
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.parseColor(c))
        setOnClickListener { f() } 
    }

    override fun onPause() { super.onPause() }

    override fun onBackPressed() { 
        if (wv.canGoBack()) wv.goBack() else super.onBackPressed() 
    }
}