// Instrumented tests for BookingDates.kt. Run on the emulator.
// Outstanding Issues: N/A

package com.example.code

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@RunWith(AndroidJUnit4::class)
class BookingDatesTest {
    private val day = 24L * 60 * 60 * 1000
    private val start = Date(System.currentTimeMillis() + 1 * day)
    private val end =  Date(System.currentTimeMillis() + 3 * day)
    private val testDate = "2026-12-01"
    private val testDates = mutableListOf<Date>(
        Date(System.currentTimeMillis() + 1 * day),
        Date(System.currentTimeMillis() + 2 * day),
        Date(System.currentTimeMillis() + 3 * day),
        Date(System.currentTimeMillis() + 4 * day))
    @Test
    fun dayKeyReturnsCorrectDate() {
        assertEquals(testDate, dayKey(Date(System.currentTimeMillis() + 2 * day)))
    }

    @Test
    fun isDayBetweenCorrectlyReturnsTrue() {
        val date = Date(System.currentTimeMillis() + 2 * day)
        val isInBetween = isDayBetween(date, start, end)

        assertEquals(true, isInBetween)
    }

    @Test
    fun isDayBetweenCorrectlyReturnsFalse() {
        val date = Date(System.currentTimeMillis() + 4 * day)
        val isInBetween = isDayBetween(date, start, end)

        assertEquals(false, isInBetween)
    }

    @Test
    fun isRangeAvailableCorrectlyReturnsTrue() {
        assertEquals(true, isRangeAvailable(start, end, testDates))
    }

    @Test
    fun isRangeAvailableCorrectlyReturnsFalse() {
        testDates.remove(Date(System.currentTimeMillis() + 2 * day))
        assertEquals(false, isRangeAvailable(start, end, testDates))
    }
}
