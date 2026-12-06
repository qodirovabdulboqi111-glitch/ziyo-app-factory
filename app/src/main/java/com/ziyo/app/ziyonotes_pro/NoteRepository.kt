package com.ziyoprime.notesapp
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




import android.media.MediaPlayer

import android.speech.RecognizerIntent



import android.view.animation.OvershootInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.lifecycle.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.room.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// --- ROOM DATABASE ---
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String,
    val date: Long = System.currentTimeMillis()
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY date DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note)

    @Delete
    suspend fun delete(note: Note)
}

@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile private var INSTANCE: NoteDatabase? = null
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

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun insert(note: Note) = noteDao.insert(note)
    suspend fun delete(note: Note) = noteDao.delete(note)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    val allNotes: Flow<List<Note>>

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allNotes = repository.allNotes
    }

    fun insert(note: Note) = viewModelScope.launch { repository.insert(note) }
    fun delete(note: Note) = viewModelScope.launch { repository.delete(note) }
}

// --- SOUND UTILS ---
object SoundManager {
    fun playClick(context: Context) {
        try {
            val mp = MediaPlayer.create(context, android.R.) // fallback or system click
            mp?.start()
            mp?.setOnCompletionListener { it.release() }
        } catch (e: Exception) { }
    }
}

// --- ADAPTER ---
class NoteAdapter(private val onDelete: (Note) -> Unit) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.noteCard)
        val title: TextView = view.findViewById(R.id.noteTitle)
        val content: TextView = view.findViewById(R.id.noteContent)
        val category: TextView = view.findViewById(R.id.noteCategory)
        val date: TextView = view.findViewById(R.id.noteDate)
        val deleteBtn: ImageView = view.findViewById(R.id.noteDelete)
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note) = oldItem == newItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.title.text = note.title
        holder.content.text = note.content
        holder.category.text = "🏷️ ${note.category}"
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        holder.date.text = sdf.format(Date(note.date))

        // Animation
        holder.card.alpha = 0f
        holder.card.animate().alpha(1f).setDuration(300).start()

        holder.deleteBtn.setOnClickListener {
            SoundManager.playClick(it.context)
            onDelete(note)
        }
    }
}

// --- ADD/EDIT BOTTOM SHEET ---
class AddNoteBottomSheet(private val onSave: (String, String, String) -> Unit) : BottomSheetDialogFragment() {
    private val speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == AppCompatActivity.RESULT_OK) {
            val data = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            data?.get(0)?.let { spokenText ->
                contentInput.setText(contentInput.text.toString() + " " + spokenText)
            }
        }
    }

    private lateinit var contentInput: TextInputEditText

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_add_note, container, false)
        val titleInput = view.findViewById<TextInputEditText>(R.id.inputTitle)
        contentInput = view.findViewById<TextInputEditText>(R.id.inputContent)
        val categorySpinner = view.findViewById<Spinner>(R.id.spinnerCategory)
        val saveBtn = view.findViewById<Button>(R.id.btnSave)
        val micBtn = view.findViewById<ImageButton>(R.id.btnMic)

        val categories = arrayOf("Shaxsiy", "Ish", "O'qish", "Moliya", "G'oya")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        categorySpinner.adapter = adapter

        micBtn.setOnClickListener {
            SoundManager.playClick(requireContext())
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Gapiring, eslatma yozib olaman...")
            }
            try {
                speechLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ovozli kiritish qo'llab-quvvatlanmaydi", Toast.LENGTH_SHORT).show()
            }
        }

        saveBtn.setOnClickListener {
            SoundManager.playClick(requireContext())
            val title = titleInput.text.toString().trim()
            val content = contentInput.text.toString().trim()
            val category = categorySpinner.selectedItem.toString()

            if (title.isNotEmpty() && content.isNotEmpty()) {
                onSave(title, content, category)
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Barcha maydonlarni to'ldiring bro!", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {
    private val viewModel: NoteViewModel by lazy {
        ViewModelProvider(this)[NoteViewModel::class.java]
    }
    private lateinit var adapter: NoteAdapter
    private var allNotesList = listOf<Note>()
    private var currentFilter = "Barchasi"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // UI Initialization
        val recyclerView = findViewById<RecyclerView>(R.id.notesRecyclerView)
        val fab = findViewById<FloatingActionButton>(R.id.fabAdd)
        val searchInput = findViewById<EditText>(R.id.searchEditText)
        val themeSwitch = findViewById<Switch>(R.id.themeSwitch)
        val chipGroup = findViewById<LinearLayout>(R.id.chipGroupLayout)

        recyclerView.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        adapter = NoteAdapter { note -> viewModel.delete(note) }
        recyclerView.adapter = adapter

        // Theme Switch
        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            SoundManager.playClick(this)
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
        themeSwitch.isChecked = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES

        // LiveData Observe
        lifecycleScope.launch {
            viewModel.allNotes.collect { notes ->
                allNotesList = notes
                filterAndSearch(searchInput.text.toString())
            }
        }

        // Search
        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before, count) {
                filterAndSearch(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // Category Chips logic
        val categories = listOf("Barchasi", "Shaxsiy", "Ish", "O'qish", "Moliya", "G'oya")
        chipGroup.removeAllViews()
        for (cat in categories) {
            val btn = Button(this, null, android.R.attr.buttonStyleSmall).apply {
                text = cat
                isAllCaps = false
                setBackgroundColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                setTextColor(ContextCompat.getColor(context, android.R.color.white))
                setOnClickListener {
                    SoundManager.playClick(context)
                    currentFilter = cat
                    filterAndSearch(searchInput.text.toString())
                }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(8, 0, 8, 0) }
            chipGroup.addView(btn, params)
        }

        // FAB Animation & Click
        fab.scaleX = 0f
        fab.scaleY = 0f
        fab.animate().scaleX(1f).scaleY(1f).setDuration(500)
            .setInterpolator(OvershootInterpolator()).start()

        fab.setOnClickListener {
            SoundManager.playClick(this)
            val sheet = AddNoteBottomSheet { title, content, category ->
                viewModel.insert(Note(title = title, content = content, category = category))
                Toast.makeText(this, "Eslatma saqlandi bro! 🚀", Toast.LENGTH_SHORT).show()
            }
            sheet.show(supportFragmentManager, "AddNoteSheet")
        }
    }

    private fun filterAndSearch(query: String) {
        val filtered = allNotesList.filter { note ->
            val matchesCategory = currentFilter == "Barchasi" || note.category.equals(currentFilter, ignoreCase = true)
            val matchesSearch = note.title.contains(query, ignoreCase = true) || note.content.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
        adapter.submitList(filtered)
    }
}