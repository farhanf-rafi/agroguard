package com.example.agroguardai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.agroguardai.R
import com.example.agroguardai.data.database.AppDatabase
import com.example.agroguardai.databinding.FragmentHomeBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupObservers()
    }

    private fun setupUI() {
        // Set greeting based on time of day
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        binding.greetingText.text = when {
            hour < 12 -> "Good Morning!"
            hour < 17 -> "Good Afternoon!"
            else -> "Good Evening!"
        }

        // Quick action handlers
        binding.actionScan.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_scan)
        }



        binding.actionHistory.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_history)
        }

        binding.actionLibrary.setOnClickListener {
            findNavController().navigate(R.id.library_fragment)
        }
    }

    private fun setupObservers() {
        val database = AppDatabase.getDatabase(requireContext())
        val scanHistoryDao = database.scanHistoryDao()

        // Observe total scans count
        viewLifecycleOwner.lifecycleScope.launch {
            scanHistoryDao.getTotalScansCount().collectLatest { count ->
                binding.totalScansText.text = count.toString()
            }
        }

        // Observe latest scan result
        viewLifecycleOwner.lifecycleScope.launch {
            scanHistoryDao.getAllScans().collectLatest { scans ->
                if (scans.isNotEmpty()) {
                    binding.latestResultText.text = scans.first().diseaseName
                } else {
                    binding.latestResultText.text = getString(R.string.home_no_scans_yet)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
