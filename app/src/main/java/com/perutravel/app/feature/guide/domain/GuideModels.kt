package com.perutravel.app.feature.guide.domain

data class ChecklistItem(
    val id: String,
    val category: String,
    val title: String,
    val isChecked: Boolean,
    val isCustom: Boolean
)

data class TravelTip(
    val id: String,
    val title: String,
    val category: String,
    val body: String
)

data class UsefulPhrase(
    val id: String,
    val spanish: String,
    val quechua: String,
    val english: String
)
