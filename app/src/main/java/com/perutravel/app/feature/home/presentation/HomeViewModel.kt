package com.perutravel.app.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.common.UiState
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationRatingSummary
import com.perutravel.app.feature.destination.domain.DestinationRepository
import com.perutravel.app.feature.destination.domain.ReviewRepository
import com.perutravel.app.feature.destination.domain.toRatingSummary
import com.perutravel.app.feature.guide.domain.GuideRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiData(
    val featuredDestinations: List<Destination>,
    val favoriteIds: Set<String>,
    val ratingsByDestination: Map<String, DestinationRatingSummary>,
    val checklistCompleted: Int,
    val checklistTotal: Int
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val destinationRepository: DestinationRepository,
    private val reviewRepository: ReviewRepository,
    private val guideRepository: GuideRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            destinationRepository.ensureSeedData()
            reviewRepository.ensureSeedReviews()
            guideRepository.ensureSeedChecklist()
        }
    }

    val uiState: StateFlow<UiState<HomeUiData>> = combine(
        destinationRepository.observeDestinations(),
        destinationRepository.observeFavoriteIds(),
        reviewRepository.observeAllReviews(),
        guideRepository.observeChecklist()
    ) { destinations, favoriteIds, reviews, checklist ->
        if (destinations.isEmpty()) {
            UiState.Empty("Aún no hay destinos cargados en el catálogo local.")
        } else {
            val ratingsMap = reviews
                .groupBy { it.destinationId }
                .mapNotNull { (destId, list) -> list.toRatingSummary()?.let { destId to it } }
                .toMap()
            UiState.Success(
                HomeUiData(
                    featuredDestinations = destinations.take(4),
                    favoriteIds = favoriteIds,
                    ratingsByDestination = ratingsMap,
                    checklistCompleted = checklist.count { it.isChecked },
                    checklistTotal = checklist.size
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading
    )

    fun toggleFavorite(destinationId: String) {
        viewModelScope.launch {
            destinationRepository.toggleFavorite(destinationId)
        }
    }
}
