package com.example.code.screens

import android.graphics.fonts.Font
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.code.R
import com.example.code.User
import com.example.code.ui.theme.ButtonCream
import com.example.code.ui.theme.DeepSage
import com.example.code.ui.theme.TitleBrown

/**
 * Welcome screen. This is the screen users see when they first start up/launch the app. Shown when the phone isn't linked to a user yet.
 * The user enters their ID once, then the app remembers their device (US 01.09.01)
 * Outstanding Issues: N/A
 */

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit, // New users go to the registration screen
    onExistingProfileClick: () -> Unit, // To restore profile on new phone or after logging out (backup only, normally device is recognized automatically)
    onPolicyClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(modifier = modifier.fillMaxSize()) {

        // Dark brown header bar with app name
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(13.dp), // Gap between logo and title
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(1f) // Shadow falls on beige background
                .shadow(8.dp) // Soft shadow under header
                .background(
                    Brush.verticalGradient(
                        listOf(
                            TitleBrown, // Dark brown to lighter brown gradient
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .statusBarsPadding() // So status bar is also brown
                .padding(top = 2.dp, bottom = 14.dp)
        ) {
            // App logo in a circle
            // Learned how to load an image from Android Developers
            // https://developer.android.com/jetpack/compose/graphics/images/loading
            Image(
                painter = painterResource(R.mipmap.ic_launcher_foreground), // Load app icon picture of pichu Prisha added
                contentDescription = "pichus logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.onTertiary, CircleShape)
            )
            Text(
                text = "pichus",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onTertiary
            )
        }

        // Center everything
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(start = 24.dp, end = 24.dp, top = 60.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sage card that goes behind text and buttons
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp), // soft shadow like mockup
                modifier = Modifier.fillMaxWidth(0.9f) // card is 90% of screen width
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 25.dp, vertical = 60.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "WELCOME",
                        style = MaterialTheme.typography.bodyLarge.copy( // Use font but make bigger
                            fontSize = 27.sp, // Like title
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp, // spaced out letters
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    //Tagline
                    Text(
                        text = "Skip the race, win your place",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal), // don't want bolded
                        textAlign = TextAlign.Center
                    )

                    // Short description
                    Text(
                        text = "Fair campsite reservations by lottery.\nNo refreshing, no rush.\nJust join the waitlist!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepSage,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onGetStarted,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepSage,
                            contentColor = ButtonCream
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ){
                        Text("GET STARTED")
                    }

                    Button(
                        onClick = onPolicyClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            MaterialTheme.colorScheme.outline
                        ), // Outline the button so stands out from background
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("POLICY AND GUIDELINES")
                    }

                    TextButton(
                        onClick = onExistingProfileClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = DeepSage)
                    ) {
                        Text("Use My Existing Profile")
                    }
                }
            }
        }
    }
}