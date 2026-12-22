package com.perutravel.app.feature.auth.data

import com.perutravel.app.core.common.AppError
import com.perutravel.app.core.common.AppResult
import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.datastore.PreferencesDataStore
import com.perutravel.app.core.network.TokenManager
import com.perutravel.app.core.network.api.LoginRequestDto
import com.perutravel.app.core.network.api.PeruTravelApiService
import com.perutravel.app.core.network.api.RegisterRequestDto
import com.perutravel.app.core.network.api.UpdateProfileRequestDto
import com.perutravel.app.core.network.api.UserDto
import com.perutravel.app.feature.auth.domain.AuthProvider
import com.perutravel.app.feature.auth.domain.AuthRepository
import com.perutravel.app.feature.auth.domain.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val preferencesDataStore: PreferencesDataStore,
    private val api: PeruTravelApiService,
    private val tokenManager: TokenManager,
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

            try {
                val response = api.login(LoginRequestDto(cleanEmail, pass))
                tokenManager.saveToken(response.accessToken)
                val user = response.user.toDomain()
                preferencesDataStore.saveCurrentUserJson(json.encodeToString(user))
                return@withContext AppResult.Success(user)
            } catch (http: HttpException) {
                return@withContext AppResult.Error(
                    when (http.code()) {
                        401, 403 -> AppError.Unauthorized("Correo o contraseña incorrectos.")
                        else -> AppError.Server(http.code())
                    }
                )
            } catch (_: IOException) {
                // Backend no disponible: fallback a cuentas locales para modo offline
                return@withContext loginOffline(cleanEmail, pass)
            } catch (t: Throwable) {
                return@withContext AppResult.Error(AppError.Unknown(t.message ?: "No se pudo iniciar sesión."))
            }
        }

    private suspend fun loginOffline(cleanEmail: String, pass: String): AppResult<User> {
        val registeredMap = getRegisteredAccountsMap()
        val account = registeredMap[cleanEmail]
            ?: return AppResult.Error(
                AppError.NotFound("Sin conexión al servidor y no existe cuenta local para este correo.")
            )
        if (account.passwordHash != hashPassword(pass)) {
            return AppResult.Error(AppError.Validation("La contraseña ingresada es incorrecta."))
        }
        val user = User(
            id = "user_${cleanEmail.hashCode()}",
            name = account.name,
            email = account.email,
            photoUrl = account.photoUrl,
            provider = AuthProvider.EMAIL
        )
        preferencesDataStore.saveCurrentUserJson(json.encodeToString(user))
        return AppResult.Success(user)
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

        try {
            val response = api.register(RegisterRequestDto(cleanName, cleanEmail, pass))
            tokenManager.saveToken(response.accessToken)
            val user = response.user.toDomain()
            preferencesDataStore.saveCurrentUserJson(json.encodeToString(user))
            return@withContext AppResult.Success(user)
        } catch (http: HttpException) {
            return@withContext AppResult.Error(
                when (http.code()) {
                    409 -> AppError.Validation("Ya existe una cuenta registrada con este correo.")
                    400 -> AppError.Validation("Revisa los datos ingresados.")
                    else -> AppError.Server(http.code())
                }
            )
        } catch (_: IOException) {
            // Fallback offline en DataStore si el servidor no está encendido
            return@withContext registerOffline(cleanName, cleanEmail, pass)
        } catch (t: Throwable) {
            return@withContext AppResult.Error(AppError.Unknown(t.message ?: "No se pudo registrar la cuenta."))
        }
    }

    private suspend fun registerOffline(
        cleanName: String,
        cleanEmail: String,
        pass: String
    ): AppResult<User> {
        val registeredMap = getRegisteredAccountsMap().toMutableMap()
        if (registeredMap.containsKey(cleanEmail)) {
            return AppResult.Error(
                AppError.Validation("Ya existe una cuenta creada con este correo. Inicia sesión.")
            )
        }
        registeredMap[cleanEmail] = RegisteredAccount(
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashPassword(pass)
        )
        preferencesDataStore.saveRegisteredUsersJson(json.encodeToString(registeredMap))

        val user = User(
            id = "user_${cleanEmail.hashCode()}",
            name = cleanName,
            email = cleanEmail,
            provider = AuthProvider.EMAIL
        )
        preferencesDataStore.saveCurrentUserJson(json.encodeToString(user))
        return AppResult.Success(user)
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
        tokenManager.clearToken()
        val guestUser = User(
            id = "guest_${System.currentTimeMillis()}",
            name = "Viajero Invitado",
            email = "invitado@perutravel.app",
            provider = AuthProvider.GUEST,
            role = "VISITOR"
        )
        preferencesDataStore.saveCurrentUserJson(json.encodeToString(guestUser))
        AppResult.Success(guestUser)
    }

    override suspend fun updateUserName(newName: String): AppResult<User> = withContext(dispatchers.io) {
        val cleanName = newName.trim()
        if (cleanName.length < 2) {
            return@withContext AppResult.Error(
                AppError.Validation("Ingresa un nombre válido (mínimo 2 caracteres).")
            )
        }
        val raw = preferencesDataStore.currentUserJson.first()
        val current = raw?.let { runCatching { json.decodeFromString<User>(it) }.getOrNull() }
            ?: return@withContext AppResult.Error(AppError.NotFound("No hay sesión activa."))

        var updated = current.copy(name = cleanName)
        if (!tokenManager.getToken().isNullOrBlank()) {
            try {
                val remote = api.updateMyProfile(UpdateProfileRequestDto(name = cleanName, photoUrl = current.photoUrl))
                updated = remote.toDomain()
            } catch (_: Exception) {
                // Si el backend no responde, mantenemos el cambio local
            }
        }

        preferencesDataStore.saveCurrentUserJson(json.encodeToString(updated))
        if (current.provider == AuthProvider.EMAIL) {
            val registeredMap = getRegisteredAccountsMap().toMutableMap()
            val key = current.email.trim().lowercase()
            registeredMap[key]?.let { existing ->
                registeredMap[key] = existing.copy(name = cleanName)
                preferencesDataStore.saveRegisteredUsersJson(json.encodeToString(registeredMap))
            }
        }
        AppResult.Success(updated)
    }

    override suspend fun logout() = withContext(dispatchers.io) {
        if (!tokenManager.getToken().isNullOrBlank()) {
            runCatching { api.logout() }
        }
        tokenManager.clearToken()
        preferencesDataStore.saveCurrentUserJson(null)
    }

    private fun UserDto.toDomain(): User = User(
        id = id,
        name = name,
        email = email,
        photoUrl = photoUrl,
        provider = runCatching { AuthProvider.valueOf(provider) }.getOrDefault(AuthProvider.EMAIL),
        role = role
    )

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
