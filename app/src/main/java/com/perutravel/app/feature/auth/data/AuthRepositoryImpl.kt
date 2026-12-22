package com.perutravel.app.feature.auth.data

import com.perutravel.app.core.common.AppError
import com.perutravel.app.core.common.AppResult
import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.datastore.PreferencesDataStore
import com.perutravel.app.feature.auth.domain.AuthProvider
import com.perutravel.app.feature.auth.domain.AuthRepository
import com.perutravel.app.feature.auth.domain.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val preferencesDataStore: PreferencesDataStore,
    private val json: Json,
    private val dispatchers: DispatcherProvider
) : AuthRepository {

    override val currentUser: Flow<User?> = preferencesDataStore.currentUserJson.map { raw ->
        if (raw.isNullOrBlank()) null
        else runCatching { json.decodeFromString<User>(raw) }.getOrNull()
    }

    override suspend fun loginWithEmail(email: String, pass: String): AppResult<User> =
        withContext(dispatchers.io) {
            val cleanEmail = email.trim().lowercase()
            if (cleanEmail.isBlank() || pass.isBlank()) {
                return@withContext AppResult.Error(
                    AppError.Validation("Por favor ingresa tu correo y contraseña.")
                )
            }

            val registeredMap = getRegisteredAccountsMap()
            val account = registeredMap[cleanEmail]

            if (account == null) {
                return@withContext AppResult.Error(
                    AppError.NotFound("No existe una cuenta registrada con este correo.")
                )
            }

            if (account.passwordHash != hashPassword(pass)) {
                return@withContext AppResult.Error(
                    AppError.Validation("La contraseña ingresada es incorrecta.")
                )
            }

            val user = User(
                id = "user_${cleanEmail.hashCode()}",
                name = account.name,
                email = account.email,
                photoUrl = account.photoUrl,
                provider = AuthProvider.EMAIL
            )

            preferencesDataStore.saveCurrentUserJson(json.encodeToString(user))
            AppResult.Success(user)
        }

    override suspend fun registerWithEmail(
        name: String,
        email: String,
        pass: String
    ): AppResult<User> = withContext(dispatchers.io) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()

        if (cleanName.length < 2) {
            return@withContext AppResult.Error(
                AppError.Validation("Ingresa tu nombre completo (mínimo 2 caracteres).")
            )
        }

        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return@withContext AppResult.Error(
                AppError.Validation("Ingresa un correo electrónico válido.")
            )
        }

        if (pass.length < 6) {
            return@withContext AppResult.Error(
                AppError.Validation("La contraseña debe tener al menos 6 caracteres.")
            )
        }

        val registeredMap = getRegisteredAccountsMap().toMutableMap()
        if (registeredMap.containsKey(cleanEmail)) {
            return@withContext AppResult.Error(
                AppError.Validation("Ya existe una cuenta creada con este correo. Inicia sesión.")
            )
        }

        val newAccount = RegisteredAccount(
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashPassword(pass)
        )
        registeredMap[cleanEmail] = newAccount
        preferencesDataStore.saveRegisteredUsersJson(json.encodeToString(registeredMap))

        val user = User(
            id = "user_${cleanEmail.hashCode()}",
            name = cleanName,
            email = cleanEmail,
            provider = AuthProvider.EMAIL
        )
        preferencesDataStore.saveCurrentUserJson(json.encodeToString(user))
        AppResult.Success(user)
    }

    override suspend fun loginWithGoogle(
        idToken: String?,
        displayName: String?,
        email: String?,
        photoUrl: String?
    ): AppResult<User> = withContext(dispatchers.io) {
        val googleEmail = email?.trim()?.lowercase() ?: "usuario.google@gmail.com"
        val googleName = displayName?.ifBlank { "Viajero Google" } ?: "Viajero Google"

        val user = User(
            id = idToken ?: "google_${UUID.randomUUID()}",
            name = googleName,
            email = googleEmail,
            photoUrl = photoUrl ?: "https://lh3.googleusercontent.com/a/default-user",
            provider = AuthProvider.GOOGLE
        )

        preferencesDataStore.saveCurrentUserJson(json.encodeToString(user))
        AppResult.Success(user)
    }

    override suspend fun loginAsGuest(): AppResult<User> = withContext(dispatchers.io) {
        val guestUser = User(
            id = "guest_${System.currentTimeMillis()}",
            name = "Viajero Invitado",
            email = "invitado@perutravel.app",
            provider = AuthProvider.GUEST
        )
        preferencesDataStore.saveCurrentUserJson(json.encodeToString(guestUser))
        AppResult.Success(guestUser)
    }

    override suspend fun logout() = withContext(dispatchers.io) {
        preferencesDataStore.saveCurrentUserJson(null)
    }

    private suspend fun getRegisteredAccountsMap(): Map<String, RegisteredAccount> {
        val rawJson = preferencesDataStore.registeredUsersJson.first()
        if (rawJson.isNullOrBlank()) return emptyMap()
        return runCatching {
            json.decodeFromString<Map<String, RegisteredAccount>>(rawJson)
        }.getOrElse { emptyMap() }
    }

    private fun hashPassword(password: String): String {
        return password.reversed() + "_pt_salt_2027"
    }
}
