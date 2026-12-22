package com.perutravel.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.perutravel.app.core.database.dao.BookingDao
import com.perutravel.app.core.database.dao.ChecklistItemDao
import com.perutravel.app.core.database.dao.DestinationDao
import com.perutravel.app.core.database.dao.FavoriteDao
import com.perutravel.app.core.database.dao.ItineraryItemDao
import com.perutravel.app.core.database.dao.ReviewDao
import com.perutravel.app.core.database.dao.TripDao
import com.perutravel.app.core.database.entity.BookingEntity
import com.perutravel.app.core.database.entity.ChecklistItemEntity
import com.perutravel.app.core.database.entity.DestinationEntity
import com.perutravel.app.core.database.entity.FavoriteEntity
import com.perutravel.app.core.database.entity.ItineraryItemEntity
import com.perutravel.app.core.database.entity.ReviewEntity
import com.perutravel.app.core.database.entity.TripEntity

@Database(
    entities = [
        DestinationEntity::class,
        FavoriteEntity::class,
        TripEntity::class,
        ItineraryItemEntity::class,
        ChecklistItemEntity::class,
        BookingEntity::class,
        ReviewEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class PeruTravelDatabase : RoomDatabase() {
    abstract fun destinationDao(): DestinationDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun tripDao(): TripDao
    abstract fun itineraryItemDao(): ItineraryItemDao
    abstract fun checklistItemDao(): ChecklistItemDao
    abstract fun bookingDao(): BookingDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        const val DATABASE_NAME = "peru_travel.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `itinerary_items` (
                        `id` TEXT NOT NULL,
                        `tripId` TEXT NOT NULL,
                        `dayNumber` INTEGER NOT NULL,
                        `timeLabel` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `destinationId` TEXT,
                        `notes` TEXT NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_itinerary_items_tripId` ON `itinerary_items` (`tripId`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `checklist_items` (
                        `id` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `isChecked` INTEGER NOT NULL,
                        `isCustom` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bookings` (
                        `id` TEXT NOT NULL,
                        `destinationId` TEXT NOT NULL,
                        `destinationName` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `userName` TEXT NOT NULL,
                        `userEmail` TEXT NOT NULL,
                        `numberOfTravelers` INTEGER NOT NULL,
                        `bookingDateIso` TEXT NOT NULL,
                        `totalPricePen` REAL NOT NULL,
                        `status` TEXT NOT NULL,
                        `createdAtIso` TEXT NOT NULL,
                        `specialRequests` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reviews` (
                        `id` TEXT NOT NULL,
                        `destinationId` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `userName` TEXT NOT NULL,
                        `rating` INTEGER NOT NULL,
                        `comment` TEXT NOT NULL,
                        `createdAtIso` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_reviews_destinationId` ON `reviews` (`destinationId`)"
                )
            }
        }
    }
}
