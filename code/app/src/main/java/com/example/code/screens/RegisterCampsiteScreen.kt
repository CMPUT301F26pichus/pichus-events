package com.example.code.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.code.Campsite
import com.example.code.Image
import com.example.code.ImageDB
import com.example.code.components.BackButton
import com.example.code.components.ImageUtils
import com.example.code.ui.theme.DarkBrown
import com.example.code.ui.theme.DeepSage
import com.example.code.ui.theme.PichusTheme
import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Display used by campsite owners to register campsites with all
 * the needed information.
 * Outstanding Issues: N/A
 */
@Composable
fun RegisterCampsiteScreen(
    currentUserId: Int,
    imageDB: ImageDB,
    onCampsiteRegistered: (Campsite) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var occupancyText by rememberSaveable { mutableStateOf("") }
    var priceText by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }
    var latText by rememberSaveable { mutableStateOf("") }
    var lonText by rememberSaveable { mutableStateOf("") }
    var bookingStartMillis by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var bookingEndMillis by rememberSaveable { mutableStateOf(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000) }

    val bookingStartDate = Date(bookingStartMillis)
    val bookingEndDate = Date(bookingEndMillis)

    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isUploading by remember { mutableStateOf(false) }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        selectedImageUris = (selectedImageUris + uris).distinct()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackButton(
            onBack = onBack,
            modifier = Modifier.align(Alignment.Start)
        )

        Text(
            text = "REGISTER CAMPSITE",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        CampsitePillTextField(
            value = name,
            onValueChange = { name = it },
            placeholderText = "CAMPSITE NAME"
        )

        CampsitePillTextField(
            value = location,
            onValueChange = { location = it },
            placeholderText = "Location"
        )

        CampsitePillTextField(
            value = description,
            onValueChange = { description = it },
            placeholderText = "Description"
        )

        CampsitePillTextField(
            value = occupancyText,
            onValueChange = { occupancyText = it.filter { char -> char.isDigit() } },
            placeholderText = "Max Occupancy: #",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        CampsitePillTextField(
            value = priceText,
            onValueChange = { priceText = it },
            placeholderText = "Price per night ($)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        CampsitePillTextField(
            value = tags,
            onValueChange = { tags = it },
            placeholderText = "Tags"
        )

        Text(
            text = "MAP LOCATION (GEOLOCATION)",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.Start).padding(top = 4.dp)
        )

        CampsitePillTextField(
            value = latText,
            onValueChange = { latText = it },
            placeholderText = "Latitude (e.g. 53.5461)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        CampsitePillTextField(
            value = lonText,
            onValueChange = { lonText = it },
            placeholderText = "Longitude (e.g. -113.4938)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        // Booking Period Start Date & Time
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Booking Start Date & Time:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline
            )
            Button(
                onClick = {
                    showRegDateTimePicker(context, bookingStartDate) { bookingStartMillis = it.time }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(bookingStartDate),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Booking Period End Date & Time
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Booking End Date & Time:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline
            )
            Button(
                onClick = {
                    showRegDateTimePicker(context, bookingEndDate) { bookingEndMillis = it.time }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(bookingEndDate),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Text(
            text = "GENERATE QR CODE",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp)
        )

        if (qrBitmap != null) {
            Image(
                bitmap = qrBitmap!!.asImageBitmap(),
                contentDescription = "Campsite QR Code",
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        Button(
            onClick = {
                val tempCampsite = Campsite(
                    name = name.ifBlank { "Campsite" },
                    ownerID = currentUserId
                )
                qrBitmap = tempCampsite.createQRCode()
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = DeepSage,
                contentColor = MaterialTheme.colorScheme.onTertiary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        ) {
            Text(
                text = "GENERATE",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Text(
            text = "CAMPSITE IMAGE (OPTIONAL)",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.Start)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(16.dp)
                )
                .clickable(enabled = !isUploading) { imagePicker.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUris.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${selectedImageUris.size} image(s) selected",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Tap to select more images",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp)
                    )
                    Text("Tap to select campsite images")
                }
            }
        }

        if (selectedImageUris.isNotEmpty()) {
            TextButton(onClick = { selectedImageUris = emptyList() }, enabled = !isUploading) {
                Text("Remove selected images")
            }
        }

        if (errorMessage != null) {
            Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                if (name.isBlank() || location.isBlank()) {
                    errorMessage = "Campsite name and location are required."
                    return@Button
                }

                val occupancy = occupancyText.toIntOrNull()
                if (occupancy == null || occupancy <= 0) {
                    errorMessage = "Please enter a valid maximum occupancy."
                    return@Button
                }

                val price = priceText.toDoubleOrNull()
                if (price == null || price < 0.0) {
                    errorMessage = "Please enter a valid price."
                    return@Button
                }

                if (bookingEndMillis <= bookingStartMillis) {
                    errorMessage = "Booking end time must be after booking start time."
                    return@Button
                }

                val lat = latText.toDoubleOrNull()
                val lon = lonText.toDoubleOrNull()
                val geoPoint = if (lat != null && lon != null) GeoPoint(lat, lon) else null

                val newCampsite = Campsite(
                    name = name.trim(),
                    locationName = location.trim(),
                    description = description.trim(),
                    occupancy = occupancy,
                    price = price,
                    rating = 0.0,
                    policy = "",
                    ownerID = currentUserId,
                    tags = tags.trim(),
                    location = geoPoint,
                    bookingStart = Timestamp(bookingStartDate),
                    bookingEnd = Timestamp(bookingEndDate)
                )

                if (selectedImageUris.isEmpty()) {
                    onCampsiteRegistered(newCampsite)
                } else {
                    isUploading = true
                    errorMessage = null
                    val imageUris = selectedImageUris

                    scope.launch {
                        try {
                            for (uri in imageUris) {
                                val compressedBytes = withContext(Dispatchers.IO) {
                                    ImageUtils.compressImage(context, uri)
                                }
                                val imageId = "campsite_${newCampsite.id}_${UUID.randomUUID()}"
                                val campsiteImage = Image(
                                    id = imageId,
                                    imageData = imageDB.createBlob(compressedBytes),
                                    imageType = "CAMPSITE",
                                    userId = currentUserId.toString(),
                                    campsiteId = newCampsite.id
                                )
                                imageDB.addImageAwait(campsiteImage)
                            }
                            isUploading = false
                            onCampsiteRegistered(newCampsite)
                        } catch (exception: Exception) {
                            isUploading = false
                            errorMessage = exception.message ?: "Could not upload campsite images."
                        }
                    }
                }
            },
            enabled = !isUploading,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkBrown,
                contentColor = MaterialTheme.colorScheme.onTertiary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(48.dp)
        ) {
            Text(
                text = if (isUploading) "Uploading Images..." else "REGISTER",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

private fun showRegDateTimePicker(context: Context, initialDate: Date, onSelected: (Date) -> Unit) {
    val calendar = Calendar.getInstance().apply { time = initialDate }
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            TimePickerDialog(
                context,
                { _, hourOfDay, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    onSelected(calendar.time)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

@Composable
private fun CampsitePillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholderText: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholderText,
                color = Color(0xFF8A7F6E)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            focusedBorderColor = MaterialTheme.colorScheme.outline,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        keyboardOptions = keyboardOptions,
        modifier = modifier.fillMaxWidth()
    )
}

private suspend fun ImageDB.addImageAwait(image: Image) {
    suspendCancellableCoroutine<Unit> { continuation ->
        addImage(
            image = image,
            onSuccess = {
                if (continuation.isActive) {
                    continuation.resume(Unit)
                }
            },
            onFailure = { exception ->
                if (continuation.isActive) {
                    continuation.resumeWithException(exception)
                }
            }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF4EFE3)
@Composable
private fun RegisterCampsiteScreenPreview() {
    PichusTheme {
        RegisterCampsiteScreen(
            currentUserId = 1,
            imageDB = ImageDB(),
            onCampsiteRegistered = {},
            onBack = {}
        )
    }
}
