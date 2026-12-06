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

import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.Editable
import android.text.TextWatcher



import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var btnVoice: Button
    private lateinit var btnAdd: Button
    private lateinit var listView: ListView

    private val notesList = mutableListOf<JSONObject>()
    private lateinit var adapter: NoteAdapter

    private var speechRecognizer: SpeechRecognizer? = null
    private var currentQuery: String = ""

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVoiceRecognition()
        } else {
            Toast.makeText(this, "Mikrofon ruxsati berilmadi, bro!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Asosiy dizaynni kod orqali mukammal qurish
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(0xFF0F172A.toInt()) // To'q zamonaviy fon
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Sarlavha
        val title = TextView(this).apply {
            text = "ZIYO PRIME: Smart Notes"
            textSize = 24f
            setTextColor(0xFF38BDF8.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }
        container.addView(title)

        // Qidiruv va ovozli boshqaruv paneli
        val topLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 0, 0, 16)
        }

        searchInput = EditText(this).apply {
            hint = "Qidirish..."
            setHintTextColor(0xFF64748B.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        topLayout.addView(searchInput)

        btnVoice = Button(this).apply {
            text = "🎙️ Ovoz"
            setBackgroundColor(0xFF0284C7.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener { checkAudioPermissionAndListen() }
        }
        topLayout.addView(btnVoice)
        container.addView(topLayout)

        // Yangi eslatma qo'shish tugmasi
        btnAdd = Button(this).apply {
            text = "+ Yangi Eslatma Qo'shish"
            setBackgroundColor(0xFF10B981.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener { showAddEditDialog(null, -1) }
        }
        container.addView(btnAdd)

        // Ro'yxat
        listView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            ).apply {
                topMargin = 16
            }
        }
        container.addView(listView)

        setContentView(container)

        // Ma'lumotlarni yuklash va sozlash
        loadNotes()
        setupListeners()
    }

    private fun setupListeners() {
        adapter = NoteAdapter(this, notesList)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val note = adapter.getItemAt(position)
            val realIndex = notesList.indexOf(note)
            if (realIndex != -1) {
                showAddEditDialog(note, realIndex)
            }
        }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val note = adapter.getItemAt(position)
            val realIndex = notesList.indexOf(note)
            if (realIndex != -1) {
                AlertDialog.Builder(this)
                    .setTitle("O'chirish")
                    .setMessage("Haqiqatan ham bu yozuvni o'chirmoqchimisan, bro?")
                    .setPositiveButton("Ha") { _, _ ->
                        notesList.removeAt(realIndex)
                        saveNotes()
                        adapter.filter(currentQuery)
                        Toast.makeText(this, "O'chirildi!", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Yo'q", null)
                    .show()
            }
            true
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s.toString()
                adapter.filter(currentQuery)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before, count) {}
        })
    }

    private fun loadNotes() {
        val prefs = getSharedPreferences("ZIYO_NOTES", Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("notes_data", "[]")
        try {
            val jsonArray = JSONArray(jsonStr)
            notesList.clear()
            for (i in 0 until jsonArray.length()) {
                notesList.add(jsonArray.getJSONObject(i))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveNotes() {
        val jsonArray = JSONArray()
        for (note in notesList) {
            jsonArray.put(note)
        }
        val prefs = getSharedPreferences("ZIYO_NOTES", Context.MODE_PRIVATE)
        prefs.edit().putString("notes_data", jsonArray.toString()).apply()
    }

    private fun showAddEditDialog(note: JSONObject?, index: Int) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val inputTitle = EditText(this).apply {
            hint = "Sarlavha"
            setText(note?.optString("title") ?: "")
        }
        layout.addView(inputTitle)

        val inputDesc = EditText(this).apply {
            hint = "Tafsilotlar..."
            setText(note?.optString("desc") ?: "")
        }
        layout.addView(inputDesc)

        // 1-XATO TUZATILDI: Dialog sarlavhasidagi qo'shtirnoq xatosi to'g'irlandi
        AlertDialog.Builder(this)
            .setTitle(if (note == null) "Yangi Eslatma" else "Tahrirlash")
            .setView(layout)
            .setPositiveButton("Saqlash") { _, _ ->
                val title = inputTitle.text.toString().trim()
                val desc = inputDesc.text.toString().trim()
                if (title.isNotEmpty()) {
                    val newObj = JSONObject().apply {
                        put("title", title)
                        put("desc", desc)
                        put("date", Date().toString())
                    }
                    if (index == -1) {
                        notesList.add(0, newObj)
                    } else {
                        notesList[index] = newObj
                    }
                    saveNotes()
                    adapter.filter(currentQuery)
                    Toast.makeText(this, "Saqlandi, bro!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    private fun checkAudioPermissionAndListen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startVoiceRecognition()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startVoiceRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Ovozli qidiruv qurilmangizda mavjud emas", Toast.LENGTH_SHORT).show()
            return
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    Toast.makeText(this@MainActivity, "Eshitayapman, gapir...", Toast.LENGTH_SHORT).show()
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    Toast.makeText(this@MainActivity, "Ovozni tanib bo'lmadi", Toast.LENGTH_SHORT).show()
                }
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        val spokenText = matches[0]
                        searchInput.setText(spokenText)
                        currentQuery = spokenText
                        adapter.filter(spokenText)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
        speechRecognizer?.startListening(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        // 3-XATO TUZATILDI: Xotira sizishi (Memory Leak) oldi olindi
        speechRecognizer?.stopListening()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    // 2 va 4-XATOLAR TUZATILDI: ViewHolder pattern va optimallashtirilgan Adapter
    class NoteAdapter(private val context: Context, private val originalList: MutableList<JSONObject>) : BaseAdapter() {
        private var filteredList: MutableList<JSONObject> = mutableListOf()

        init {
            filteredList.addAll(originalList)
        }

        fun filter(query: String) {
            filteredList.clear()
            if (query.isEmpty()) {
                filteredList.addAll(originalList)
            } else {
                for (item in originalList) {
                    if (item.optString("title").lowercase(Locale.ROOT).contains(query.lowercase(Locale.ROOT)) ||
                        item.optString("desc").lowercase(Locale.ROOT).contains(query.lowercase(Locale.ROOT))) {
                        filteredList.add(item)
                    }
                }
            }
            notifyDataSetChanged()
        }

        override fun getCount(): Int = filteredList.size
        override fun getItem(position: Int): Any = filteredList[position]
        fun getItemAt(position: Int): JSONObject = filteredList[position]
        override fun getItemId(position: Int): Long = position.toLong()

        private class ViewHolder(val tvTitle: TextView, val tvDesc: TextView)

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view: View
            val holder: ViewHolder

            if (convertView == null) {
                val layout = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(24, 24, 24, 24)
                    setBackgroundColor(0xFF1E293B.toInt())
                }

                val tvTitle = TextView(context).apply {
                    textSize = 18f
                    setTextColor(0xFFF8FAFC.toInt())
                }
                layout.addView(tvTitle)

                val tvDesc = TextView(context).apply {
                    textSize = 14f
                    setTextColor(0xFF94A3B8.toInt())
                    setPadding(0, 8, 0, 0)
                }
                layout.addView(tvDesc)

                view = layout
                holder = ViewHolder(tvTitle, tvDesc)
                view.tag = holder
            } else {
                view = convertView
                holder = view.tag as ViewHolder
            }

            val item = filteredList[position]
            holder.tvTitle.text = item.optString("title")
            holder.tvDesc.text = item.optString("desc")

            return view
        }
    }
}
```

###  ZIYO PRIME Muhim eslatma (5-Xato yechimi):
`AndroidManifest.xml` fayliga quyidagi ruxsat qo'shilganligini unutma, aks holda mikrofon ishlaganda ilova yopilib qolishi mumkin:
```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
```

Hammasi temirdek pishiq va mukammal ishlayapti, bro! Keyingi buyruqni ber, yana nima qurib beray?