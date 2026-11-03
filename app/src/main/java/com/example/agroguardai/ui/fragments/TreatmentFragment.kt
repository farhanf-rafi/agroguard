package com.example.agroguardai.ui.fragments

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agroguardai.R
import com.example.agroguardai.data.database.AppDatabase
import com.example.agroguardai.data.database.entity.Treatment
import com.example.agroguardai.data.database.entity.TreatmentStep
import com.example.agroguardai.databinding.FragmentTreatmentBinding
import com.example.agroguardai.notification.TreatmentAlarmManager
import com.example.agroguardai.ui.adapters.TreatmentStepAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TreatmentFragment : Fragment() {
    private var _binding: FragmentTreatmentBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var stepAdapter: TreatmentStepAdapter
    private lateinit var alarmManager: TreatmentAlarmManager
    private var currentTreatment: Treatment? = null
    private var historyId: Int = -1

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
        
        historyId = arguments?.getInt("historyId", -1) ?: -1
        if (historyId == -1) {
            Toast.makeText(requireContext(), getString(R.string.treatment_unavailable), Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        alarmManager = TreatmentAlarmManager(requireContext())
        setupToolbar()
        setupRecyclerView()
        loadTreatmentData()
        
        binding.completeTreatmentButton.setOnClickListener {
            showCompletionDialog()
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupRecyclerView() {
        stepAdapter = TreatmentStepAdapter(
            emptyList(),
            onStepCheckChanged = { step, isChecked -> updateStepStatus(step, isChecked) },
            onSetReminder = { step -> showDateTimePicker(step) }
        )
        binding.stepsRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = stepAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun loadTreatmentData() {
        val db = AppDatabase.getDatabase(requireContext())
        
        viewLifecycleOwner.lifecycleScope.launch {
            // Load Scan Info for header
            val scan = db.scanHistoryDao().getScanById(historyId)
            scan?.let {
                binding.diseaseName.text = it.diseaseName
                val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                binding.detectedDate.text = sdf.format(Date(it.timestamp))
                binding.confidenceText.text = getString(R.string.confidence_format, it.confidence)
            }

            // Load Treatment and Steps
            db.treatmentDao().getTreatmentFlowByHistoryId(historyId).collectLatest { treatment ->
                currentTreatment = treatment
                if (treatment != null) {
                    updateTreatmentUi(treatment)
                    observeSteps(treatment.treatmentId)
                } else {
                    // This should ideally not happen if coming from Detection or History properly
                    binding.statusText.text = getString(R.string.treatment_not_started)
                    binding.progressIndicator.progress = 0
                    binding.progressPercent.text = "0%"
                }
            }
        }
    }

    private fun observeSteps(treatmentId: Long) {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            db.treatmentDao().getStepsForTreatment(treatmentId).collectLatest { steps ->
                stepAdapter.updateData(steps)
                updateProgress(steps)
            }
        }
    }

    private fun updateTreatmentUi(treatment: Treatment) {
        binding.statusText.text = when (treatment.status) {
            Treatment.STATUS_COMPLETED -> getString(R.string.treatment_completed)
            Treatment.STATUS_ONGOING -> getString(R.string.treatment_ongoing)
            else -> getString(R.string.treatment_not_started)
        }
        
        if (treatment.status == Treatment.STATUS_COMPLETED) {
            binding.completeTreatmentButton.visibility = View.GONE
        } else {
            binding.completeTreatmentButton.visibility = View.VISIBLE
        }
    }

    private fun updateProgress(steps: List<TreatmentStep>) {
        if (steps.isEmpty()) return
        val completedCount = steps.count { it.isCompleted }
        val percent = (completedCount.toFloat() / steps.size * 100).toInt()
        
        binding.progressIndicator.setProgress(percent, true)
        binding.progressPercent.text = "$percent%"
        
        // Auto-complete treatment if all steps are done? 
        // User requested a manual "Mark Completed" button, so we'll stick to that.
    }

    private fun updateStepStatus(step: TreatmentStep, isCompleted: Boolean) {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val updatedStep = step.copy(isCompleted = isCompleted)
            db.treatmentDao().updateTreatmentStep(updatedStep)
            
            if (isCompleted) {
                alarmManager.cancelReminder(step.id)
            }
        }
    }

    private fun showDateTimePicker(step: TreatmentStep) {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                
                showTimePicker(step, calendar)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun showTimePicker(step: TreatmentStep, calendar: Calendar) {
        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                
                saveReminder(step, calendar.timeInMillis)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        )
        timePickerDialog.show()
    }

    private fun saveReminder(step: TreatmentStep, timeInMillis: Long) {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val updatedStep = step.copy(
                scheduledDateTime = timeInMillis,
                notificationEnabled = true
            )
            db.treatmentDao().updateTreatmentStep(updatedStep)
            
            currentTreatment?.let {
                alarmManager.scheduleReminder(it.historyId, it.diseaseName, updatedStep)
            }
            
            withContext(Dispatchers.Main) {
                Toast.makeText(requireContext(), "Reminder set", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCompletionDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.treatment_completed))
            .setMessage(getString(R.string.treatment_confirm_complete))
            .setPositiveButton(getString(R.string.common_ok)) { _, _ ->
                completeTreatment()
            }
            .setNegativeButton(getString(R.string.common_cancel), null)
            .show()
    }

    private fun completeTreatment() {
        val treatment = currentTreatment ?: return
        val db = AppDatabase.getDatabase(requireContext())
        
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            // Update treatment status
            val updatedTreatment = treatment.copy(
                status = Treatment.STATUS_COMPLETED,
                completedAt = System.currentTimeMillis()
            )
            db.treatmentDao().updateTreatment(updatedTreatment)
            
            // Cancel all reminders for this treatment
            db.treatmentDao().getStepsForTreatment(treatment.treatmentId).collectLatest { steps ->
                steps.forEach { step ->
                    alarmManager.cancelReminder(step.id)
                }
            }
            
            withContext(Dispatchers.Main) {
                Toast.makeText(requireContext(), getString(R.string.treatment_completed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
