package com.perutravel.app.feature.destination.domain

data class Review(
    val id: String,
    val destinationId: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val createdAtIso: String
)

data class DestinationRatingSummary(
    val averageRating: Double,
    val reviewCount: Int
)

fun List<Review>.toRatingSummary(): DestinationRatingSummary? {
    if (isEmpty()) return null
    val avg = map { it.rating }.average()
    return DestinationRatingSummary(averageRating = avg, reviewCount = size)
}
