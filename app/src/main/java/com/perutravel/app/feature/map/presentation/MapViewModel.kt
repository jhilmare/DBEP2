package com.perutravel.app.feature.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.network.api.PeruTravelApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class MapItemType(val label: String) {
    PLACE("Atractivo"),
    BUSINESS("Negocio")
}

enum class MapFilter(val label: String) {
    ALL("Todos"),
    PLACES("Atractivos"),
    BUSINESSES("Negocios")
}

data class MapPointItem(
    val id: String,
    val name: String,
    val category: String,
    val region: String,
    val description: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val type: MapItemType,
    val distanceKm: Double? = null
)

data class MapUiState(
    val allItems: List<MapPointItem> = emptyList(),
    val selectedFilter: MapFilter = MapFilter.ALL,
    val selectedItem: MapPointItem? = null,
    val userLat: Double? = null,
    val userLng: Double? = null,
    val isGpsEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val visibleItems: List<MapPointItem>
        get() = allItems
            .filter {
                when (selectedFilter) {
                    MapFilter.ALL -> true
                    MapFilter.PLACES -> it.type == MapItemType.PLACE
                    MapFilter.BUSINESSES -> it.type == MapItemType.BUSINESS
                }
            }
            .sortedWith(compareBy({ it.distanceKm ?: Double.MAX_VALUE }, { it.name }))
}

@HiltViewModel
class MapViewModel @Inject constructor(
    private val api: PeruTravelApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadMapData()
    }

    fun selectFilter(filter: MapFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun selectItem(item: MapPointItem?) {
        _uiState.update { it.copy(selectedItem = item) }
    }

    fun onLocationUpdated(lat: Double, lng: Double) {
        _uiState.update { state ->
            val updatedItems = state.allItems.map { item ->
                item.copy(distanceKm = haversineKm(lat, lng, item.latitude, item.longitude))
            }
            val updatedSelected = state.selectedItem?.let { sel ->
                updatedItems.find { it.id == sel.id }
            }
            state.copy(
                allItems = updatedItems,
                selectedItem = updatedSelected,
                userLat = lat,
                userLng = lng,
                isGpsEnabled = true
            )
        }
    }

    fun loadMapData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val lat = _uiState.value.userLat
                val lng = _uiState.value.userLng

                val places = api.getPlaces(lat = lat, lng = lng).map { p ->
                    MapPointItem(
                        id = p.id,
                        name = p.name,
                        category = p.category,
                        region = p.region,
                        description = p.summary,
                        address = p.address ?: p.region,
                        latitude = p.latitude,
                        longitude = p.longitude,
                        type = MapItemType.PLACE,
                        distanceKm = p.distanceKm ?: if (lat != null && lng != null) {
                            haversineKm(lat, lng, p.latitude, p.longitude)
                        } else null
                    )
                }

                val businesses = api.getBusinesses(region = "Puno", lat = lat, lng = lng).map { b ->
                    MapPointItem(
                        id = b.id,
                        name = b.name,
                        category = b.category,
                        region = b.region,
                        description = b.description,
                        address = b.address,
                        latitude = b.latitude,
                        longitude = b.longitude,
                        type = MapItemType.BUSINESS,
                        distanceKm = b.distanceKm ?: if (lat != null && lng != null) {
                            haversineKm(lat, lng, b.latitude, b.longitude)
                        } else null
                    )
                }

                _uiState.update {
                    it.copy(
                        allItems = places + businesses,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = t.message ?: "No se pudieron cargar los puntos del mapa."
                    )
                }
            }
        }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return ((r * c) * 100.0).roundToInt() / 100.0
    }
}
