package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class AppSettings(
    @PrimaryKey
    val id: Int = 1,
    val isDarkMode: Boolean = false,
    val contractorName: String = "SK Workers Contractor",
    val companyName: String = "SK Construction Nepal"
)
