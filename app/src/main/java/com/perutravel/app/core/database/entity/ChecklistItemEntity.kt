package com.perutravel.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checklist_items")
data class ChecklistItemEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val isChecked: Boolean = false,
    val isCustom: Boolean = false
)
