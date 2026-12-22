package com.perutravel.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "peru_travel_preferences"
)

@Singleton
class PreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val LANGUAGE_TAG = stringPreferencesKey("language_tag")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val OFFLINE_MODE_ONLY = booleanPreferencesKey("offline_mode_only")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val CURRENT_USER_JSON = stringPreferencesKey("current_user_json")
        val REGISTERED_USERS_JSON = stringPreferencesKey("registered_users_json")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
    }

    val userPreferences: Flow<UserPreferences> = context.userPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                languageTag = prefs[Keys.LANGUAGE_TAG] ?: "es-PE",
                currencyCode = prefs[Keys.CURRENCY_CODE] ?: "PEN",
                offlineModeOnly = prefs[Keys.OFFLINE_MODE_ONLY] ?: false,
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
            )
        }

    val currentUserJson: Flow<String?> = context.userPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs -> prefs[Keys.CURRENT_USER_JSON] }

    val registeredUsersJson: Flow<String?> = context.userPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs -> prefs[Keys.REGISTERED_USERS_JSON] }

    val authToken: Flow<String?> = context.userPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs -> prefs[Keys.AUTH_TOKEN] }

    suspend fun saveAuthToken(token: String?) {
        context.userPreferencesDataStore.edit { prefs ->
            if (token == null) {
                prefs.remove(Keys.AUTH_TOKEN)
            } else {
                prefs[Keys.AUTH_TOKEN] = token
            }
        }
    }

    suspend fun saveCurrentUserJson(jsonString: String?) {
        context.userPreferencesDataStore.edit { prefs ->
            if (jsonString == null) {
                prefs.remove(Keys.CURRENT_USER_JSON)
            } else {
                prefs[Keys.CURRENT_USER_JSON] = jsonString
            }
        }
    }

    suspend fun saveRegisteredUsersJson(jsonString: String) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.REGISTERED_USERS_JSON] = jsonString
        }
    }

    suspend fun setCurrencyCode(currencyCode: String) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = currencyCode
        }
    }

    suspend fun setOfflineModeOnly(enabled: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.OFFLINE_MODE_ONLY] = enabled
        }
    }

    suspend fun setLanguageTag(languageTag: String) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_TAG] = languageTag
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }
}
