package com.perutravel.app.feature.auth.data

import kotlinx.serialization.Serializable

@Serializable
data class RegisteredAccount(
    val name: String,
    val email: String,
    val passwordHash: String,
    val photoUrl: String? = null
)
