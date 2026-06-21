package com.example.agroguardai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agroguardai.data.database.entity.ScanHistory
import com.example.agroguardai.databinding.ItemScanHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScanHistoryAdapter(
    private var items: List<ScanHistory>,
    private val onDeleteClick: (ScanHistory) -> Unit
) : RecyclerView.Adapter<ScanHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemScanHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ScanHistory) {
            binding.diseaseName.text = item.diseaseName

            // Format date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            binding.scanDate.text = dateFormat.format(Date(item.timestamp))

            binding.confidenceText.text = "${item.confidence}%"
            binding.severityBadge.text = item.severity

            binding.deleteButton.setOnClickListener {
                onDeleteClick(item)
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

    fun updateData(newItems: List<ScanHistory>) {
        items = newItems
        notifyDataSetChanged()
    }
}
