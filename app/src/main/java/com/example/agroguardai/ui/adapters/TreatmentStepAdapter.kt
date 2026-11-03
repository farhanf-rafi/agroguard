package com.example.agroguardai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agroguardai.data.database.entity.TreatmentStep
import com.example.agroguardai.databinding.ItemTreatmentStepBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TreatmentStepAdapter(
    private var steps: List<TreatmentStep>,
    private val onStepCheckChanged: (TreatmentStep, Boolean) -> Unit,
    private val onSetReminder: (TreatmentStep) -> Unit
) : RecyclerView.Adapter<TreatmentStepAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemTreatmentStepBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(step: TreatmentStep) {
            binding.stepTitle.text = step.title
            binding.stepDescription.text = step.description
            
            // Avoid triggering listener during binding
            binding.stepCheckbox.setOnCheckedChangeListener(null)
            binding.stepCheckbox.isChecked = step.isCompleted
            
            binding.stepCheckbox.setOnCheckedChangeListener { _, isChecked ->
                onStepCheckChanged(step, isChecked)
            }

            if (step.notificationEnabled && step.scheduledDateTime != null) {
                val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
                binding.reminderText.text = "Reminder: ${sdf.format(Date(step.scheduledDateTime))}"
            } else {
                binding.reminderText.text = "Reminder: Off"
            }

            binding.setReminderButton.setOnClickListener {
                onSetReminder(step)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTreatmentStepBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(steps[position])
    }

    override fun getItemCount(): Int = steps.size

    fun updateData(newSteps: List<TreatmentStep>) {
        steps = newSteps
        notifyDataSetChanged()
    }
}
