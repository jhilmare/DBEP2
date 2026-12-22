package com.perutravel.app.core.network

import com.perutravel.app.core.datastore.PreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Administra el token JWT de sesión en memoria (para OkHttp síncrono)
 * respaldado en PreferencesDataStore.
 */
@Singleton
class TokenManager @Inject constructor(
    private val preferencesDataStore: PreferencesDataStore
) {
    @Volatile
    private var cachedToken: String? = null

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        scope.launch {
            cachedToken = preferencesDataStore.authToken.first()
        }
    }

    fun getToken(): String? = cachedToken

    suspend fun saveToken(token: String?) {
        cachedToken = token
        preferencesDataStore.saveAuthToken(token)
    }

    suspend fun clearToken() {
        cachedToken = null
        preferencesDataStore.saveAuthToken(null)
    }
}
