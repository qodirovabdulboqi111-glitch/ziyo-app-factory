package uz.ziyoprime.ziyonotes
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




import android.content.res.Configuration







import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

// --- ROOM DATABASE (Model & DAO) ---

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String,
    val priorityColor: Int, // 0: Qizil, 1: Sariq, 2: Yashil, 3: Ko'k
    val date: String
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): LiveData<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%'")
    fun searchNotes(query: String): LiveData<List<Note>>
}

@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: NoteDatabase? = null

        fun getDatabase(context: Context): NoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoteDatabase::class.java,
                    "ziyo_notes_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- REPOSITORY & VIEWMODEL ---

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: LiveData<List<Note>> = noteDao.getAllNotes()

    suspend fun insert(note: Note) {
        noteDao.insertNote(note)
    }

    suspend fun delete(note: Note) {
        noteDao.deleteNote(note)
    }

    fun search(query: String): LiveData<List<Note>> {
        return noteDao.searchNotes(query)
    }
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    val allNotes: LiveData<List<Note>>

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allNotes = repository.allNotes
    }

    fun insert(note: Note) = CoroutineScope(Dispatchers.IO).launch {
        repository.insert(note)
    }

    fun delete(note: Note) = CoroutineScope(Dispatchers.IO).launch {
        repository.delete(note)
    }

    fun search(query: String): LiveData<List<Note>> {
        return repository.search(query)
    }
}

// --- ADAPTER ---

class NoteAdapter(private val onDeleteClick: (Note) -> Unit) :
    ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: MaterialCardView = itemView.findViewById(R.id.noteCard)
        val title: TextView = itemView.findViewById(R.id.noteTitle)
        val content: TextView = itemView.findViewById(R.id.noteContent)
        val category: TextView = itemView.findViewById(R.id.noteCategory)
        val date: TextView = itemView.findViewById(R.id.noteDate)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.title.text = note.title
        holder.content.text = note.content
        holder.category.text = note.category
        holder.date.text = note.date

        // Ranglar palitrasi
        val cardColor = when (note.priorityColor) {
            0 -> Color.parseColor("#FFCDD2") // Qizil (Muhim)
            1 -> Color.parseColor("#FFF9C4") // Sariq (O'rta)
            2 -> Color.parseColor("#C8E6C9") // Yashil (Oddiy)
            else -> Color.parseColor("#BBDEFB") // Ko'k (Reja)
        }
        holder.card.setCardBackgroundColor(cardColor)
        holder.btnDelete.setOnClickListener { onDeleteClick(note) }
    }
}

// --- UI ACTIVITY ---

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        setContentView(createUILayout())

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        adapter = NoteAdapter { note -> viewModel.delete(note) }
        recyclerView.adapter = adapter

        viewModel.allNotes.observe(this) { notes ->
            adapter.submitList(notes)
        }

        findViewById<ExtendedFloatingActionButton>(R.id.fabAdd).setOnClickListener {
            showAddNoteDialog()
        }

        findViewById<TextInputEditText>(R.id.etSearch).addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val query = s.toString()
                if (query.isNotEmpty()) {
                    viewModel.search(query).observe(this@MainActivity) { notes ->
                        adapter.submitList(notes)
                    }
                } else {
                    viewModel.allNotes.observe(this@MainActivity) { notes ->
                        adapter.submitList(notes)
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun showAddNoteDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_note, null)
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etDialogTitle)
        val etContent = dialogView.findViewById<TextInputEditText>(R.id.etDialogContent)
        val etCategory = dialogView.findViewById<TextInputEditText>(R.id.etDialogCategory)

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Yangi Eslatma")
            .setView(dialogView)
            .setPositiveButton("Saqlash") { _, _ ->
                val title = etTitle.text.toString().ifEmpty { "Nomsiz" }
                val content = etContent.text.toString().ifEmpty { "Matn yo'q" }
                val category = etCategory.text.toString().ifEmpty { "Umumiy" }
                val randomColor = Random().nextInt(4)
                val dateStr = android.text.format.DateFormat.format("dd-MM-yyyy HH:mm", java.util.Date()).toString()

                val newNote = Note(
                    title = title,
                    content = content,
                    category = category,
                    priorityColor = randomColor,
                    date = dateStr
                )
                viewModel.insert(newNote)
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun createUILayout(): View {
        val root = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#121212"))
        }
        return root
    }
}