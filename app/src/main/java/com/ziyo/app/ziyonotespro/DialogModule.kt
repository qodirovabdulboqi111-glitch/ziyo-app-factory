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













class DialogModule(private val context: Context, private val onNoteEdited: () -> Unit) {

    fun showEditDeleteDialog(position: Int, currentNote: String, noteList: MutableList<String>, saveAction: () -> Unit) {
        val dialogView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(48, 48, 48, 48)
        }

        val titleView = TextView(context).apply {
            text = "ESLATмани BOSHQARISH"
            setTextColor(Color.parseColor("#00E676"))
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        dialogView.addView(titleView)

        val inputEdit = EditText(context).apply {
            // Vaqt tamg'asini olib tashlab, faqat matnni tahrirlashga berish
            val cleanText = if (currentNote.contains("\n[")) currentNote.substringBefore("\n[") else currentNote
            setText(cleanText)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#757575"))
            setBackgroundColor(Color.parseColor("#2D2D2D"))
            setPadding(32, 32, 32, 32)
            textSize = 16f
        }
        dialogView.addView(inputEdit)

        val buttonLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(0, 32, 0, 0)
        }

        val btnDelete = TextView(context).apply {
            text = " O'CHIRISH "
            setTextColor(Color.parseColor("#FF5252"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(16, 16, 16, 16)
        }

        val btnSave = TextView(context).apply {
            text = " SAQLASH "
            setTextColor(Color.parseColor("#00E676"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(32, 16, 16, 16)
        }

        buttonLayout.addView(btnDelete)
        buttonLayout.addView(btnSave)
        dialogView.addView(buttonLayout)

        val dialog = AlertDialog.Builder(context, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar)
            .setView(dialogView)
            .create()

        btnDelete.setOnClickListener {
            if (position >= 0 && position < noteList.size) {
                noteList.removeAt(position)
                saveAction()
                onNoteEdited()
                Toast.makeText(context, "Eslatma o'chirildi, bro!", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val newText = inputEdit.text.toString().trim()
            if (newText.isNotEmpty()) {
                val timeStamp = android.text.format.DateFormat.format("dd.MM.yyyy HH:mm", java.util.Date()).toString()
                val updatedNote = "$newText\n[$timeStamp]"
                if (position >= 0 && position < noteList.size) {
                    noteList[position] = updatedNote
                    saveAction()
                    onNoteEdited()
                    Toast.makeText(context, "Muvaffaqiyatli yangilandi!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Matn bo'sh bo'lishi mumkin emas!", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }
}