package com.example.code

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Unit tests for working out which dates a lottery winner can book (US 01.04.01).
 */
class BookingDatesTest {

    // Makes a date at midnight
    private fun day(year: Int, month: Int, dayOfMonth: Int): Date {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, dayOfMonth, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }

    // Turns dates into strings like 2026-12-07 so they are easy to compare
    private fun keys(dates: List<Date>): List<String> {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dates.map { format.format(it) }
    }

    // Booking period is all of December 2026
    private val lottery = Lottery(
        lotteryID = "lottery1",
        bookingStart = Timestamp(day(2026, 12, 1)),
        bookingEnd = Timestamp(day(2026, 12, 31))
    )

    // camp1 is available Nov 30 (outside the booking period) and Dec 7 to 10
    private val availabilities = listOf(
        Availability(
            "camp1", mutableListOf(
                Timestamp(day(2026, 11, 30)),
                Timestamp(day(2026, 12, 7)),
                Timestamp(day(2026, 12, 8)),
                Timestamp(day(2026, 12, 9)),
                Timestamp(day(2026, 12, 10))
            )
        )
    )

    @Test
    fun onlyIncludesDaysInBookingPeriod() {
        val result = availableBookingDays("camp1", lottery, availabilities, emptyList())
        assertEquals(listOf("2026-12-07", "2026-12-08", "2026-12-09", "2026-12-10"), keys(result))
    }

    @Test
    fun excludesDaysTakenByActiveReservation() {
        val reservation = Reservation(
            campsiteID = "camp1",
            startDate = Timestamp(day(2026, 12, 8)),
            endDate = Timestamp(day(2026, 12, 9)),
            status = "ACTIVE"
        )
        val result = availableBookingDays("camp1", lottery, availabilities, listOf(reservation))
        assertEquals(listOf("2026-12-07", "2026-12-10"), keys(result))
    }

    @Test
    fun cancelledReservationDoesNotTakeDays() {
        val reservation = Reservation(
            campsiteID = "camp1",
            startDate = Timestamp(day(2026, 12, 8)),
            endDate = Timestamp(day(2026, 12, 9)),
            status = "CANCELLED"
        )
        val result = availableBookingDays("camp1", lottery, availabilities, listOf(reservation))
        assertEquals(4, result.size)
    }

    @Test
    fun otherCampsitesDatesAreIgnored() {
        val result = availableBookingDays("camp2", lottery, availabilities, emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun rangeWithAllDaysAvailableIsValid() {
        val available = listOf(day(2026, 12, 7), day(2026, 12, 8), day(2026, 12, 9))
        assertTrue(isRangeAvailable(day(2026, 12, 7), day(2026, 12, 9), available))
    }

    @Test
    fun rangeWithGapIsInvalid() {
        // Dec 8 is missing
        val available = listOf(day(2026, 12, 7), day(2026, 12, 9))
        assertFalse(isRangeAvailable(day(2026, 12, 7), day(2026, 12, 9), available))
    }
}