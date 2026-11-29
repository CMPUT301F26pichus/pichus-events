package com.example.code.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.example.code.Notification
import com.example.code.NotificationService
import com.example.code.NotificationType
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Notifications screen. Shows the current user's notifications, newest first,
 * including lottery win (US 01.03.01) and lose (US 01.03.02) results.
 */
@Composable
fun NotificationsScreen(
    notifications: List<Notification>,
    onNotificationClick: (Notification) -> Unit = {},
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false,
    sentNotifications: List<Notification> = emptyList(),
    allNotifications: List<Notification> = emptyList()
) {
    // 0 = Inbox, 1 = Sent, 2 = All
    var selectedAdminTab by rememberSaveable { mutableStateOf(0) }

    val dateFormat = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault())

    // Choose which notifications to display.
    val displayedNotifications = when {
        !isAdmin -> notifications
        selectedAdminTab == 0 -> notifications
        selectedAdminTab == 1 -> sentNotifications
        else -> allNotifications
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

        // Only admins get the three notification tabs
        if (isAdmin) {
            PrimaryTabRow(selectedTabIndex = selectedAdminTab) {
                Tab(selected = selectedAdminTab == 0, onClick = { selectedAdminTab = 0 }, text = { Text("INBOX") })
                Tab(selected = selectedAdminTab == 1, onClick = { selectedAdminTab = 1 }, text = { Text("SENT") })
                Tab(selected = selectedAdminTab == 2, onClick = { selectedAdminTab = 2 }, text = { Text("ALL") })
            }
        }
        if (displayedNotifications.isEmpty()) {
            val emptyMessage = when {
                !isAdmin -> "No notifications yet."
                selectedAdminTab == 0 -> "No notifications received yet."
                selectedAdminTab == 1 -> "You haven't sent any notifications yet."
                else -> "No notifications in the system yet."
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
                                if (!isAdmin || selectedAdminTab == 0) {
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
                                text = notificationTitle(notification.type),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = notification.message.content,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            // Admin can identify who sent and received each notification.
                            if (isAdmin && selectedAdminTab != 0) {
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
fun notificationTitle(type: NotificationType): String {
    return when (type) {
        NotificationType.LOTTERY_WON -> "Lottery Results: You Won!"
        NotificationType.LOTTERY_LOST -> "Lottery Results: Not Selected"
        NotificationType.JOINED_WAITLIST -> "Joined Waitlist"
        NotificationType.RESERVATION_CONFIRMED -> "Reservation Confirmed"
        NotificationType.RESERVATION_CANCELLED -> "Reservation Cancelled"
        NotificationType.OWNER_ANNOUNCEMENT -> "Notification From Owner"
        NotificationType.ENTRANT_MESSAGE -> "New Message"
    }
}