package com.perutravel.app.feature.booking.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.datastore.PreferencesDataStore
import com.perutravel.app.feature.auth.domain.AuthRepository
import com.perutravel.app.feature.auth.domain.User
import com.perutravel.app.feature.booking.domain.Booking
import com.perutravel.app.feature.booking.domain.BookingRepository
import com.perutravel.app.feature.booking.domain.BookingStatus
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

data class BookingUiState(
    val destination: Destination? = null,
    val user: User? = null,
    val userBookings: List<Booking> = emptyList(),
    val currencyCode: String = "PEN",
    val isBookingSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class BookingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bookingRepository: BookingRepository,
    private val destinationRepository: DestinationRepository,
    private val authRepository: AuthRepository,
    preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    private val destinationId: String = checkNotNull(savedStateHandle["destinationId"])
    private val errorMessageFlow = MutableStateFlow<String?>(null)
    private val isBookingSuccessFlow = MutableStateFlow(false)

    val uiState: StateFlow<BookingUiState> = combine(
        destinationRepository.observeDestinationById(destinationId),
        authRepository.currentUser,
        bookingRepository.observeAllBookings(),
        preferencesDataStore.userPreferences,
        errorMessageFlow,
        isBookingSuccessFlow
    ) { values ->
        val destination = values[0] as Destination?
        val user = values[1] as User?
        @Suppress("UNCHECKED_CAST")
        val allBookings = values[2] as List<Booking>
        val prefs = values[3] as com.perutravel.app.core.datastore.UserPreferences
        val error = values[4] as String?
        val isSuccess = values[5] as Boolean

        val userBookings = if (user != null) {
            allBookings.filter { it.userId == user.id || it.userEmail == user.email }
        } else {
            allBookings
        }
        BookingUiState(
            destination = destination,
            user = user,
            userBookings = userBookings,
            currencyCode = prefs.currencyCode,
            isBookingSuccess = isSuccess,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookingUiState()
    )

    fun createBooking(
        travelerName: String,
        travelerEmail: String,
        bookingDateIso: String,
        numberOfTravelers: Int,
        pricePerPersonPen: Double,
        specialRequests: String
    ): Boolean {
        val dest = uiState.value.destination
        val destinationName = dest?.name ?: "Destino Perú ($destinationId)"

        if (travelerName.trim().length < 2) {
            errorMessageFlow.value = "Ingresa el nombre completo del pasajero."
            return false
        }

        if (!travelerEmail.contains("@") || !travelerEmail.contains(".")) {
            errorMessageFlow.value = "Ingresa un correo electrónico válido."
            return false
        }

        val totalPrice = pricePerPersonPen * numberOfTravelers
        val nowIso = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

        val newBooking = Booking(
            id = "bk_${UUID.randomUUID().toString().take(8)}",
            destinationId = destinationId,
            destinationName = destinationName,
            userId = uiState.value.user?.id ?: "guest_local",
            userName = travelerName.trim(),
            userEmail = travelerEmail.trim(),
            numberOfTravelers = numberOfTravelers,
            bookingDateIso = bookingDateIso.trim(),
            totalPricePen = totalPrice,
            status = BookingStatus.CONFIRMED,
            createdAtIso = nowIso,
            specialRequests = specialRequests.trim()
        )

        viewModelScope.launch {
            bookingRepository.saveBooking(newBooking)
            isBookingSuccessFlow.value = true
        }

        errorMessageFlow.value = null
        return true
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            bookingRepository.updateBookingStatus(bookingId, BookingStatus.CANCELLED)
        }
    }

    fun deleteBooking(bookingId: String) {
        viewModelScope.launch {
            bookingRepository.deleteBooking(bookingId)
        }
    }

    fun resetBookingSuccess() {
        isBookingSuccessFlow.value = false
    }

    fun clearError() {
        errorMessageFlow.value = null
    }
}
