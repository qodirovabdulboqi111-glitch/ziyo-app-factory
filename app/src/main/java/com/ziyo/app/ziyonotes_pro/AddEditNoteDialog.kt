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
import android.media.MediaRecorder

import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer




import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- ROOM DATABASE ---
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // "Shaxsiy", "Ish", "O'qish", "Moliya"
    val audioPath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): kotlinx.coroutines.flow.Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)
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

// --- REPOSITORY & VIEWMODEL ---
class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: kotlinx.coroutines.flow.Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun insert(note: Note) = noteDao.insertNote(note)
    suspend fun delete(note: Note) = noteDao.deleteNote(note)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NoteRepository(NoteDatabase.getDatabase(application).noteDao())
    
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("Barchasi")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<Note>> = combine(_searchQuery, _selectedCategory, repository.allNotes) { query, category, list ->
        list.filter { note ->
            val matchesQuery = note.title.contains(query, true) || note.content.contains(query, true)
            val matchesCategory = category == "Barchasi" || note.category == category
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setCategory(category: String) { _selectedCategory.value = category }

    fun addNote(title: String, content: String, category: String, audioPath: String?) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(Note(title = title, content = content, category = category, audioPath = audioPath))
    }

    fun deleteNote(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(note)
        note.audioPath?.let { File(it).delete() }
    }
}

// --- ADAPTER ---
class NoteAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: android.widget.TextView = view.findViewById(android.R.id.text1)
        val subtitle: android.widget.TextView = view.findViewById(android.R.id.text2)
        val categoryChip: Chip = view.findViewById(R.id.chipCategory)
        val btnDelete: View = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.title.text = note.title
        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))
        holder.subtitle.text = "${note.content}\n$dateStr" + if(note.audioPath != null) " 🎤 [Ovozli]" else ""
        holder.categoryChip.text = note.category
        
        holder.itemView.setOnClickListener { onNoteClick(note) }
        holder.btnDelete.setOnClickListener { onDeleteClick(note) }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note) = oldItem == newItem
    }
}

// --- ADD/EDIT BOTTOM SHEET ---
class AddNoteBottomSheet(private val onSave: (String, String, String, String?) -> Unit) : BottomSheetDialogFragment() {
    private var mediaRecorder: MediaRecorder? = null
    private var audioFilePath: String? = null
    private var isRecording = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.sheet_add_note, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val etTitle = view.findViewById<TextInputEditText>(R.id.etTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etContent)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupCategories)
        val btnRecord = view.findViewById<MaterialButton>(R.id.btnRecordAudio)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSaveNote)

        btnRecord.setOnClickListener {
            if (!isRecording) {
                audioFilePath = "${requireContext().externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.3gp"
                mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                    setOutputFile(audioFilePath)
                    try {
                        prepare()
                        start()
                        isRecording = true
                        btnRecord.text = "Tugatish ⏹"
                        btnRecord.setIconResource(android.R.drawable.ic_media_pause)
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                }
            } else {
                mediaRecorder?.apply {
                    stop()
                    release()
                }
                mediaRecorder = null
                isRecording = false
                btnRecord.text = "Ovozli eslatma yozilgan ✅"
                Toast.makeText(requireContext(), "Audio saqlandi!", Toast.LENGTH_SHORT).show()
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            val selectedChipId = chipGroup.checkedChipId
            val category = if (selectedChipId != View.NO_ID) view.findViewById<Chip>(selectedChipId).text.toString() else "Shaxsiy"

            if (title.isNotEmpty()) {
                onSave(title, content, category, audioFilePath)
                dismiss()
            } else {
                etTitle.error = "Sarlavha bo'sh bo'lmasin!"
            }
        }
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NoteAdapter
    private var mediaPlayer: MediaPlayer? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) Toast.makeText(this, "Mikrofondan foydalanishga ruxsat berilmadi!", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val fab = findViewById<FloatingActionButton>(R.id.fabAdd)
        val searchView = findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView)
        val chipGroupFilter = findViewById<ChipGroup>(R.id.chipGroupFilter)
        val btnTheme = findViewById<MaterialButton>(R.id.btnThemeToggle)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        adapter = NoteAdapter(
            onNoteClick = { note ->
                note.audioPath?.let { path ->
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer().apply {
                        setDataSource(path)
                        prepare()
                        start()
                    }
                    Toast.makeText(this, "Audio ijro etilmoqda...", Toast.LENGTH_SHORT).show()
                } ?: Toast.makeText(this, note.content, Toast.LENGTH_LONG).show()
            },
            onDeleteClick = { note ->
                viewModel.deleteNote(note)
                Toast.makeText(this, "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
            }
        )

        recyclerView.adapter = adapter

        viewModel.notes.observe(this) { notes ->
            adapter.submitList(notes)
        }

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = true
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText.orEmpty())
                return true
            }
        })

        chipGroupFilter.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            val category = chip?.text?.toString() ?: "Barchasi"
            viewModel.setCategory(category)
        }

        fab.setOnClickListener {
            AddNoteBottomSheet { title, content, category, audioPath ->
                viewModel.addNote(title, content, category, audioPath)
                Toast.makeText(this, "Muvaffaqiyatli saqlandi, bro!", Toast.LENGTH_SHORT).show()
            }.show(supportFragmentManager, "AddNote")
        }

        btnTheme.setOnClickListener {
            val isDark = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
            AppCompatDelegate.setDefaultNightMode(
                if (isDark) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}