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



import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.room.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.*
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
    val category: String, // Muhim, Shaxsiy, Ish, O'qish
    val colorRes: Int, // Hex color code
    val timestamp: Long = System.currentTimeMillis(),
    val isImportant: Boolean = false,
    val audioPath: String? = null
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    suspend fun getAllNotes(): List<Note>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)
    
    @Query("SELECT * FROM notes WHERE title LIKE :query OR content LIKE :query ORDER BY timestamp DESC")
    suspend fun searchNotes(query: String): List<Note>
}

@Database(entities = [Note::class], version = 1)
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

class ZiyoNotesApp : Application() {
    val database by lazy { NoteDatabase.getDatabase(this) }
}

// --- ADAPTER ---
class NotesAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit,
    private val onPlayAudio: (String) -> Unit
) : ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: CardView = itemView.findViewById(R.id.noteCard)
        val title: TextView = itemView.findViewById(R.id.noteTitle)
        val content: TextView = itemView.findViewById(R.id.noteContent)
        val category: TextView = itemView.findViewById(R.id.noteCategory)
        val date: TextView = itemView.findViewById(R.id.noteDate)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
        val btnPlayAudio: ImageView = itemView.findViewById(R.id.btnPlayAudio)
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
        
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        holder.date.text = sdf.format(Date(note.timestamp))

        try {
            holder.card.setCardBackgroundColor(Color.parseColor(getHexColor(note.colorRes)))
        } catch (e: Exception) {
            holder.card.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
        }

        holder.btnPlayAudio.visibility = if (note.audioPath != null) View.VISIBLE else View.GONE
        holder.btnPlayAudio.setOnClickListener { note.audioPath?.let { path -> onPlayAudio(path) } }

        holder.itemView.setOnClickListener { onNoteClick(note) }
        holder.btnDelete.setOnClickListener { onDeleteClick(note) }
        
        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).setInterpolator(DecelerateInterpolator()).start()
    }

    private fun getHexColor(colorCode: Int): String {
        return when(colorCode) {
            1 -> "#FFCDD2" // Qizil (Muhim)
            2 -> "#FFF9C4" // Sariq
            3 -> "#C8E6C9" // Yashil
            4 -> "#BBDEFB" // Ko'k
            else -> "#F5F5F5"
        }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
}

// --- ADD/EDIT BOTTOM SHEET ---
class AddNoteBottomSheet(private val onSave: (Note) -> Unit) : BottomSheetDialogFragment() {
    private var selectedColor = 1
    private var audioFilePath: String? = null
    private var mediaRecorder: MediaRecorder? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.bottom_sheet_add_note, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val titleEdit = view.findViewById<TextInputEditText>(R.id.etTitle)
        val contentEdit = view.findViewById<TextInputEditText>(R.id.etContent)
        val categorySpinner = view.findViewById<Spinner>(R.id.spinnerCategory)
        val btnSave = view.findViewById<Button>(R.id.btnSaveNote)
        val btnRecord = view.findViewById<Button>(R.id.btnRecordAudio)
        
        val categories = arrayOf("Shaxsiy", "Ish", "O'qish", "Muhim")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        categorySpinner.adapter = adapter

        view.findViewById<View>(R.id.colorRed).setOnClickListener { selectedColor = 1 }
        view.findViewById<View>(R.id.colorYellow).setOnClickListener { selectedColor = 2 }
        view.findViewById<View>(R.id.colorGreen).setOnClickListener { selectedColor = 3 }
        view.findViewById<View>(R.id.colorBlue).setOnClickListener { selectedColor = 4 }

        var isRecording = false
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
                        btnRecord.text = "Tugatish (Yozilmoqda...)"
                        btnRecord.setBackgroundColor(Color.RED)
                    } catch (e: IOException) {
                        Toast.makeText(context, "Ovoz yozishda xatolik!", Toast.SHORT).show()
                    }
                }
            } else {
                try {
                    mediaRecorder?.apply {
                        stop()
                        release()
                    }
                    mediaRecorder = null
                    isRecording = false
                    btnRecord.text = "Ovozli eslatma (Saqlandi)"
                    btnRecord.setBackgroundColor(Color.GRAY)
                    Toast.makeText(context, "Ovoz saqlandi!", Toast.SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Xatolik!", Toast.SHORT).show()
                }
            }
        }

        btnSave.setOnClickListener {
            val title = titleEdit.text.toString().trim()
            val content = contentEdit.text.toString().trim()
            val category = categorySpinner.selectedItem.toString()

            if (title.isEmpty()) {
                titleEdit.error = "Sarlavha bo'sh bo'lmasin!"
                return@setOnClickListener
            }

            val note = Note(
                title = title,
                content = content,
                category = category,
                colorRes = selectedColor,
                audioPath = audioFilePath,
                isImportant = category == "Muhim"
            )
            onSave(note)
            dismiss()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}

// --- MAIN ACTIVITY ---
class MainActivity : AppCompatActivity() {

    private lateinit var bindingHelper: Any
    private val noteDao by lazy { (application as ZiyoNotesApp).database.noteDao() }
    private lateinit var adapter: NotesAdapter
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var mediaPlayer: MediaPlayer? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Mikrofondan foydalanish ruxsati berilmadi!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewNotes)
        val fab = findViewById<FloatingActionButton>(R.id.fabAddNote)
        val searchView = findViewById<SearchView>(R.id.searchView)
        val themeSwitch = findViewById<Switch>(R.id.switchTheme)

        // Theme Restore
        val isDarkMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        themeSwitch.isChecked = isDarkMode
        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        adapter = NotesAdapter(
            onNoteClick = { note ->
                Toast.makeText(this, "Eslatma: ${note.title}", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { note ->
                scope.launch(Dispatchers.IO) {
                    noteDao.deleteNote(note)
                    loadNotes()
                }
            },
            onPlayAudio = { path ->
                playAudio(path)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadNotes()

        fab.setOnClickListener {
            val bottomSheet = AddNoteBottomSheet { newNote ->
                scope.launch(Dispatchers.IO) {
                    noteDao.insertNote(newNote)
                    loadNotes()
                }
            }
            bottomSheet.show(supportFragmentManager, "AddNoteBottomSheet")
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { filterNotes(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let { filterNotes(it) }
                return true
            }
        })
    }

    private fun loadNotes() {
        scope.launch(Dispatchers.IO) {
            val notes = noteDao.getAllNotes()
            withContext(Dispatchers.Main) {
                adapter.submitList(notes)
            }
        }
    }

    private fun filterNotes(query: String) {
        scope.launch(Dispatchers.IO) {
            val notes = if (query.isEmpty()) {
                noteDao.getAllNotes()
            } else {
                noteDao.searchNotes("%$query%")
            }
            withContext(Dispatchers.Main) {
                adapter.submitList(notes)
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
            Toast.makeText(this, "Ovoz ijro etilmoqda...", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            Toast.makeText(this, "Ovozni o'qib bo'lmadi!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        mediaPlayer?.release()
    }
}

// --- LAYOUTS (XML string equivalents for programmatic structure or standard resource definitions) ---
/*
res/layout/activity_main.xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical">

        <SearchView
            android:id="@+id/searchView"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:queryHint="Qidirish..."/>

        <Switch
            android:id="@+id/switchTheme"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Dark"/>
    </LinearLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerViewNotes"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:layout_marginTop="12dp"/>

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabAddNote"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="end"
        android:src="@android:drawable/ic_input_add"/>
</LinearLayout>

res/layout/item_note.xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/noteCard"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="8dp"
    app:cardCornerRadius="12dp"
    app:cardElevation="4dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/noteTitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:textSize="18sp"
                android:textStyle="bold"
                android:textColor="@color/black"/>

            <ImageView
                android:id="@+id/btnPlayAudio"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:src="@android:drawable/ic_media_play"
                android:visibility="gone"
                android:layout_marginEnd="8dp"/>

            <ImageView
                android:id="@+id/btnDelete"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:src="@android:drawable/ic_menu_delete"/>
        </LinearLayout>

        <TextView
            android:id="@+id/noteContent"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:textSize="14sp"
            android:textColor="@color/dark_gray"/>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:layout_marginTop="12dp"
            android:gravity="center_vertical">

            <TextView
                android:id="@+id/noteCategory"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="#20000000"
                android:paddingStart="8dp"
                android:paddingEnd="8dp"
                android:paddingTop="4dp"
                android:paddingBottom="4dp"
                android:textSize="12sp"
                android:textStyle="bold"/>

            <TextView
                android:id="@+id/noteDate"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="end"
                android:textSize="12sp"
                android:textColor="@color/gray"/>
        </LinearLayout>
    </LinearLayout>
</androidx.cardview.widget.CardView>
*/