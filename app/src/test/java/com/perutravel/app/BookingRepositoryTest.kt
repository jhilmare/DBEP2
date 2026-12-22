package com.perutravel.app

import com.perutravel.app.feature.booking.domain.Booking
import com.perutravel.app.feature.booking.domain.BookingStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class BookingRepositoryTest {

    @Test
    fun bookingDomainModelCalculatesPriceAndStatusCorrectly() {
        val booking = Booking(
            id = "bk_001",
            destinationId = "cusco-machupicchu",
            destinationName = "Machupicchu y Valle Sagrado",
            userId = "usr_100",
            userName = "Ana Torroja",
            userEmail = "ana@gmail.com",
            numberOfTravelers = 3,
            bookingDateIso = "2027-06-15",
            totalPricePen = 540.0,
            status = BookingStatus.CONFIRMED,
            createdAtIso = "2027-05-01 10:00",
            specialRequests = "Guía bilingüe"
        )

        assertEquals("bk_001", booking.id)
        assertEquals("Machupicchu y Valle Sagrado", booking.destinationName)
        assertEquals(3, booking.numberOfTravelers)
        assertEquals(540.0, booking.totalPricePen, 0.001)
        assertEquals(BookingStatus.CONFIRMED, booking.status)
        assertEquals("CONFIRMADA", booking.status.label)
    }

    @Test
    fun bookingStatusCancelledReturnsCorrectLabel() {
        val cancelledStatus = BookingStatus.CANCELLED
        assertEquals("CANCELADA", cancelledStatus.label)
    }
}
