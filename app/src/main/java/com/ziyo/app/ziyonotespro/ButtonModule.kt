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




import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet





class ButtonModule @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : androidx.appcompat.widget.AppCompatButton(context, attrs, defStyleAttr) {

    private val normalColor = Color.parseColor("#00E676")
    private val pressedColor = Color.parseColor("#00C853")
    private val disabledColor = Color.parseColor("#2C2C2C")
    private val disabledTextColor = Color.parseColor("#757575")

    init {
        setupButtonAppearance()
        setupTouchAnimations()
    }

    private fun setupButtonAppearance() {
        text = "QO'SHISH"
        setTextColor(Color.BLACK)
        textSize = 16f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setPadding(32, 24, 32, 24)
        updateBackground(normalCs = normalColor)
        isClickable = true
        isFocusable = true
    }

    private fun updateBackground(normalCs: Int) {
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 16f
            setColor(normalCs)
        }
        background = drawable
    }

    private fun setupTouchAnimations() {
        setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start()
                    updateBackground(pressedColor)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                    updateBackground(if (isEnabled) normalColor else disabledColor)
                    v.performClick()
                }
            }
            false
        }
    }

    fun setCustomEnabled(enabled: Boolean) {
        isEnabled = enabled
        if (enabled) {
            setTextColor(Color.BLACK)
            updateBackground(normalColor)
            alpha = 1.0f
        } else {
            setTextColor(disabledTextColor)
            updateBackground(disabledColor)
            alpha = 0.6f
        }
    }

    fun setButtonText(customText: String) {
        text = customText.uppercase()
    }
}