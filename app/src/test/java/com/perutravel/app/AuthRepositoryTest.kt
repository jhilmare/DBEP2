package com.perutravel.app

import com.perutravel.app.feature.auth.domain.AuthProvider
import com.perutravel.app.feature.auth.domain.User
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthRepositoryTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun userSerializationAndDeserializationWorks() {
        val user = User(
            id = "usr_123",
            name = "Juan Perez",
            email = "juan@gmail.com",
            photoUrl = "https://example.com/photo.png",
            provider = AuthProvider.GOOGLE
        )

        val jsonString = json.encodeToString(user)
        val decodedUser = json.decodeFromString<User>(jsonString)

        assertEquals(user, decodedUser)
        assertEquals(AuthProvider.GOOGLE, decodedUser.provider)
    }

    @Test
    fun guestUserSerializationWorks() {
        val guest = User(
            id = "guest_999",
            name = "Viajero Invitado",
            email = "invitado@perutravel.app",
            provider = AuthProvider.GUEST
        )

        val jsonString = json.encodeToString(guest)
        val decoded = json.decodeFromString<User>(jsonString)

        assertEquals(guest, decoded)
        assertEquals(AuthProvider.GUEST, decoded.provider)
    }
}
