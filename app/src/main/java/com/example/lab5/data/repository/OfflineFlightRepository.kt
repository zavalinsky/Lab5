package com.example.lab5.data.repository

import com.example.lab5.data.local.dao.AirportDao
import com.example.lab5.data.local.dao.FavoriteDao
import com.example.lab5.data.local.entity.AirportEntity
import com.example.lab5.data.local.entity.FavoriteEntity
import com.example.lab5.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow

class OfflineFlightRepository(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) : FlightRepository {
    override fun searchAirports(query: String): Flow<List<AirportEntity>> =
        airportDao.searchAirports(query)

    override fun getAirportByCode(iataCode: String): Flow<AirportEntity> =
        airportDao.getAirportByCode(iataCode)

    override fun getDestinationAirports(iataCode: String): Flow<List<AirportEntity>> =
        airportDao.getDestinationAirports(iataCode)

    override fun getAllFavorites(): Flow<List<FavoriteEntity>> =
        favoriteDao.getAllFavorites()

    override fun isFavorite(departureCode: String, destinationCode: String): Flow<Boolean> =
        favoriteDao.isFavorite(departureCode, destinationCode)

    override suspend fun insertFavorite(favorite: FavoriteEntity) =
        favoriteDao.insertFavorite(favorite)

    override suspend fun deleteFavorite(favorite: FavoriteEntity) =
        favoriteDao.deleteFavorite(favorite)
}