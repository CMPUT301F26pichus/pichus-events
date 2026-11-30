package com.example.code.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.code.User
import com.example.code.UserDB

/**
 * Edit profile screen. Entrants can update their name, email, and phone number (US 01.07.03) or delete their profile (US 01.08.01)
 * Outstanding Issues: N/A
 */

@Composable
fun EditProfileScreen (
    user: User,
    userDB: UserDB, // to save changes in firstore
    onDeleteAccount: (User) -> Unit, // deletes the profile and everything tied to it
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Should start with user's current info already filled in
    var name by remember { mutableStateOf(user.name) }
    var email by remember {mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phoneNum.toString()) }
    var notificationsOn by remember { mutableStateOf(user.notificationsEnabled) }

    var showDeleteDialog by remember { mutableStateOf(false) } // Are you sure dialog

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }

        Text(text = "EDIT PROFILE", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())

        // Switch to opt in or out of notifications
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Receive Notifications",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = notificationsOn,
                onCheckedChange = { notificationsOn = it },
                colors = SwitchDefaults.colors(
                    uncheckedTrackColor = MaterialTheme.colorScheme.secondaryContainer
                )
            )
        }

        // Save changes - should be green
        Button(
            onClick = {
                //Each userDB update will rebuild whole user, each step will pass in already updated info (otherwise will overwrite last one)
                val withNewName = User(name, user.userID, user.email, user.phoneNum, user.role, user.deviceID, notificationsOn, user.profilePictureId) // Pass all fields so they don't get wiped
                val withNewEmail = User(name, user.userID, email, user.phoneNum, user.role, user.deviceID, notificationsOn, user.profilePictureId)
                userDB.updateName(user, name)
                userDB.updateEmail(withNewName, email)
                userDB.updatePhoneNum(withNewEmail, phone)
                userDB.updateNotificationsEnabled(user, notificationsOn) // Last so makes switch stick
                onBack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("SAVE")
        }

        // red button to alert - irreversible - delete profile
        Button(
            onClick = { showDeleteDialog = true }, // Should show Are you sure?
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("DELETE ACCOUNT")
        }
    }

    // "Are you sure" popup before deleting
    if (showDeleteDialog) {
        // Learned how to confirm popup from Android Developers, "Dialog", https://developer.android.com/develop/ui/compose/components/dialog
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account?")},
            text = { Text("This permanently deletes your profile.") },
            confirmButton = {
                // red to match the DELETE ACCOUNT button
                Button(
                    onClick = {
                        onDeleteAccount(user)
                        showDeleteDialog = false
                        onDeleted()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("DELETE")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                ) {
                    Text("CANCEL")
                }
            }
        )
    }
}