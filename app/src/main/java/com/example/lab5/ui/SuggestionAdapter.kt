package com.example.lab5.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.data.local.entity.AirportEntity
import com.example.lab5.databinding.ItemSuggestionBinding

class SuggestionAdapter(
    private val onAirportClick: (AirportEntity) -> Unit
) : ListAdapter<AirportEntity, SuggestionAdapter.SuggestionViewHolder>(AirportDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val binding = ItemSuggestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SuggestionViewHolder(binding, onAirportClick)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SuggestionViewHolder(
        private val binding: ItemSuggestionBinding,
        private val onAirportClick: (AirportEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(airport: AirportEntity) {
            binding.iataCode.text = airport.iataCode
            binding.airportName.text = airport.name
            binding.root.setOnClickListener {
                onAirportClick(airport)
            }
        }
    }

    class AirportDiffCallback : DiffUtil.ItemCallback<AirportEntity>() {
        override fun areItemsTheSame(oldItem: AirportEntity, newItem: AirportEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AirportEntity, newItem: AirportEntity): Boolean {
            return oldItem == newItem
        }
    }
}