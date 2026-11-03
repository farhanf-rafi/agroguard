package com.example.agroguardai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agroguardai.R
import com.example.agroguardai.data.mock.DiseaseDatabase
import com.example.agroguardai.databinding.FragmentLibraryBinding
import com.example.agroguardai.ui.adapters.DiseaseLibraryAdapter

class DiseaseLibraryFragment : Fragment() {
    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!
    private var allDiseases = DiseaseDatabase.diseases
    private lateinit var adapter: DiseaseLibraryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView(allDiseases)

        binding.searchInput.addTextChangedListener { query ->
            val filtered = if (query.isNullOrBlank()) {
                allDiseases
            } else {
                DiseaseDatabase.searchDiseases(query.toString())
            }

            if (filtered.isEmpty()) {
                binding.emptyState.visibility = View.VISIBLE
                binding.libraryRecyclerview.visibility = View.GONE
            } else {
                binding.emptyState.visibility = View.GONE
                binding.libraryRecyclerview.visibility = View.VISIBLE
                adapter = DiseaseLibraryAdapter(filtered) { disease ->
                    navigateToDetail(disease)
                }
                binding.libraryRecyclerview.adapter = adapter
            }
        }
    }

    private fun setupRecyclerView(diseases: List<com.example.agroguardai.data.model.PlantDisease>) {
        adapter = DiseaseLibraryAdapter(diseases) { disease ->
            navigateToDetail(disease)
        }
        binding.libraryRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@DiseaseLibraryFragment.adapter
        }
    }

    private fun navigateToDetail(disease: com.example.agroguardai.data.model.PlantDisease) {
        val bundle = Bundle().apply {
            putString("diseaseName", disease.name)
        }
        findNavController().navigate(R.id.action_library_to_detail, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
