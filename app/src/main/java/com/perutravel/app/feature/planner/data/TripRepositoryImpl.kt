package com.perutravel.app.feature.planner.data

import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.database.dao.ItineraryItemDao
import com.perutravel.app.core.database.dao.TripDao
import com.perutravel.app.core.database.entity.ItineraryItemEntity
import com.perutravel.app.core.database.entity.TripEntity
import com.perutravel.app.feature.planner.domain.ItineraryItem
import com.perutravel.app.feature.planner.domain.Trip
import com.perutravel.app.feature.planner.domain.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripRepositoryImpl @Inject constructor(
    private val tripDao: TripDao,
    private val itineraryItemDao: ItineraryItemDao,
    private val dispatchers: DispatcherProvider
) : TripRepository {

    override fun observeTrips(): Flow<List<Trip>> = combine(
        tripDao.observeAll(),
        itineraryItemDao.observeAll()
    ) { trips, items ->
        val itemsByTrip = items.groupBy { it.tripId }
        trips.map { entity ->
            Trip(
                id = entity.id,
                title = entity.title,
                startDateIso = entity.startDateIso,
                endDateIso = entity.endDateIso,
                daysCount = entity.daysCount,
                notes = entity.notes,
                items = itemsByTrip[entity.id].orEmpty().map { it.toDomain() }
            )
        }
    }

    override suspend fun saveTrip(trip: Trip) = withContext(dispatchers.io) {
        tripDao.upsert(
            TripEntity(
                id = trip.id,
                title = trip.title.trim(),
                startDateIso = trip.startDateIso.trim(),
                endDateIso = trip.endDateIso.trim(),
                daysCount = trip.daysCount,
                notes = trip.notes.trim()
            )
        )
    }

    override suspend fun deleteTrip(tripId: String) = withContext(dispatchers.io) {
        tripDao.deleteById(tripId)
    }

    override suspend fun saveItineraryItem(item: ItineraryItem) = withContext(dispatchers.io) {
        itineraryItemDao.upsert(
            ItineraryItemEntity(
                id = item.id,
                tripId = item.tripId,
                dayNumber = item.dayNumber,
                timeLabel = item.timeLabel.trim(),
                title = item.title.trim(),
                destinationId = item.destinationId,
                notes = item.notes.trim()
            )
        )
    }

    override suspend fun deleteItineraryItem(itemId: String) = withContext(dispatchers.io) {
        itineraryItemDao.deleteById(itemId)
    }

    private fun ItineraryItemEntity.toDomain(): ItineraryItem = ItineraryItem(
        id = id,
        tripId = tripId,
        dayNumber = dayNumber,
        timeLabel = timeLabel,
        title = title,
        destinationId = destinationId,
        notes = notes
    )
}
