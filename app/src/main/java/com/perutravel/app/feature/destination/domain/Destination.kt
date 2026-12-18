package com.perutravel.app.feature.destination.domain

enum class DestinationCategory(val label: String) {
    CULTURA("Cultura"),
    NATURALEZA("Naturaleza"),
    AVENTURA("Aventura"),
    GASTRONOMIA("Gastronomía"),
    HISTORIA("Historia")
}

data class Destination(
    val id: String,
    val name: String,
    val region: String,
    val category: DestinationCategory,
    val summary: String,
    val description: String,
    val altitudeMeters: Int,
    val bestSeason: String,
    val isDemoData: Boolean = true
)
