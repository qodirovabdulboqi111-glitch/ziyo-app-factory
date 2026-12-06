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









class InputModule(context: Context) : LinearLayout(context) {

    val inputField: EditText = EditText(context)
    var onNoteSubmitted: ((String) -> Unit)? = null

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        setPadding(16, 16, 16, 16)
        setupInputUI()
    }

    private fun setupInputUI() {
        // Zamonaviy input maydoni sozlamalari
        inputField.apply {
            hint = "Yangi eslatma yoki g'oya yozing..."
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            textSize = 16f
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(32, 32, 32, 32)
            gravity = Gravity.TOP or Gravity.START
            
            val params = LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                200
            )
            params.setMargins(0, 0, 0, 16)
            layoutParams = params
        }

        addView(inputField)
    }

    fun validateAndSubmit(): Boolean {
        val text = inputField.text.toString().trim()
        if (text.isNotEmpty()) {
            onNoteSubmitted?.invoke(text)
            inputField.setText("")
            return true
        } else {
            Toast.makeText(context, "Bro, bo'sh matn kiritib bo'lmaydi!", Toast.LENGTH_SHORT).show()
            return false
        }
    }
}