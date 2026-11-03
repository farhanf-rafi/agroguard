package com.example.agroguardai.data.model

data class PlantDisease(
    val id: Int,
    val name: String,
    val scientificName: String,
    val category: String,
    val symptoms: List<String>,
    val causes: List<String>,
    val treatments: List<String>,
    val preventionTips: List<String>
)

data class AnalysisResult(
    val diseaseName: String,
    val scientificName: String,
    val confidence: Int, // 0-100
    val category: String,
    val symptoms: List<String>,
    val causes: List<String>,
    val treatments: List<String>,
    val preventionTips: List<String>
)
