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



import android.view.animation.DecelerateInterpolator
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- ROOM DATABASE & ENTITY ---

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val category: String, // "Shaxsiy", "Ish", "O'qish", "Moliya", "G'oya"
    val timestamp: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val audioPath: String? = null,
    val colorRes: Int = 0
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, timestamp DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("UPDATE notes SET isPinned = :isPinned WHERE id = :noteId")
    suspend fun updatePin(noteId: Long, isPinned: Boolean)
}

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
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
    suspend fun insert(note: NoteEntity) = noteDao.insert(note)
    suspend fun delete(note: NoteEntity) = noteDao.delete(note)
    suspend fun updatePin(id: Long, isPinned: Boolean) = noteDao.updatePin(id, isPinned)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository = NoteRepository(AppDatabase.getDatabase(application).noteDao())
    val allNotes: StateFlow<List<NoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("Barchasi")

    val filteredNotes = combine(allNotes, searchQuery, selectedCategory) { notes, query, category ->
        notes.filter { note ->
            val matchesQuery = note.title.contains(query, true) || note.content.contains(query, true)
            val matchesCategory = category == "Barchasi" || note.category == category
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun insert(note: NoteEntity) = viewModelScope.launch(Dispatchers.IO) { repository.insert(note) }
    fun delete(note: NoteEntity) = viewModelScope.launch(Dispatchers.IO) { repository.delete(note) }
    fun togglePin(id: Long, currentPin: Boolean) = viewModelScope.launch(Dispatchers.IO) { repository.updatePin(id, !currentPin) }
}

// --- ADAPTER ---

class NoteAdapter(
    private val onPinClick: (NoteEntity) -> Unit,
    private val onDeleteClick: (NoteEntity) -> Unit,
    private val onAudioClick: (String) -> Unit,
    private val onItemClick: (NoteEntity) -> Unit
) : ListAdapter<NoteEntity, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvNoteTitle)
        val content: TextView = view.findViewById(R.id.tvNoteContent)
        val category: TextView = view.findViewById(R.id.tvNoteCategory)
        val date: TextView = view.findViewById(R.id.tvNoteDate)
        val btnPin: ImageButton = view.findViewById(R.id.btnPin)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
        val btnPlayAudio: Button = view.findViewById(R.id.btnPlayAudio)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val frame = LinearLayout(parent.context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(24, 12, 24, 12) }
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
            setBackgroundColor(0xFF1E1E2E.toInt())
            elevation = 8f
        }
        
        // Bu yerda kod orqali UI elementlarini mukammal yig'amiz
        val topLayout = LinearLayout(parent.context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        
        val tvCategory = TextView(parent.context).apply {
            id = R.id.tvNoteCategory
            textSize = 12f
            setTextColor(0xFF89B4FA.toInt())
            setPadding(12, 4, 12, 4)
        }
        
        val spacer = View(parent.context).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        
        val btnPin = ImageButton(parent.context).apply {
            id = R.id.btnPin
            setBackgroundColor(0x00000000)
            setImageResource(android.R.drawable.ic_menu_agenda)
        }
        
        val btnDelete = ImageButton(parent.context).apply {
            id = R.id.btnDelete
            setBackgroundColor(0x00000000)
            setImageResource(android.R.drawable.ic_menu_delete)
        }
        
        topLayout.addView(tvCategory)
        topLayout.addView(spacer)
        topLayout.addView(btnPin)
        topLayout.addView(btnDelete)

        val tvTitle = TextView(parent.context).apply {
            id = R.id.tvNoteTitle
            textSize = 18f
            setTextColor(0xFFCDD6F4.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 16, 0, 8)
        }

        val tvContent = TextView(parent.context).apply {
            id = R.id.tvNoteContent
            textSize = 14f
            setTextColor(0xFFA6ADC8.toInt())
            maxLines = 4
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        val btnPlayAudio = Button(parent.context).apply {
            id = R.id.btnPlayAudio
            text = "Ovozli eslatmani tinglash 🎙️"
            textSize = 12f
            visibility = View.GONE
            setBackgroundColor(0xFF313244.toInt())
            setTextColor(0xFFF38BA8.toInt())
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 16
            }
        }

        val tvDate = TextView(parent.context).apply {
            id = R.id.tvNoteDate
            textSize = 10f
            setTextColor(0xFF6C7086.toInt())
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 12
            }
            gravity = Gravity.END
        }

        frame.addView(topLayout)
        frame.addView(tvTitle)
        frame.addView(tvContent)
        frame.addView(btnPlayAudio)
        frame.addView(tvDate)

        return NoteViewHolder(frame)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.title.text = note.title
        holder.content.text = note.content
        holder.category.text = "#${note.category}"
        
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        holder.date.text = sdf.format(Date(note.timestamp))

        holder.btnPin.setImageResource(if (note.isPinned) android.R.drawable.star_on else android.R.drawable.star_off)
        
        if (!note.audioPath.isNullOrEmpty()) {
            holder.btnPlayAudio.visibility = View.VISIBLE
            holder.btnPlayAudio.setOnClickListener { onAudioClick(note.audioPath) }
        } else {
            holder.btnPlayAudio.visibility = View.GONE
        }

        holder.btnPin.setOnClickListener { onPinClick(note) }
        holder.btnDelete.setOnClickListener { onDeleteClick(note) }
        holder.view.setOnClickListener { onItemClick(note) }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<NoteEntity>() {
    override fun areItemsTheSame(oldItem: NoteEntity, newItem: NoteEntity) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: NoteEntity, newItem: NoteEntity) = oldItem == newItem
}

// --- MAIN ACTIVITY ---

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NoteAdapter
    
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPalyer: MediaPlayer? = null
    private var audioFilePath: String = ""
    private var isRecording = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(this, "Ruxsat berildi, yozishni boshlang!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Mikrofondan foydalanish uchun ruxsat kerak!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        
        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]
        
        // Asosiy UI Root Layout
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF11111B.toInt())
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }

        // Header / Toolbar
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 32, 32, 16)
            gravity = Gravity.CENTER_VERTICAL
        }
        
        val tvAppTitle = TextView(this).apply {
            text = "ZIYO PRIME NOTES ⚡"
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(0xFFFAB387.toInt())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        
        val btnTheme = Button(this).apply {
            text = "💡"
            setBackgroundColor(0xFF313244.toInt())
            setOnClickListener {
                val current = AppCompatDelegate.getDefaultNightMode()
                if (current == AppCompatDelegate.MODE_NIGHT_YES) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                }
            }
        }
        headerLayout.addView(tvAppTitle)
        headerLayout.addView(btnTheme)
        rootLayout.addView(headerLayout)

        // Search bar
        val searchInput = EditText(this).apply {
            hint = "Qidiruv (Matn bo'yicha)... 🔍"
            setPadding(32, 24, 32, 24)
            setTextColor(0xFFCDD6F4.toInt())
            setHintTextColor(0xFF6C7086.toInt())
            setBackgroundColor(0xFF181825.toInt())
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(24, 0, 24, 16)
            }
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before, count) {
                    viewModel.searchQuery.value = s.toString()
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        rootLayout.addView(searchInput)

        // Categories Filter Chips
        val categories = listOf("Barchasi", "Shaxsiy", "Ish", "O'qish", "Moliya", "G'oya")
        val chipLayout = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(24, 0, 24, 16)
        }
        val chipContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        
        for (cat in categories) {
            val chip = Button(this).apply {
                text = cat
                textSize = 12f
                setBackgroundColor(0xFF313244.toInt())
                setTextColor(0xFFCBA6F7.toInt())
                setPadding(24, 0, 24, 0)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 90).apply {
                    marginEnd = 16
                }
                setOnClickListener {
                    viewModel.selectedCategory.value = cat
                    Toast.makeText(this@MainActivity, "Kategoriya: $cat", Toast.LENGTH_SHORT).show()
                }
            }
            chipContainer.addView(chip)
        }
        chipLayout.addView(chipContainer)
        rootLayout.addView(chipLayout)

        // RecyclerView for Notes
        val recyclerView = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@MainActivity)
        }
        
        adapter = NoteAdapter(
            onPinClick = { note -> viewModel.togglePin(note.id, note.isPinned) },
            onDeleteClick = { note -> viewModel.delete(note) },
            onAudioClick = { path -> playAudio(path) },
            onItemClick = { note -> showAddEditDialog(note) }
        )
        recyclerView.adapter = adapter
        rootLayout.addView(recyclerView)

        // Floating Action Button to Add Note
        val fabLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(32, 16, 32, 32)
        }
        
        val fab = Button(this).apply {
            text = "+ Yangi Eslatma ✍️"
            setBackgroundColor(0xFF89B4FA.toInt())
            setTextColor(0xFF11111B.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(48, 24, 48, 24)
            setOnClickListener { showAddEditDialog(null) }
        }
        fabLayout.addView(fab)
        rootLayout.addView(fabLayout)

        setContentView(rootLayout)

        // Collect flows
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.filteredNotes.collect { notes ->
                    adapter.submitList(notes)
                }
            }
        }
        
        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun showAddEditDialog(existingNote: NoteEntity?) {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(0xFF1E1E2E.toInt())
        }

        val titleInput = EditText(this).apply {
            hint = "Sarlavha..."
            setText(existingNote?.title ?: "")
            setTextColor(0xFFCDD6F4.toInt())
            setHintTextColor(0xFF6C7086.toInt())
        }

        val contentInput = EditText(this).apply {
            hint = "Eslatma matni..."
            setText(existingNote?.content ?: "")
            setTextColor(0xFFCDD6F4.toInt())
            setHintTextColor(0xFF6C7086.toInt())
            minLines = 4
        }

        val spinnerCategory = Spinner(this).apply {
            val cats = arrayOf("Shaxsiy", "Ish", "O'qish", "Moliya", "G'oya")
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, cats)
            existingNote?.let {
                setSelection(cats.indexOf(it.category).coerceAtLeast(0))
            }
        }

        val btnRecordVoice = Button(this).apply {
            text = "🎙️ Ovozli eslatma yozish"
            setBackgroundColor(0xFFF38BA8.toInt())
            setTextColor(0xFF11111B.toInt())
            setOnClickListener {
                if (!isRecording) {
                    startRecording()
                    text = "⏹️ To'xtatish va saqlash"
                    isRecording = true
                } else {
                    stopRecording()
                    text = "🎙️ Ovozli eslatma yozildi! ✅"
                    isRecording = false
                }
            }
        }

        dialogLayout.addView(titleInput)
        dialogLayout.addView(contentInput)
        dialogLayout.addView(spinnerCategory)
        dialogLayout.addView(btnRecordVoice)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(if (existingNote == null) "Yangi Eslatma" else "Tahrirlash")
            .setView(dialogLayout)
            .setPositiveButton("Saqlash") { _, _ ->
                val title = titleInput.text.toString()
                val content = contentInput.text.toString()
                val category = spinnerCategory.selectedItem.toString()

                if (title.isNotEmpty() || content.isNotEmpty()) {
                    val note = NoteEntity(
                        id = existingNote?.id ?: 0L,
                        title = title,
                        content = content,
                        category = category,
                        audioPath = if (audioFilePath.isNotEmpty()) audioFilePath else existingNote?.audioPath,
                        timestamp = System.currentTimeMillis(),
                        isPinned = existingNote?.isPinned ?: false
                    )
                    viewModel.insert(note)
                    audioFilePath = ""
                    Toast.makeText(this, "Saqlandi! ⚡", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .create()

        dialog.show()
    }

    private fun startRecording() {
        val audioDir = externalCacheDir?.absolutePath ?: cacheDir.absolutePath
        audioFilePath = "$audioDir/audio_${System.currentTimeMillis()}.3gp"
        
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
        Toast.makeText(this, "Yozish boshlandi...", Toast.LENGTH_SHORT).show()
    }

    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            Toast.makeText(this, "Ovoz saqlandi!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playAudio(path: String) {
        try {
            mediaPalyer?.release()
            mediaPalyer = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
            Toast.makeText(this, "Tinglanmoqda...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Xatolik yuz berdi!", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
}