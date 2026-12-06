package com.ziyoprime.ziyonotespro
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
import android.content.res.Configuration
import android.media.MediaPlayer
import android.media.MediaRecorder






import android.view.animation.DecelerateInterpolator

import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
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

// --- DATABASE & MODELS ---

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // Ish, Shaxsiy, G'oyalar
    val date: String,
    val audioPath: String? = null,
    val isPinned: Boolean = false
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, id DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note)

    @Delete
    suspend fun delete(note: Note)

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%'")
    fun searchNotes(query: String): Flow<List<Note>>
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

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun insert(note: Note) = noteDao.insert(note)
    suspend fun delete(note: Note) = noteDao.delete(note)
    fun search(query: String): Flow<List<Note>> = noteDao.searchNotes(query)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    val allNotes: LiveData<List<Note>>

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allNotes = repository.allNotes.asLiveData()
    }

    fun insert(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(note)
    }

    fun delete(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(note)
    }
}

// --- ADAPTER ---

class NotesAdapter(private val onDeleteClick: (Note) -> Unit, private val onAudioPlay: (String) -> Unit) :
    ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: android.widget.TextView = view.findViewById(R.id.tvTitle)
        val content: android.widget.TextView = view.findViewById(R.id.tvContent)
        val category: Chip = view.findViewById(R.id.chipCategory)
        val date: android.widget.TextView = view.findViewById(R.id.tvDate)
        val btnDelete: View = view.findViewById(R.id.btnDelete)
        val btnPlayAudio: MaterialButton = view.findViewById(R.id.btnPlayAudio)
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

        if (!note.audioPath.isNullOrEmpty()) {
            holder.btnPlayAudio.visibility = View.VISIBLE
            holder.btnPlayAudio.setOnClickListener { onAudioPlay(note.audioPath) }
        } else {
            holder.btnPlayAudio.visibility = View.GONE
        }

        holder.btnDelete.setOnClickListener { onDeleteClick(note) }
        
        // Animatsiya
        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).setInterpolator(DecelerateInterpolator()).start()
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
}

// --- ADD/EDIT BOTTOM SHEET ---

class AddNoteBottomSheet(private val onSave: (Note) -> Unit) : BottomSheetDialogFragment() {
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

        audioFilePath = "${requireContext().externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.3gp"

        btnRecord.setOnClickListener {
            if (!isRecording) {
                startRecording()
                btnRecord.text = "Ovoz yozilmoqda... (To'xtatish)"
                btnRecord.setIconResource(android.R.drawable.ic_media_pause)
                isRecording = true
            } else {
                stopRecording()
                btnRecord.text = "Ovozli eslatma saqlandi ✅"
                btnRecord.setIconResource(android.R.drawable.ic_btn_speak_now)
                isRecording = false
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()
            val selectedChipId = chipGroup.checkedChipId
            val category = when (selectedChipId) {
                R.id.chipWork -> "Ish"
                R.id.chipPersonal -> "Shaxsiy"
                else -> "G'oyalar"
            }

            if (title.isEmpty() && content.isEmpty()) {
                Toast.makeText(requireContext(), "Sarlavha yoki matn kiriting!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val note = Note(
                title = if (title.isEmpty()) "Nomsiz eslatma" else title,
                content = content,
                category = category,
                date = dateFormat.format(Date()),
                audioPath = if (File(audioFilePath ?: "").exists() && isRecording.not() && audioFilePath != null) audioFilePath else null
            )

            onSave(note)
            dismiss()
        }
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

// --- MAIN FRAGMENT ---

class MainNotesFragment : Fragment() {
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var adapter: NotesAdapter
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_main_notes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewNotes)
        val fabAdd = view.findViewById<ExtendedFloatingActionButton>(R.id.fabAddNote)
        val btnThemeToggle = view.findViewById<MaterialButton>(R.id.btnThemeToggle)
        val emptyState = view.findViewById<View>(R.id.emptyStateLayout)

        adapter = NotesAdapter(
            onDeleteClick = { note ->
                viewModel.delete(note)
                vibratePhone()
                Toast.makeText(requireContext(), "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
            },
            onAudioPlay = { path ->
                playAudio(path)
            }
        )

        recyclerView.adapter = adapter

        viewModel.allNotes.observe(viewLifecycleOwner) { notes ->
            adapter.submitList(notes)
            if (notes.isEmpty()) {
                emptyState.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyState.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }
        }

        fabAdd.setOnClickListener {
            val sheet = AddNoteBottomSheet { newNote ->
                viewModel.insert(newNote)
                vibratePhone()
                Toast.makeText(requireContext(), "Muvaffaqiyatli saqlandi! 🚀", Toast.LENGTH_SHORT).show()
            }
            sheet.show(parentFragmentManager, "AddNoteSheet")
        }

        btnThemeToggle.setOnClickListener {
            val currentMode = AppCompatDelegate.getDefaultNightMode()
            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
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
            Toast.makeText(requireContext(), "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Ovozni ochishda xatolik!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun vibratePhone() {
        val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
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