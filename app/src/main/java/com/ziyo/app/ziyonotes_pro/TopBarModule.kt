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







import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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

// --- ROOM DATABASE ---
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // Shaxsiy, Ish, O'qish, G'oya
    val audioPath: String? = null,
    val date: Long = System.currentTimeMillis()
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY date DESC")
    fun getAllNotes(): Flow<List<Note>>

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
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun insert(note: Note) = noteDao.insertNote(note)
    suspend fun delete(note: Note) = noteDao.deleteNote(note)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    val allNotes: Flow<List<Note>>

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allNotes = repository.allNotes
    }

    fun insert(note: Note) = viewModelScope.launch(Dispatchers.IO) { repository.insert(note) }
    fun delete(note: Note) = viewModelScope.launch(Dispatchers.IO) { repository.delete(note) }
}

// --- ADAPTER ---
class NotesAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextInputEditText = view.findViewById(R.id.tvNoteTitle) // Oddiy TextView o'rniga helper
        // Soddalik uchun to'g'ridan-to'g'ri View binding o'rniga oddiy find
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        // ViewHolder ichida View larni to'g'rilash
        val titleView = holder.itemView.findViewById<android.widget.TextView>(R.id.tvNoteTitle)
        val contentView = holder.itemView.findViewById<android.widget.TextView>(R.id.tvNoteContent)
        val dateView = holder.itemView.findViewById<android.widget.TextView>(R.id.tvNoteDate)
        val chipCategory = holder.itemView.findViewById<Chip>(R.id.chipCategory)
        val btnPlayAudio = holder.itemView.findViewById<MaterialButton>(R.id.btnPlayAudio)
        val btnDelete = holder.itemView.findViewById<View>(R.id.btnDelete)

        titleView.text = note.title
        contentView.text = note.content
        chipCategory.text = note.category
        
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        dateView.text = sdf.format(Date(note.date))

        if (note.audioPath != null) {
            btnPlayAudio.visibility = View.VISIBLE
            btnPlayAudio.setOnClickListener {
                try {
                    val mediaPlayer = MediaPlayer().apply {
                        setDataSource(note.audioPath)
                        prepare()
                        start()
                    }
                    Toast.makeText(it.context, "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(it.context, "Ovozni o'qib bo'lmadi", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            btnPlayAudio.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onNoteClick(note) }
        btnDelete.setOnClickListener { onDeleteClick(note) }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note) = oldItem == newItem
}

// --- ADD/EDIT BOTTOM SHEET ---
class AddNoteBottomSheet(private val onSave: (String, String, String, String?) -> Unit) : BottomSheetDialogFragment() {
    private var mediaRecorder: MediaRecorder? = null
    private var audioFilePath: String? = null
    private var isRecording = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.bottom_sheet_add_note, container, false)
        
        val etTitle = view.findViewById<TextInputEditText>(R.id.etTitle)
        val etContent = view.findViewById<TextInputEditText>(R.id.etContent)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSaveNote)
        val btnRecord = view.findViewById<MaterialButton>(R.id.btnRecordAudio)
        val chipGroup = view.findViewById<com.google.android.material.chip.ChipGroup>(R.id.chipGroupCategories)

        audioFilePath = "${requireContext().externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.3gp"

        btnRecord.setOnClickListener {
            if (!isRecording) {
                startRecording()
                btnRecord.text = "Yozishni to'xtatish"
                btnRecord.setIconResource(android.R.drawable.ic_media_pause)
                isRecording = true
            } else {
                stopRecording()
                btnRecord.text = "Ovozli eslatma yozish"
                btnRecord.setIconResource(android.R.drawable.ic_btn_speak_now)
                isRecording = false
                Toast.makeText(requireContext(), "Ovoz saqlandi!", Toast.LENGTH_SHORT).show()
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            
            val selectedChipId = chipGroup.checkedChipId
            val category = if (selectedChipId != View.NO_ID) {
                view.findViewById<Chip>(selectedChipId).text.toString()
            } else {
                "Shaxsiy"
            }

            if (title.isNotEmpty() && content.isNotEmpty()) {
                onSave(title, content, category, if (isRecording || audioFilePath != null) audioFilePath else null)
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Sarlavha va matn bo'sh bo'lmasligi kerak!", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun startRecording() {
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
        mediaRecorder?.apply {
            stop()
            release()
        }
        mediaRecorder = null
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NotesAdapter
    private var currentFilter = "Hammasi"

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Ovoz yozish uchun ruxsat kerak!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ruxsatni so'rash
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewNotes)
        val fabAdd = findViewById<ExtendedFloatingActionButton>(R.id.fabAddNote)
        val searchView = findViewById<TextInputEditText>(R.id.etSearch)
        val chipAll = findViewById<Chip>(R.id.chipAll)
        val chipPersonal = findViewById<Chip>(R.id.chipPersonal)
        val chipWork = findViewById<Chip>(R.id.chipWork)
        val chipStudy = findViewById<Chip>(R.id.chipStudy)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]
        
        adapter = NotesAdapter(
            onNoteClick = { note ->
                // O'zgartirish yoki ko'rish oynasi
                Toast.makeText(this, note.title, Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { note ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("O'chirish")
                    .setMessage("Haqiqatan ham bu eslatmani o'chirmoqchimisiz?")
                    .setPositiveButton("Ha") { _, _ -> viewModel.delete(note) }
                    .setNegativeButton("Yo'q", null)
                    .show()
            }
        )

        recyclerView.adapter = adapter

        lifecycleScope.launch {
            viewModel.allNotes.collect { notes ->
                filterAndSubmit(notes, searchView.text.toString(), currentFilter)
            }
        }

        searchView.addTextChangedListener { text ->
            lifecycleScope.launch {
                viewModel.allNotes.collect { notes ->
                    filterAndSubmit(notes, text.toString(), currentFilter)
                }
            }
        }

        val categoryChips = listOf(chipAll, chipPersonal, chipWork, chipStudy)
        categoryChips.forEach { chip ->
            chip.setOnClickListener {
                currentFilter = chip.text.toString()
                lifecycleScope.launch {
                    viewModel.allNotes.collect { notes ->
                        filterAndSubmit(notes, searchView.text.toString(), currentFilter)
                    }
                }
            }
        }

        fabAdd.setOnClickListener {
            val bottomSheet = AddNoteBottomSheet { title, content, category, audioPath ->
                viewModel.insert(Note(title = title, content = content, category = category, audioPath = audioPath))
                vibratePhone()
            }
            bottomSheet.show(supportFragmentManager, "AddNoteBottomSheet")
        }
    }

    private fun filterAndSubmit(notes: List<Note>, query: String, category: String) {
        val filtered = notes.filter { note ->
            val matchesQuery = note.title.contains(query, true) || note.content.contains(query, true)
            val matchesCategory = category == "Hammasi" || note.category == category
            matchesQuery && matchesCategory
        }
        adapter.submitList(filtered)
    }

    private fun vibratePhone() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }
}