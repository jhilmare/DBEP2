package com.perutravel.app.core.datastore

data class UserPreferences(
    val languageTag: String = "es-PE",
    val currencyCode: String = "PEN",
    val offlineModeOnly: Boolean = false,
    val onboardingCompleted: Boolean = false
)
