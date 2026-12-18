package com.perutravel.app.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.common.UiState
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiData(
    val featuredDestinations: List<Destination>,
    val favoriteIds: Set<String>
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val destinationRepository: DestinationRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            destinationRepository.ensureSeedData()
        }
    }

    val uiState: StateFlow<UiState<HomeUiData>> = combine(
        destinationRepository.observeDestinations(),
        destinationRepository.observeFavoriteIds()
    ) { destinations, favoriteIds ->
        if (destinations.isEmpty()) {
            UiState.Empty("Aún no hay destinos cargados en el catálogo local.")
        } else {
            UiState.Success(
                HomeUiData(
                    featuredDestinations = destinations.take(4),
                    favoriteIds = favoriteIds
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
