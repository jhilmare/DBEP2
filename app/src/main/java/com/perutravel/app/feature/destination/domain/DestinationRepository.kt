package com.perutravel.app.feature.destination.domain

import kotlinx.coroutines.flow.Flow

interface DestinationRepository {
    fun observeDestinations(): Flow<List<Destination>>
    fun observeDestinationById(id: String): Flow<Destination?>
    fun observeFavoriteIds(): Flow<Set<String>>
    fun observeIsFavorite(destinationId: String): Flow<Boolean>
    suspend fun ensureSeedData()
    suspend fun toggleFavorite(destinationId: String)
}
