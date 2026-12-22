package com.perutravel.app.feature.explore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationCategory
import com.perutravel.app.feature.destination.domain.DestinationRatingSummary
import com.perutravel.app.feature.destination.domain.DestinationRepository
import com.perutravel.app.feature.destination.domain.ReviewRepository
import com.perutravel.app.feature.destination.domain.toRatingSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreUiState(
    val query: String = "",
    val selectedCategory: DestinationCategory? = null,
    val destinations: List<Destination> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val ratingsByDestination: Map<String, DestinationRatingSummary> = emptyMap()
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val destinationRepository: DestinationRepository,
    private val reviewRepository: ReviewRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow<DestinationCategory?>(null)

    init {
        viewModelScope.launch {
            destinationRepository.ensureSeedData()
            reviewRepository.ensureSeedReviews()
        }
    }

    val uiState: StateFlow<ExploreUiState> = combine(
        queryFlow,
        selectedCategoryFlow,
        destinationRepository.observeDestinations(),
        destinationRepository.observeFavoriteIds(),
        reviewRepository.observeAllReviews()
    ) { query, category, destinations, favoriteIds, reviews ->
        val trimmed = query.trim()
        val filtered = destinations.filter { item ->
            val matchesCategory = category == null || item.category == category
            val matchesQuery = trimmed.isEmpty() ||
                item.name.contains(trimmed, ignoreCase = true) ||
                item.region.contains(trimmed, ignoreCase = true) ||
                item.summary.contains(trimmed, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        val ratingsMap = reviews
            .groupBy { it.destinationId }
            .mapNotNull { (destId, list) -> list.toRatingSummary()?.let { destId to it } }
            .toMap()
        ExploreUiState(
            query = query,
            selectedCategory = category,
            destinations = filtered,
            favoriteIds = favoriteIds,
            ratingsByDestination = ratingsMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState()
    )

    fun onQueryChange(value: String) {
        queryFlow.value = value
    }

    fun onSelectCategory(category: DestinationCategory?) {
        selectedCategoryFlow.value = if (selectedCategoryFlow.value == category) null else category
    }

    fun toggleFavorite(destinationId: String) {
        viewModelScope.launch {
            destinationRepository.toggleFavorite(destinationId)
        }
    }
}
