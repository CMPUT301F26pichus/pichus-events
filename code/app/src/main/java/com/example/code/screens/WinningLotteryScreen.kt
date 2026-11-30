package com.example.code.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.code.Availability
import com.example.code.Campsite
import com.example.code.Lottery
import com.example.code.Reservation
import com.example.code.availableBookingDays
import com.example.code.components.BackButton
import com.example.code.isRangeAvailable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Winning lottery screen. A winner chooses a campsite if the lottery had more than one (US 01.04.02),
 * sees the available dates (US 01.04.01), and picks a start date, end date and number of guests.
 * They can also decline the win (US 01.04.03).
 * Outstanding Issues: N/A
 */
@Composable
fun WinningLotteryScreen(
    lottery: Lottery, // Lottery that was won
    campsites: List<Campsite>, // Campsites in this lottery
    availabilities: List<Availability>,
    reservations: List<Reservation>,
    onConfirm: (campsite: Campsite, start: Date, end: Date, guests: Int) -> Unit,
    onDecline: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    // If the lottery only has one campsite, it is chosen automatically
    var selectedCampsite by remember(lottery.lotteryID, campsites.size) {
        mutableStateOf(campsites.singleOrNull())
    }
    // Picked dates reset whenever a different campsite is chosen
    var startDate by remember(selectedCampsite?.id) { mutableStateOf<Date?>(null) }
    var endDate by remember(selectedCampsite?.id) { mutableStateOf<Date?>(null) }
    var guestsText by remember { mutableStateOf("") }
    var showDeclineConfirmation by remember { mutableStateOf(false) }
    var rulesConfirmed by remember { mutableStateOf(false) }

    val availableDays = selectedCampsite?.let {
        availableBookingDays(it.id, lottery, availabilities, reservations)
    } ?: emptyList()
    val guests = guestsText.toIntOrNull()
    val guestsValid = guests != null && guests in 1..(selectedCampsite?.occupancy ?: 0)
    val datesPicked = startDate != null && endDate != null
    val rangeValid = datesPicked && isRangeAvailable(startDate!!, endDate!!, availableDays)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BackButton(onBack = onBack)

        Text(text = "YOU WON THE LOTTERY!", style = MaterialTheme.typography.titleLarge)

        // The lottery's campsites couldn't be found (for example, a campsite was deleted)
        if (campsites.isEmpty()) {
            Text(
                text = "The campsites in this lottery could not be found. They may have been removed.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Step 1: choose a campsite, only for multiple campsite lotteries (US 01.04.02)
        if (campsites.size > 1) {
            Text(text = "Choose a campsite", style = MaterialTheme.typography.titleMedium)
            campsites.forEach { campsite ->
                if (campsite.id == selectedCampsite?.id) {
                    Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                        Text(campsite.name)
                    }
                } else {
                    OutlinedButton(onClick = { selectedCampsite = campsite }, modifier = Modifier.fillMaxWidth()) {
                        Text(campsite.name)
                    }
                }
            }
        }

        val campsite = selectedCampsite
        if (campsite != null) {
            Text(text = campsite.name.uppercase(), style = MaterialTheme.typography.titleMedium)
            Text(text = campsite.locationName, style = MaterialTheme.typography.bodyMedium)
            Text(text = "Max Occupancy: ${campsite.occupancy}", style = MaterialTheme.typography.bodyMedium)

            // Step 2: pick a start and end date from the available days (US 01.04.01)
            Text(text = "Available dates", style = MaterialTheme.typography.titleMedium)
            if (availableDays.isEmpty()) {
                Text(text = "No dates are available for this campsite.", style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(text = "Tap your start date, then your end date.", style = MaterialTheme.typography.bodySmall)
                availableDays.forEach { day ->
                    // A day is highlighted if it is the start date or inside the picked range
                    val start = startDate
                    val end = endDate
                    val isSelected = start != null &&
                            (day == start || (end != null && !day.before(start) && !day.after(end)))

                    val onDayClick: () -> Unit = {
                        if (start == null || end != null || day.before(start)) {
                            // Start a new selection
                            startDate = day
                            endDate = null
                        } else {
                            endDate = day
                        }
                    }

                    if (isSelected) {
                        Button(onClick = onDayClick, modifier = Modifier.fillMaxWidth()) {
                            Text(dateFormat.format(day))
                        }
                    } else {
                        OutlinedButton(onClick = onDayClick, modifier = Modifier.fillMaxWidth()) {
                            Text(dateFormat.format(day))
                        }
                    }
                }
            }

            if (datesPicked && !rangeValid) {
                Text(
                    text = "Some days between your start and end date are not available. Please pick different dates.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Step 3: number of guests, up to the campsite's max occupancy
            OutlinedTextField(
                value = guestsText,
                onValueChange = { input -> guestsText = input.filter { it.isDigit() } },
                label = { Text("Number of guests (max ${campsite.occupancy})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("guestsField")
            )
            if (guestsText.isNotBlank() && !guestsValid) {
                Text(
                    text = "Enter between 1 and ${campsite.occupancy} guests.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (campsite.policy.isNotBlank()) {
                Text(text = "Campsite Rules and Policies", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                Text(text = campsite.policy, style = MaterialTheme.typography.bodySmall)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Checkbox(
                    checked = rulesConfirmed,
                    onCheckedChange = { rulesConfirmed = it }
                )
                Text(
                    text = "I confirm that I have read and agree to the campsite rules and policies.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        
        if (selectedCampsite != null && (!rangeValid || !guestsValid || !rulesConfirmed)) {
            val missing = mutableListOf<String>()
            if (!rangeValid) missing.add("pick valid dates")
            if (!guestsValid) missing.add("enter valid guests")
            if (!rulesConfirmed) missing.add("confirm rules")
            
            Text(
                text = "Missing: ${missing.joinToString(", ")}.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = { onConfirm(selectedCampsite!!, startDate!!, endDate!!, guests!!) },
            enabled = selectedCampsite != null && rangeValid && guestsValid && rulesConfirmed,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("CONFIRM")
        }

        // Decline the win (US 01.04.03)
        Button(
            onClick = { showDeclineConfirmation = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("DECLINE")
        }

        Spacer(Modifier.height(16.dp))
    }

    // Ask before declining, since it can't be undone
    if (showDeclineConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeclineConfirmation = false },
            title = { Text("Decline Win?") },
            text = { Text("Are you sure? You won't be able to reserve this campsite from this lottery.") },
            confirmButton = {
                Button(onClick = {
                    showDeclineConfirmation = false
                    onDecline()
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    )
                ) {
                    Text("DECLINE")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeclineConfirmation = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                ) {
                    Text("CANCEL")
                }
            }
        )
    }
}