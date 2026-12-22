package com.perutravel.app.feature.businesses.domain

enum class BusinessCategory(val label: String) {
    RESTAURANTE("Restaurantes"),
    HOTEL("Hoteles"),
    HOSPEDAJE("Hospedajes"),
    AGENCIA_TURISMO("Agencias"),
    TRANSPORTE_TURISTICO("Transporte"),
    GUIA_TURISTICO("Guías"),
    SERVICIO_COMPLEMENTARIO("Servicios")
}

data class Business(
    val id: String,
    val name: String,
    val description: String,
    val category: BusinessCategory,
    val region: String,
    val address: String,
    val schedule: String,
    val contactPhone: String?,
    val contactEmail: String?,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String?,
    val distanceKm: Double?
)
