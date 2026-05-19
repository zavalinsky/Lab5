package com.example.lab5

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.lab5.databinding.ActivityMainBinding
import com.example.lab5.ui.*
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: FlightViewModel by viewModels {
        val container = (application as FlightApplication).container
        FlightViewModelFactory(container.flightRepository, container.userPreferencesRepository)
    }

    private lateinit var flightAdapter: FlightAdapter
    private lateinit var suggestionAdapter: SuggestionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerViews()
        setupSearch()
        observeUiState()
    }

    private fun setupRecyclerViews() {
        flightAdapter = FlightAdapter { flight ->
            viewModel.toggleFavorite(flight)
        }
        suggestionAdapter = SuggestionAdapter { airport ->
            viewModel.selectAirport(airport)
        }
        // Initial adapter
        binding.recyclerView.adapter = flightAdapter
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.updateSearchQuery(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { uiState ->
                        when (uiState) {
                            FlightUiState.Favorites -> {
                                binding.listTitle.text = "Favorite Flights"
                                binding.recyclerView.adapter = flightAdapter
                            }
                            FlightUiState.Suggestions -> {
                                binding.listTitle.text = "Airports"
                                binding.recyclerView.adapter = suggestionAdapter
                            }
                            FlightUiState.FlightResults -> {
                                binding.listTitle.text = "Flights from ${viewModel.selectedAirport.value?.iataCode}"
                                binding.recyclerView.adapter = flightAdapter
                            }
                        }
                    }
                }

                launch {
                    viewModel.searchQuery.collect { query ->
                        if (binding.searchEditText.text.toString() != query) {
                            binding.searchEditText.setText(query)
                            binding.searchEditText.setSelection(query.length)
                        }
                    }
                }

                launch {
                    viewModel.favoriteFlightResults.collect { favorites ->
                        if (viewModel.uiState.value == FlightUiState.Favorites) {
                            flightAdapter.submitList(favorites)
                        }
                    }
                }

                launch {
                    viewModel.airportSuggestions.collect { suggestions ->
                        if (viewModel.uiState.value == FlightUiState.Suggestions) {
                            suggestionAdapter.submitList(suggestions)
                        }
                    }
                }

                launch {
                    viewModel.flightResults.collect { results ->
                        if (viewModel.uiState.value == FlightUiState.FlightResults) {
                            flightAdapter.submitList(results)
                        }
                    }
                }
            }
        }
    }
}