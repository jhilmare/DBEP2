package com.perutravel.app.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.network.api.BusinessDto
import com.perutravel.app.core.network.api.BusinessRequestDto
import com.perutravel.app.core.network.api.PeruTravelApiService
import com.perutravel.app.core.network.api.PlaceDto
import com.perutravel.app.core.network.api.PlaceRequestDto
import com.perutravel.app.core.network.api.UpdateRoleRequestDto
import com.perutravel.app.core.network.api.UserDto
import com.perutravel.app.core.network.toAppError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AdminTab(val label: String) {
    USERS("Usuarios"),
    PLACES("Atractivos"),
    BUSINESSES("Negocios")
}

data class AdminUiState(
    val selectedTab: AdminTab = AdminTab.USERS,
    val users: List<UserDto> = emptyList(),
    val places: List<PlaceDto> = emptyList(),
    val businesses: List<BusinessDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val api: PeruTravelApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun selectTab(tab: AdminTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val users = api.getAllUsers()
                val places = api.getPlaces()
                val businesses = api.getBusinesses()
                _uiState.update {
                    it.copy(
                        users = users,
                        places = places,
                        businesses = businesses,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = t.toAppError().userMessage
                    )
                }
            }
        }
    }

    fun updateUserRole(userId: String, newRole: String) {
        viewModelScope.launch {
            try {
                val updated = api.updateUserRole(userId, UpdateRoleRequestDto(newRole))
                _uiState.update { state ->
                    state.copy(
                        users = state.users.map { if (it.id == userId) updated else it },
                        statusMessage = "Rol actualizado a $newRole para ${updated.name}."
                    )
                }
            } catch (t: Throwable) {
                _uiState.update { it.copy(errorMessage = t.toAppError().userMessage) }
            }
        }
    }

    fun createPlace(request: PlaceRequestDto, onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                val created = api.createPlace(request)
                _uiState.update { state ->
                    state.copy(
                        places = listOf(created) + state.places,
                        statusMessage = "Atractivo \"${created.name}\" creado."
                    )
                }
                onDone()
            } catch (t: Throwable) {
                _uiState.update { it.copy(errorMessage = t.toAppError().userMessage) }
            }
        }
    }

    fun deletePlace(placeId: String) {
        viewModelScope.launch {
            try {
                api.deletePlace(placeId)
                _uiState.update { state ->
                    state.copy(
                        places = state.places.filterNot { it.id == placeId },
                        statusMessage = "Atractivo eliminado."
                    )
                }
            } catch (t: Throwable) {
                _uiState.update { it.copy(errorMessage = t.toAppError().userMessage) }
            }
        }
    }

    fun createBusiness(request: BusinessRequestDto, onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                val created = api.createBusiness(request)
                _uiState.update { state ->
                    state.copy(
                        businesses = listOf(created) + state.businesses,
                        statusMessage = "Negocio \"${created.name}\" registrado."
                    )
                }
                onDone()
            } catch (t: Throwable) {
                _uiState.update { it.copy(errorMessage = t.toAppError().userMessage) }
            }
        }
    }

    fun deleteBusiness(businessId: String) {
        viewModelScope.launch {
            try {
                api.deleteBusiness(businessId)
                _uiState.update { state ->
                    state.copy(
                        businesses = state.businesses.filterNot { it.id == businessId },
                        statusMessage = "Negocio eliminado."
                    )
                }
            } catch (t: Throwable) {
                _uiState.update { it.copy(errorMessage = t.toAppError().userMessage) }
            }
        }
    }
}
