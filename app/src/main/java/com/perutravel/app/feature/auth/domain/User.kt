package com.perutravel.app.feature.auth.domain

import kotlinx.serialization.Serializable

@Serializable
enum class AuthProvider {
    EMAIL,
    GOOGLE,
    GUEST
}

@Serializable
data class User(
    val id: String,
    val name: String,
    val email: String,
    val photoUrl: String? = null,
    val provider: AuthProvider = AuthProvider.EMAIL,
    val role: String = "USER"
)
