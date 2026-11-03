package com.example.agroguardai.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.agroguardai.R
import com.example.agroguardai.data.database.AppDatabase
import com.example.agroguardai.data.database.entity.ScanHistory
import com.example.agroguardai.data.database.entity.Treatment
import com.example.agroguardai.data.TreatmentProvider
import com.example.agroguardai.data.database.entity.TreatmentStep
import com.example.agroguardai.databinding.FragmentResultBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResultFragment : Fragment() {
    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!
    private var isAlreadySaved = false
    private var savedHistoryId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = arguments ?: return
        val diseaseName = args.getString("diseaseName", "Unknown")
        val scientificName = args.getString("scientificName", "Unknown")
        val confidence = args.getInt("confidence", 0)
        val category = args.getString("category", "Unknown")
        val imageUri = args.getString("imageUri")

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.diseaseName.text = diseaseName
        binding.scientificName.text = scientificName
        binding.confidenceText.text = getString(R.string.confidence_format, confidence)
        binding.categoryBadge.text = category

        val categoryColor = when (category) {
            "Fungal" -> android.R.color.holo_orange_dark
            "Bacterial" -> android.R.color.holo_blue_dark
            "Pest" -> android.R.color.holo_red_dark
            "Healthy" -> android.R.color.holo_green_dark
            else -> R.color.md_theme_light_secondary
        }
        binding.categoryBadge.backgroundTintList = ColorStateList.valueOf(requireContext().getColor(categoryColor))

        // Save scan and get ID
        saveScan(diseaseName, confidence, category, imageUri, isAutoSave = true)

        binding.saveButton.setOnClickListener {
            if (isAlreadySaved) {
                Toast.makeText(requireContext(), getString(R.string.result_save_success), Toast.LENGTH_SHORT).show()
            } else {
                saveScan(diseaseName, confidence, category, imageUri, isAutoSave = false)
            }
        }

        binding.treatmentButton.setOnClickListener {
            if (savedHistoryId != -1) {
                startOrOpenTreatment(savedHistoryId, diseaseName)
            } else {
                // If not saved yet, save it first
                lifecycleScope.launch(Dispatchers.IO) {
                    val db = AppDatabase.getDatabase(requireContext())
                    val scanHistory = ScanHistory(
                        diseaseName = diseaseName,
                        confidence = confidence,
                        category = category,
                        imageUri = imageUri
                    )
                    val id = db.scanHistoryDao().insertScan(scanHistory)
                    savedHistoryId = id.toInt()
                    isAlreadySaved = true
                    withContext(Dispatchers.Main) {
                        startOrOpenTreatment(savedHistoryId, diseaseName)
                    }
                }
            }
        }
    }

    private fun startOrOpenTreatment(historyId: Int, diseaseName: String) {
        val db = AppDatabase.getDatabase(requireContext())
        lifecycleScope.launch(Dispatchers.IO) {
            val existingTreatment = db.treatmentDao().getTreatmentByHistoryId(historyId)
            
            if (existingTreatment == null) {
                // Create new treatment
                val treatment = Treatment(
                    historyId = historyId,
                    diseaseName = diseaseName,
                    status = Treatment.STATUS_ONGOING
                )
                
                val plan = TreatmentProvider.getPlanForDisease(diseaseName)
                val steps = plan.steps.map { template ->
                    TreatmentStep(
                        treatmentId = 0, // Will be updated by DAO
                        title = template.title,
                        description = template.description
                    )
                }
                
                db.treatmentDao().insertTreatmentWithSteps(treatment, steps)
            }
            
            withContext(Dispatchers.Main) {
                val bundle = Bundle().apply {
                    putInt("historyId", historyId)
                }
                findNavController().navigate(R.id.action_result_to_treatment, bundle)
            }
        }
    }

    private fun saveScan(diseaseName: String, confidence: Int, category: String, imageUri: String?, isAutoSave: Boolean) {
        if (isAlreadySaved && isAutoSave) return

        val db = AppDatabase.getDatabase(requireContext())
        val scanHistory = ScanHistory(
            diseaseName = diseaseName,
            confidence = confidence,
            category = category,
            imageUri = imageUri
        )

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val id = db.scanHistoryDao().insertScan(scanHistory)
            savedHistoryId = id.toInt()
            isAlreadySaved = true
            
            if (!isAutoSave) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.result_save_success),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
