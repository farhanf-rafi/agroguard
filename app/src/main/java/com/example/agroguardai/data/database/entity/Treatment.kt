package com.example.agroguardai.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "treatments")
data class Treatment(
    @PrimaryKey(autoGenerate = true)
    val treatmentId: Long = 0,
    val historyId: Int, // Foreign key to ScanHistory.id
    val diseaseName: String,
    val status: String, // NOT_STARTED, ONGOING, COMPLETED
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
) {
    companion object {
        const val STATUS_NOT_STARTED = "NOT_STARTED"
        const val STATUS_ONGOING = "ONGOING"
        const val STATUS_COMPLETED = "COMPLETED"
    }
}
