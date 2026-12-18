package com.perutravel.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "destinations")
data class DestinationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val region: String,
    val category: String,
    val summary: String,
    val description: String,
    val altitudeMeters: Int,
    val bestSeason: String,
    val isDemoData: Boolean = true
)
