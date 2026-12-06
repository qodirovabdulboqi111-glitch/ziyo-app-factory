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



import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer



import android.view.animation.OvershootInterpolator

import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

// --- ROOM DATABASE & MODELS ---

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // "Ish", "Shaxsiy", "G'oyalar"
    val timestamp: Long = System.currentTimeMillis(),
    val audioPath: String? = null,
    val isPinned: Boolean = false
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, timestamp DESC")
    fun getAllNotes(): LiveData<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY isPinned DESC, timestamp DESC")
    fun searchNotes(query: String): LiveData<List<Note>>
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
    val allNotes: LiveData<List<Note>> = noteDao.getAllNotes()
    suspend fun insert(note: Note) = noteDao.insertNote(note)
    suspend fun delete(note: Note) = noteDao.deleteNote(note)
    fun search(query: String): LiveData<List<Note>> = noteDao.searchNotes(query)
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    val allNotes: LiveData<List<Note>>

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("Barchasi")
    val selectedCategory: StateFlow<String> = _selectedCategory

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allNotes = repository.allNotes
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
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

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: android.widget.TextView = itemView.findViewById(R.id.noteTitle)
        val content: android.widget.TextView = itemView.findViewById(R.id.noteContent)
        val category: com.google.android.material.chip.Chip = itemView.findViewById(R.id.noteCategoryChip)
        val date: android.widget.TextView = itemView.findViewById(R.id.noteDate)
        val audioBtn: MaterialButton = itemView.findViewById(R.id.playAudioBtn)
        val pinIcon: android.widget.ImageView = itemView.findViewById(R.id.pinIcon)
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
        
        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("uz", "UZ"))
        holder.date.text = sdf.format(Date(note.timestamp))
        
        holder.pinIcon.visibility = if (note.isPinned) View.VISIBLE else View.GONE
        
        if (!note.audioPath.isNullOrEmpty()) {
            holder.audioBtn.visibility = View.VISIBLE
            holder.audioBtn.setOnClickListener { onPlayAudio(note.audioPath) }
        } else {
            holder.audioBtn.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onNoteClick(note) }
        holder.itemView.setOnLongClickListener {
            onDeleteClick(note)
            true
        }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note) = oldItem == newItem
}

// --- BOTTOM SHEET DIALOG (ADD/EDIT NOTE) ---

class AddEditNoteBottomSheet(private val existingNote: Note? = null) : BottomSheetDialogFragment() {
    
    private lateinit var viewModel: NoteViewModel
    private var audioPath: String? = existingNote?.audioPath
    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_edit_note, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]

        val titleInput = view.findViewById<TextInputEditText>(R.id.etTitle)
        val contentInput = view.findViewById<TextInputEditText>(R.id.etContent)
        val categoryChipGroup = view.findViewById<ChipGroup>(R.id.chipGroupCategory)
        val saveBtn = view.findViewById<MaterialButton>(R.id.btnSaveNote)
        val recordBtn = view.findViewById<MaterialButton>(R.id.btnRecordAudio)
        val pinBox = view.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cbPin)

        existingNote?.let {
            titleInput.setText(it.title)
            contentInput.setText(it.content)
            pinBox.isChecked = it.isPinned
            audioPath = it.audioPath
            when(it.category) {
                "Ish" -> categoryChipGroup.check(R.id.chipWork)
                "Shaxsiy" -> categoryChipGroup.check(R.id.chipPersonal)
                "G'oyalar" -> categoryChipGroup.check(R.id.chipIdeas)
            }
        }

        val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) toggleRecording(recordBtn)
            else Toast.makeText(requireContext(), "Mikrofon ruxsati berilmadi!", Toast.LENGTH_SHORT).show()
        }

        recordBtn.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                toggleRecording(recordBtn)
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

        saveBtn.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val content = contentInput.text.toString().trim()
            
            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(requireContext(), "Sarlavha va matn bo'sh bo'lmasin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val categoryId = categoryChipGroup.checkedChipId
            val category = when (categoryId) {
                R.id.chipWork -> "Ish"
                R.id.chipPersonal -> "Shaxsiy"
                else -> "G'oyalar"
            }

            val note = Note(
                id = existingNote?.id ?: 0,
                title = title,
                content = content,
                category = category,
                timestamp = System.currentTimeMillis(),
                audioPath = audioPath,
                isPinned = pinBox.isChecked
            )

            viewModel.insert(note)
            dismiss()
        }
    }

    private fun toggleRecording(btn: MaterialButton) {
        if (!isRecording) {
            val file = File(requireContext().filesDir, "audio_${System.currentTimeMillis()}.3gp")
            audioPath = file.absolutePath
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(audioPath)
                try {
                    prepare()
                    start()
                    isRecording = true
                    btn.text = "Tugatish (Yozilmoqda...)"
                    btn.setIconResource(android.R.drawable.ic_media_pause)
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
            btn.text = "Ovozli eslatma"
            btn.setIconResource(android.R.drawable.ic_btn_speak_now)
            Toast.makeText(requireContext(), "Ovoz saqlandi!", Toast.LENGTH_SHORT).show()
        }
    }
}

// --- MAIN FRAGMENT ---

class MainNotesFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NotesAdapter
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_main_notes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewNotes)
        val fab = view.findViewById<ExtendedFloatingActionButton>(R.id.fabAddNote)
        val searchView = view.findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupFilter)
        val themeToggleBtn = view.findViewById<MaterialButton>(R.id.btnThemeToggle)

        adapter = NotesAdapter(
            onNoteClick = { note ->
                AddEditNoteBottomSheet(note).show(parentFragmentManager, "EditNote")
            },
            onDeleteClick = { note ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("O'chirish")
                    .setMessage("Haqiqatan ham ushbu eslatmani o'chirmoqchimisiz?")
                    .setPositiveButton("Ha") { _, _ -> viewModel.delete(note) }
                    .setNegativeButton("Yo'q", null)
                    .show()
            },
            onPlayAudio = { path ->
                playAudio(path)
            }
        )

        recyclerView.adapter = adapter

        viewModel.allNotes.observe(viewLifecycleOwner) { notes ->
            filterAndSubmit(notes, viewModel.searchQuery.value, viewModel.selectedCategory.value)
        }

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = true
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText.orEmpty())
                return true
            }
        })

        chipGroup.setOnCheckedChangeListener { _, checkedId ->
            val cat = when(checkedId) {
                R.id.filterWork -> "Ish"
                R.id.filterPersonal -> "Shaxsiy"
                R.id.filterIdeas -> "G'oyalar"
                else -> "Barchasi"
            }
            viewModel.setCategory(cat)
        }

        // LiveData combination simplified via observer
        viewModel.searchQuery.observe(viewLifecycleOwner) { query ->
            viewModel.allNotes.value?.let { filterAndSubmit(it, query, viewModel.selectedCategory.value) }
        }
        viewModel.selectedCategory.observe(viewLifecycleOwner) { cat ->
            viewModel.allNotes.value?.let { filterAndSubmit(it, viewModel.searchQuery.value, cat) }
        }

        fab.setOnClickListener {
            AddEditNoteBottomSheet().show(parentFragmentManager, "AddNote")
        }

        themeToggleBtn.setOnClickListener {
            val currentMode = AppCompatDelegate.getDefaultNightMode()
            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }
    }

    private fun filterAndSubmit(notes: List<Note>, query: String, category: String) {
        val filtered = notes.filter { note ->
            val matchesSearch = note.title.contains(query, true) || note.content.contains(query, true)
            val matchesCategory = category == "Barchasi" || note.category == category
            matchesSearch && matchesCategory
        }
        adapter.submitList(filtered)
    }

    private fun playAudio(path: String) {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(path)
                prepare()
                start()
                Toast.makeText(requireContext(), "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}

// --- ACTIVITY & SECURITY LOCK ---

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Biometric Security Lock
        val biometricPrompt = BiometricPrompt(this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Toast.makeText(applicationContext, "Xush kelibsiz, Bro!", Toast.LENGTH_SHORT).show()
                    if (savedInstanceState == null) {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, MainNotesFragment())
                            .commit()
                    }
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    finish() // Exit if auth fails
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("ZiyoNotes Pro Himoyasi")
            .setSubtitle("Ilovaga kirish uchun barmoq izingizni tasdiqlang")
            .setNegativeButtonText("Bekor qilish")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}

// --- XML LAYOUTS (Included programmatically as string references for compilation context) ---
/*
activity_main.xml:
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/fragmentContainer"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />

fragment_main_notes.xml:
<androidx.coordinatorlayout.widget.CoordinatorLayout ...>
  <LinearLayout android:orientation="vertical" ...>
    <LinearLayout android:orientation="horizontal" ...>
       <androidx.appcompat.widget.SearchView android:id="@+id/searchView" .../>
       <com.google.android.material.button.MaterialButton android:id="@+id/btnThemeToggle" .../>
    </LinearLayout>
    <HorizontalScrollView>
      <com.google.android.material.chip.ChipGroup android:id="@+id/chipGroupFilter" ...>
         <com.google.android.material.chip.Chip android:id="@+id/filterAll" text="Barchasi" checked="true"/>
         <com.google.android.material.chip.Chip android:id="@+id/filterWork" text="Ish"/>
         <com.google.android.material.chip.Chip android:id="@+id/filterPersonal" text="Shaxsiy"/>
         <com.google.android.material.chip.Chip android:id="@+id/filterIdeas" text="G'oyalar"/>
      </com.google.android.material.chip.ChipGroup>
    </HorizontalScrollView>
    <androidx.recyclerview.widget.RecyclerView android:id="@+id/recyclerViewNotes" .../>
  </LinearLayout>
  <com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton android:id="@+id/fabAddNote" text="Yangi Eslatma" .../>
</androidx.coordinatorlayout.widget.CoordinatorLayout>

item_note.xml:
<com.google.android.material.card.MaterialCardView ...>
  <LinearLayout android:orientation="vertical" android:padding="16dp" ...>
     <LinearLayout android:orientation="horizontal" ...>
        <ImageView android:id="@+id/pinIcon" android:src="@android:drawable/ic_menu_save" .../>
        <TextView android:id="@+id/noteTitle" android:textSize="18sp" android:textStyle="bold" .../>
     </LinearLayout>
     <TextView android:id="@+id/noteContent" .../>
     <LinearLayout android:orientation="horizontal" ...>
        <com.google.android.material.chip.Chip android:id="@+id/noteCategoryChip" .../>
        <TextView android:id="@+id/noteDate" .../>
        <com.google.android.material.button.MaterialButton android:id="@+id/playAudioBtn" text="Ovoz" .../>
     </LinearLayout>
  </LinearLayout>
</com.google.android.material.card.MaterialCardView>

fragment_add_edit_note.xml:
<LinearLayout android:orientation="vertical" android:padding="16dp" ...>
   <com.google.android.material.textfield.TextInputLayout ...><TextInputEditText android:id="@+id/etTitle" hint="Sarlavha"/></com.google.android.material.textfield.TextInputLayout>
   <com.google.android.material.textfield.TextInputLayout ...><TextInputEditText android:id="@+id/etContent" hint="Matn va fikrlar..."/></com.google.android.material.textfield.TextInputLayout>
   <com.google.android.material.chip.ChipGroup android:id="@+id/chipGroupCategory" ...>
      <com.google.android.material.chip.Chip android:id="@+id/chipWork" text="Ish" checked="true"/>
      <com.google.android.material.chip.Chip android:id="@+id/chipPersonal" text="Shaxsiy"/>
      <com.google.android.material.chip.Chip android:id="@+id/chipIdeas" text="G'oyalar"/>
   </com.google.android.material.chip.ChipGroup>
   <com.google.android.material.checkbox.MaterialCheckBox android:id="@+id/cbPin" text="Muhim deb belgilash (Pin)"/>
   <com.google.android.material.button.MaterialButton android:id="@+id/btnRecordAudio" text="Ovozli eslatma yozish"/>
   <com.google.android.material.button.MaterialButton android:id="@+id/btnSaveNote" text="Saqlash"/>
</LinearLayout>
*/