package com.example.code.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.KeyboardType
import com.example.code.User

/**
 * Welcome screen. This is the screen users see when they first start up/launch the app. Shown when the phone isn't linked to a user yet.
 * The user enters their ID once, then the app remembers their device (US 01.09.01)
 * Outstanding Issues: N/A
 */

@Composable
fun WelcomeScreen(
    users: List<User>, // Registered users from firestore, used to check ID
    onContinue: (Int) -> Unit, // When continue is tapped - carries entered ID
    onPolicyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // What user typed in input box
    var idText by rememberSaveable { mutableStateOf("") }

    // Show error if id isn't registered user
    var showError by rememberSaveable { mutableStateOf(false) }

    // Center everything
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "WELCOME", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = idText,
            onValueChange = {
                idText = it
                            showError = false }, // hide error once they start typing
            placeholder = { Text("Enter your user ID") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), // pop up number keyboard
            modifier = Modifier.fillMaxWidth()
        )

        if (showError) {
            Text(text = "No registered user with that ID", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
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
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("CONTINUE")
        }

        Button(
            onClick = onPolicyClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline), // Outline the button so stands out from background
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("POLICY AND GUIDELINES")
        }
    }
}