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

class ListModule(context: Context, resource: Int, objects: ArrayList<String>) : ArrayAdapter<String>(context, resource, objects) {

    private val items: ArrayList<String> = objects

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent)
        val textView = view.findViewById<TextView>(android.R.id.text1)
        
        textView.setTextColor(Color.parseColor("#FFFFFF"))
        textView.textSize = 16f
        textView.setPadding(24, 24, 24, 24)
        
        if (position % 2 == 0) {
            view.setBackgroundColor(Color.parseColor("#1E1E1E"))
        } else {
            view.setBackgroundColor(Color.parseColor("#252525"))
        }
        
        return view
    }

    fun updateNotes(newNotes: ArrayList<String>) {
        items.clear()
        items.addAll(newNotes)
        notifyDataSetChanged()
    }

    fun getNoteItem(position: Int): String {
        return items[position]
    }

    fun removeNoteItem(position: Int) {
        if (position >= 0 && position < items.size) {
            items.removeAt(position)
            notifyDataSetChanged()
        }
    }
}