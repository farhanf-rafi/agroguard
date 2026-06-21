package com.example.agroguardai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agroguardai.R
import com.example.agroguardai.databinding.FragmentTreatmentBinding
import com.example.agroguardai.ui.adapters.StringListAdapter

class TreatmentFragment : Fragment() {
    private var _binding: FragmentTreatmentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTreatmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = arguments ?: return
        val diseaseName = args.getString("diseaseName", "Unknown")
        val scientificName = args.getString("scientificName", "Unknown")
        val symptoms = args.getStringArray("symptoms")?.toList() ?: emptyList()
        val causes = args.getStringArray("causes")?.toList() ?: emptyList()
        val treatments = args.getStringArray("treatments")?.toList() ?: emptyList()
        val preventionTips = args.getStringArray("preventionTips")?.toList() ?: emptyList()

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.diseaseTitle.text = diseaseName
        binding.scientificName.text = scientificName

        // Setup RecyclerViews
        binding.symptomsList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = StringListAdapter(symptoms)
        }

        binding.causesList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = StringListAdapter(causes)
        }

        binding.treatmentsList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = StringListAdapter(treatments)
        }

        binding.preventionList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = StringListAdapter(preventionTips)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

