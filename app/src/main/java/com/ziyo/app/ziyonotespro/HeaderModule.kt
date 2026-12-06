package com.ziyo.app.ziyonotespro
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









class HeaderModule(context: Context) : LinearLayout(context) {

    init {
        setupHeader(context)
    }

    private fun setupHeader(context: Context) {
        orientation = VERTICAL
        setBackgroundColor(Color.parseColor("#1A1A1A"))
        setPadding(32, 48, 32, 32)

        val layoutParams = LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        setLayoutParams(layoutParams)

        val titleView = TextView(context).apply {
            text = "ZIYO NOTES PRO"
            setTextColor(Color.parseColor("#00E676"))
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 8)
        }

        val subtitleView = TextView(context).apply {
            text = "Mukammal va xavfsiz eslatmalar tizimi, bro!"
            setTextColor(Color.parseColor("#B0BEC5"))
            textSize = 14f
            typeface = Typeface.DEFAULT
            gravity = Gravity.CENTER
        }

        val divider = View(context).apply {
            val divParams = LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                2
            )
            divParams.setMargins(0, 24, 0, 0)
            layoutParams = divParams
            setBackgroundColor(Color.parseColor("#00E676"))
        }

        addView(titleView)
        addView(subtitleView)
        addView(divider)
    }
}