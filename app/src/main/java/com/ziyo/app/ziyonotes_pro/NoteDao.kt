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


import android.Manifest


import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder





import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- ROOM DATABASE & ENTITY ---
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
    fun getAllNotes(): LiveData<List<Note>>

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
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    val allNotes: LiveData<List<Note>>

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allNotes = repository.allNotes
    }

    fun insert(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(note)
    }

    fun delete(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(note)
    }
}

// --- ADAPTER ---
class NotesAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit,
    private val onPlayAudio: (String) -> Unit
) : ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: android.widget.TextView = view.findViewById(R.id.tvTitle)
        val tvContent: android.widget.TextView = view.findViewById(R.id.tvContent)
        val tvCategory: Chip = view.findViewById(R.id.chipCategory)
        val tvDate: android.widget.TextView = view.findViewById(R.id.tvDate)
        val btnPlay: MaterialButton = view.findViewById(R.id.btnPlayAudio)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.tvTitle.text = note.title
        holder.tvContent.text = note.content
        holder.tvCategory.text = note.category
        
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        holder.tvDate.text = sdf.format(Date(note.timestamp))

        if (!note.audioPath.isNullOrEmpty()) {
            holder.btnPlay.visibility = View.VISIBLE
            holder.btnPlay.setOnClickListener { onPlayAudio(note.audioPath) }
        } else {
            holder.btnPlay.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onNoteClick(note) }
        holder.btnDelete.setOnClickListener { onDeleteClick(note) }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NotesAdapter
    private var currentCategoryFilter: String = "Barchasi"
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFilePath: String? = null
    private var isRecording = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Ovozli eslatma uchun mikrofon ruxsati kerak!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        setContentView(R.layout.activity_main)

        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        setupUI()
        observeData()
    }

    private fun setupUI() {
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewNotes)
        val fabAdd = findViewById<ExtendedFloatingActionButton>(R.id.fabAddNote)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupCategories)
        val searchView = findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView)

        adapter = NotesAdapter(
            onNoteClick = { note -> showNoteDialog(note) },
            onDeleteClick = { note -> viewModel.delete(note) },
            onPlayAudio = { path -> playAudio(path) }
        )

        recyclerView.adapter = adapter
        recyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)

        fabAdd.setOnClickListener { showNoteDialog(null) }

        chipGroup.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            currentCategoryFilter = chip?.text?.toString() ?: "Barchasi"
            filterNotes(searchView.query.toString())
        }

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterNotes(query ?: "")
                return true
            }

            override fun onQueryTextNewText(newText: String?): Boolean {
                filterNotes(newText ?: "")
                return true
            }
        })
    }

    private fun observeData() {
        viewModel.allNotes.observe(this) { notes ->
            adapter.submitList(notes)
        }
    }

    private fun filterNotes(query: String) {
        val currentList = viewModel.allNotes.value ?: return
        val filtered = currentList.filter { note ->
            val matchesCategory = currentCategoryFilter == "Barchasi" || note.category == currentCategoryFilter
            val matchesQuery = note.title.contains(query, true) || note.content.contains(query, true)
            matchesCategory && matchesQuery
        }
        adapter.submitList(filtered)
    }

    private fun showNoteDialog(noteToEdit: Note?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_note, null)
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTitle)
        val etContent = dialogView.findViewById<TextInputEditText>(R.id.etContent)
        val chipGroup = dialogView.findViewById<ChipGroup>(R.id.chipGroupCategoryDialog)
        val btnRecord = dialogView.findViewById<MaterialButton>(R.id.btnRecordAudio)

        audioFilePath = noteToEdit?.audioPath

        if (noteToEdit != null) {
            etTitle.setText(noteToEdit.title)
            etContent.setText(noteToEdit.content)
            when (noteToEdit.category) {
                "Ish" -> chipGroup.check(R.id.chipWork)
                "O'qish" -> chipGroup.check(R.id.chipStudy)
                "Moliya" -> chipGroup.check(R.id.chipFinance)
                else -> chipGroup.check(R.id.chipPersonal)
            }
        }

        btnRecord.setOnClickListener {
            if (!isRecording) {
                startRecording()
                btnRecord.text = "To'xtatish (Yozilmoqda...)"
                btnRecord.setIconResource(android.R.drawable.ic_media_pause)
                isRecording = true
            } else {
                stopRecording()
                btnRecord.text = "Ovozli eslatma yozish"
                btnRecord.setIconResource(android.R.drawable.ic_btn_speak_now)
                isRecording = false
                Toast.makeText(this, "Ovoz saqlandi!", Toast.LENGTH_SHORT).show()
            }
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (noteToEdit == null) "Yangi Eslatma" else "Eslatmani Tahrirlash")
            .setView(dialogView)
            .setPositiveButton("Saqlash") { _, _ ->
                val title = etTitle.text.toString().trim()
                val content = etContent.text.toString().trim()
                val selectedChipId = chipGroup.checkedChipId
                val category = when (selectedChipId) {
                    R.id.chipWork -> "Ish"
                    R.id.chipStudy -> "O'qish"
                    R.id.chipFinance -> "Moliya"
                    else -> "Shaxsiy"
                }

                if (title.isNotEmpty() || content.isNotEmpty()) {
                    val newNote = Note(
                        id = noteToEdit?.id ?: 0,
                        title = if (title.isEmpty()) "Nomsiz eslatma" else title,
                        content = content,
                        category = category,
                        audioPath = audioFilePath,
                        timestamp = System.currentTimeMillis()
                    )
                    viewModel.insert(newNote)
                    Snackbar.make(findViewById(R.id.recyclerViewNotes), "Muvaffaqiyatli saqlandi, bro!", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun startRecording() {
        val audioFile = File(externalCacheDir, "audio_${System.currentTimeMillis()}.3gp")
        audioFilePath = audioFile.absolutePath
        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFilePath)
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

    private fun playAudio(path: String) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
            Toast.makeText(this, "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Ovozni o'qib bo'lmadi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaRecorder?.release()
    }
}