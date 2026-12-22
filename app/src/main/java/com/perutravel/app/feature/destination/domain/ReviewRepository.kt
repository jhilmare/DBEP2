package com.perutravel.app.feature.destination.domain

import kotlinx.coroutines.flow.Flow

interface ReviewRepository {
    fun observeAllReviews(): Flow<List<Review>>
    fun observeReviewsForDestination(destinationId: String): Flow<List<Review>>
    suspend fun ensureSeedReviews()
    suspend fun saveReview(review: Review)
    suspend fun deleteReview(reviewId: String)
}
