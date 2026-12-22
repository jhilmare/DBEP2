package com.perutravel.app.core.network.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato REST completo entre la app Android Perú Travel y el backend Spring Boot.
 */
interface PeruTravelApiService {

    // Autenticación
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("api/auth/logout")
    suspend fun logout()

    @GET("api/auth/me")
    suspend fun getMe(): UserDto

    // Perfil de usuario y administración
    @PUT("api/users/me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequestDto): UserDto

    @GET("api/users")
    suspend fun getAllUsers(): List<UserDto>

    @PATCH("api/users/{id}/role")
    suspend fun updateUserRole(
        @Path("id") userId: String,
        @Body request: UpdateRoleRequestDto
    ): UserDto

    // Atractivos turísticos y favoritos
    @GET("api/places")
    suspend fun getPlaces(
        @Query("region") region: String? = null,
        @Query("category") category: String? = null,
        @Query("query") query: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null
    ): List<PlaceDto>

    @GET("api/places/nearby")
    suspend fun getNearbyPlaces(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radiusKm") radiusKm: Double = 25.0
    ): List<PlaceDto>

    @POST("api/places")
    suspend fun createPlace(@Body request: PlaceRequestDto): PlaceDto

    @DELETE("api/places/{id}")
    suspend fun deletePlace(@Path("id") placeId: String)

    @POST("api/places/{id}/favorite")
    suspend fun addFavorite(@Path("id") placeId: String)

    @DELETE("api/places/{id}/favorite")
    suspend fun removeFavorite(@Path("id") placeId: String)

    // Negocios turísticos de Puno
    @GET("api/businesses")
    suspend fun getBusinesses(
        @Query("category") category: String? = null,
        @Query("region") region: String? = null,
        @Query("query") query: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null
    ): List<BusinessDto>

    @GET("api/businesses/nearby")
    suspend fun getNearbyBusinesses(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radiusKm") radiusKm: Double = 10.0
    ): List<BusinessDto>

    @POST("api/businesses")
    suspend fun createBusiness(@Body request: BusinessRequestDto): BusinessDto

    @DELETE("api/businesses/{id}")
    suspend fun deleteBusiness(@Path("id") businessId: String)

    // Itinerarios
    @GET("api/itineraries")
    suspend fun getItineraries(): List<ItineraryDto>

    @POST("api/itineraries")
    suspend fun createItinerary(@Body request: ItineraryRequestDto): ItineraryDto

    @PUT("api/itineraries/{id}")
    suspend fun updateItinerary(
        @Path("id") id: String,
        @Body request: ItineraryRequestDto
    ): ItineraryDto

    @DELETE("api/itineraries/{id}")
    suspend fun deleteItinerary(@Path("id") id: String)

    @POST("api/itineraries/{id}/items")
    suspend fun addItineraryItem(
        @Path("id") itineraryId: String,
        @Body request: ItineraryItemRequestDto
    ): ItineraryItemDto

    @PATCH("api/itineraries/{id}/items/{itemId}/move")
    suspend fun moveItineraryItem(
        @Path("id") itineraryId: String,
        @Path("itemId") itemId: String,
        @Body request: MoveItemRequestDto
    ): ItineraryItemDto

    @DELETE("api/itineraries/{id}/items/{itemId}")
    suspend fun deleteItineraryItem(
        @Path("id") itineraryId: String,
        @Path("itemId") itemId: String
    )

    // Reseñas
    @GET("api/reviews/place/{placeId}")
    suspend fun getReviewsByPlace(@Path("placeId") placeId: String): List<ReviewDto>

    @POST("api/reviews")
    suspend fun createReview(@Body request: ReviewRequestDto): ReviewDto

    @PUT("api/reviews/{id}")
    suspend fun updateReview(
        @Path("id") reviewId: String,
        @Body request: ReviewUpdateRequestDto
    ): ReviewDto

    @DELETE("api/reviews/{id}")
    suspend fun deleteReview(@Path("id") reviewId: String)

    // Recomendaciones explicables
    @GET("api/recommendations")
    suspend fun getRecommendations(
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("limit") limit: Int = 6
    ): List<RecommendationDto>
}
