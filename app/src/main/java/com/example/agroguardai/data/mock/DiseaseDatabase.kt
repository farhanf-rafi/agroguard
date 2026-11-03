package com.example.agroguardai.data.mock

import com.example.agroguardai.data.model.PlantDisease

object DiseaseDatabase {
    val diseases = listOf(
        PlantDisease(
            id = 1,
            name = "Anthracnose",
            scientificName = "Colletotrichum gloeosporioides",
            category = "Fungal",
            symptoms = listOf(
                "Dark, sunken lesions on leaves, stems, and fruit",
                "Small, dark spots that enlarge rapidly",
                "Pinkish spore masses in the center of lesions during wet weather",
                "Premature leaf drop and fruit rot"
            ),
            causes = listOf(
                "Fungal infection by Colletotrichum gloeosporioides",
                "High humidity and frequent rainfall",
                "Poor air circulation within the canopy",
                "Infected plant debris left on the ground"
            ),
            treatments = listOf(
                "Prune and destroy infected branches and leaves",
                "Apply copper-based fungicides or Mancozeb",
                "Improve air circulation by proper pruning",
                "Avoid overhead irrigation"
            ),
            preventionTips = listOf(
                "Use resistant mango varieties",
                "Maintain clean orchard hygiene",
                "Apply preventive fungicide sprays during flowering",
                "Space trees appropriately for better airflow"
            )
        ),
        PlantDisease(
            id = 2,
            name = "Bacterial Canker",
            scientificName = "Xanthomonas campestris pv. mangiferaeindicae",
            category = "Bacterial",
            symptoms = listOf(
                "Small, water-soaked, clear lesions on leaves",
                "Lesions turn dark brown to black and become raised",
                "Cankerous growth on stems and branches",
                "Cracking of fruit with bacterial ooze"
            ),
            causes = listOf(
                "Bacterium Xanthomonas campestris",
                "Wind-driven rain spreading bacteria",
                "Mechanical injuries to the plant",
                "High temperatures and humidity"
            ),
            treatments = listOf(
                "Remove and burn infected plant parts",
                "Apply streptomycin or copper oxychloride",
                "Spray with antibiotics during the rainy season",
                "Seal pruning wounds with Bordeaux paste"
            ),
            preventionTips = listOf(
                "Use disease-free planting material",
                "Avoid working in the orchard when foliage is wet",
                "Plant windbreaks to reduce wind-driven rain spread",
                "Disinfect pruning tools regularly"
            )
        ),
        PlantDisease(
            id = 3,
            name = "Cutting Weevil",
            scientificName = "Deporaus marginatus",
            category = "Pest",
            symptoms = listOf(
                "Clean-cut leaves hanging from the tree",
                "Adult weevils cut the leaf blade near the base",
                "Eggs laid in the cut portion of the leaf",
                "Reduced photosynthetic area of the tree"
            ),
            causes = listOf(
                "Infestation by the mango leaf-cutting weevil",
                "Presence of new leaf flushes which attract adults",
                "Lack of natural predators"
            ),
            treatments = listOf(
                "Collect and destroy the fallen cut leaves containing eggs",
                "Apply systemic insecticides like Imidacloprid",
                "Spray during the emergence of new flushes",
                "Use light traps to monitor adult activity"
            ),
            preventionTips = listOf(
                "Regularly monitor new leaf growth",
                "Maintain healthy soil to support vigorous growth",
                "Encourage natural enemies like birds and spiders"
            )
        ),
        PlantDisease(
            id = 4,
            name = "Die Back",
            scientificName = "Lasiodiplodia theobromae",
            category = "Fungal",
            symptoms = listOf(
                "Drying of twigs from top downwards",
                "Leaves turn brown and roll upwards",
                "Discoloration and darkening of the bark",
                "Internal wood shows brownish streaks"
            ),
            causes = listOf(
                "Fungal infection by Lasiodiplodia theobromae",
                "Drought stress or nutrient deficiency",
                "Mechanical injuries to branches",
                "High temperatures and humidity"
            ),
            treatments = listOf(
                "Prune affected twigs 2-3 inches below the dead part",
                "Apply Bordeaux paste to the cut ends",
                "Spray with systemic fungicides like Carbendazim",
                "Improve tree vigor with proper fertilization"
            ),
            preventionTips = listOf(
                "Maintain proper irrigation during dry spells",
                "Avoid wounding the tree during harvesting",
                "Apply balanced NPK fertilizers",
                "Regularly inspect for early symptoms"
            )
        ),
        PlantDisease(
            id = 5,
            name = "Gall Midge",
            scientificName = "Erosomyia mangiferae",
            category = "Pest",
            symptoms = listOf(
                "Small, raised galls or bumps on leaves",
                "Deformation of young leaves and shoots",
                "Premature dropping of infested leaves",
                "Reduced flowering and fruit set"
            ),
            causes = listOf(
                "Infestation by Gall Midge larvae",
                "High humidity levels in the orchard",
                "Lack of pest management during flush periods"
            ),
            treatments = listOf(
                "Prune and destroy infested shoots and leaves",
                "Apply soil insecticides to kill pupating larvae",
                "Spray contact insecticides like Dimethoate",
                "Deep plowing of the orchard soil"
            ),
            preventionTips = listOf(
                "Monitor for galls during new leaf flushes",
                "Maintain proper orchard spacing",
                "Use yellow sticky traps to catch adults"
            )
        ),
        PlantDisease(
            id = 6,
            name = "Healthy",
            scientificName = "Mangifera indica",
            category = "Healthy",
            symptoms = listOf(
                "Lush green leaves with no spots or lesions",
                "Strong, upright stems and branches",
                "Normal growth and development",
                "Clear leaf margins and surfaces"
            ),
            causes = listOf(
                "Optimal growing conditions",
                "Proper nutrient management",
                "Effective pest and disease control",
                "Good orchard hygiene"
            ),
            treatments = listOf(
                "Continue regular monitoring",
                "Maintain consistent watering and fertilization",
                "Ensure adequate sunlight and airflow"
            ),
            preventionTips = listOf(
                "Follow best agricultural practices",
                "Regularly inspect for any signs of change",
                "Protect from extreme weather conditions"
            )
        ),
        PlantDisease(
            id = 7,
            name = "Powdery Mildew",
            scientificName = "Oidium mangiferae",
            category = "Fungal",
            symptoms = listOf(
                "White powdery growth on leaves and flowers",
                "Flowers fail to open and drop prematurely",
                "Infected leaves become distorted and curl",
                "Small, stunted fruit that may drop"
            ),
            causes = listOf(
                "Fungal infection by Oidium mangiferae",
                "Cool, dry days followed by humid nights",
                "Shady conditions within the canopy",
                "Excessive nitrogen fertilization"
            ),
            treatments = listOf(
                "Apply wettable sulfur or Karathane",
                "Spray systemic fungicides like Dinocap",
                "Remove and burn infected plant parts",
                "Improve sunlight penetration by pruning"
            ),
            preventionTips = listOf(
                "Plant in sunny locations",
                "Avoid over-crowding of trees",
                "Apply preventive sulfur sprays before flowering",
                "Use resistant varieties"
            )
        ),
        PlantDisease(
            id = 8,
            name = "Sooty Mould",
            scientificName = "Capnodium mangiferae",
            category = "Fungal (Secondary)",
            symptoms = listOf(
                "Black, velvety film covering leaf surfaces",
                "Reduced photosynthesis due to leaf covering",
                "Presence of honeydew-secreting insects (aphids, scales)",
                "Blackened fruit surface"
            ),
            causes = listOf(
                "Growth of fungi on honeydew excreted by insects",
                "High populations of aphids, mealybugs, or scales",
                "Poor ventilation and high humidity"
            ),
            treatments = listOf(
                "Control the insects that produce honeydew",
                "Spray with starch solution to peel off the mould",
                "Wash leaves with a mild soap solution",
                "Apply neem oil or insecticidal soap"
            ),
            preventionTips = listOf(
                "Regularly monitor and control sucking insects",
                "Prune trees to improve airflow and sunlight",
                "Keep the orchard floor clean of weeds"
            )
        )
    )

    fun getDiseaseById(id: Int): PlantDisease? = diseases.find { it.id == id }
    fun getDiseaseByName(name: String): PlantDisease? = diseases.find { it.name.equals(name, ignoreCase = true) }
    fun searchDiseases(query: String): List<PlantDisease> = diseases.filter {
        it.name.contains(query, ignoreCase = true) ||
                it.scientificName.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
    }
}
