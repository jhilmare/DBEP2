package com.perutravel.app.feature.planner.domain

import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeTrips(): Flow<List<Trip>>
    suspend fun saveTrip(trip: Trip)
    suspend fun deleteTrip(tripId: String)
    suspend fun saveItineraryItem(item: ItineraryItem)
    suspend fun deleteItineraryItem(itemId: String)
}
