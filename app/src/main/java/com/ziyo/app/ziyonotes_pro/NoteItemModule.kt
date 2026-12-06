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
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- DATA LAYER (ROOM DATABASE) ---

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // "Shaxsiy", "Ish", "O'qish", "Moliya"
    val timestamp: Long = System.currentTimeMillis(),
    val audioPath: String? = null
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
    suspend fun insertNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)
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

    suspend fun insert(note: Note) = noteDao.insertNote(note)
    suspend fun delete(note: Note) = noteDao.deleteNote(note)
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

class NoteAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit,
    private val onPlayAudio: (String) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        // Custom root container style for Material You
        val container = android.widget.LinearLayout(parent.context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(16, 8, 16, 8) }
            background = ContextCompat.getDrawable(context, android.R.drawable.dialog_holo_light_frame)
        }
        return NoteViewHolder(container, onNoteClick, onDeleteClick, onPlayAudio)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class NoteViewHolder(
        private val container: android.widget.LinearLayout,
        private val onNoteClick: (Note) -> Unit,
        private val onDeleteClick: (Note) -> Unit,
        private val onPlayAudio: (String) -> Unit
    ) : RecyclerView.ViewHolder(container) {

        private val titleView = MaterialTextView(container.context).apply {
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, android.R.color.primary_text_light))
        }
        private val contentView = MaterialTextView(container.context).apply {
            textSize = 14f
            setPadding(0, 8, 0, 8)
            setTextColor(ContextCompat.getColor(context, android.R.color.secondary_text_light))
        }
        private val infoView = MaterialTextView(container.context).apply {
            textSize = 12f
            setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
        }

        init {
            container.addView(titleView)
            container.addView(contentView)
            container.addView(infoView)
        }

        fun bind(note: Note) {
            titleView.text = "${note.title} [${note.category}]"
            contentView.text = note.content
            val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))
            infoView.text = dateStr + if (note.audioPath != null) " 🎤 Ovozli eslatma" else ""

            container.setOnClickListener { onNoteClick(note) }
            container.setOnLongClickListener {
                onDeleteClick(note)
                true
            }
        }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
}

// --- MAIN ACTIVITY ---

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NoteAdapter
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFilePath: String? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.RECORD_AUDIO] == true) {
            Toast.makeText(this, "Mikrofon ruxsati berildi!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

        // UI Generation Programmatically for Zero XML dependency
        val rootLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Search Bar
        val searchInput = TextInputEditText(this).apply {
            hint = "Ziyo Prime qidiruv..."
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val query = s.toString()
                    if (query.isNotEmpty()) {
                        viewModel.setFilter(FilterType.Search(query))
                    } else {
                        viewModel.setFilter(FilterType.All)
                    }
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        rootLayout.addView(searchInput)

        // Categories Chips
        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            setPadding(0, 16, 0, 16)
        }
        val categories = listOf("Barchasi", "Shaxsiy", "Ish", "O'qish", "Moliya")
        categories.forEachIndexed { index, cat ->
            val chip = Chip(this).apply {
                text = cat
                isCheckable = true
                isChecked = index == 0
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        if (cat == "Barchasi") viewModel.setFilter(FilterType.All)
                        else viewModel.setFilter(FilterType.Category(cat))
                    }
                }
            }
            chipGroup.addView(chip)
        }
        rootLayout.addView(chipGroup)

        // RecyclerView for Notes
        val recyclerView = RecyclerView(this).apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@MainActivity)
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f
            )
        }
        rootLayout.addView(recyclerView)

        // FAB for Adding Note
        val fab = ExtendedFloatingActionButton(this).apply {
            text = "+ Yangi Eslatma"
            setOnClickListener { showAddNoteDialog() }
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = android.view.Gravity.END
                setMargins(0, 16, 0, 0)
            }
        }
        rootLayout.addView(fab)

        setContentView(rootLayout)

        // ViewModel init
        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        adapter = NoteAdapter(
            onNoteClick = { note -> showNoteDetailsDialog(note) },
            onDeleteClick = { note -> viewModel.delete(note); Toast.makeText(this, "O'chirildi", Toast.LENGTH_SHORT).show() },
            onPlayAudio = { path -> playAudio(path) }
        )
        recyclerView.adapter = adapter

        viewModel.notes.observe(this) { notes ->
            adapter.submitList(notes)
        }

        // Check Permissions
        requestPermissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
    }

    private fun showAddNoteDialog() {
        val dialogView = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val titleInput = TextInputEditText(this).apply { hint = "Sarlavha" }
        val contentInput = TextInputEditText(this).apply { hint = "Matn yoki eslatma tafsiloti..." }
        
        val categorySpinner = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                arrayOf("Shaxsiy", "Ish", "O'qish", "Moliya")
            )
        }

        val recordButton = MaterialButton(this).apply {
            text = "🎤 Ovozli eslatma yozish"
            setOnClickListener {
                if (audioFilePath == null) {
                    startRecording()
                    text = "⏹ Yozishni to'xtatish"
                } else {
                    stopRecording()
                    text = "🎤 Ovoz yozildi (Qayta yozish)"
                }
            }
        }

        dialogView.addView(titleInput)
        dialogView.addView(contentInput)
        dialogView.addView(categorySpinner)
        dialogView.addView(recordButton)

        MaterialAlertDialogBuilder(this)
            .setTitle("Ziyo Prime: Yangi Eslatma")
            .setView(dialogView)
            .setPositiveButton("Saqlash") { _, _ ->
                val title = titleInput.text.toString().trim()
                val content = contentInput.text.toString().trim()
                val category = categorySpinner.selectedItem.toString()

                if (title.isNotEmpty() || content.isNotEmpty()) {
                    val note = Note(
                        title = if (title.isEmpty()) "Eslatma" else title,
                        content = content,
                        category = category,
                        audioPath = audioFilePath
                    )
                    viewModel.insert(note)
                    audioFilePath = null // Reset
                    Toast.makeText(this, "Mukammal saqlandi!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Ma'lumot kiritilmadi!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun showNoteDetailsDialog(note: Note) {
        val details = "Sarlavha: ${note.title}\nKategoriya: ${note.category}\nSana: ${SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))}\n\nMatn:\n${note.content}"
        
        val builder = MaterialAlertDialogBuilder(this)
            .setTitle("Eslatma Tafsiloti")
            .setMessage(details)
            .setPositiveButton("Yopish", null)

        if (note.audioPath != null) {
            builder.setNeutralButton("🔊 Ovozni tinglash") { _, _ ->
                playAudio(note.audioPath)
            }
        }
        builder.show()
    }

    private fun startRecording() {
        audioFilePath = "${externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.3gp"
        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFilePath)
            try {
                prepare()
                start()
                Toast.makeText(this@MainActivity, "Yozish boshlandi...", Toast.LENGTH_SHORT).show()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    private fun stopRecording() {
        mediaRecorder?.apply {
            stop()
            release()
        }
        mediaRecorder = null
        Toast.makeText(this, "Ovoz saqlandi!", Toast.LENGTH_SHORT).show()
    }

    private fun playAudio(path: String) {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(path)
                prepare()
                start()
                Toast.makeText(this@MainActivity, "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaRecorder?.release()
        mediaPlayer?.release()
    }
}