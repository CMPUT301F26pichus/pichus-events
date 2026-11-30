package com.example.code

import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Turns a reservation into CSV text so entrants can download a copy of their reservation or cancellation
 * Outstanding Issues: N/A
 */

fun reservationToCsv(reservation: Reservation, campsite: Campsite): String {
    val dateFormat = SimpleDateFormat("MMM dd yyyy", Locale.getDefault())
    val start = reservation.startDate?.toDate()?.let { dateFormat.format(it) } ?: "TBD"
    val end = reservation.endDate?.toDate()?.let { dateFormat.format(it) } ?: "TBD"

    val header = "Campsite,Location,Start Date,End Date,Guests,Status"

    val row = listOf(
        campsite.name,
        campsite.locationName,
        start,
        end,
        reservation.guestCount.toString(),
        reservation.status
    ).joinToString(",") { "\"" + it.replace("\"", "\"\"") + "\"" } // Wrap in quotes so commas like "Edmonton, AB" stay in one column

    return header + "\n" + row
}