package com.example.code

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/*
 * Helpers for working out which dates a lottery winner can book (US 01.04.01).
 * Outstanding Issues: N/A
 */

/**
 * Turns a date into a day string like 2026-12-07, so dates can be compared by day.
 */
fun dayKey(date: Date): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
}

/**
 * Checks if a date falls on or between two days.
 *
 * @param date date to check
 * @param start first day of the range
 * @param end last day of the range
 * @return true if date is on start, on end, or between them
 */
fun isDayBetween(date: Date, start: Date, end: Date): Boolean {
    val day = dayKey(date)
    return day >= dayKey(start) && day <= dayKey(end)
}

/**
 * Finds the days a winner can book a campsite: days the owner marked available,
 * inside the lottery's booking period, that are not taken by an active reservation.
 *
 * @param campsiteID campsite to check
 * @param lottery lottery that was won, for its booking period
 * @param availabilities all campsite availabilities
 * @param reservations all reservations
 * @param campsite optional Campsite object to fall back on its bookingStart/bookingEnd if availabilities is empty
 * @return bookable days, earliest first, no duplicates
 */
fun availableBookingDays(
    campsiteID: String,
    lottery: Lottery,
    availabilities: List<Availability>,
    reservations: List<Reservation>,
    campsite: Campsite? = null
): List<Date> {
    val activeReservations = reservations.filter { it.campsiteID == campsiteID && it.status == "ACTIVE" }

    var configuredDates = availabilities
        .filter { it.campsiteID == campsiteID }
        .flatMap { it.dates.orEmpty() }
        .map { it.toDate() }

    if (configuredDates.isEmpty() && campsite?.bookingStart != null && campsite.bookingEnd != null) {
        val days = mutableListOf<Date>()
        val startCal = Calendar.getInstance().apply {
            time = campsite.bookingStart!!.toDate()
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance().apply { time = campsite.bookingEnd!!.toDate() }
        while (startCal.timeInMillis <= endCal.timeInMillis) {
            days.add(startCal.time)
            startCal.add(Calendar.DAY_OF_YEAR, 1)
        }
        configuredDates = days
    }

    return configuredDates
        .filter { date ->
            val inBookingPeriod = isDayBetween(date, lottery.bookingStart.toDate(), lottery.bookingEnd.toDate())
            val alreadyBooked = activeReservations.any { res ->
                val start = res.startDate ?: return@any false
                val end = res.endDate ?: return@any false
                isDayBetween(date, start.toDate(), end.toDate())
            }
            inBookingPeriod && !alreadyBooked
        }
        .distinctBy { dayKey(it) }
        .sorted()
}

/**
 * Checks that every day from start to end is bookable, so a stay has no gaps.
 *
 * @param start first day of the stay
 * @param end last day of the stay
 * @param availableDays days that can be booked
 * @return true if every day from start to end is in availableDays
 */
fun isRangeAvailable(start: Date, end: Date, availableDays: List<Date>): Boolean {
    val availableKeys = availableDays.map { dayKey(it) }.toSet()
    val endKey = dayKey(end)
    val cal = Calendar.getInstance()
    cal.time = start
    while (dayKey(cal.time) <= endKey) {
        if (dayKey(cal.time) !in availableKeys) {
            return false
        }
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return true
}