package com.perutravel.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.perutravel.app.core.database.entity.ItineraryItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItineraryItemDao {
    @Query("SELECT * FROM itinerary_items ORDER BY dayNumber ASC, timeLabel ASC, title ASC")
    fun observeAll(): Flow<List<ItineraryItemEntity>>

    @Query("SELECT * FROM itinerary_items WHERE tripId = :tripId ORDER BY dayNumber ASC, timeLabel ASC, title ASC")
    fun observeByTripId(tripId: String): Flow<List<ItineraryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ItineraryItemEntity)

    @Query("DELETE FROM itinerary_items WHERE id = :id")
    suspend fun deleteById(id: String)
}
