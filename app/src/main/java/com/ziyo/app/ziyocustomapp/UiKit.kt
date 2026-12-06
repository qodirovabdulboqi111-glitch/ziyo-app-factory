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

import android.animation.ObjectAnimator

import android.graphics.*
import android.graphics.drawable.GradientDrawable

import android.widget.*
object UiKit {
    fun card(ctx: Context, bgHex: String = "#0F172A", radius: Float = 30f): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL; setPadding(30, 26, 30, 26)
        background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.parseColor(bgHex), Color.parseColor("#1E293B"))).apply {
            cornerRadius = radius; setStroke(2, Color.parseColor("#38BDF8"))
        }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 18) }
        alpha = 0f; ObjectAnimator.ofFloat(this, View.ALPHA, 0f, 1f).setDuration(350).start()
    }
    fun pillBtn(ctx: Context, label: String, hex: String = "#0284C7", onClick: () -> Unit): Button = Button(ctx).apply {
        text = label; textSize = 13f; isAllCaps = false; setTextColor(Color.WHITE); setPadding(30, 14, 30, 14)
        background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(Color.parseColor(hex), Color.parseColor("#1D4ED8"))).apply { cornerRadius = 24f }
        layoutParams = LinearLayout.LayoutParams(-2, -2).apply { setMargins(8, 0, 0, 0) }
        setOnClickListener { onClick() }
    }
    fun input(ctx: Context, hintStr: String): EditText = EditText(ctx).apply {
        hint = hintStr; setHintTextColor(Color.parseColor("#94A3B8")); setTextColor(Color.WHITE); textSize = 14f; setPadding(30, 22, 30, 22)
        background = GradientDrawable().apply { setColor(Color.parseColor("#1E293B")); cornerRadius = 24f; setStroke(2, Color.parseColor("#334155")) }
    }
    fun titleText(ctx: Context, txt: String, size: Float = 18f, colorHex: String = "#F8FAFC"): TextView = TextView(ctx).apply {
        text = txt; textSize = size; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(colorHex))
    }
}