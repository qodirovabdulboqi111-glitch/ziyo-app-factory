```kotlin
package com.ziyo.app.ziyostreampro

data class VideoItem(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnail: String,
    val duration: String = "0:00"
)

data class ArtistItem(
    val name: String,
    val country: String,
    var isChecked: Boolean = false
)
```

---

###