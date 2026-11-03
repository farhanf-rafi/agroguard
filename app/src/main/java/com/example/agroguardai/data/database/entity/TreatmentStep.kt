package com.example.agroguardai.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "treatment_steps",
    foreignKeys = [
        ForeignKey(
            entity = Treatment::class,
            parentColumns = ["treatmentId"],
            childColumns = ["treatmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("treatmentId")]
)
data class TreatmentStep(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val treatmentId: Long,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val scheduledDateTime: Long? = null,
    val notificationEnabled: Boolean = false
)
