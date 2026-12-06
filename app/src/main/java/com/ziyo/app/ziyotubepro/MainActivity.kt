package com.ziyo.app.ziyotubepro
import android.app.*
import android.content.*
import android.database.*
import android.database.sqlite.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*


data class MediaItem(
    val id: Long = 0,
    val title: String,
    val artist: String,
    val category: String,
    val genre: String,
    val country: String,
    val rating: Double,
    val queryUrl: String,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
```

---

### 2. `AppDatabase.kt` (SQLite Baza & 30+ Real Ma'lumot)
```kotlin