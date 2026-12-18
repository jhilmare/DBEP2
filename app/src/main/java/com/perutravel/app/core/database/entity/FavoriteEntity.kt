package com.perutravel.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val destinationId: String,
    val addedAtEpochMillis: Long
)
