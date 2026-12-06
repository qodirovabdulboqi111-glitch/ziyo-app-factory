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









import java.util.ArrayList

class AdapterModule(context: Context, private val notesList: ArrayList<String>) : ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, notesList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent)
        val textView = view.findViewById<TextView>(android.R.id.text1)

        textView.setTextColor(Color.WHITE)
        textView.textSize = 16f
        textView.setPadding(24, 24, 24, 24)
        textView.gravity = Gravity.CENTER_VERTICAL
        
        view.setBackgroundColor(Color.parseColor("#1E1E1E"))
        
        val params = ViewGroup.MarginLayoutParams(view.layoutParams ?: ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        params.setMargins(0, 8, 0, 8)
        view.layoutParams = params

        return view
    }

    fun updateData(newNotes: List<String>) {
        notesList.clear()
        notesList.addAll(newNotes)
        notifyDataSetChanged()
    }
}