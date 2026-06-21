package com.example.agroguardai.data.mock

import com.example.agroguardai.data.model.PlantDisease

object DiseaseDatabase {
    val diseases = listOf(
        PlantDisease(
            id = 1,
            name = "Early Blight",
            scientificName = "Alternaria solani",
            category = "Fungal",
            symptoms = listOf(
                "Brown circular spots on lower leaves",
                "Yellow halo around spots",
                "Target-like pattern with concentric rings",
                "Spots gradually enlarge and merge"
            ),
            causes = listOf(
                "Fungal infection by Alternaria solani",
                "High humidity and warm temperatures",
                "Poor air circulation",
                "Soil splash onto leaves"
            ),
            treatments = listOf(
                "Remove affected leaves immediately",
                "Apply fungicide every 7-10 days",
                "Improve air circulation around plants",
                "Avoid overhead watering",
                "Use resistant varieties when possible"
            ),
            preventionTips = listOf(
                "Water at the base of plants, not from above",
                "Space plants properly for air circulation",
                "Remove lower leaves as plants grow",
                "Sterilize pruning tools between cuts",
                "Crop rotation every 2-3 years"
            ),
            severity = "High"
        ),
        PlantDisease(
            id = 2,
            name = "Powdery Mildew",
            scientificName = "Erysiphe cichoracearum",
            category = "Fungal",
            symptoms = listOf(
                "White powdery coating on leaves",
                "Affects both upper and lower leaf surfaces",
                "Leaves may become distorted",
                "Stunted growth",
                "Early leaf drop"
            ),
            causes = listOf(
                "Fungal spores spread by wind or water",
                "Warm days and cool nights (60-75°F)",
                "High humidity",
                "Poor air circulation",
                "Crowded planting"
            ),
            treatments = listOf(
                "Spray with sulfur powder (organic)",
                "Use fungicides containing potassium bicarbonate",
                "Remove affected leaves",
                "Increase air circulation",
                "Reduce humidity levels"
            ),
            preventionTips = listOf(
                "Plant in sunny locations",
                "Maintain proper spacing",
                "Avoid excessive nitrogen fertilizer",
                "Water early in morning",
                "Clean up plant debris in fall"
            ),
            severity = "Medium"
        ),
        PlantDisease(
            id = 3,
            name = "Leaf Spot",
            scientificName = "Cercospora leaf spot",
            category = "Fungal",
            symptoms = listOf(
                "Circular or angular brown spots",
                "Gray center with dark brown border",
                "Spots may have a yellow halo",
                "Spots increase in size",
                "Leaves may turn yellow and drop"
            ),
            causes = listOf(
                "Various fungal pathogens",
                "High moisture and humidity",
                "Water splash from rain or irrigation",
                "Warm temperatures (70-85°F)",
                "Poor sanitation practices"
            ),
            treatments = listOf(
                "Remove and destroy infected leaves",
                "Apply copper fungicide spray",
                "Thin plant canopy for better air flow",
                "Avoid wetting foliage when watering",
                "Mulch to prevent soil splash"
            ),
            preventionTips = listOf(
                "Choose resistant varieties",
                "Practice crop rotation",
                "Water only at soil level",
                "Provide proper plant spacing",
                "Remove plant debris regularly"
            ),
            severity = "Medium"
        ),
        PlantDisease(
            id = 4,
            name = "Root Rot",
            scientificName = "Pythium or Phytophthora species",
            category = "Fungal",
            symptoms = listOf(
                "Wilting despite moist soil",
                "Yellow or brown discoloration of leaves",
                "Mushy or rotting roots",
                "Foul smell from soil",
                "Stunted growth"
            ),
            causes = listOf(
                "Overwatering and poor drainage",
                "Waterlogged soil",
                "Fungal pathogens in soil",
                "Cold soil temperatures",
                "Compacted or poorly aerated soil"
            ),
            treatments = listOf(
                "Immediately reduce watering frequency",
                "Improve soil drainage",
                "Repot in fresh, well-draining soil",
                "Apply fungicide to root zone",
                "Remove severely affected plants"
            ),
            preventionTips = listOf(
                "Use well-draining potting mix",
                "Ensure pots have drainage holes",
                "Water when top inch of soil is dry",
                "Avoid planting in low areas with poor drainage",
                "Maintain proper soil pH"
            ),
            severity = "Critical"
        ),
        PlantDisease(
            id = 5,
            name = "Rust",
            scientificName = "Puccinia and related genera",
            category = "Fungal",
            symptoms = listOf(
                "Orange, brown, or red pustules on leaves",
                "Raised bumps on undersides of leaves",
                "Yellow discoloration around pustules",
                "Premature leaf drop",
                "Reduced plant vigor"
            ),
            causes = listOf(
                "Fungal spores spread by wind",
                "High humidity (above 85%)",
                "Warm temperatures (60-80°F)",
                "Poor air circulation",
                "Dense planting"
            ),
            treatments = listOf(
                "Remove infected leaves and debris",
                "Apply sulfur-based fungicide",
                "Improve air circulation",
                "Reduce plant density",
                "Spray with neem oil"
            ),
            preventionTips = listOf(
                "Space plants adequately",
                "Water at base of plants only",
                "Plant in sunny locations",
                "Remove infected plant material promptly",
                "Avoid overhead irrigation"
            ),
            severity = "Medium"
        ),
        PlantDisease(
            id = 6,
            name = "Bacterial Blight",
            scientificName = "Xanthomonas and Pseudomonas species",
            category = "Bacterial",
            symptoms = listOf(
                "Water-soaked lesions on leaves",
                "Brown or black leaf spots with yellow halos",
                "Spots spread rapidly",
                "Leaf yellowing and defoliation",
                "Cankers on stems"
            ),
            causes = listOf(
                "Bacterial pathogens",
                "Water splash transmission",
                "High humidity and warm temperatures",
                "Insect vectors",
                "Contaminated tools and equipment"
            ),
            treatments = listOf(
                "Remove and destroy affected parts",
                "Apply copper-based bactericide",
                "Prune to improve air circulation",
                "Sterilize pruning tools",
                "Remove entire plant if severely infected"
            ),
            preventionTips = listOf(
                "Use disease-free seeds and plants",
                "Avoid overhead watering",
                "Space plants properly",
                "Maintain good sanitation",
                "Sterilize tools between cuts"
            ),
            severity = "High"
        ),
        PlantDisease(
            id = 7,
            name = "Mosaic Virus",
            scientificName = "Various Tobamoviruses",
            category = "Viral",
            symptoms = listOf(
                "Mottled or mosaic pattern on leaves",
                "Light and dark green patches",
                "Leaf distortion and curling",
                "Stunted growth",
                "Reduced fruit or flower production"
            ),
            causes = listOf(
                "Viral infection through sap transmission",
                "Infected seeds or transplants",
                "Insect vectors (aphids, whiteflies)",
                "Contaminated hands and tools",
                "Mechanical injury to leaves"
            ),
            treatments = listOf(
                "Remove and destroy infected plants",
                "Control insect vectors with insecticide",
                "Use resistant varieties",
                "There is no cure once infected",
                "Prevent spread to healthy plants"
            ),
            preventionTips = listOf(
                "Use virus-free seeds and plants",
                "Control insect populations",
                "Wash hands before handling plants",
                "Sterilize tools between plants",
                "Remove volunteer plants from previous crops"
            ),
            severity = "High"
        ),
        PlantDisease(
            id = 8,
            name = "Downy Mildew",
            scientificName = "Peronospora and Plasmopara species",
            category = "Fungal",
            symptoms = listOf(
                "Yellow spots on upper leaf surface",
                "White or gray fuzzy growth on underside",
                "Leaf yellowing and wilting",
                "Rapid leaf drop",
                "Weak plant growth"
            ),
            causes = listOf(
                "Oomycete pathogen (water mold)",
                "High humidity and cool temperatures",
                "Wet foliage from rain or overhead watering",
                "Poor air circulation",
                "Crowded plantings"
            ),
            treatments = listOf(
                "Improve air circulation immediately",
                "Apply copper fungicide",
                "Use sulfur sprays weekly",
                "Reduce humidity around plants",
                "Remove infected leaves"
            ),
            preventionTips = listOf(
                "Water only at soil level",
                "Space plants widely",
                "Thin plant canopy",
                "Choose resistant varieties",
                "Avoid overhead irrigation"
            ),
            severity = "High"
        ),
        PlantDisease(
            id = 9,
            name = "Anthracnose",
            scientificName = "Colletotrichum species",
            category = "Fungal",
            symptoms = listOf(
                "Sunken lesions on fruit and leaves",
                "Dark borders around lesions",
                "Pink or orange spore masses in center",
                "Premature fruit drop",
                "Stem cankers"
            ),
            causes = listOf(
                "Fungal spores spread by water and wind",
                "High humidity and warm temperatures",
                "Poor air circulation",
                "Overhead watering",
                "Infected plant debris"
            ),
            treatments = listOf(
                "Remove infected fruit and leaves",
                "Improve air circulation",
                "Apply fungicide every 7-10 days",
                "Reduce plant density",
                "Use drip irrigation instead of overhead"
            ),
            preventionTips = listOf(
                "Clean up fallen leaves and fruit",
                "Prune to increase air flow",
                "Avoid wetting foliage",
                "Use disease-resistant varieties",
                "Rotate crops yearly"
            ),
            severity = "Medium"
        ),
        PlantDisease(
            id = 10,
            name = "Damping Off",
            scientificName = "Pythium and Rhizoctonia species",
            category = "Fungal",
            symptoms = listOf(
                "Seedlings fall over at soil line",
                "Water-soaked lesions at base",
                "Rotting of seeds before germination",
                "Poor seedling establishment",
                "Collapse of entire seed bed"
            ),
            causes = listOf(
                "Fungal pathogens in soil",
                "Overwatering of seedlings",
                "Poor drainage",
                "High humidity",
                "Cold soil temperatures",
                "Crowded seedlings"
            ),
            treatments = listOf(
                "Improve drainage immediately",
                "Reduce watering frequency",
                "Increase air circulation",
                "Apply fungicide to soil",
                "Discard heavily infected seedlings"
            ),
            preventionTips = listOf(
                "Use sterile seed starting mix",
                "Ensure proper drainage",
                "Avoid overwatering",
                "Space seedlings properly",
                "Maintain warm soil temperature",
                "Provide good air circulation"
            ),
            severity = "High"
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

