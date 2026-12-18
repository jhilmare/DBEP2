package com.perutravel.app

import com.perutravel.app.feature.planner.domain.TripValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TripValidatorTest {
    @Test
    fun validTripInputReturnsNull() {
        assertNull(TripValidator.validateTripInput("Cusco y Puno", "2027-05-10", 4))
    }

    @Test
    fun invalidTripDateReturnsError() {
        assertNotNull(TripValidator.validateTripInput("Cusco", "10/05/2027", 3))
    }

    @Test
    fun computeEndDateIsoAddsDaysProperly() {
        assertEquals("2027-05-12", TripValidator.computeEndDateIso("2027-05-10", 3))
        assertEquals("2027-06-01", TripValidator.computeEndDateIso("2027-05-30", 3))
    }

    @Test
    fun validateActivityChecksBounds() {
        assertNull(TripValidator.validateActivityInput("Uros", 2, 3))
        assertNotNull(TripValidator.validateActivityInput("Uros", 4, 3))
    }
}
