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


import android.text.TextUtils
import android.util.Patterns
import java.util.regex.Pattern

object ValidatorModule {

    private const val MIN_NOTE_LENGTH = 1
    private const val MAX_NOTE_LENGTH = 1000
    private val TITLE_PATTERN: Pattern = Pattern.compile("^[a-zA-Z0-9а-яА-ЯўғқҳЎҒҚҲ\\s.,!?()-]{1,100}$")

    fun validateNoteContent(content: String?): ValidationResult {
        if (content == null) {
            return ValidationResult(false, "Eslatma matni bo'sh bo'lishi mumkin emas, bro!")
        }
        
        val trimmed = content.trim()
        
        if (trimmed.length < MIN_NOTE_LENGTH) {
            return ValidationResult(false, "Eslatma juda qisqa. Hech bo'lmasa 1 ta belgi yoz!")
        }
        
        if (trimmed.length > MAX_NOTE_LENGTH) {
            return ValidationResult(false, "Eslatma hajmi juda katta! Maksimal 1000 ta belgi ruxsat etiladi.")
        }
        
        if (containsOnlySpaces(trimmed)) {
            return ValidationResult(false, "Faqat bo'shliqlardan iborat matnni saqlab bo'lmaydi.")
        }
        
        return ValidationResult(true, "Hammasi joyida, mukammal!")
    }

    fun validateTitle(title: String?): ValidationResult {
        if (title.isNullOrBlank()) {
            return ValidationResult(false, "Sarlavha bo'sh bo'lmasligi kerak.")
        }
        
        val matcher = TITLE_PATTERN.matcher(title.trim())
        if (!matcher.matches()) {
            return ValidationResult(false, "Sarlavhada taqiqlangan maxsus belgilar mavjud.")
        }
        
        return ValidationResult(true, "Sarlavha to'g'ri kiritildi.")
    }

    fun sanitizeInput(input: String?): String {
        if (input.isNullOrEmpty()) return ""
        
        val noHtml = input.replace(Regex("<[^>]*>"), "")
        val escaped = noHtml.replace("'", "''").replace(";", "")
        
        return escaped.trim()
    }

    fun isValidEmail(email: String?): Boolean {
        return !email.isNullOrEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun containsOnlySpaces(str: String): Boolean {
        for (element in str) {
            if (!element.isWhitespace()) {
                return false
            }
        }
        return true
    }

    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String
    )
}