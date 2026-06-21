package com.example.agroguardai.data.mock

import com.example.agroguardai.data.model.AnalysisResult
import kotlin.random.Random

object AIPredictor {
    private val diseaseConfidenceMap = mapOf(
        "Early Blight" to 85..95,
        "Powdery Mildew" to 78..92,
        "Leaf Spot" to 75..90,
        "Root Rot" to 65..85,
        "Rust" to 80..93,
        "Bacterial Blight" to 82..94,
        "Mosaic Virus" to 70..88,
        "Downy Mildew" to 76..91,
        "Anthracnose" to 81..94,
        "Damping Off" to 72..89
    )

    fun analyzeImage(): AnalysisResult {
        // Randomly select a disease from our database
        val randomDisease = DiseaseDatabase.diseases.random()

        // Get confidence range for this disease
        val confidenceRange = diseaseConfidenceMap[randomDisease.name] ?: (60..90)
        val confidence = Random.nextInt(confidenceRange.first, confidenceRange.last + 1)

        return AnalysisResult(
            diseaseName = randomDisease.name,
            scientificName = randomDisease.scientificName,
            confidence = confidence,
            severity = randomDisease.severity,
            symptoms = randomDisease.symptoms,
            causes = randomDisease.causes,
            treatments = randomDisease.treatments,
            preventionTips = randomDisease.preventionTips
        )
    }

    fun analyzeImageWithDelay(delayMs: Long = 2000): AnalysisResult {
        // Simulate AI processing time
        Thread.sleep(delayMs)
        return analyzeImage()
    }
}

