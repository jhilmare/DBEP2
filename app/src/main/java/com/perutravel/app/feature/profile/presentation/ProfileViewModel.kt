package com.perutravel.app.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.datastore.PreferencesDataStore
import com.perutravel.app.core.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesDataStore.userPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    fun setCurrencyCode(currencyCode: String) {
        viewModelScope.launch {
            preferencesDataStore.setCurrencyCode(currencyCode)
        }
    }

    fun setOfflineModeOnly(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setOfflineModeOnly(enabled)
        }
    }
}
