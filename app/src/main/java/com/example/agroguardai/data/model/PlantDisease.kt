package com.example.agroguardai.data.model

data class PlantDisease(
    val id: Int,
    val name: String,
    val scientificName: String,
    val category: String,
    val symptoms: List<String>,
    val causes: List<String>,
    val treatments: List<String>,
    val preventionTips: List<String>,
    val severity: String // "Low", "Medium", "High", "Critical"
)

data class AnalysisResult(
    val diseaseName: String,
    val scientificName: String,
    val confidence: Int, // 0-100
    val severity: String,
    val symptoms: List<String>,
    val causes: List<String>,
    val treatments: List<String>,
    val preventionTips: List<String>
)

