package com.ziyoprime.dailynotes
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




import android.view.animation.OvershootInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- ROOM DATABASE & ENTITY ---
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String,
    val date: Long,
    val audioPath: String? = null
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY date DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Delete
    suspend fun deleteNote(note: NoteEntity)
}

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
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
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    suspend fun insert(note: NoteEntity) = noteDao.insertNote(note)
    suspend fun delete(note: NoteEntity) = noteDao.deleteNote(note)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    val allNotes: Flow<List<NoteEntity>>

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allNotes = repository.allNotes
    }

    fun insert(note: NoteEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(note)
    }

    fun delete(note: NoteEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(note)
    }
}

// --- ADAPTER ---
class NoteAdapter(
    private val onNoteClick: (NoteEntity) -> Unit,
    private val onDeleteClick: (NoteEntity) -> Unit,
    private val onPlayAudio: (String) -> Unit
) : ListAdapter<NoteEntity, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvContent: TextView = view.findViewById(R.id.tvContent)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val chipCategory: Chip = view.findViewById(R.id.chipCategory)
        val btnPlayAudio: ImageButton = view.findViewById(R.id.btnPlayAudio)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.tvTitle.text = note.title
        holder.tvContent.text = note.content
        holder.chipCategory.text = note.category
        holder.tvDate.text = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(note.date))

        if (!note.audioPath.isNullOrEmpty()) {
            holder.btnPlayAudio.visibility = View.VISIBLE
            holder.btnPlayAudio.setOnClickListener { onPlayAudio(note.audioPath) }
        } else {
            holder.btnPlayAudio.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onNoteClick(note) }
        holder.btnDelete.setOnClickListener { onDeleteClick(note) }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<NoteEntity>() {
    override fun areItemsTheSame(oldItem: NoteEntity, newItem: Item) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: NoteEntity, newItem: Item) = oldItem == newItem
}

// --- ADD NOTE BOTTOM SHEET ---
class AddNoteBottomSheet(private val onSave: (String, String, String, String?) -> Unit) : BottomSheetDialogFragment() {
    private var audioFilePath: String? = null
    private var mediaPlayer: MediaPlayer? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var isRecordingAudio = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) startVoiceInput()
        else Toast.makeText(requireContext(), "Mikrofon ruxsati berilmadi!", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.bottom_sheet_add_note, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val etTitle = view.findViewById<TextInputEditText>(R.id.etTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etContent)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupCategories)
        val btnVoice = view.findViewById<ImageButton>(R.id.btnVoiceInput)
        val btnSave = view.findViewById<Button>(R.id.btnSaveNote)

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext())

        btnVoice.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startVoiceInput()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

        btnSave.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            val checkedChipId = chipGroup.checkedChipId
            val category = if (checkedChipId != View.NO_ID) view.findViewById<Chip>(checkedChipId).text.toString() else "Umumiy"

            if (title.isNotEmpty() || content.isNotEmpty()) {
                onSave(title.ifEmpty { "Eslatma" }, content, category, audioFilePath)
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Maydonlarni to'ldiring!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Gapiring, Ziyo Prime eshitmoqda...")
        }

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Toast.makeText(requireContext(), "Eshitilmoqda...", Toast.LENGTH_SHORT).show()
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                Toast.makeText(requireContext(), "Xatolik yuz berdi", Toast.LENGTH_SHORT).show()
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val etContent = view?.findViewById<TextInputEditText>(R.id.etContent)
                    etContent?.setText(matches[0])
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer?.startListening(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        speechRecognizer?.destroy()
        mediaPlayer?.release()
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NoteAdapter
    private var allNotesList: List<NoteEntity> = emptyList()
    private var currentFilter: String = "Barchasi"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewNotes)
        val searchView = findViewById<SearchView>(R.id.searchView)
        val fabAdd = findViewById<ExtendedFloatingActionButton>(R.id.fabAddNote)
        val chipGroupFilter = findViewById<ChipGroup>(R.id.chipGroupFilter)
        val btnThemeToggle = findViewById<ImageButton>(R.id.btnThemeToggle)

        adapter = NoteAdapter(
            onNoteClick = { note ->
                // Tafsilotlarni ko'rsatish yoki tahrirlash
                Toast.makeText(this, note.title, Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { note ->
                viewModel.delete(note)
                Toast.makeText(this, "O'chirildi", Toast.LENGTH_SHORT).show()
            },
            onPlayAudio = { path ->
                playAudio(path)
            }
        )

        recyclerView.adapter = adapter

        lifecycleScope.launch {
            viewModel.allNotes.collect { notes ->
                allNotesList = notes
                filterAndSearchNotes(searchView.query.toString())
            }
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterAndSearchNotes(newText ?: "")
                return true
            }
        })

        chipGroupFilter.setOnCheckedChangeListener { _, checkedId ->
            val chip = findViewById<Chip>(checkedId)
            currentFilter = chip?.text?.toString() ?: "Barchasi"
            filterAndSearchNotes(searchView.query.toString())
        }

        fabAdd.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            val bottomSheet = AddNoteBottomSheet { title, content, category, audioPath ->
                val newNote = NoteEntity(title = title, content = content, category = category, date = System.currentTimeMillis(), audioPath = audioPath)
                viewModel.insert(newNote)
            }
            bottomSheet.show(supportFragmentManager, "AddNoteBottomSheet")
        }

        btnThemeToggle.setOnClickListener {
            val isDark = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
            if (isDark) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }
    }

    private fun filterAndSearchNotes(query: String) {
        val filtered = allNotesList.filter { note ->
            val matchesCategory = currentFilter == "Barchasi" || note.category.equals(currentFilter, ignoreCase = true)
            val matchesSearch = note.title.contains(query, ignoreCase = true) || note.content.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
        adapter.submitList(filtered)
    }

    private fun playAudio(path: String) {
        try {
            MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
        } catch (e: IOException) {
            Toast.makeText(this, "Ovozni o'qib bo'lmadi", Toast.LENGTH_SHORT).show()
        }
    }
}