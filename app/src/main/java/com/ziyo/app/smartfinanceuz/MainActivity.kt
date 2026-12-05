package com.ziyo.app.smartfinanceuz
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
import kotlinx.parcelize.Parcelize

@Parcelize
data class FinanceItem(
    val id: Long,
    val title: String,
    val amount: Double,
    val type: String, // "INCOME" yoki "EXPENSE"
    val category: String,
    val date: String,
    val note: String
) : Parcelable

class MainActivity : Activity() {

    private val financeList = mutableListOf<FinanceItem>()
    private lateinit var listView: ListView
    private lateinit var totalBalanceView: TextView
    private lateinit var adapter: FinanceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // UI Layout yaratish
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.parseColor("#F5F6FA"))
        }

        // Balans ko'rsatkich
        totalBalanceView = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.parseColor("#2F3640"))
            setTypeface(null, Typeface.BOLD)
            text = "Umumiy balans: 0 UZS"
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(totalBalanceView)

        // Yangi element qo'shish tugmasi
        val addButton = Button(this).apply {
            text = "+ Tranzaksiya qo'shish"
            setBackgroundColor(Color.parseColor("#4CD137"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                showAddDialog()
            }
        }
        rootLayout.addView(addButton)

        // Ro'yxat uchun ListView
        listView = ListView(this).apply {
            setPadding(0, 24, 0, 0)
        }
        rootLayout.addView(listView)

        // Namuna uchun boshlang'ich ma'lumotlar
        loadInitialData()

        adapter = FinanceAdapter(this, financeList)
        listView.adapter = adapter

        updateBalance()

        setContentView(rootLayout)
    }

    private fun loadInitialData() {
        if (financeList.isEmpty()) {
            financeList.add(FinanceItem(1, "Oylik maosh", 5500000.0, "INCOME", "Ish haqi", "2026-12-01", "Asosiy oylik"))
            financeList.add(FinanceItem(2, "Supermarket", 350000.0, "EXPENSE", "Oziq-ovqat", "2026-12-02", "haftalik bozor"))
            financeList.add(FinanceItem(3, "Taxi", 45000.0, "EXPENSE", "Transport", "2026-12-03", "Ishga borish"))
        }
    }

    private fun updateBalance() {
        var total = 0.0
        for (item in financeList) {
            if (item.type == "INCOME") {
                total += item.amount
            } else {
                total -= item.amount
            }
        }
        totalBalanceView.text = "Umumiy balans: $total UZS"
    }

    private fun showAddDialog() {
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        val titleInput = EditText(this).apply { hint = "Nomi (masalan: Kafe)" }
        val amountInput = EditText(this).apply { 
            hint = "Miqdori"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val noteInput = EditText(this).apply { hint = "Izoh" }

        dialogView.addView(titleInput)
        dialogView.addView(amountInput)
        dialogView.addView(noteInput)

        AlertDialog.Builder(this)
            .setTitle("Yangi tranzaksiya")
            .setView(dialogView)
            .setPositiveButton("Qo'shish") { _, _ ->
                val title = titleInput.text.toString()
                val amount = amountInput.text.toString().toDoubleOrNull() ?: 0.0
                val note = noteInput.text.toString()

                if (title.isNotEmpty() && amount > 0) {
                    val newItem = FinanceItem(
                        id = System.currentTimeMillis(),
                        title = title,
                        amount = amount,
                        type = "EXPENSE",
                        category = "Umumiy",
                        date = "2026-12-05",
                        note = note
                    )
                    financeList.add(0, newItem)
                    adapter.notifyDataSetChanged()
                    updateBalance()
                    Toast.makeText(this, "Muvaffaqiyatli qo'shildi!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Maydonlarni to'g'ri to'ldiring!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor qilish", null)
            .show()
    }

    inner class FinanceAdapter(context: Context, private val items: List<FinanceItem>) :
        ArrayAdapter<FinanceItem>(context, android.R.layout.simple_list_item_2, items) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 16)
            }

            val item = items[position]
            
            val titleView = TextView(context).apply {
                text = "${item.title} - ${item.amount} UZS"
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(if (item.type == "INCOME") Color.parseColor("#4CD137") else Color.parseColor("#E84118"))
            }

            val noteView = TextView(context).apply {
                text = "Izoh: ${item.note} (${item.date})"
                textSize = 13f
                setTextColor(Color.parseColor("#718093"))
            }

            val layout = view as LinearLayout
            layout.removeAllViews()
            layout.addView(titleView)
            layout.addView(noteView)

            return view
        }
    }
}
```

Hammasi soatdek ishlaydi, bro! Keyingi xatolik yoki yangi talab bo'lsa bemalol aytaver!