package com.example.agroguardai.ui.fragments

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
import com.example.agroguardai.databinding.FragmentResultBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResultFragment : Fragment() {
    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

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
        val severity = args.getString("severity", "Unknown")

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        // Display results
        binding.diseaseName.text = diseaseName
        binding.scientificName.text = scientificName
        binding.confidenceText.text = getString(R.string.confidence_format, confidence)
        binding.severityBadge.text = severity

        // Color severity badge
        val severityColor = when (severity) {
            "Critical" -> R.color.md_theme_light_error
            "High" -> android.R.color.holo_red_dark
            "Medium" -> android.R.color.holo_orange_light
            else -> R.color.md_theme_light_secondary
        }
        binding.severityBadge.setBackgroundColor(requireContext().getColor(severityColor))

        // Automatically save the scan to history so the counter updates
        saveScan(diseaseName, confidence, severity, isAutoSave = true)

        binding.saveButton.setOnClickListener {
            saveScan(diseaseName, confidence, severity, isAutoSave = false)
        }

        binding.treatmentButton.setOnClickListener {
            val treatmentBundle = Bundle().apply {
                putString("diseaseName", diseaseName)
                putString("scientificName", scientificName)
                putStringArray("symptoms", args.getStringArray("symptoms"))
                putStringArray("causes", args.getStringArray("causes"))
                putStringArray("treatments", args.getStringArray("treatments"))
                putStringArray("preventionTips", args.getStringArray("preventionTips"))
            }
            findNavController().navigate(R.id.action_result_to_treatment, treatmentBundle)
        }
    }

    private fun saveScan(diseaseName: String, confidence: Int, severity: String, isAutoSave: Boolean) {
        val db = AppDatabase.getDatabase(requireContext())
        val scanHistory = ScanHistory(
            diseaseName = diseaseName,
            confidence = confidence,
            severity = severity,
            imageUri = null
        )

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            db.scanHistoryDao().insertScan(scanHistory)
            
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
