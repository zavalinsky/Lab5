package com.example.lab5

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.example.lab5.data.local.database.DatabaseProvider
import com.example.lab5.data.local.datastore.UserPreferencesRepository
import com.example.lab5.data.repository.OfflineFlightRepository

private const val LAYOUT_PREFERENCES_NAME = "layout_preferences"
private val Context.dataStore by preferencesDataStore(
    name = LAYOUT_PREFERENCES_NAME
)

class FlightApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}

interface AppContainer {
    val flightRepository: com.example.lab5.domain.repository.FlightRepository
    val userPreferencesRepository: UserPreferencesRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val flightRepository: com.example.lab5.domain.repository.FlightRepository by lazy {
        OfflineFlightRepository(
            DatabaseProvider.getDatabase(context).airportDao(),
            DatabaseProvider.getDatabase(context).favoriteDao()
        )
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }
}