package com.perutravel.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.perutravel.app.core.database.dao.BookingDao
import com.perutravel.app.core.database.dao.ChecklistItemDao
import com.perutravel.app.core.database.dao.DestinationDao
import com.perutravel.app.core.database.dao.FavoriteDao
import com.perutravel.app.core.database.dao.ItineraryItemDao
import com.perutravel.app.core.database.dao.TripDao
import com.perutravel.app.core.database.entity.BookingEntity
import com.perutravel.app.core.database.entity.ChecklistItemEntity
import com.perutravel.app.core.database.entity.DestinationEntity
import com.perutravel.app.core.database.entity.FavoriteEntity
import com.perutravel.app.core.database.entity.ItineraryItemEntity
import com.perutravel.app.core.database.entity.TripEntity

@Database(
    entities = [
        DestinationEntity::class,
        FavoriteEntity::class,
        TripEntity::class,
        ItineraryItemEntity::class,
        ChecklistItemEntity::class,
        BookingEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PeruTravelDatabase : RoomDatabase() {
    abstract fun destinationDao(): DestinationDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun tripDao(): TripDao
    abstract fun itineraryItemDao(): ItineraryItemDao
    abstract fun checklistItemDao(): ChecklistItemDao
    abstract fun bookingDao(): BookingDao

    companion object {
        const val DATABASE_NAME = "peru_travel.db"
    }
}
