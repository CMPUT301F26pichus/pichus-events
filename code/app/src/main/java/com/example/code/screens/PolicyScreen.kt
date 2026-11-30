package com.example.code.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Policy and guidelines screen (US 01.11.01). Shows the app's rules for lottery, reservations,
 * cancellations, community and data
 * Outstanding Issues: N/A
 */

@Composable
fun PolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // Stacked top to bottom and scrolls if text doens't fit
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(text = "POLICY AND GUIDELINES",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(1.dp))

        // Summary card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp), // soft shadow
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Join waitlists, winners are drawn fairly, be a good camper.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(1.dp))

        PolicySection(Icons.Default.ConfirmationNumber, "How the lottery works", "Join a waitlist during the registration period. Winners are drawn at random and notified in the app.")
        PolicySection(Icons.Default.DateRange, "Reservations", "Winners may reserve suitable dates or decline. Read each campsite's rules before confirming.")
        PolicySection(Icons.Default.Refresh, "Cancellations and refunds", "Cancel any time. If an owner rejects a reservation, you are refunded.")
        PolicySection(Icons.Default.Groups, "Community guidelines", "Keep listings accurate and appropriate. Admins may remove content that violates policy.")
        PolicySection(Icons.Default.Assessment, "Your data", "Your profile is linked to your device. Deleting your profile removes your data.")
    }
}

// Makes one heading with text underneath
// Makes one section: sage icon on the left, heading with text underneath
@Composable
private fun PolicySection(icon: ImageVector, title: String, body: String) {
    Row(modifier = Modifier.padding(vertical = 6.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = null, // decoration, the heading says what it is
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}