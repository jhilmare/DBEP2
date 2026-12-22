package com.perutravel.app.core.network.api

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String
)

@Serializable
data class UpdateProfileRequestDto(
    val name: String,
    val photoUrl: String? = null
)

@Serializable
data class UpdateRoleRequestDto(
    val role: String
)

@Serializable
data class PlaceRequestDto(
    val name: String,
    val region: String,
    val category: String,
    val summary: String,
    val description: String,
    val altitudeMeters: Int,
    val bestSeason: String,
    val address: String? = null,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null
)

@Serializable
data class BusinessRequestDto(
    val name: String,
    val description: String,
    val category: String,
    val region: String,
    val address: String,
    val schedule: String,
    val contactPhone: String? = null,
    val contactEmail: String? = null,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null
)

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "USER",
    val photoUrl: String? = null,
    val provider: String = "EMAIL"
)

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val user: UserDto
)

@Serializable
data class PlaceDto(
    val id: String,
    val name: String,
    val region: String,
    val category: String,
    val summary: String,
    val description: String,
    val altitudeMeters: Int,
    val bestSeason: String,
    val address: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val photoUrl: String? = null,
    val popularityScore: Int = 0,
    val averageRating: Double = 0.0,
    val reviewCount: Long = 0L,
    val isFavorite: Boolean = false,
    val distanceKm: Double? = null,
    val isDemoData: Boolean = false
)

@Serializable
data class BusinessDto(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val region: String,
    val address: String,
    val schedule: String,
    val contactPhone: String? = null,
    val contactEmail: String? = null,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null,
    val ownerId: String? = null,
    val distanceKm: Double? = null
)

@Serializable
data class ItineraryItemRequestDto(
    val dayNumber: Int,
    val sortOrder: Int = 0,
    val timeLabel: String,
    val title: String,
    val placeId: String? = null,
    val notes: String = ""
)

@Serializable
data class MoveItemRequestDto(
    val dayNumber: Int,
    val sortOrder: Int = 0
)

@Serializable
data class ItineraryItemDto(
    val id: String,
    val itineraryId: String,
    val dayNumber: Int,
    val sortOrder: Int = 0,
    val timeLabel: String,
    val title: String,
    val placeId: String? = null,
    val notes: String = ""
)

@Serializable
data class ItineraryRequestDto(
    val title: String,
    val startDateIso: String,
    val daysCount: Int,
    val notes: String = ""
)

@Serializable
data class ItineraryDto(
    val id: String,
    val userId: String,
    val title: String,
    val startDateIso: String,
    val endDateIso: String,
    val daysCount: Int,
    val notes: String = "",
    val items: List<ItineraryItemDto> = emptyList()
)

@Serializable
data class ReviewRequestDto(
    val placeId: String,
    val rating: Int,
    val comment: String
)

@Serializable
data class ReviewUpdateRequestDto(
    val rating: Int,
    val comment: String
)

@Serializable
data class ReviewDto(
    val id: String,
    val placeId: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val createdAtIso: String
)

@Serializable
data class RecommendationDto(
    val place: PlaceDto,
    val score: Double,
    val reason: String
)
