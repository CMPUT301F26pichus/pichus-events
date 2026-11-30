package com.example.code.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.example.code.ui.theme.ButtonCream
import com.example.code.ui.theme.DeepSage
import com.example.code.ui.theme.PichusTheme
import com.example.code.ui.theme.TitleBrown

/**
 * Registration screen. New users create their profile here when they open the app for the first time.
 * Their profile gets linked to this phone, so they never need to type an ID or password.
 *
 *
 */
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegister: (String, String, String, String, Uri?) -> Unit, // name, email, phone number, role, optional profile picture
    modifier: Modifier = Modifier
) {
    // What the user types in each box
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }

    // Entrant by default, can switch to owner
    var role by rememberSaveable { mutableStateOf("Entrant") }

    // If they tap create profile too early
    var errorText by rememberSaveable { mutableStateOf("") }

    // Profile picture - remember for now, upload after profile is created
    var photoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null ) photoUri = uri // null if they back out
    }

    //Turn picked photo into smth we can show in circle
    val photoPreview = remember(photoUri) {
        photoUri?.let { uri ->
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
        }
    }

    // Same color theme as old welcome screen id box
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        focusedBorderColor = MaterialTheme.colorScheme.outline,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline
    )

    // Dark brown background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        TitleBrown,
                        MaterialTheme.colorScheme.tertiary
                    )
                )
            ) // slight gradient
            .statusBarsPadding() // Make status bar brown too (content stays below)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())  // so keyboard doesn't hide button

                .padding(start = 32.dp, end = 32.dp, top = 70.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SET UP YOUR PROFILE",
                style = MaterialTheme.typography.titleLarge,
                color = ButtonCream,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sage card like welcome screen
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp), // Shadow
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .clickable { photoPicker.launch("image/*") }
                    ) {
                        if (photoPreview != null) {
                            Image(
                                bitmap = photoPreview,
                                contentDescription = "Profile picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Add photo",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }

                    Text(
                        text = if (photoUri == null) "Add Photo (Optional)" else "Tap to Change Photo",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Tell us about yourself!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorText = "" },
                        label = { Text("Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorText = "" },
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), // email keyboard with @ included
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { input ->
                            phone = input.filter { it.isDigit() }
                                .take(10) // Check if digit and only take 10 numbers max
                            errorText = ""
                        },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), // number keyboard
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Pick account type (default entrant)
                    Text(
                        text = "I am a...",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RoleButton(
                            text = "ENTRANT",
                            selected = role == "Entrant",
                            onClick = { role = "Entrant" },
                            modifier = Modifier.weight(1f)
                        )

                        RoleButton(
                            text = "OWNER",
                            selected = role == "Campsite Owner",
                            onClick = { role = "Campsite Owner" },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (errorText.isNotEmpty()) {
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            // Tells user what's wrong/missing
                            errorText = when {
                                name.isBlank() -> "Please enter your name"
                                !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Please enter a valid email address" // Checks for proper email format (not just @)
                                phone.length != 10 -> "Phone number must be 10 digits"
                                else -> ""
                            }
                            if (errorText.isEmpty()) {
                                onRegister(name.trim(), email.trim(), phone, role, photoUri)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepSage,
                            contentColor = ButtonCream
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("CREATE PROFILE")
                    }

                    Text(
                        text = "No password needed. Your device identifies you.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Back arrow
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = ButtonCream
            )
        }
    }
}

/**
 * One account type choice.
 */
@Composable
private fun RoleButton(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) DeepSage else MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (selected) ButtonCream else MaterialTheme.colorScheme.onSecondaryContainer
        ),
        border = if (selected) null else BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Text(text)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF4EFE3)
@Composable
private fun RegisterScreenPreview() {
    PichusTheme {
        RegisterScreen(
            onBack = {},
            onRegister = { _, _, _, _, _ -> } // does nothing in the preview
        )
    }
}