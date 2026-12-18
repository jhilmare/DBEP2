package com.perutravel.app.feature.explore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationCategory
import com.perutravel.app.feature.destination.domain.DestinationRepository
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
    val favoriteIds: Set<String> = emptySet()
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val destinationRepository: DestinationRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow<DestinationCategory?>(null)

    init {
        viewModelScope.launch {
            destinationRepository.ensureSeedData()
        }
    }

    val uiState: StateFlow<ExploreUiState> = combine(
        queryFlow,
        selectedCategoryFlow,
        destinationRepository.observeDestinations(),
        destinationRepository.observeFavoriteIds()
    ) { query, category, destinations, favoriteIds ->
        val trimmed = query.trim()
        val filtered = destinations.filter { item ->
            val matchesCategory = category == null || item.category == category
            val matchesQuery = trimmed.isEmpty() ||
                item.name.contains(trimmed, ignoreCase = true) ||
                item.region.contains(trimmed, ignoreCase = true) ||
                item.summary.contains(trimmed, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        ExploreUiState(
            query = query,
            selectedCategory = category,
            destinations = filtered,
            favoriteIds = favoriteIds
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
