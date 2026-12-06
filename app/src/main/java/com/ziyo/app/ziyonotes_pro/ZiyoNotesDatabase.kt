package uz.ziyoprime.notes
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


import android.Manifest


import android.content.pm.PackageManager
import android.media.MediaPlayer

import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer




import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

// --- ROOM DATABASE & ENTITY ---

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // "Shaxsiy", "Ish", "O'qish", "Moliya"
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE category = :category ORDER BY timestamp DESC")
    fun getNotesByCategory(category: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)
}

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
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
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    fun search(query: String) = noteDao.searchNotes(query)
    fun getByCategory(cat: String) = noteDao.getNotesByCategory(cat)
    suspend fun insert(note: NoteEntity) = noteDao.insertNote(note)
    suspend fun delete(note: NoteEntity) = noteDao.deleteNote(note)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NoteRepository(NoteDatabase.getDatabase(application).noteDao())
    val allNotes: Flow<List<NoteEntity>> = repository.allNotes

    fun searchNotes(query: String) = repository.search(query)
    fun getByCategory(category: String) = repository.getByCategory(category)

    fun insert(note: NoteEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(note)
    }

    fun delete(note: NoteEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(note)
    }
}

// --- ADAPTER ---

class NoteAdapter(private val onDelete: (NoteEntity) -> Unit) :
    ListAdapter<NoteEntity, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: android.widget.TextView = view.findViewById(R.id.noteTitle)
        val content: android.widget.TextView = view.findViewById(R.id.noteContent)
        val category: Chip = view.findViewById(R.id.noteCategoryChip)
        val date: android.widget.TextView = view.findViewById(R.id.noteDate)
        val deleteBtn: android.widget.ImageButton = view.findViewById(R.id.deleteBtn)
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
        holder.date.text = android.text.format.DateFormat.format("dd.MM.yyyy HH:mm", Date(note.timestamp))
        holder.deleteBtn.setOnClickListener { onDelete(note) }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<NoteEntity>() {
        override fun areItemsTheSame(oldItem: NoteEntity, newItem: NoteEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: NoteEntity, newItem: NoteEntity) = oldItem == newItem
    }
}

// --- ADD NOTE BOTTOM SHEET (WITH VOICE RECOGNITION) ---

class AddNoteBottomSheet : BottomSheetDialogFragment() {
    private val viewModel: NoteViewModel by lazy {
        ViewModelProvider(requireActivity())[NoteViewModel::class.java]
    }
    private lateinit var speechRecognizer: SpeechRecognizer
    private var isListening = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) startVoiceInput()
        else Toast.makeText(requireContext(), "Mikrofon ruxsati berilmadi!", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_note, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val titleInput = view.findViewById<TextInputEditText>(R.id.inputTitle)
        val contentInput = view.findViewById<TextInputEditText>(R.id.inputContent)
        val categoryGroup = view.findViewById<ChipGroup>(R.id.categoryChipGroup)
        val saveBtn = view.findViewById<MaterialButton>(R.id.saveNoteBtn)
        val voiceBtn = view.findViewById<MaterialButton>(R.id.voiceInputBtn)

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext())
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val currentText = contentInput.text.toString()
                    contentInput.setText(if (currentText.isEmpty()) matches[0] else "$currentText ${matches[0]}")
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        voiceBtn.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startVoiceInput()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

        saveBtn.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val content = contentInput.text.toString().trim()
            val selectedChipId = categoryGroup.checkedChipId
            val category = if (selectedChipId != View.ID_NULL) {
                view.findViewById<Chip>(selectedChipId).text.toString()
            } else "Shaxsiy"

            if (title.isNotEmpty() && content.isNotEmpty()) {
                viewModel.insert(NoteEntity(title = title, content = content, category = category))
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Sarlavha va matn bo'sh bo'lmasin, bro!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Gapiring, yozib olaman...")
        }
        speechRecognizer.startListening(intent)
        isListening = true
        Toast.makeText(requireContext(), "Tinglayapman...", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer.destroy()
    }
}

// --- MAIN FRAGMENT ---

class MainNotesFragment : Fragment() {
    private val viewModel: NoteViewModel by lazy {
        ViewModelProvider(requireActivity())[NoteViewModel::class.java]
    }
    private lateinit var adapter: NoteAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.LayoutInflater.inflate(R.layout.fragment_main_notes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.notesRecyclerView)
        val searchView = view.findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView)
        val fab = view.findViewById<ExtendedFloatingActionButton>(R.id.addNoteFab)
        val filterGroup = view.findViewById<ChipGroup>(R.id.filterChipGroup)
        val themeSwitch = view.findViewById<com.google.android.material.materialswitch.MaterialSwitch>(R.id.themeSwitch)

        adapter = NoteAdapter { note -> viewModel.delete(note) }
        recyclerView.layoutManager = androidx.recyclerview.widget.StaggeredGridLayoutManager(2, androidx.recyclerview.widget.StaggeredGridLayoutManager.VERTICAL)
        recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allNotes.collect { notes ->
                adapter.submitList(notes)
            }
        }

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = true
            override fun onQueryTextChange(newText: String?): Boolean {
                if (!newText.isNullOrEmpty()) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        viewModel.searchNotes(newText).collect { adapter.submitList(it) }
                    }
                } else {
                    viewLifecycleOwner.lifecycleScope.launch {
                        viewModel.allNotes.collect { adapter.submitList(it) }
                    }
                }
                return true
            }
        })

        filterGroup.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            if (chip != null) {
                val category = chip.text.toString()
                if (category == "Barchasi") {
                    viewLifecycleOwner.lifecycleScope.launch {
                        viewModel.allNotes.collect { adapter.submitList(it) }
                    }
                } else {
                    viewLifecycleOwner.lifecycleScope.launch {
                        viewModel.getByCategory(category).collect { adapter.submitList(it) }
                    }
                }
            }
        }

        fab.setOnClickListener {
            AddNoteBottomSheet().show(parentFragmentManager, "AddNoteBottomSheet")
        }

        themeSwitch.isChecked = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }
}

// --- ACTIVITY ---

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, MainNotesFragment())
                .commit()
        }
    }
}