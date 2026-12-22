package com.perutravel.app.feature.auth.domain

import com.perutravel.app.core.common.AppResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun loginWithEmail(email: String, pass: String): AppResult<User>
    suspend fun registerWithEmail(name: String, email: String, pass: String): AppResult<User>
    suspend fun loginWithGoogle(
        idToken: String?,
        displayName: String?,
        email: String?,
        photoUrl: String?
    ): AppResult<User>
    suspend fun loginAsGuest(): AppResult<User>
    suspend fun updateUserName(newName: String): AppResult<User>
    suspend fun logout()
}
