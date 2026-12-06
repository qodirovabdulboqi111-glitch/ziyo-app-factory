package com.ziyo.app.ziyonotes_pro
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








import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import androidx.core.view.setPadding

class NoteDetailScreenModule : BaseScreenModule() {

    private lateinit var titleInput: AppCompatEditText
    private lateinit var contentInput: AppCompatEditText
    private lateinit var saveButton: AppCompatButton
    private lateinit var deleteButton: AppCompatButton
    
    private var currentNoteId: Long = -1L

    override fun onCreateView(context: android.content.Context): android.view.View {
        currentNoteId = arguments?.getLong("NOTE_ID", -1L) ?: -1L

        val rootLayout = LinearLayout(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0F172A.toInt()) // Deep Dark Slate
            setPadding(48)
        }

        val headerText = AppCompatTextView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 32 }
            text = if (currentNoteId == -1L) "✨ Yangi Qayd" else "📝 Qaydni Tahrirlash"
            textSize = 24f
            setTextColor(0xFFF8FAFC.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        rootLayout.addView(headerText)

        val scrollView = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val scrollContent = LinearLayout(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.VERTICAL
        }

        titleInput = AppCompatEditText(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
            hint = "Qayd sarlavhasi..."
            setHintTextColor(0xFF64748B.toInt())
            setTextColor(0xFFF8FAFC.toInt())
            textSize = 18f
            setPadding(32, 32, 32, 32)
            background = ContextCompat.getDrawable(context, android.R.drawable.editbox_background_normal)
        }
        scrollContent.addView(titleInput)

        contentInput = AppCompatEditText(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                400
            ).apply { bottomMargin = 24 }
            hint = "Bu yerga o'z fikrlaringizni yozing..."
            setHintTextColor(0xFF64748B.toInt())
            setTextColor(0xFFF8FAFC.toInt())
            textSize = 16f
            gravity = Gravity.TOP or Gravity.START
            setPadding(32, 32, 32, 32)
            background = ContextCompat.getDrawable(context, android.R.drawable.editbox_background_normal)
        }
        scrollContent.addView(contentInput)

        saveButton = AppCompatButton(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                120
            ).apply { bottomMargin = 16 }
            text = "Saqlash"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
            setBackgroundColor(0xFF6366F1.toInt()) // Indigo Primary
            setOnClickListener { saveNote() }
        }
        scrollContent.addView(saveButton)

        if (currentNoteId != -1L) {
            deleteButton = AppCompatButton(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    120
                )
                text = "O'chirish"
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 16f
                setBackgroundColor(0xFFEF4444.toInt()) // Red Danger
                setOnClickListener { deleteNote() }
            }
            scrollContent.addView(deleteButton)
        }

        scrollView.addView(scrollContent)
        rootLayout.addView(scrollView)

        if (currentNoteId != -1L) {
            loadNoteData()
        }

        return rootLayout
    }

    private fun loadNoteData() {
        val note = DatabaseHelper.getInstance(requireContext()).getNoteById(currentNoteId)
        note?.let {
            titleInput.setText(it.title)
            contentInput.setText(it.content)
        }
    }

    private fun saveNote() {
        val title = titleInput.text.toString().trim()
        val content = contentInput.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Sarlavha bo'sh bo'lishi mumkin emas, bro!", Toast.LENGTH_SHORT).show()
            return
        }

        val db = DatabaseHelper.getInstance(requireContext())
        if (currentNoteId == -1L) {
            val newNote = NoteModel(
                id = System.currentTimeMillis(),
                title = title,
                content = content,
                timestamp = System.currentTimeMillis(),
                category = "Umumiy"
            )
            db.insertNote(newNote)
            Toast.makeText(requireContext(), "Qayd muvaffaqiyatli saqlandi!", Toast.LENGTH_SHORT).show()
        } else {
            val updatedNote = NoteModel(
                id = currentNoteId,
                title = title,
                content = content,
                timestamp = System.currentTimeMillis(),
                category = "Umumiy"
            )
            db.updateNote(updatedNote)
            Toast.makeText(requireContext(), "Qayd yangilandi!", Toast.LENGTH_SHORT).show()
        }
        
        requireActivity().onBackPressedDispatcher.onBackPressed()
    }

    private fun deleteNote() {
        if (currentNoteId != -1L) {
            DatabaseHelper.getInstance(requireContext()).deleteNote(currentNoteId)
            Toast.makeText(requireContext(), "Qayd o'chirib yuborildi!", Toast.LENGTH_SHORT).show()
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }
}