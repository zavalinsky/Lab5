package com.example.lab5.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.lab5.data.local.entity.AirportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {
    @Query("""
        SELECT * FROM airport 
        WHERE iata_code LIKE '%' || :query || '%' 
        OR name LIKE '%' || :query || '%' 
        ORDER BY passengers DESC
    """)
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query("SELECT * FROM airport WHERE iata_code = :iataCode")
    fun getAirportByCode(iataCode: String): Flow<AirportEntity>

    @Query("SELECT * FROM airport WHERE iata_code != :iataCode ORDER BY passengers DESC")
    fun getDestinationAirports(iataCode: String): Flow<List<AirportEntity>>
}