package com.example.code.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.code.Campsite
import com.example.code.Reservation
import com.example.code.reservationToCsv
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

/** Responsible for displaying a selected reservation's details and allows
 *  for cancellations.
 * Outstanding Issues: N/A
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationDetailsScreen(
    reservation: Reservation,
    campsite: Campsite,
    userRole: String,
    onBack: () -> Unit,
    onCancelReservation: () -> Unit,
    onRate: (Int)->Unit,
    existingReview: String? = null,
    onPostReview: (String) -> Unit = {},
    onMessageOwner: (String) -> Unit = {},
    entrantName: String? = null,
    onMessageEntrant: (String) -> Unit = {},
    onRejectReservation: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val startString = reservation.startDate?.toDate()?.let { dateFormat.format(it) } ?: "TBD"
    val endString = reservation.endDate?.toDate()?.let { dateFormat.format(it) } ?: "TBD"
    var showMessageDialog by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }
    var messageSent by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) } // "are you sure" before cancellation
    val context = LocalContext.current
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) { //null if user backs out
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(reservationToCsv(reservation, campsite).toByteArray())
            }
            Toast.makeText(context, "CSV Saved!", Toast.LENGTH_SHORT).show()
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(campsite.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 0.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Location: ${campsite.locationName}")
            Text(text = "Number of Guests: ${reservation.guestCount}")
            Text(text = "Confirmed Dates:\n$startString - $endString")
            Text(text = "Details:\n${campsite.policy}")

            if (userRole.equals("Campsite Owner", ignoreCase = true) && entrantName != null) {
                Text(text = "Entrant: $entrantName", style = MaterialTheme.typography.bodyLarge)
            }

            // Download a copy of the reservation confirmation or cancellation
            if (userRole == "Entrant" || userRole == "Admin") {
                Button(
                    onClick = { csvLauncher.launch("${campsite.name}_${reservation.status.lowercase()}.csv") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("DOWNLOAD CSV")
                }
            }

            if (reservation.status == "CANCELLED") {

                Text(
                    text = "CANCELLED",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp)
                )
            } else if (reservation.status == "ACTIVE" && reservation.endDate != null && reservation.endDate >= Timestamp.now()) {
                if (userRole == "Entrant" || userRole == "Admin") {
                    Button(
                        onClick = { showMessageDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("MESSAGE OWNER")
                    }
                    if (messageSent) {
                        Text("Message sent!", style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { showCancelDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    ) {
                        Text("CANCEL RESERVATION")
                    }
                } else if (userRole.equals("Campsite Owner", ignoreCase = true)) {
                    if (reservation.agreedToRules) {
                        Text("RULES & POLICIES\n✅ Camper has accepted rules and policies of campsite")
                    } else {
                        Text(
                            text = "RULES & POLICIES\n❌ Camper did not accept rules and policies of campsite",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showMessageDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("MESSAGE")
                        }

                        Button(
                            onClick = onRejectReservation,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text("REJECT")
                        }
                    }
                    if (messageSent) {
                        Text("Message sent!", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            } else {
                if (userRole == "Entrant" || userRole == "Admin") {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    var currentRating by remember { mutableIntStateOf(reservation.rating) }
                    var hasRated by remember { mutableStateOf(reservation.rating > 0) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        for (i in 1..5) {
                            IconButton(
                                onClick = { currentRating = i },
                                enabled = !hasRated
                            ) {
                                Icon(
                                    imageVector = if (i <= currentRating) Icons.Filled.Star else Icons.Outlined.Star,
                                    contentDescription = "Rate $i Stars",
                                    modifier = Modifier.size(40.dp),
                                    tint = if (i <= currentRating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onRate(currentRating)
                            hasRated = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        enabled = currentRating > 0 && !hasRated
                    ) {
                        Text(if (hasRated) "RATED!" else "LEAVE RATING!")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    var reviewText by remember(existingReview) {
                        mutableStateOf(existingReview ?: "")
                    }
                    var hasReviewed by remember(existingReview) {
                        mutableStateOf(!existingReview.isNullOrBlank())
                    }

                    Text(
                        text = "Write a Review",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Share your experience...") },
                        enabled = !hasReviewed,
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onPostReview(reviewText.trim())
                            hasReviewed = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        enabled = reviewText.isNotBlank() && !hasReviewed
                    ) {
                        Text(if (hasReviewed) "REVIEW POSTED!" else "POST REVIEW")
                    }
                }
            }
        }
    }

    // Popup to ask before cancelling reservation since it can't be undone
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Reservation?") },
            text = { Text("Are you sure you want to cancel your reservation at ${campsite.name}?")},
            confirmButton = {
                Button(
                    onClick = {
                        showCancelDialog = false
                        onCancelReservation()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    )
                ) {
                    Text("YES, CANCEL")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCancelDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                ) {
                    Text("KEEP IT")
                }
            }

        )
    }
    // Popup to write a message to the campsite owner

    if (showMessageDialog) {
        AlertDialog(
            onDismissRequest = { showMessageDialog = false },
            title = { Text(if (userRole.equals("Campsite Owner", ignoreCase = true)) "Message Entrant" else "Message Owner") },
            text = {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Type a message...")},
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (userRole.equals("Campsite Owner", ignoreCase = true)) {
                            onMessageEntrant(messageText)
                        } else {
                            onMessageOwner(messageText)
                        }
                        messageText = ""
                        showMessageDialog = false
                        messageSent = true
                    },
                    enabled = messageText.isNotBlank() // Can't be empty message
                ) {
                    Text("SEND")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showMessageDialog = false},
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                ) {
                    Text("CANCEL")
                }
            }
        )
    }
}