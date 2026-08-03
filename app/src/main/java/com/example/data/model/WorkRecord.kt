package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "work_records")
data class WorkRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // Format: YYYY-MM-DD
    val workName: String, // कामको नाम
    val unit: String, // "Piece", "Square Feet", "Running Feet"
    val quantity: Double,
    val rate: Double,
    val totalAmount: Double = quantity * rate,
    val remarks: String = ""
)
