package com.perutravel.app.feature.destination.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.common.AppError
import com.perutravel.app.core.common.UiState
import com.perutravel.app.feature.auth.domain.AuthRepository
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationRatingSummary
import com.perutravel.app.feature.destination.domain.DestinationRepository
import com.perutravel.app.feature.destination.domain.Review
import com.perutravel.app.feature.destination.domain.ReviewRepository
import com.perutravel.app.feature.destination.domain.toRatingSummary
import dagger.hilt.android.lifecycle.HiltViewModel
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

data class DestinationDetailUiData(
    val destination: Destination,
    val isFavorite: Boolean,
    val reviews: List<Review>,
    val ratingSummary: DestinationRatingSummary?,
    val currentUserId: String,
    val userReview: Review?
)

@HiltViewModel
class DestinationDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val destinationRepository: DestinationRepository,
    private val reviewRepository: ReviewRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val destinationId: String = checkNotNull(savedStateHandle["destinationId"])
    private var cachedUserName: String = "Viajero Invitado"
    private var cachedUserId: String = "guest_local"

    init {
        viewModelScope.launch {
            reviewRepository.ensureSeedReviews()
        }
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                cachedUserId = user?.id ?: "guest_local"
                cachedUserName = user?.name ?: "Viajero Invitado"
            }
        }
    }

    val uiState: StateFlow<UiState<DestinationDetailUiData>> = combine(
        destinationRepository.observeDestinationById(destinationId),
        destinationRepository.observeIsFavorite(destinationId),
        reviewRepository.observeReviewsForDestination(destinationId),
        authRepository.currentUser
    ) { destination, isFavorite, reviews, user ->
        if (destination == null) {
            UiState.Error(AppError.NotFound("No encontramos el destino seleccionado."), isRetryable = false)
        } else {
            val activeUserId = user?.id ?: "guest_local"
            UiState.Success(
                DestinationDetailUiData(
                    destination = destination,
                    isFavorite = isFavorite,
                    reviews = reviews,
                    ratingSummary = reviews.toRatingSummary(),
                    currentUserId = activeUserId,
                    userReview = reviews.firstOrNull { it.userId == activeUserId }
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading
    )

    fun toggleFavorite() {
        viewModelScope.launch {
            destinationRepository.toggleFavorite(destinationId)
        }
    }

    /**
     * Registra una nueva reseña o actualiza la reseña existente del mismo usuario
     * para evitar duplicados por destino (RF-10).
     */
    fun saveOrUpdateReview(rating: Int, comment: String) {
        val cleanComment = comment.trim()
        if (cleanComment.isEmpty()) return
        val existing = (uiState.value as? UiState.Success)?.data?.userReview
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val review = Review(
            id = existing?.id ?: "rev_${UUID.randomUUID().toString().take(8)}",
            destinationId = destinationId,
            userId = cachedUserId,
            userName = cachedUserName,
            rating = rating.coerceIn(1, 5),
            comment = cleanComment,
            createdAtIso = today
        )
        viewModelScope.launch {
            reviewRepository.saveReview(review)
        }
    }

    fun deleteReview(reviewId: String) {
        viewModelScope.launch {
            reviewRepository.deleteReview(reviewId)
        }
    }
}
