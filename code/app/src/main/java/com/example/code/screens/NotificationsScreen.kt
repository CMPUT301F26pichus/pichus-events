package com.example.code.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.code.Notification
import com.example.code.NotificationService
import com.example.code.NotificationType
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Notifications screen. Shows the current user's notifications, newest first,
 * including lottery win (US 01.03.01) and lose (US 01.03.02) results.
 *
 * Outstanding Issues: N/A
 */
@Composable
fun NotificationsScreen(
    notifications: List<Notification>,
    onNotificationClick: (Notification) -> Unit = {},
    modifier: Modifier = Modifier,
    isOwner: Boolean = false,
    isAdmin: Boolean = false,
    sentNotifications: List<Notification> = emptyList(),
    allNotifications: List<Notification> = emptyList()
) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }

    val dateFormat = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault())

    val displayedNotifications = when {
        isAdmin -> when (selectedTab) {
            0 -> notifications
            1 -> sentNotifications
            else -> allNotifications
        }
        isOwner -> when (selectedTab) {
            0 -> notifications
            else -> sentNotifications
        }
        else -> notifications
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "NOTIFICATIONS",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 12.dp)
        )

        if (isAdmin) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("INBOX") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("SENT") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("ALL") })
            }
        } else if (isOwner) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selectedTab == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("INBOX")
                }
                Button(
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selectedTab == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("SENT")
                }
            }
        }

        if (displayedNotifications.isEmpty()) {
            val emptyMessage = when {
                isAdmin -> when (selectedTab) {
                    0 -> "No notifications received yet."
                    1 -> "You haven't sent any notifications yet."
                    else -> "No notifications in the system yet."
                }
                isOwner -> if (selectedTab == 1) "No sent notifications yet." else "No notifications yet."
                else -> "No notifications yet."
            }
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().padding(top = 12.dp)
            ) {
                items(displayedNotifications) { notification ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (!isAdmin || selectedTab == 0) {
                                    Modifier.clickable { onNotificationClick(notification) }
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = notificationTitle(notification),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = notification.message.content,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (isAdmin && selectedTab != 0) {
                                Text(
                                    text = "From: ${if (notification.message.senderID == NotificationService.SYSTEM_ID) "System" else notification.message.senderID}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    text = "To: ${notification.message.receiverID}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            notification.message.timestamp?.let { time ->
                                Text(
                                    text = dateFormat.format(time.toDate()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Picks a heading for a notification based on what it is about.
 *
 * @param type what the notification is about
 * @return heading shown at the top of the notification card
 */
fun notificationTitle(notification: Notification): String {
    return when (notification.type) {
        NotificationType.LOTTERY_WON -> "Lottery Results: You Won!"
        NotificationType.LOTTERY_LOST -> "Lottery Results: Not Selected"
        NotificationType.JOINED_WAITLIST -> "Joined Waitlist"
        NotificationType.RESERVATION_CONFIRMED -> "Reservation Confirmed"
        NotificationType.RESERVATION_CANCELLED -> "Reservation Cancelled"
        NotificationType.OWNER_ANNOUNCEMENT -> {
            if (notification.message.content.contains("collaborate", ignoreCase = true)) {
                "Potential Collaboration"
            } else {
                "Notification From Owner"
            }
        }
        NotificationType.ENTRANT_MESSAGE -> "New Message"
    }
}
