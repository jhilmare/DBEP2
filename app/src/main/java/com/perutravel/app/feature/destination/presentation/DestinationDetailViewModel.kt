package com.perutravel.app.feature.destination.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.common.AppError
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

data class DestinationDetailUiData(
    val destination: Destination,
    val isFavorite: Boolean
)

@HiltViewModel
class DestinationDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val destinationRepository: DestinationRepository
) : ViewModel() {

    private val destinationId: String = checkNotNull(savedStateHandle["destinationId"])

    val uiState: StateFlow<UiState<DestinationDetailUiData>> = combine(
        destinationRepository.observeDestinationById(destinationId),
        destinationRepository.observeIsFavorite(destinationId)
    ) { destination, isFavorite ->
        if (destination == null) {
            UiState.Error(AppError.NotFound("No encontramos el destino seleccionado."), isRetryable = false)
        } else {
            UiState.Success(DestinationDetailUiData(destination, isFavorite))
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
}
