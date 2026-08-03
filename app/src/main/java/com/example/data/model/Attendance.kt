package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance",
    foreignKeys = [
        ForeignKey(
            entity = Worker::class,
            parentColumns = ["id"],
            childColumns = ["workerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["workerId"]), Index(value = ["workerId", "date"], unique = true)]
)
data class Attendance(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val workerId: Long,
    val date: String, // Format: YYYY-MM-DD
    val status: String, // "PRESENT" (उपस्थित), "ABSENT" (अनुपस्थित), "HALF_DAY" (आधा दिन)
    val dayValue: Double = 1.0 // 1.0 for PRESENT, 0.0 for ABSENT, 0.5 for HALF_DAY
)
