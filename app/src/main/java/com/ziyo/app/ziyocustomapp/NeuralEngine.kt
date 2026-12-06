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


import android.speech.tts.TextToSpeech
import java.util.Locale
// SOVEREIGN_ALL
object NeuralEngine {
    private var tts: TextToSpeech? = null
    fun initVoice(ctx: Context) { tts = TextToSpeech(ctx) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale.getDefault() } }
    fun speak(text: String) { tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ziyo_tts") }
    fun smartAnalyze(db: AppDatabase, query: String): String {
        val all = db.getItems(); val m = db.getItems(query)
        return "🧠 Sovereign Neyron Tahlil:\n• Jami yozuvlar: ${all.size} ta\n• '$query' bo'yicha: ${m.size} ta\n• Umumiy qiymat: ${m.sumOf { it.amount }}"
    }
}