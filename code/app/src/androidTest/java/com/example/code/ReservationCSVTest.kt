// Instrumented tests for the .CSV file generated for a reservation. Run on the emulator.
// Outstanding Issues: N/A

package com.example.code

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

@RunWith(AndroidJUnit4::class)
class ReservationCSVTest {
    private val campsite = Campsite(name = "testSite", locationName = "Edmonton, AB")
    private val day = 24L * 60 * 60 * 1000
    private val reservation = Reservation(
        startDate = Timestamp(Date(System.currentTimeMillis() + 2 * day)),
        endDate = Timestamp(Date(System.currentTimeMillis() + 3 * day)),
        guestCount = 5)
    private val dateFormat = SimpleDateFormat("MMM dd yyyy", Locale.getDefault())
    private val start = reservation.startDate?.toDate()?.let { dateFormat.format(it) } ?: "TBD"
    private val end = reservation.endDate?.toDate()?.let { dateFormat.format(it) } ?: "TBD"

    private val header = "Campsite,Location,Start Date,End Date,Guests,Status"
    private val testRow = listOf(
        campsite.name,
        campsite.locationName,
        start,
        end,
        reservation.guestCount.toString(),
        reservation.status
    ).joinToString(",") { "\"" + it.replace("\"", "\"\"") + "\"" }

    @Test
    fun reservationToCsvGeneratesCorrectCsv() {
        assertEquals(header + "\n" + testRow, reservationToCsv(reservation, campsite))
    }
}
