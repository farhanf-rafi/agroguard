package com.example.agroguardai.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agroguardai.R
import com.example.agroguardai.data.mock.DiseaseDatabase
import com.example.agroguardai.databinding.FragmentDiseaseDetailBinding
import com.example.agroguardai.ui.adapters.StringListAdapter

class DiseaseDetailFragment : Fragment() {
    private var _binding: FragmentDiseaseDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiseaseDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val diseaseName = arguments?.getString("diseaseName") ?: return
        val disease = DiseaseDatabase.getDiseaseByName(diseaseName) ?: return

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
        binding.toolbar.title = disease.name

        binding.diseaseName.text = disease.name
        binding.scientificName.text = disease.scientificName
        binding.categoryBadge.text = disease.category

        val categoryColor = when (disease.category) {
            "Fungal" -> android.R.color.holo_orange_dark
            "Bacterial" -> android.R.color.holo_blue_dark
            "Pest" -> android.R.color.holo_red_dark
            "Healthy" -> android.R.color.holo_green_dark
            else -> R.color.md_theme_light_secondary
        }
        binding.categoryBadge.backgroundTintList = ColorStateList.valueOf(requireContext().getColor(categoryColor))

        // Setup lists
        binding.symptomsRecyclerview.layoutManager = LinearLayoutManager(requireContext())
        binding.symptomsRecyclerview.adapter = StringListAdapter(disease.symptoms)

        binding.causesRecyclerview.layoutManager = LinearLayoutManager(requireContext())
        binding.causesRecyclerview.adapter = StringListAdapter(disease.causes)

        binding.treatmentsRecyclerview.layoutManager = LinearLayoutManager(requireContext())
        binding.treatmentsRecyclerview.adapter = StringListAdapter(disease.treatments)

        binding.preventionRecyclerview.layoutManager = LinearLayoutManager(requireContext())
        binding.preventionRecyclerview.adapter = StringListAdapter(disease.preventionTips)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
