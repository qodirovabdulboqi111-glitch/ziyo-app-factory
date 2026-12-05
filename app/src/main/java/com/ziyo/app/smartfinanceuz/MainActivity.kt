package com.ziyo.app.smartfinanceuz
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
```

---

### 2. `MainActivity.kt` (Senior Auditor talablari asosida 100% to'g'rilangan versiya)
```kotlin