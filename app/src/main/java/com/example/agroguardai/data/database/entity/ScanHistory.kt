package com.example.agroguardai.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val diseaseName: String,
    val confidence: Int,
    val severity: String,
    val imageUri: String?,
    val timestamp: Long = System.currentTimeMillis()
)

