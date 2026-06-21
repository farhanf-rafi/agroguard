package com.example.agroguardai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agroguardai.databinding.ItemListTextBinding

class StringListAdapter(private val items: List<String>) : RecyclerView.Adapter<StringListAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemListTextBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(text: String) {
            binding.itemText.text = text
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemListTextBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}

