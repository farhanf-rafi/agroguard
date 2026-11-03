package com.example.agroguardai.data.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ScanHistoryWithTreatment(
    @Embedded val scan: ScanHistory,
    @Relation(
        parentColumn = "id",
        entityColumn = "historyId"
    )
    val treatment: Treatment?
)
