package com.perutravel.app.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reviews",
    indices = [Index(value = ["destinationId"])]
)
data class ReviewEntity(
    @PrimaryKey val id: String,
    val destinationId: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val createdAtIso: String
)
