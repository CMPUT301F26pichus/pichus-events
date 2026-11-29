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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.code.Message
import com.example.code.User
import com.example.code.components.BackButton
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MessagesScreen(
    receivedMessages: List<Message>,
    sentMessages: List<Message>,
    users: List<User>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val displayedMessages = if (selectedTab == 0) {
        receivedMessages
    } else {
        sentMessages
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
                text = { Text("INBOX") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("SENT") }
            )
        }

        Spacer(Modifier.height(12.dp))

        if (displayedMessages.isEmpty()) {
            Text(
                text = if (selectedTab == 0) {
                    "You have no received messages."
                } else {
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
                    val otherUserID = if (selectedTab == 0) {
                        message.senderID
                    } else {
                        message.receiverID
                    }

                    val otherUser = users.find { it.userID == otherUserID }
                    val otherName = otherUser?.name?.ifBlank { null }
                        ?: "User #$otherUserID"

                    val date = message.timestamp?.toDate()?.let {
                        SimpleDateFormat(
                            "MMM dd, yyyy h:mm a",
                            Locale.getDefault()
                        ).format(it)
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
                            Text(
                                text = if (selectedTab == 0) {
                                    "From: $otherName"
                                } else {
                                    "To: $otherName"
                                },
                                style = MaterialTheme.typography.titleSmall
                            )

                            Text(
                                text = message.content,
                                style = MaterialTheme.typography.bodyLarge
                            )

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
