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



import android.view.animation.OvershootInterpolator


import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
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
    fun getAllNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE category = :category ORDER BY timestamp DESC")
    fun getNotesByCategory(category: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchNotes(query: String): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note)

    @Delete
    suspend fun delete(note: Note)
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
                    "ziyo_prime_notes_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- REPOSITORY & VIEWMODEL ---

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()

    fun getNotesByCategory(category: String): Flow<List<Note>> = noteDao.getNotesByCategory(category)
    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)

    suspend fun insert(note: Note) = noteDao.insert(note)
    suspend fun delete(note: Note) = noteDao.delete(note)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    private val _currentFilter = MutableStateFlow<FilterType>(FilterType.All)

    val notes: LiveData<List<Note>>

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        
        notes = _currentFilter.flatMapLatest { filter ->
            when (filter) {
                is FilterType.All -> repository.allNotes
                is FilterType.Category -> repository.getNotesByCategory(filter.name)
                is FilterType.Search -> repository.searchNotes(filter.query)
            }
        }.flowOn(Dispatchers.IO).asLiveData()
    }

    fun setFilter(filter: FilterType) {
        _currentFilter.value = filter
    }

    fun insert(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(note)
    }

    fun delete(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(note)
    }
}

sealed class FilterType {
    object All : FilterType()
    data class Category(val name: String) : FilterType()
    data class Search(val query: String) : FilterType()
}

// --- ADAPTER ---

class NoteAdapter(private val onDeleteClick: (Note) -> Unit) :
    ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        // Custom UI programmatic styling for Material You
        val container = LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(16, 12, 16, 12) }
            background = ContextCompat.getDrawable(parent.context, android.R.drawable.dialog_holo_light_frame)
        }
        
        val title = MaterialTextView(parent.context).apply {
            textSize = 18f
            setTextColor(ContextCompat.getColor(parent.context, android.R.color.primary_text_light))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val content = MaterialTextView(parent.context).apply {
            textSize = 14f
            setPadding(0, 8, 0, 0)
            setTextColor(ContextCompat.getColor(parent.context, android.R.color.secondary_text_light))
        }
        val meta = MaterialTextView(parent.context).apply {
            textSize = 12f
            setPadding(0, 12, 0, 0)
            setTextColor(ContextCompat.getColor(parent.context, android.R.color.holo_blue_dark))
        }

        container.addView(title)
        container.addView(content)
        container.addView(meta)

        return NoteViewHolder(container, title, content, meta, onDeleteClick)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class NoteViewHolder(
        private val container: View,
        private val titleView: MaterialTextView,
        private val contentView: MaterialTextView,
        private val metaView: MaterialTextView,
        private val onDeleteClick: (Note) -> Unit
    ) : RecyclerView.ViewHolder(container) {
        fun bind(note: Note) {
            titleView.text = note.title
            contentView.text = note.content
            val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))
            metaView.text = "[${note.category}] • $date ${if (note.audioPath != null) "  Ovozli" else ""}"
            
            container.setOnLongClickListener {
                onDeleteClick(note)
                true
            }
        }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note) = oldItem == newItem
    }
}

// --- ADD NOTE BOTTOM SHEET ---

class AddNoteBottomSheet(private val onSave: (Note) -> Unit) : BottomSheetDialogFragment() {
    private var audioPath: String? = null
    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val titleInput = TextInputLayout(requireContext()).apply {
            hint = "Sarlavha"
            addView(TextInputEditText(context))
        }
        val contentInput = TextInputLayout(requireContext()).apply {
            hint = "Eslatma matni..."
            setPadding(0, 24, 0, 24)
            addView(TextInputEditText(context).apply { height = 300 })
        }

        val chipGroup = ChipGroup(requireContext()).apply {
            isSingleSelection = true
            setPadding(0, 0, 0, 24)
            val categories = listOf("Shaxsiy", "Ish", "O'qish", "Moliya")
            categories.forEachIndexed { index, cat ->
                addView(Chip(context).apply {
                    text = cat
                    isCheckable = true
                    if (index == 0) isChecked = true
                })
            }
        }

        val recordBtn = MaterialButton(requireContext()).apply {
            text = "🎙️ Ovozli yozish"
            setOnClickListener {
                if (!isRecording) {
                    startRecording()
                    text = "⏹️ To'xtatish"
                    isRecording = true
                } else {
                    stopRecording()
                    text = "🎙️ Yozildi!"
                    isRecording = false
                }
            }
        }

        val saveBtn = MaterialButton(requireContext()).apply {
            text = "Saqlash"
            setPadding(0, 24, 0, 24)
            setOnClickListener {
                val t = (titleInput.editText as TextInputEditText).text.toString()
                val c = (contentInput.editText as TextInputEditText).text.toString()
                val selectedChipId = chipGroup.checkedChipId
                val selectedChip = chipGroup.findViewById<Chip>(selectedChipId)
                val cat = selectedChip?.text?.toString() ?: "Shaxsiy"

                if (t.isNotBlank() || c.isNotBlank()) {
                    onSave(Note(title = t.ifBlank { "Nomsiz" }, content = c, category = cat, audioPath = audioPath))
                    dismiss()
                }
            }
        }

        root.addView(titleInput)
        root.addView(contentInput)
        root.addView(chipGroup)
        root.addView(recordBtn)
        root.addView(saveBtn)

        return root
    }

    private fun startRecording() {
        val audioFile = File(requireContext().externalCacheDir, "audio_${System.currentTimeMillis()}.3gp")
        audioPath = audioFile.absolutePath
        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioPath)
            try {
                prepare()
                start()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

// --- MAIN ACTIVITY ---

class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NoteAdapter

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            // Permission denied handling silently
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        
        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundColor(ContextCompat.getColor(context, android.R.color.background_light))
        }

        // Search Bar
        val searchBox = TextInputEditText(this).apply {
            hint = "🔍 Qidirish..."
            addTextChangedListener { text ->
                viewModel.setFilter(FilterType.Search(text.toString()))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(32, 32, 32, 16) }
        }
        rootLayout.addView(searchBox)

        // Categories Filter Chips
        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            setPadding(32, 0, 32, 16)
            val filters = listOf("Barchasi", "Shaxsiy", "Ish", "O'qish", "Moliya")
            filters.forEachIndexed { index, fName ->
                addView(Chip(context).apply {
                    text = fName
                    isCheckable = true
                    if (index == 0) isChecked = true
                    setOnCheckedChangeListener { _, checked ->
                        if (checked) {
                            if (fName == "Barchasi") viewModel.setFilter(FilterType.All)
                            else viewModel.setFilter(FilterType.Category(fName))
                        }
                    }
                })
            }
        }
        rootLayout.addView(chipGroup)

        // RecyclerView Frame
        val frameLayout = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
            )
        }

        val recyclerView = RecyclerView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        }

        adapter = NoteAdapter { note ->
            viewModel.delete(note)
        }
        recyclerView.adapter = adapter
        frameLayout.addView(recyclerView)

        // FAB
        val fab = FloatingActionButton(this).apply {
            setImageResource(android.R.drawable.ic_input_add}
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = android.view.Gravity.BOTTOM or android.view.Gravity.END
                setMargins(48, 48, 48, 48)
            }
            setOnClickListener {
                val sheet = AddNoteBottomSheet { newNote ->
                    viewModel.insert(newNote)
                }
                sheet.show(supportFragmentManager, "AddNoteSheet")
            }
            // Silliq animatsiya
            scaleX = 0f
            scaleY = 0f
            animate().scaleX(1f).scaleY(1f).setInterpolator(OvershootInterpolator()).setDuration(400).start()
        }
        frameLayout.addView(fab)

        rootLayout.addView(frameLayout)
        setContentView(rootLayout)

        // LiveData Observer
        viewModel.notes.observe(this) { notes ->
            adapter.submitList(notes)
        }
    }
})