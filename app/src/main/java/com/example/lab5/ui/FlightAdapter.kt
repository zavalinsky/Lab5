package com.example.lab5.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.databinding.ItemFlightBinding
import com.example.lab5.domain.model.Flight

class FlightAdapter(
    private val onFavoriteClick: (Flight) -> Unit
) : ListAdapter<Flight, FlightAdapter.FlightViewHolder>(FlightDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlightViewHolder {
        val binding = ItemFlightBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FlightViewHolder(binding, onFavoriteClick)
    }

    override fun onBindViewHolder(holder: FlightViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FlightViewHolder(
        private val binding: ItemFlightBinding,
        private val onFavoriteClick: (Flight) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(flight: Flight) {
            binding.departureCode.text = flight.departureAirport.iataCode
            binding.departureName.text = flight.departureAirport.name
            binding.arrivalCode.text = flight.destinationAirport.iataCode
            binding.arrivalName.text = flight.destinationAirport.name

            val icon = if (flight.isFavorite) {
                android.R.drawable.btn_star_big_on
            } else {
                android.R.drawable.btn_star_big_off
            }
            binding.favoriteButton.setImageResource(icon)

            binding.favoriteButton.setOnClickListener {
                onFavoriteClick(flight)
            }
        }
    }

    class FlightDiffCallback : DiffUtil.ItemCallback<Flight>() {
        override fun areItemsTheSame(oldItem: Flight, newItem: Flight): Boolean {
            return oldItem.departureAirport.iataCode == newItem.departureAirport.iataCode &&
                    oldItem.destinationAirport.iataCode == newItem.destinationAirport.iataCode
        }

        override fun areContentsTheSame(oldItem: Flight, newItem: Flight): Boolean {
            return oldItem == newItem
        }
    }
}