package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workers")
data class Worker(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val workType: String, // उदा: मिस्त्री, कारपेन्टर, हेल्पर, प्लम्बर, इलेक्ट्रिसियन, पेन्टर
    val dailyWage: Double,
    val remarks: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
