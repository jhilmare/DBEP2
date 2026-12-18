package com.perutravel.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey val id: String,
    val title: String,
    val startDateIso: String,
    val endDateIso: String,
    val daysCount: Int,
    val notes: String
)
