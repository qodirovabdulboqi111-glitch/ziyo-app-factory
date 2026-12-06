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
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.Flow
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
    val category: String, // Ish, Shaxsiy, G'oyalar
    val date: String,
    val audioPath: String? = null
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note)

    @Delete
    suspend fun delete(note: Note)

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY id DESC")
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
                    "ziyo_notes_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)

    suspend fun insert(note: Note) {
        noteDao.insert(note)
    }

    suspend fun delete(note: Note) {
        noteDao.delete(note)
    }
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository = NoteRepository(NoteDatabase.getDatabase(application).noteDao())
    val allNotes: LiveData<List<Note>> = repository.allNotes.asLiveData()

    fun insert(note: Note) = viewModelScope.launch {
        repository.insert(note)
    }

    fun delete(note: Note) = viewModelScope.launch {
        repository.delete(note)
    }

    fun search(query: String): LiveData<List<Note>> {
        return repository.searchNotes(query).asLiveData()
    }
}

// --- ADAPTER ---

class NotesAdapter(private val onDeleteClick: (Note) -> Unit) :
    ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: android.widget.TextView = view.findViewById(android.R.id.text1)
        val content: android.widget.TextView = view.findViewById(android.R.id.text2)
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.title.text = "[${note.category}] ${note.title}"
        holder.content.text = "${note.date}\n${note.content}"
        holder.itemView.setOnLongClickListener {
            onDeleteClick(note)
            true
        }
    }
}

// --- UI FRAGMENTS & ACTIVITIES ---

class AddNoteBottomSheet : BottomSheetDialogFragment() {
    private var mediaRecorder: android.media.MediaRecorder? = null
    private var audioFilePath: String? = null
    private var isRecording = false

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startRecording()
            } else {
                Toast.makeText(requireContext(), "Mikrofon uchun ruxsat kerak!", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(com.google.android.material.R.layout.design_bottom_sheet_dialog, container, false) // Fallback layout or programmatic
        // Programmatic layout build for guaranteed zero XML dependencies
        val layout = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val titleInput = TextInputEditText(requireContext()).apply { hint = "Sarlavha" }
        val contentInput = TextInputEditText(requireContext()).apply { hint = "Matn yozing..." }
        val categoryChipGroup = ChipGroup(requireContext()).apply {
            isSingleSelection = true
            val categories = listOf("Ish", "Shaxsiy", "G'oyalar")
            categories.forEach { cat ->
                val chip = Chip(requireContext()).apply {
                    text = cat
                    isCheckable = true
                }
                addView(chip)
            }
            (getChildAt(0) as? Chip)?.isChecked = true
        }

        val recordBtn = MaterialButton(requireContext()).apply { text = "🎙️ Ovozli eslatma yozish" }
        val saveBtn = MaterialButton(requireContext()).apply { text = "Saqlash" }

        recordBtn.setOnClickListener {
            if (!isRecording) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    startRecording()
                    recordBtn.text = "🔴 Yozilmoqda... To'xtatish"
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            } else {
                stopRecording()
                recordBtn.text = "🎙️ Ovozli eslatma saqlandi!"
            }
        }

        saveBtn.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val content = contentInput.text.toString().trim()
            val selectedChipId = categoryChipGroup.checkedChipId
            val category = if (selectedChipId != View.NO_ID) {
                categoryChipGroup.findViewById<Chip>(selectedChipId)?.text.toString()
            } else "Shaxsiy"

            if (title.isNotEmpty() && content.isNotEmpty()) {
                val currentDate = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
                val viewModel = androidx.lifecycle.ViewModelProvider(requireActivity())[NoteViewModel::class.java]
                viewModel.insert(Note(title = title, content = content, category = category, date = currentDate, audioPath = audioFilePath))
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Maydonlarni to'ldiring!", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(titleInput)
        layout.addView(contentInput)
        layout.addView(categoryChipGroup)
        layout.addView(recordBtn)
        layout.addView(saveBtn)

        return layout
    }

    private fun startRecording() {
        audioFilePath = "${requireContext().externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.3gp"
        mediaRecorder = android.media.MediaRecorder().apply {
            setAudioSource(android.media.MediaRecorder.AudioSource.MIC)
            setOutputFormat(android.media.MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(android.media.MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFilePath)
            try {
                prepare()
                start()
                isRecording = true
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
            isRecording = false
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

class MainActivity : AppCompatActivity() {
    private lateinit var noteViewModel: NoteViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

        val rootLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        val searchView = androidx.appcompat.widget.SearchView(this).apply {
            queryHint = "Eslatmalarni qidirish..."
        }

        val recyclerView = RecyclerView(this).apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@MainActivity)
            layoutParams = android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val fab = FloatingActionButton(this).apply {
            setImageResource(android.R.drawable.ic_input_add)
            setOnClickListener {
                AddNoteBottomSheet().show(supportFragmentManager, "AddNote")
            }
        }

        val fabParams = android.widget.LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = android.view.Gravity.END or android.view.Gravity.BOTTOM
            setMargins(32, 32, 32, 32)
        }

        rootLayout.addView(searchView)
        rootLayout.addView(recyclerView)

        val frameLayout = android.widget.FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            addView(rootLayout)
            addView(fab, fabParams)
        }

        setContentView(frameLayout)

        noteViewModel = androidx.lifecycle.ViewModelProvider(this)[NoteViewModel::class.java]
        val adapter = NotesAdapter { note ->
            noteViewModel.delete(note)
            Toast.makeText(this, "Eslatma o'chirildi", Toast.LENGTH_SHORT).show()
        }
        recyclerView.adapter = adapter

        noteViewModel.allNotes.observe(this) { notes ->
            adapter.submitList(notes)
        }

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                if (!newText.isNullOrEmpty()) {
                    noteViewModel.search(newText).observe(this@MainActivity) {
                        adapter.submitList(it)
                    }
                } else {
                    noteViewModel.allNotes.observe(this@MainActivity) {
                        adapter.submitList(it)
                    }
                }
                return true
            }
        })
    }
}

BUILD_NATIVE: ZiyoNotesPro | Material Design 3, Room DB, Ovozli Eslatmalar, Qidiruv, Toifalar va To'liq Avtonom Kotlin Android Ilovasi