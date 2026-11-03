package com.example.agroguardai.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agroguardai.R
import com.example.agroguardai.data.database.AppDatabase
import com.example.agroguardai.data.database.entity.Treatment
import com.example.agroguardai.data.TreatmentProvider
import com.example.agroguardai.data.database.entity.TreatmentStep
import com.example.agroguardai.databinding.FragmentHistoryBinding
import com.example.agroguardai.ui.adapters.ScanHistoryAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ScanHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupToolbar()
        observeScans()
    }

    private fun setupRecyclerView() {
        adapter = ScanHistoryAdapter(
            items = emptyList(),
            onItemClick = { wrapper ->
                openTreatment(wrapper.scan.id, wrapper.scan.diseaseName)
            },
            onDeleteClick = { wrapper ->
                deleteScan(wrapper.scan.id)
            }
        )
        binding.historyRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = this@HistoryFragment.adapter
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.delete_all -> {
                    showDeleteAllConfirmation()
                    true
                }
                else -> false
            }
        }
    }

    private fun observeScans() {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            db.scanHistoryDao().getAllScansWithTreatment().collectLatest { scansList ->
                if (scansList.isEmpty()) {
                    binding.emptyState.visibility = View.VISIBLE
                    binding.historyRecyclerview.visibility = View.GONE
                } else {
                    binding.emptyState.visibility = View.GONE
                    binding.historyRecyclerview.visibility = View.VISIBLE
                    adapter.updateData(scansList)
                }
            }
        }
    }

    private fun openTreatment(historyId: Int, diseaseName: String) {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val existingTreatment = db.treatmentDao().getTreatmentByHistoryId(historyId)
            
            if (existingTreatment == null) {
                // If opening from history and treatment doesn't exist yet, we create it
                val treatment = Treatment(
                    historyId = historyId,
                    diseaseName = diseaseName,
                    status = Treatment.STATUS_ONGOING
                )
                
                val plan = TreatmentProvider.getPlanForDisease(diseaseName)
                val steps = plan.steps.map { template ->
                    TreatmentStep(
                        treatmentId = 0,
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
                findNavController().navigate(R.id.action_history_to_treatment, bundle)
            }
        }
    }

    private fun deleteScan(scanId: Int) {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val scan = db.scanHistoryDao().getScanById(scanId)
            scan?.let {
                db.scanHistoryDao().deleteScan(it)
            }
        }
    }

    private fun showDeleteAllConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.history_title))
            .setMessage(getString(R.string.history_confirm_delete))
            .setPositiveButton(getString(R.string.history_delete)) { _, _ ->
                deleteAllScans()
            }
            .setNegativeButton(getString(R.string.history_cancel), null)
            .show()
    }

    private fun deleteAllScans() {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            db.scanHistoryDao().deleteAllScans()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
