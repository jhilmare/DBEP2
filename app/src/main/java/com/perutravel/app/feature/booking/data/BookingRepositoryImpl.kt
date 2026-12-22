package com.perutravel.app.feature.booking.data

import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.database.dao.BookingDao
import com.perutravel.app.core.database.entity.BookingEntity
import com.perutravel.app.feature.booking.domain.Booking
import com.perutravel.app.feature.booking.domain.BookingRepository
import com.perutravel.app.feature.booking.domain.BookingStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepositoryImpl @Inject constructor(
    private val bookingDao: BookingDao,
    private val dispatchers: DispatcherProvider
) : BookingRepository {

    override fun observeAllBookings(): Flow<List<Booking>> =
        bookingDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeBookingsForUser(userId: String): Flow<List<Booking>> =
        bookingDao.observeByUser(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun saveBooking(booking: Booking) = withContext(dispatchers.io) {
        bookingDao.upsert(
            BookingEntity(
                id = booking.id,
                destinationId = booking.destinationId,
                destinationName = booking.destinationName,
                userId = booking.userId,
                userName = booking.userName,
                userEmail = booking.userEmail,
                numberOfTravelers = booking.numberOfTravelers,
                bookingDateIso = booking.bookingDateIso,
                totalPricePen = booking.totalPricePen,
                status = booking.status.name,
                createdAtIso = booking.createdAtIso,
                specialRequests = booking.specialRequests
            )
        )
    }

    override suspend fun updateBookingStatus(bookingId: String, status: BookingStatus) =
        withContext(dispatchers.io) {
            bookingDao.updateStatus(bookingId, status.name)
        }

    override suspend fun deleteBooking(bookingId: String) = withContext(dispatchers.io) {
        bookingDao.deleteById(bookingId)
    }

    private fun BookingEntity.toDomain(): Booking {
        val domainStatus = try {
            BookingStatus.valueOf(status)
        } catch (e: Exception) {
            BookingStatus.CONFIRMED
        }
        return Booking(
            id = id,
            destinationId = destinationId,
            destinationName = destinationName,
            userId = userId,
            userName = userName,
            userEmail = userEmail,
            numberOfTravelers = numberOfTravelers,
            bookingDateIso = bookingDateIso,
            totalPricePen = totalPricePen,
            status = domainStatus,
            createdAtIso = createdAtIso,
            specialRequests = specialRequests
        )
    }
}
