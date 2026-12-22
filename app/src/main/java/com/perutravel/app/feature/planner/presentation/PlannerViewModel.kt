package com.perutravel.app.feature.planner.presentation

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
import com.perutravel.app.feature.planner.domain.ItineraryItem
import com.perutravel.app.feature.planner.domain.Trip
import com.perutravel.app.feature.planner.domain.TripRepository
import com.perutravel.app.feature.planner.domain.TripValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class PlannerUiState(
    val trips: List<Trip> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val destinations: List<Destination> = emptyList(),
    val currencyCode: String = "PEN",
    val validationError: String? = null
)

@HiltViewModel
class PlannerViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val destinationRepository: DestinationRepository,
    private val bookingRepository: BookingRepository,
    authRepository: AuthRepository,
    preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    private val validationErrorFlow = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            destinationRepository.ensureSeedData()
        }
    }

    val uiState: StateFlow<PlannerUiState> = combine(
        tripRepository.observeTrips(),
        bookingRepository.observeAllBookings(),
        authRepository.currentUser,
        destinationRepository.observeDestinations(),
        preferencesDataStore.userPreferences,
        validationErrorFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val trips = values[0] as List<Trip>
        @Suppress("UNCHECKED_CAST")
        val allBookings = values[1] as List<Booking>
        val user = values[2] as User?
        @Suppress("UNCHECKED_CAST")
        val destinations = values[3] as List<Destination>
        val prefs = values[4] as UserPreferences
        val error = values[5] as String?

        val userBookings = if (user != null) {
            allBookings.filter { it.userId == user.id || it.userEmail == user.email }
        } else {
            allBookings
        }
        PlannerUiState(
            trips = trips,
            bookings = userBookings,
            destinations = destinations,
            currencyCode = prefs.currencyCode,
            validationError = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlannerUiState()
    )

    fun clearValidationError() {
        validationErrorFlow.value = null
    }

    fun createTrip(
        title: String,
        startDateIso: String,
        daysCount: Int,
        notes: String
    ): Boolean {
        val error = TripValidator.validateTripInput(title, startDateIso, daysCount)
        if (error != null) {
            validationErrorFlow.value = error
            return false
        }
        val endDateIso = TripValidator.computeEndDateIso(startDateIso, daysCount)
        val trip = Trip(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            startDateIso = startDateIso.trim(),
            endDateIso = endDateIso,
            daysCount = daysCount,
            notes = notes.trim()
        )
        viewModelScope.launch {
            tripRepository.saveTrip(trip)
        }
        validationErrorFlow.value = null
        return true
    }

    fun updateTrip(
        existingTrip: Trip,
        title: String,
        startDateIso: String,
        daysCount: Int,
        notes: String
    ): Boolean {
        val error = TripValidator.validateTripInput(title, startDateIso, daysCount)
        if (error != null) {
            validationErrorFlow.value = error
            return false
        }
        val endDateIso = TripValidator.computeEndDateIso(startDateIso, daysCount)
        val updated = existingTrip.copy(
            title = title.trim(),
            startDateIso = startDateIso.trim(),
            endDateIso = endDateIso,
            daysCount = daysCount,
            notes = notes.trim()
        )
        viewModelScope.launch {
            tripRepository.saveTrip(updated)
        }
        validationErrorFlow.value = null
        return true
    }

    fun deleteTrip(tripId: String) {
        viewModelScope.launch {
            tripRepository.deleteTrip(tripId)
        }
    }

    fun addActivity(
        trip: Trip,
        dayNumber: Int,
        timeLabel: String,
        title: String,
        destinationId: String?,
        notes: String
    ): Boolean {
        val error = TripValidator.validateActivityInput(title, dayNumber, trip.daysCount)
        if (error != null) {
            validationErrorFlow.value = error
            return false
        }
        val item = ItineraryItem(
            id = UUID.randomUUID().toString(),
            tripId = trip.id,
            dayNumber = dayNumber,
            timeLabel = timeLabel.trim().ifEmpty { "Sin hora" },
            title = title.trim(),
            destinationId = destinationId,
            notes = notes.trim()
        )
        viewModelScope.launch {
            tripRepository.saveItineraryItem(item)
        }
        validationErrorFlow.value = null
        return true
    }

    /**
     * Reordena una actividad moviéndola al día anterior (-1) o siguiente (+1)
     * dentro de los límites del itinerario (RF-08).
     */
    fun moveActivityDay(trip: Trip, item: ItineraryItem, delta: Int) {
        val newDay = (item.dayNumber + delta).coerceIn(1, trip.daysCount)
        if (newDay == item.dayNumber) return
        viewModelScope.launch {
            tripRepository.saveItineraryItem(item.copy(dayNumber = newDay))
        }
    }

    fun deleteActivity(itemId: String) {
        viewModelScope.launch {
            tripRepository.deleteItineraryItem(itemId)
        }
    }
}
