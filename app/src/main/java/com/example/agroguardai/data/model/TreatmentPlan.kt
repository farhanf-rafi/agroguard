package com.example.agroguardai.data.model

import com.example.agroguardai.data.database.entity.TreatmentStep

data class TreatmentPlan(
    val diseaseName: String,
    val steps: List<TreatmentStepTemplate>
)

data class TreatmentStepTemplate(
    val title: String,
    val description: String,
    val defaultDelayDays: Int = 0
)
