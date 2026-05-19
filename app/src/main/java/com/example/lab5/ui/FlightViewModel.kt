package com.example.lab5.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab5.data.local.entity.AirportEntity
import com.example.lab5.data.local.entity.FavoriteEntity
import com.example.lab5.data.local.datastore.UserPreferencesRepository
import com.example.lab5.domain.model.Flight
import com.example.lab5.domain.repository.FlightRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FlightViewModel(
    private val flightRepository: FlightRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedAirport = MutableStateFlow<AirportEntity?>(null)
    val selectedAirport: StateFlow<AirportEntity?> = _selectedAirport.asStateFlow()

    val airportSuggestions: StateFlow<List<AirportEntity>> = _searchQuery
        .debounce(300L)
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                flowOf(emptyList())
            } else {
                flightRepository.searchAirports(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteFlights: StateFlow<List<FavoriteEntity>> = flightRepository.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state to decide what to show
    val uiState: StateFlow<FlightUiState> = combine(
        _searchQuery,
        _selectedAirport,
        favoriteFlights
    ) { query, selected, favorites ->
        when {
            selected != null -> FlightUiState.FlightResults
            query.isEmpty() -> FlightUiState.Favorites
            else -> FlightUiState.Suggestions
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FlightUiState.Favorites)

    val flightResults: StateFlow<List<Flight>> = _selectedAirport
        .flatMapLatest { airport ->
            if (airport == null) {
                flowOf(emptyList())
            } else {
                combine(
                    flightRepository.getDestinationAirports(airport.iataCode),
                    favoriteFlights
                ) { destinations, favorites ->
                    destinations.map { destination ->
                        Flight(
                            departureAirport = airport,
                            destinationAirport = destination,
                            isFavorite = favorites.any {
                                it.departureCode == airport.iataCode && it.destinationCode == destination.iataCode
                            }
                        )
                    }
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Convert FavoriteEntity to Flight for uniform display
    val favoriteFlightResults: StateFlow<List<Flight>> = combine(
        favoriteFlights,
        // We need all airports to resolve names for favorite codes
        // For simplicity, let's just assume we'll fetch them as needed or have a way to get them.
        // A better way would be a SQL JOIN or a more complex repository method.
        // Let's add a method to repository to get favorite flights with airport info.
        flightRepository.searchAirports("") // Get all airports to map codes
    ) { favorites, allAirports ->
        favorites.mapNotNull { fav ->
            val departure = allAirports.find { it.iataCode == fav.departureCode }
            val destination = allAirports.find { it.iataCode == fav.destinationCode }
            if (departure != null && destination != null) {
                Flight(departure, destination, true)
            } else {
                null
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val savedQuery = userPreferencesRepository.lastSearchQuery.first()
            _searchQuery.value = savedQuery
            // If we want to restore selection, we'd need to save the selected airport code too.
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            userPreferencesRepository.saveLastSearchQuery(query)
        }
        if (query.isEmpty()) {
            _selectedAirport.value = null
        }
    }

    fun selectAirport(airport: AirportEntity) {
        _selectedAirport.value = airport
        _searchQuery.value = airport.iataCode
    }

    fun toggleFavorite(flight: Flight) {
        viewModelScope.launch {
            val favorite = FavoriteEntity(
                departureCode = flight.departureAirport.iataCode,
                destinationCode = flight.destinationAirport.iataCode
            )
            if (flight.isFavorite) {
                val existing = favoriteFlights.value.find {
                    it.departureCode == favorite.departureCode && it.destinationCode == favorite.destinationCode
                }
                existing?.let { flightRepository.deleteFavorite(it) }
            } else {
                flightRepository.insertFavorite(favorite)
            }
        }
    }

    fun clearSearch() {
        updateSearchQuery("")
        _selectedAirport.value = null
    }
}

sealed class FlightUiState {
    object Favorites : FlightUiState()
    object Suggestions : FlightUiState()
    object FlightResults : FlightUiState()
}

class FlightViewModelFactory(
    private val flightRepository: FlightRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlightViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FlightViewModel(flightRepository, userPreferencesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}