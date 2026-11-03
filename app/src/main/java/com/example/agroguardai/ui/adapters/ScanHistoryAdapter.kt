package com.example.agroguardai.ui.adapters

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agroguardai.R
import com.example.agroguardai.data.database.entity.ScanHistoryWithTreatment
import com.example.agroguardai.data.database.entity.Treatment
import com.example.agroguardai.databinding.ItemScanHistoryBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScanHistoryAdapter(
    private var items: List<ScanHistoryWithTreatment>,
    private val onItemClick: (ScanHistoryWithTreatment) -> Unit,
    private val onDeleteClick: (ScanHistoryWithTreatment) -> Unit
) : RecyclerView.Adapter<ScanHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemScanHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(wrapper: ScanHistoryWithTreatment) {
            val item = wrapper.scan
            val treatment = wrapper.treatment

            binding.diseaseName.text = item.diseaseName

            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            binding.scanDate.text = dateFormat.format(Date(item.timestamp))

            binding.confidenceText.text = "${item.confidence}%"
            binding.categoryBadge.text = item.category

            // Update category badge color
            val categoryColor = when (item.category) {
                "Fungal" -> android.R.color.holo_orange_dark
                "Bacterial" -> android.R.color.holo_blue_dark
                "Pest" -> android.R.color.holo_red_dark
                "Healthy" -> android.R.color.holo_green_dark
                else -> R.color.md_theme_light_secondary
            }
            binding.categoryBadge.backgroundTintList = binding.root.context.getColorStateList(categoryColor)

            // Treatment Status UI
            if (treatment != null) {
                binding.treatmentStatus.visibility = View.VISIBLE
                binding.treatmentStatus.text = when (treatment.status) {
                    Treatment.STATUS_COMPLETED -> "Treatment: COMPLETED"
                    else -> "Treatment: ONGOING"
                }
                val color = if (treatment.status == Treatment.STATUS_COMPLETED) 
                    R.color.md_theme_light_secondary else R.color.md_theme_light_primary
                binding.treatmentStatus.backgroundTintList = binding.root.context.getColorStateList(color)
            } else {
                binding.treatmentStatus.visibility = View.VISIBLE
                binding.treatmentStatus.text = "Treatment: NOT STARTED"
                binding.treatmentStatus.backgroundTintList = binding.root.context.getColorStateList(android.R.color.darker_gray)
            }

            if (!item.imageUri.isNullOrEmpty()) {
                val file = File(item.imageUri)
                if (file.exists()) {
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    if (bitmap != null) {
                        binding.scanImage.setImageBitmap(bitmap)
                        binding.scanImage.visibility = View.VISIBLE
                    } else {
                        binding.scanImage.setImageResource(android.R.color.darker_gray)
                    }
                } else {
                    binding.scanImage.setImageResource(android.R.color.darker_gray)
                }
            } else {
                binding.scanImage.setImageResource(android.R.color.darker_gray)
            }

            binding.root.setOnClickListener {
                onItemClick(wrapper)
            }

            binding.deleteButton.setOnClickListener {
                onDeleteClick(wrapper)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScanHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<ScanHistoryWithTreatment>) {
        items = newItems
        notifyDataSetChanged()
    }
}
