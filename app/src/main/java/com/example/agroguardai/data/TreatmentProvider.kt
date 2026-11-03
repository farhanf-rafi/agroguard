package com.example.agroguardai.data

import com.example.agroguardai.data.model.TreatmentPlan
import com.example.agroguardai.data.model.TreatmentStepTemplate

object TreatmentProvider {
    fun getPlanForDisease(diseaseName: String): TreatmentPlan {
        val steps = when (diseaseName) {
            "Anthracnose" -> listOf(
                TreatmentStepTemplate("Remove infected leaves", "Prune and dispose of leaves showing dark spots to prevent spread.", 0),
                TreatmentStepTemplate("Clean affected area", "Use clean tools to remove any visible fungal growth.", 0),
                TreatmentStepTemplate("Apply Copper Fungicide", "Spray recommended copper-based fungicide on the plant.", 1),
                TreatmentStepTemplate("Monitor the plant", "Check for new spots or spreading of existing ones.", 3),
                TreatmentStepTemplate("Re-check the leaf", "Ensure no recurrence of symptoms.", 7)
            )
            "Bacterial Canker" -> listOf(
                TreatmentStepTemplate("Prune infected branches", "Cut back infected stems at least 6 inches below the canker.", 0),
                TreatmentStepTemplate("Sterilize tools", "Clean pruning shears with alcohol after every cut.", 0),
                TreatmentStepTemplate("Apply bactericide", "Use a recommended bactericide as a foliar spray.", 1),
                TreatmentStepTemplate("Seal large cuts", "Use pruning paint to protect fresh cuts from infection.", 1),
                TreatmentStepTemplate("Check for new oozing", "Monitor for any fluid leaking from bark.", 5)
            )
            "Cutting Weevil" -> listOf(
                TreatmentStepTemplate("Collect fallen leaves", "Pick up and destroy fallen leaves containing eggs.", 0),
                TreatmentStepTemplate("Apply neem oil", "Spray neem oil on new flushes of leaves.", 0),
                TreatmentStepTemplate("Sticky bands", "Apply sticky bands around the trunk to trap crawling weevils.", 1),
                TreatmentStepTemplate("Monitor new growth", "Watch for characteristic cut marks on young leaves.", 4)
            )
            "Die Back" -> listOf(
                TreatmentStepTemplate("Remove dead wood", "Prune away dead or dying branches completely.", 0),
                TreatmentStepTemplate("Apply fungicide paste", "Apply a fungicide paste to the cut ends.", 0),
                TreatmentStepTemplate("Improve drainage", "Ensure the soil doesn't remain waterlogged.", 2),
                TreatmentStepTemplate("Check stem health", "Monitor the main stem for any signs of spreading decay.", 7)
            )
            "Gall Midge" -> listOf(
                TreatmentStepTemplate("Remove galled leaves", "Pick off and burn leaves with visible galls.", 0),
                TreatmentStepTemplate("Deep plowing", "Turn the soil around the tree to expose pupae.", 1),
                TreatmentStepTemplate("Pheromone traps", "Install traps to monitor adult midge population.", 2),
                TreatmentStepTemplate("Systemic insecticide", "Apply recommended insecticide if infestation is high.", 3)
            )
            "Powdery Mildew" -> listOf(
                TreatmentStepTemplate("Improve air circulation", "Thin out dense branches to allow better airflow.", 0),
                TreatmentStepTemplate("Apply sulfur dust", "Dust affected areas with fine sulfur or spray wettable sulfur.", 0),
                TreatmentStepTemplate("Remove heavily infected parts", "Safely dispose of parts covered in white powder.", 0),
                TreatmentStepTemplate("Monitor for white spots", "Check underside of leaves for early signs.", 3)
            )
            "Sooty Mould" -> listOf(
                TreatmentStepTemplate("Control sap-sucking insects", "Treat the aphids or scale insects producing honeydew.", 0),
                TreatmentStepTemplate("Wash the leaves", "Gently spray leaves with water or soapy solution to clean mold.", 1),
                TreatmentStepTemplate("Apply neem oil", "Neem oil helps control both mold and underlying insects.", 2),
                TreatmentStepTemplate("Check for regrowth", "Ensure no new black film is forming on leaves.", 5)
            )
            "Healthy" -> listOf(
                TreatmentStepTemplate("Continue monitoring", "Keep observing the plant for any changes.", 0),
                TreatmentStepTemplate("Regular watering", "Maintain a consistent watering schedule.", 0),
                TreatmentStepTemplate("Optimal fertilization", "Apply balanced fertilizer according to the season.", 0)
            )
            else -> listOf(
                TreatmentStepTemplate("Consult an expert", "Unable to provide specific treatment. Contact an agricultural officer.", 0)
            )
        }
        return TreatmentPlan(diseaseName, steps)
    }
}
