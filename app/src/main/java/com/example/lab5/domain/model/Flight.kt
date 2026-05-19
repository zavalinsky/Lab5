package com.example.lab5.domain.model

import com.example.lab5.data.local.entity.AirportEntity

data class Flight(
    val departureAirport: AirportEntity,
    val destinationAirport: AirportEntity,
    val isFavorite: Boolean = false
)