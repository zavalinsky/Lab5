package com.example.lab5.domain.repository

import com.example.lab5.data.local.entity.AirportEntity
import com.example.lab5.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

interface FlightRepository {
    fun searchAirports(query: String): Flow<List<AirportEntity>>
    fun getAirportByCode(iataCode: String): Flow<AirportEntity>
    fun getDestinationAirports(iataCode: String): Flow<List<AirportEntity>>
    fun getAllFavorites(): Flow<List<FavoriteEntity>>
    suspend fun insertFavorite(favorite: FavoriteEntity)
    suspend fun deleteFavorite(favorite: FavoriteEntity)
    fun isFavorite(departureCode: String, destinationCode: String): Flow<Boolean>
}