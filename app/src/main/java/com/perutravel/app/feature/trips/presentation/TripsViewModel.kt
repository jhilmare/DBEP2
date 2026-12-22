package com.perutravel.app.feature.trips.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.datastore.PreferencesDataStore
import com.perutravel.app.core.datastore.UserPreferences
import com.perutravel.app.feature.auth.domain.AuthRepository
import com.perutravel.app.feature.auth.domain.User
import com.perutravel.app.feature.booking.domain.Booking
import com.perutravel.app.feature.booking.domain.BookingRepository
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
    val bookings: List<Booking> = emptyList(),
    val favoriteDestinations: List<Destination> = emptyList(),
    val currencyCode: String = "PEN"
)

@HiltViewModel
class TripsViewModel @Inject constructor(
    private val destinationRepository: DestinationRepository,
    tripRepository: TripRepository,
    bookingRepository: BookingRepository,
    authRepository: AuthRepository,
    preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<TripsUiState> = combine(
        tripRepository.observeTrips(),
        bookingRepository.observeAllBookings(),
        authRepository.currentUser,
        destinationRepository.observeDestinations(),
        destinationRepository.observeFavoriteIds(),
        preferencesDataStore.userPreferences
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val trips = values[0] as List<Trip>
        @Suppress("UNCHECKED_CAST")
        val allBookings = values[1] as List<Booking>
        val user = values[2] as User?
        @Suppress("UNCHECKED_CAST")
        val destinations = values[3] as List<Destination>
        @Suppress("UNCHECKED_CAST")
        val favoriteIds = values[4] as Set<String>
        val prefs = values[5] as UserPreferences

        val userBookings = if (user != null) {
            allBookings.filter { it.userId == user.id || it.userEmail == user.email }
        } else {
            allBookings
        }
        TripsUiState(
            trips = trips,
            bookings = userBookings,
            favoriteDestinations = destinations.filter { it.id in favoriteIds },
            currencyCode = prefs.currencyCode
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
