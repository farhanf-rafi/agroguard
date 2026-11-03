package com.example.agroguardai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agroguardai.data.model.PlantDisease
import com.example.agroguardai.databinding.ItemDiseaseBinding

class DiseaseLibraryAdapter(
    private val items: List<PlantDisease>,
    private val onItemClick: (PlantDisease) -> Unit
) : RecyclerView.Adapter<DiseaseLibraryAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemDiseaseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(disease: PlantDisease) {
            binding.diseaseName.text = disease.name
            binding.scientificName.text = disease.scientificName
            binding.categoryBadge.text = disease.category
            
            binding.root.setOnClickListener {
                onItemClick(disease)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDiseaseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
