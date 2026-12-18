package com.perutravel.app.feature.trips.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationRepository
import com.perutravel.app.feature.planner.domain.Trip
import com.perutravel.app.feature.planner.domain.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripsUiState(
    val trips: List<Trip> = emptyList(),
    val favoriteDestinations: List<Destination> = emptyList()
)

@HiltViewModel
class TripsViewModel @Inject constructor(
    private val destinationRepository: DestinationRepository,
    tripRepository: TripRepository
) : ViewModel() {

    val uiState: StateFlow<TripsUiState> = combine(
        tripRepository.observeTrips(),
        destinationRepository.observeDestinations(),
        destinationRepository.observeFavoriteIds()
    ) { trips, destinations, favoriteIds ->
        TripsUiState(
            trips = trips,
            favoriteDestinations = destinations.filter { it.id in favoriteIds }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TripsUiState()
    )

    fun toggleFavorite(destinationId: String) {
        viewModelScope.launch {
            destinationRepository.toggleFavorite(destinationId)
        }
    }
}
