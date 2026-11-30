package com.example.code.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.code.Campsite
import com.example.code.Message
import com.example.code.User
import com.example.code.components.BackButton
import java.text.SimpleDateFormat
import java.util.Locale

/** Shows all messages (sent, received)
 *  Outstanding Issues: N/A
 */
@Composable
fun MessagesScreen(
    receivedMessages: List<Message>,
    sentMessages: List<Message>,
    users: List<User>,
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false,
    allMessages: List<Message> = emptyList(),
    campsites: List<Campsite> = emptyList(),
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable(isAdmin) { mutableIntStateOf(0) }

    // Choose which messages to display based on the selected tab.
    val displayedMessages = when {
        isAdmin && selectedTab == 2 -> allMessages
        selectedTab == 0 -> receivedMessages
        else -> sentMessages
    }.sortedByDescending { it.timestamp?.toDate()?.time ?: 0L }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        BackButton(onBack = onBack)

        Text(
            text = "MESSAGES",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Inbox") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Sent") }
            )
            if (isAdmin) {
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("All") }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (displayedMessages.isEmpty()) {
            Text(
                text = when {
                    isAdmin && selectedTab == 2 ->
                        "There are no messages."
                    selectedTab == 0 ->
                        "You have no received messages."
                    else ->
                        "You have not sent any messages."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                displayedMessages.forEach { message ->
                    val sender = users.find { it.userID == message.senderID }
                    val receiver = users.find { it.userID == message.receiverID }
                    val senderName = sender?.name?.ifBlank { null } ?: "User #${message.senderID}"
                    val receiverName =
                        receiver?.name?.ifBlank { null } ?: "User #${message.receiverID}"

                    // Find campsite associated with the message
                    val campsite = campsites.find { it.id == message.campsiteID }

                    val date = message.timestamp?.toDate()?.let {
                        SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault()).format(it)
                    } ?: "Date unavailable"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Admin All tab: show both sender and receiver.
                            if (isAdmin && selectedTab == 2) {
                                Text(
                                    text = "From: $senderName",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "To: $receiverName",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (message.campsiteID.isNotBlank()) {
                                    Text(
                                        text = "Campsite: ${campsite?.name ?: message.campsiteID}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            } else {
                                // Preserve existing Inbox and Sent behaviour.
                                val otherName = if (selectedTab == 0) {
                                    senderName
                                } else {
                                    receiverName
                                }
                                Text(
                                    text = if (selectedTab == 0) {
                                        "From: $otherName"
                                    } else {
                                        "To: $otherName"
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Text(text = message.content, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = date,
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
