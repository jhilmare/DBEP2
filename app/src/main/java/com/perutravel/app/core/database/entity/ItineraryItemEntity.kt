package com.perutravel.app.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "itinerary_items",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tripId"])]
)
data class ItineraryItemEntity(
    @PrimaryKey val id: String,
    val tripId: String,
    val dayNumber: Int,
    val timeLabel: String,
    val title: String,
    val destinationId: String? = null,
    val notes: String = ""
)
