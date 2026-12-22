package com.perutravel.app.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.datastore.PreferencesDataStore
import com.perutravel.app.core.datastore.UserPreferences
import com.perutravel.app.feature.auth.domain.AuthRepository
import com.perutravel.app.feature.auth.domain.User
import com.perutravel.app.feature.destination.domain.DestinationRepository
import com.perutravel.app.feature.guide.domain.GuideRepository
import com.perutravel.app.feature.planner.domain.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiData(
    val user: User? = null,
    val preferences: UserPreferences = UserPreferences(),
    val tripCount: Int = 0,
    val favoriteCount: Int = 0,
    val checklistCompleted: Int = 0,
    val checklistTotal: Int = 0
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val preferencesDataStore: PreferencesDataStore,
    private val authRepository: AuthRepository,
    private val tripRepository: TripRepository,
    private val destinationRepository: DestinationRepository,
    private val guideRepository: GuideRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            guideRepository.ensureSeedChecklist()
        }
    }

    val uiState: StateFlow<ProfileUiData> = combine(
        authRepository.currentUser,
        preferencesDataStore.userPreferences,
        tripRepository.observeTrips().map { it.size },
        destinationRepository.observeFavoriteIds().map { it.size },
        guideRepository.observeChecklist()
    ) { user, prefs, trips, favorites, checklist ->
        ProfileUiData(
            user = user,
            preferences = prefs,
            tripCount = trips,
            favoriteCount = favorites,
            checklistCompleted = checklist.count { it.isChecked },
            checklistTotal = checklist.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiData()
    )

    fun setCurrencyCode(currencyCode: String) {
        viewModelScope.launch {
            preferencesDataStore.setCurrencyCode(currencyCode)
        }
    }

    fun setLanguageTag(languageTag: String) {
        viewModelScope.launch {
            preferencesDataStore.setLanguageTag(languageTag)
        }
    }

    fun setOfflineModeOnly(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setOfflineModeOnly(enabled)
        }
    }

    fun updateUserName(newName: String) {
        viewModelScope.launch {
            authRepository.updateUserName(newName)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
