package com.perutravel.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val destinationId: String,
    val destinationName: String,
    val userId: String,
    val userName: String,
    val userEmail: String,
    val numberOfTravelers: Int,
    val bookingDateIso: String,
    val totalPricePen: Double,
    val status: String,
    val createdAtIso: String,
    val specialRequests: String
)
