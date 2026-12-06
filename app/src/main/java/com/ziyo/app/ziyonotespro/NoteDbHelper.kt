package uz.ziyoprime.ziyonotes
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*





import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper


import android.text.Editable
import android.text.TextWatcher






import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

    val id: Long,
    val title: String,
    val content: String,
    val timestamp: String
)


class NoteAdapter(
    private var notes: List<Note>,
    private val onItemClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.titleTextView.text = note.title
        holder.titleTextView.textSize = 18f
        holder.titleTextView.setTextColor(Color.parseColor("#1F2937"))
        
        holder.contentTextView.text = "${note.timestamp}\n${note.content}"
        holder.contentTextView.textSize = 14f
        holder.contentTextView.setTextColor(Color.parseColor("#4B5563"))
        
        holder.itemView.setOnClickListener { onItemClick(note) }
    }

    override fun getItemCount(): Int = notes.size

    fun updateData(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}

