package com.perutravel.app.feature.booking.domain

import kotlinx.coroutines.flow.Flow

interface BookingRepository {
    fun observeAllBookings(): Flow<List<Booking>>
    fun observeBookingsForUser(userId: String): Flow<List<Booking>>
    suspend fun saveBooking(booking: Booking)
    suspend fun updateBookingStatus(bookingId: String, status: BookingStatus)
    suspend fun deleteBooking(bookingId: String)
}
