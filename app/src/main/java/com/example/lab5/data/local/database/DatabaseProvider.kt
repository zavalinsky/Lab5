package com.example.lab5.data.local.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var INSTANCE: FlightDatabase? = null

    fun getDatabase(context: Context): FlightDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                FlightDatabase::class.java,
                "flight_search.db"
            )
                .createFromAsset("flight_search.db")
                .fallbackToDestructiveMigration()
                .build()
            INSTANCE = instance
            instance
        }
    }
}