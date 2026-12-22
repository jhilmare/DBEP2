package com.perutravel.app.feature.booking.domain

enum class BookingStatus(val label: String) {
    CONFIRMED("CONFIRMADA"),
    CANCELLED("CANCELADA")
}

data class Booking(
    val id: String,
    val destinationId: String,
    val destinationName: String,
    val userId: String,
    val userName: String,
    val userEmail: String,
    val numberOfTravelers: Int,
    val bookingDateIso: String,
    val totalPricePen: Double,
    val status: BookingStatus = BookingStatus.CONFIRMED,
    val createdAtIso: String,
    val specialRequests: String = ""
)
