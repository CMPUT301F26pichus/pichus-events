package com.example.code.screens

import android.R.attr.shape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxDefaults.colors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.code.User
import com.example.code.ui.theme.ButtonCream
import com.example.code.ui.theme.DeepSage

/**
 * Existing profile screen. A backup for restoring a profile on a new phone or after logging out.
 * Normally the device is recognized automatically, so users only need this once.
 */

@Composable
fun ExistingProfileScreen(
    users: List<User>, // Registered users from firestore, used to check ID
    onBack: () -> Unit, // Back to welcome screen
    onContinue: (Int) -> Unit, // When continue is tapped - carries entered ID
    modifier: Modifier = Modifier
) {
    // What user typed in input box
    var idText by rememberSaveable { mutableStateOf("") }

    // Show error if id isn't registered user
    var showError by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surfaceVariant) // sage background
        .statusBarsPadding()
    ) {

        // Back arrow in the top left
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        // Center everything
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "EXISTING PROFILE", style = MaterialTheme.typography.titleLarge)

            Text(
                text = "Welcome back! Enter your user ID.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                value = idText,
                onValueChange = {
                    idText = it
                    showError = false
                }, // hide error once they start typing
                placeholder = { Text("Enter your user ID") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), // pop up number keyboard
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (showError) {
                Text(
                    text = "No registered user with that ID",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val id = idText.toIntOrNull() // Text to number, null if it isn't a number
                    if (id != null && users.any { it.userID == id }) {
                        onContinue(id) // Only continue if it's a valid number
                    } else {
                        showError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepSage,
                    contentColor = ButtonCream
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("CONTINUE")
            }
        }
    }
}