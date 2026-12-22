package com.perutravel.app.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.feature.auth.domain.AuthRepository
import com.perutravel.app.feature.auth.domain.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Expone el usuario activo para adaptar la barra de navegación según su rol
 * (p. ej. mostrar solo el panel administrativo a cuentas ADMIN).
 */
@HiltViewModel
class SessionNavViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {
    val currentUser: StateFlow<User?> = authRepository.currentUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )
}
