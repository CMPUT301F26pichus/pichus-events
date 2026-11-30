package com.example.code

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import android.provider.Settings
import android.widget.Toast
import com.example.code.screens.BrowseScreen
import com.example.code.screens.CampsiteDetailsScreen
import com.example.code.screens.CreateLotteryScreen
import com.example.code.screens.OwnerCampsiteDetailsScreen
import com.example.code.screens.OwnerHomeScreen
import com.example.code.screens.RegisterCampsiteScreen
import com.example.code.screens.UpdateCampsiteScreen
import com.example.code.screens.AdminToolsScreen
import com.example.code.screens.BrowseProfilesScreen
import com.example.code.screens.ProfileScreen
import com.example.code.screens.MessagesScreen
import com.example.code.ui.theme.PichusTheme
import com.example.code.components.AppTab
import com.example.code.components.BottomNavigationBar
import com.example.code.components.AdminPage
import com.example.code.data.UserSession
import com.example.code.screens.BrowseImagesScreen
import com.example.code.screens.EditProfileScreen
import com.example.code.screens.NotificationsScreen
import com.example.code.screens.PolicyScreen
import com.example.code.screens.ReservationDetailsScreen
import com.example.code.screens.ReservationsScreen
import com.example.code.screens.WelcomeScreen
import com.example.code.screens.RegisterScreen
import com.example.code.screens.ExistingProfileScreen
import com.google.firebase.Timestamp
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.rememberCoroutineScope
import com.example.code.components.ImageUtils
import com.example.code.screens.WinningLotteryScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale


/**
 * App entry point. Wraps all content in the pichus theme.
 * Outstanding Issues: N/A
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PichusTheme {
                // Connects to Firestore, keeps watching for changes
                val campsiteDB = remember { CampsiteDB() }
                val userDB = remember { UserDB() }
                val imageDB = remember { ImageDB() }
                val waitingListDB = remember {WaitingListDB()}
                val reservationDB = remember {ReservationDB()}
                val reviewDB = remember { ReviewDB() }
                val availabilityDB = remember {AvailabilityDB()}
                val lotteryDB = remember { LotteryDB() }
                val notificationDB = remember { NotificationDB() }
                val notificationService = remember { NotificationService(notificationDB, userDB) }
                val lotteryService = remember { LotteryService(lotteryDB, reservationDB, notificationService) }
                val messageDB = remember { MessageDB() }
                var showMessages by rememberSaveable { mutableStateOf(false) }
                val cascadeDelete = remember {
                    CascadeDelete(userDB, campsiteDB, reservationDB, waitingListDB, lotteryDB, availabilityDB, imageDB)
                }
                //Track reservations
                var selectedReservationId by remember { mutableStateOf<String?>(null) }

                // Which won lottery the entrant is picking dates for, null means not picking (US 01.04.01)
                var selectedWonLotteryID by remember { mutableStateOf<String?>(null) }

                // Remember which bottom navigation tab is selected
                var selectedTab by rememberSaveable { mutableStateOf(AppTab.SEARCH) }

                // See which campsite is currently opened, null means we're still on browse screen (no campsite opened yet)
                var selectedCampsite by remember { mutableStateOf<Campsite?>(null) }

                // Tracks whether an Admin has selected the My Campsites section.
                var isAdminViewingMyCampsites by rememberSaveable { mutableStateOf(false) }

                // Controls whether the campsite registration form is open
                var isRegisteringCampsite by rememberSaveable { mutableStateOf(false) }

                // Controls whether the campsite update form is open
                var isUpdatingCampsite by rememberSaveable { mutableStateOf(false) }

                // Controls whether the waitlist creation/edit screen is open
                var isCreatingWaitlist by rememberSaveable { mutableStateOf(false) }

                // Tracks which admin screen is currently open
                var adminPage by rememberSaveable { mutableStateOf<AdminPage?>(null) }

                // True until user enters ID
                var showWelcome by remember { mutableStateOf(true) }

                /* This phone's unique Android ID, used to remember who the user is.
                   2026-11-18: Learned about it from a YouTube Tutorial from Burak Selcuk, titled,
                   “Android Device ID in Kotlin Language”,
                   https://www.youtube.com/watch?v=W5yYiZ45u9I
                 */
                val deviceID = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)

                // If this phone is already linked to a user, skip the welcome screen straight to homescreen
                val linkedUser = userDB.getUser(deviceID)

                LaunchedEffect(linkedUser) {
                    if (linkedUser != null && showWelcome) {
                        UserSession.currentUserId = linkedUser.userID
                        showWelcome = false
                    }
                }

                // True while policy screen is open
                var showPolicy by rememberSaveable { mutableStateOf(false) }

                // For uploading set up profile photo in background (same as profile picture)
                val scope = rememberCoroutineScope()

                // Which welcome flow screen is open
                var showRegister by rememberSaveable { mutableStateOf(false) }
                var showExistingProfile by rememberSaveable { mutableStateOf(false) }

                // See when edit profile screen is open
                var editingProfile by rememberSaveable { mutableStateOf(false) }


                // Back button goes to previous page browse screen instead of closing the app
                BackHandler(
                    enabled = adminPage != null ||
                            selectedCampsite != null ||
                            isRegisteringCampsite ||
                            isUpdatingCampsite ||
                            isCreatingWaitlist ||
                            (selectedTab == AppTab.SEARCH && isAdminViewingMyCampsites)
                            || selectedWonLotteryID != null ||
                            showMessages
                ) {
                    when {
                        showMessages -> { showMessages = false }

                        selectedWonLotteryID != null -> { selectedWonLotteryID = null }

                        adminPage != null -> {
                            adminPage = when (adminPage) {
                                AdminPage.MENU -> null
                                AdminPage.PROFILES, AdminPage.IMAGES -> AdminPage.MENU
                                null -> null
                            }
                        }
                        isRegisteringCampsite -> { isRegisteringCampsite = false }
                        isUpdatingCampsite -> { isUpdatingCampsite = false }
                        isCreatingWaitlist -> { isCreatingWaitlist = false }
                        selectedCampsite != null -> { selectedCampsite = null }
                        isAdminViewingMyCampsites -> { isAdminViewingMyCampsites = false }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    // Bottom navigation bar
                    bottomBar = {
                        if (!showWelcome) {
                            BottomNavigationBar(
                                selectedTab = selectedTab,
                                onTabSelected = { tab ->
                                    selectedTab = tab
                                    adminPage = null
                                    isRegisteringCampsite = false
                                    isUpdatingCampsite = false
                                    isCreatingWaitlist = false
                                    selectedCampsite = null
                                    isAdminViewingMyCampsites = false
                                    selectedWonLotteryID = null
                                }
                            )
                        }
                    }

                ) { innerPadding ->
                    // Signed-in user (found by id entered on welcome screen) - put here so it updates after signing in
                    if (showPolicy) {
                        PolicyScreen(
                            onBack = { showPolicy = false }, // Back to previous
                            modifier = Modifier.padding(innerPadding)
                        )
                    }  else if (showWelcome && showRegister) {
                        // Get started tapped, new user creates a profile, linked to this phone
                        RegisterScreen(
                            onBack = { showRegister = false },
                            onRegister = { name, email, phone, role, photoUri ->
                                val newID = userDB.addUser(name, email, phone, role, deviceID)

                                if (newID != null) {
                                    // Upload picture now that we have ID like in ProfilePicture.kt
                                    if (photoUri != null) {
                                        scope.launch {
                                            try {
                                                // Compress image in background
                                                val compressedBytes = withContext(Dispatchers.IO) {
                                                    ImageUtils.compressImage(this@MainActivity, photoUri)
                                                }

                                                val imageId = "profile_$newID"

                                                val image = Image(
                                                    id = imageId,
                                                    imageData = imageDB.createBlob(compressedBytes),
                                                    imageType = "PROFILE",
                                                    userId = newID.toString(),
                                                    campsiteId = ""
                                                )

                                                // Save image, then link to new user's profile
                                                imageDB.addImage(
                                                    image = image,
                                                    onSuccess =  { userDB.updateProfilePicture(User(userID = newID), imageId)}
                                                )
                                            } catch (exception: Exception) {
                                                // Profile is still created but just without a picture (can add it later on profile screen)
                                            }
                                        }
                                    }
                                    UserSession.currentUserId = newID
                                    showRegister = false
                                    showWelcome = false // Go into app
                                }
                            },
                            modifier = Modifier
                        )
                    } else if (showWelcome && showExistingProfile) {
                        // Backup: go to existing profile using user ID
                        ExistingProfileScreen(
                            users = userDB.users,
                            onBack = { showExistingProfile = false },
                            onContinue = { id ->
                                UserSession.currentUserId = id // Remember who the user is
                                userDB.users.find { it.userID == id }?.let { userDB.updateDeviceID(it, deviceID) } // Link this phone
                                showExistingProfile = false
                                showWelcome = false // Go into app
                            },
                            modifier = Modifier
                        )
                    } else if (showWelcome) {
                        // First screen
                        WelcomeScreen(
                            onGetStarted = { showRegister = true },
                            onExistingProfileClick = { showExistingProfile = true },
                            onPolicyClick = { showPolicy = true }, // Opens policy and guidelines screen
                            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()) // header goes behind the status bar too
                        )
                    } else {
                        // Look up currently logged-in user profile (or fallback to owner matching UserSession.currentUserId)
                        val currentUser = userDB.users.find { it.userID == UserSession.currentUserId }
                            ?: User(name = "Owner", userID = UserSession.currentUserId, role = "Campsite Owner")

                        val isAdmin = currentUser.role.equals("Admin", ignoreCase = true)
                        val isCampsiteOwner = currentUser.role.equals("Campsite Owner", ignoreCase = true)
                        // An Admin can temporarily enter owner mode without changing their role
                        val isOwnerMode = isCampsiteOwner || (isAdmin && isAdminViewingMyCampsites)

                        // US 02.05.01: while an owner is signed in, draw their lotteries once registration ends.
                        // The lottery draws from the pooled waiting lists of all its campsites (US 02.04.02).
                        LaunchedEffect(currentUser.userID) {
                            while (true) {
                                lotteryDB.viewOwnLotteries(currentUser).forEach { lottery ->
                                    lottery.waitingList = WaitingList(
                                        lottery.lotteryID,
                                        waitingListDB.getEntrantsFor(lottery.campsiteIDs).toMutableList()
                                    )
                                    lotteryService.closeIfDue(lottery)
                                }
                                delay(60_000)
                            }
                        }

                        // Decide which screen to display
                        when (selectedTab) {

                            AppTab.SEARCH -> {

                                if (isRegisteringCampsite) {
                                    RegisterCampsiteScreen(
                                        currentUserId = UserSession.currentUserId,
                                        imageDB = imageDB,
                                        onCampsiteRegistered = { newCampsite ->
                                            campsiteDB.addCampsite(
                                                campsite = newCampsite,
                                                onSuccess = {
                                                    availabilityDB.saveCampsiteAvailability(newCampsite)
                                                    isRegisteringCampsite = false
                                                },
                                                onFailure = { exception ->
                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Could not save campsite: ${exception.message}",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            )
                                        },
                                        onBack = { isRegisteringCampsite = false },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                } else if (isUpdatingCampsite && selectedCampsite != null) {
                                    UpdateCampsiteScreen(
                                        campsite = selectedCampsite!!,
                                        imageDB = imageDB,
                                        onCampsiteUpdated = { updatedCampsite ->
                                            campsiteDB.addCampsite(updatedCampsite)
                                            availabilityDB.saveCampsiteAvailability(updatedCampsite)
                                            isUpdatingCampsite = false
                                            selectedCampsite = null
                                        },
                                        onBack = { isUpdatingCampsite = false },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                } else if (isCreatingWaitlist) {
                                    CreateLotteryScreen(
                                        allCampsites = campsiteDB.campsites,
                                        ownerID = currentUser.userID,
                                        existingLottery = selectedCampsite?.let { campsite ->
                                            lotteryDB.viewOwnLotteries(currentUser).find { campsite.id in it.campsiteIDs }
                                        },
                                        onSaveLottery = { lottery ->
                                            lotteryDB.addLottery(lottery)
                                            lottery.campsiteIDs.forEach { campID ->
                                                val camp = campsiteDB.campsites.find { it.id == campID }
                                                if (camp != null && camp.ownerID != currentUser.userID) {
                                                    notificationService.send(
                                                        Notification(
                                                            message = Message(
                                                                senderID = currentUser.userID,
                                                                receiverID = camp.ownerID,
                                                                content = "Do you want to collaborate on lottery for ${camp.name}?",
                                                                timestamp = Timestamp.now()
                                                            ),
                                                            type = NotificationType.OWNER_ANNOUNCEMENT
                                                        )
                                                    )
                                                }
                                                // Keeps entrants who already joined when a lottery is edited
                                                waitingListDB.saveSettings(
                                                    campsiteID = campID,
                                                    capacity = lottery.waitingList.capacity,
                                                    deadline = lottery.registrationEnd
                                                )
                                            }
                                            isCreatingWaitlist = false
                                            selectedCampsite = null
                                        },
                                        onBack = { isCreatingWaitlist = false },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                } else if (selectedCampsite == null) {
                                    if (isOwnerMode) {
                                        // Admins see tabs so they can switch between Browse and My Campsites.
                                        if (isAdmin) {
                                            Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                                PrimaryTabRow(selectedTabIndex = 1) {
                                                    Tab(selected = false,
                                                        onClick = { isAdminViewingMyCampsites = false },
                                                        text = { Text("BROWSE") })
                                                    Tab(selected = true,
                                                        onClick = {},
                                                        text = { Text("MY CAMPSITES") })
                                                }
                                                OwnerHomeScreen(
                                                    campsites = campsiteDB.campsites.filter { it.ownerID == currentUser.userID },
                                                    onCampsiteClick = { selectedCampsite = it },
                                                    onRegisterClick = { isRegisteringCampsite = true },
                                                    onCreateLotteryClick = {
                                                        selectedCampsite = null
                                                        isCreatingWaitlist = true
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        } else {
                                            OwnerHomeScreen(
                                                campsites = campsiteDB.campsites.filter { it.ownerID == currentUser.userID },
                                                onCampsiteClick = { selectedCampsite = it },
                                                onRegisterClick = { isRegisteringCampsite = true },
                                                onCreateLotteryClick = {
                                                    selectedCampsite = null
                                                    isCreatingWaitlist = true
                                                },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                    } else {
                                        BrowseScreen(
                                            campsites = campsiteDB.campsites,
                                            availabilities = availabilityDB.availabilities,
                                            reservations = reservationDB.reservations,
                                            onCampsiteClick = { selectedCampsite = it },
                                            // US 01.12.01: the QR code holds the campsite ID, so open that campsite
                                            onQrScanned = { scannedId ->
                                                val scannedCampsite = campsiteDB.campsites.find { it.id == scannedId.trim() }
                                                if (scannedCampsite != null) {
                                                    selectedCampsite = scannedCampsite
                                                } else {
                                                    Toast.makeText(this@MainActivity, "No campsite found for this QR code", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            isAdmin = isAdmin,
                                            onMyCampsitesClick = { isAdminViewingMyCampsites = true },
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                } else {
                                    val campsite = campsiteDB.campsites.find { it.id == selectedCampsite!!.id } ?: selectedCampsite!!
                                    if (isOwnerMode) {
                                        OwnerCampsiteDetailsScreen(
                                            campsite = campsite,
                                            imageDB = imageDB,
                                            lottery = lotteryDB.getLotteryForCampsite(campsite.id) ?: lotteryDB.viewOwnLotteries(currentUser).find { campsite.id in it.campsiteIDs },
                                            bookedReservations = reservationDB.reservations.filter { it.campsiteID == campsite.id && it.status == "ACTIVE" },
                                            waitingList = waitingListDB.getWaitingList(campsite.id),
                                            users = userDB.users,
                                            onBack = { selectedCampsite = null },
                                            onUpdateClick = { isUpdatingCampsite = true },
                                            onCreateWaitlistClick = { isCreatingWaitlist = true },
                                            onDrawLotteryClick = {
                                                val lottery = lotteryDB.getLotteryForCampsite(campsite.id) ?: lotteryDB.viewOwnLotteries(currentUser).find { campsite.id in it.campsiteIDs }
                                                if (lottery != null) {
                                                    lottery.waitingList = WaitingList(
                                                        lottery.lotteryID,
                                                        waitingListDB.getEntrantsFor(lottery.campsiteIDs).toMutableList()
                                                    )
                                                    lotteryService.forceDraw(lottery)
                                                }
                                            },
                                            onMessageEntrant = { reservation, text ->
                                                messageDB.sendMessage(
                                                    Message(
                                                        senderID = currentUser.userID,
                                                        receiverID = reservation.customerID,
                                                        content = text,
                                                        timestamp = Timestamp.now(),
                                                        campsiteID = campsite.id
                                                    )
                                                )
                                            },
                                            onRejectReservation = { reservation ->
                                                reservationDB.cancelReservation(reservation)
                                                notificationService.send(
                                                    Notification(
                                                        message = Message(
                                                            senderID = NotificationService.SYSTEM_ID,
                                                            receiverID = reservation.customerID,
                                                            content = "Your reservation for ${campsite.name} was canceled and you have received a refund.",
                                                            timestamp = Timestamp.now(),
                                                            campsiteID = campsite.id
                                                        ),
                                                        type = NotificationType.RESERVATION_CANCELLED
                                                    )
                                                )
                                            },
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    } else {
                                        val waitlist = waitingListDB.getWaitingList(campsite.id)
                                        val lottery = lotteryDB.getLotteryForCampsite(campsite.id)
                                        val isWaitlistOpen = waitlist != null
                                        val isOnWaitingList = waitlist?.contains(UserSession.currentUserId) == true
                                        CampsiteDetailsScreen(
                                            campsite = campsite,
                                            onBack = { selectedCampsite = null },
                                            isOnWaitingList = isOnWaitingList,
                                            imageDB = imageDB,
                                            isWaitlistOpen = isWaitlistOpen,
                                            lottery = lottery,
                                            waitingList = waitlist,
                                            onJoinLottery = {
                                                val success = waitingListDB.joinWaitingList(
                                                    campsite.id,
                                                    UserSession.currentUserId
                                                )
                                                if (success) {
                                                    notificationService.send(
                                                        Notification(
                                                            message = Message(
                                                                senderID = NotificationService.SYSTEM_ID,
                                                                receiverID = UserSession.currentUserId,
                                                                content = "You have entered the waitlist for ${campsite.name} lottery.",
                                                                timestamp = Timestamp.now()
                                                            ),
                                                            type = NotificationType.JOINED_WAITLIST
                                                        )
                                                    )
                                                }
                                                success
                                            },
                                            onLeaveWaitlist = {
                                                waitingListDB.leaveWaitingList(
                                                    campsite.id,
                                                    UserSession.currentUserId
                                                )
                                            },
                                            isAdmin = isAdmin,
                                            onDeleteCampsite = {
                                                cascadeDelete.deleteCampsite(
                                                    campsite = campsite,
                                                    onSuccess = { selectedCampsite = null },
                                                    onFailure = { exception ->
                                                        android.util.Log.e(
                                                            "MainActivity",
                                                            "Failed to delete campsite",
                                                            exception
                                                        )
                                                    }
                                                )
                                            },
                                            onDeleteReview = { review -> reviewDB.deleteReview(review) },
                                            onDeleteRating = { reservation ->
                                                reservationDB.deleteRatingAndCalculateAverage(
                                                    reservation = reservation,
                                                    onSuccess = { newAverage ->
                                                        campsiteDB.updateRating(
                                                            campsiteId = campsite.id,
                                                            newRating = newAverage,
                                                            onFailure = { exception ->
                                                                Toast.makeText(
                                                                    this@MainActivity,
                                                                    "Rating was deleted, but the campsite average could not be updated: ${exception.message}",
                                                                    Toast.LENGTH_LONG
                                                                ).show()
                                                            }
                                                        )
                                                    },
                                                    onFailure = { exception ->
                                                        Toast.makeText(
                                                            this@MainActivity,
                                                            "Could not delete rating: ${exception.message}",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                )
                                            },
                                            reviews = reviewDB.getCampsiteReviews(campsite),
                                            users = userDB.users,
                                            reservations = reservationDB.reservations.filter { it.campsiteID == campsite.id },
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                }
                            }

                            AppTab.RESERVATIONS -> {
                                if (selectedReservationId !=null){
                                    val allUserReservations = reservationDB.viewActiveReservations(currentUser) +
                                            reservationDB.viewPastReservations(currentUser) +
                                            reservationDB.viewCancelledReservations(currentUser)

                                    val reservation = allUserReservations.find { it.campsiteID == selectedReservationId }
                                    val campsite = campsiteDB.campsites.find { it.id == selectedReservationId }

                                    if (reservation != null && campsite != null) {
                                        val existingReview = reviewDB
                                            .getCampsiteReviews(campsite)
                                            .find { it.reviewerID == UserSession.currentUserId }
                                            ?.content

                                        ReservationDetailsScreen(
                                            reservation = reservation,
                                            campsite = campsite,
                                            userRole = currentUser.role,
                                            onBack = { selectedReservationId = null },
                                            onCancelReservation = {
                                                reservationDB.cancelReservation(reservation)

                                                // Notify entrant of cancellation
                                                notificationService.send(
                                                    Notification(
                                                        message = Message(
                                                            senderID = NotificationService.SYSTEM_ID,
                                                            receiverID = reservation.customerID,
                                                            content = "Your reservation at ${campsite.name} has been cancelled.",
                                                            timestamp = Timestamp.now(),
                                                            campsiteID = campsite.id
                                                        ),
                                                        type = NotificationType.RESERVATION_CANCELLED
                                                    )
                                                )

                                                // Give the canceled days back to the campsite's availability
                                                if (reservation.startDate != null && reservation.endDate != null) {
                                                    availabilityDB.restoreDates(campsite, reservation.startDate, reservation.endDate)
                                                }
                                                selectedReservationId = null
                                            },
                                            onRate = { selectedRating ->
                                                reservationDB.rateReservation(reservation, selectedRating)

                                                // Recalculate average rating from all rated reservations for this campsite
                                                val otherRatings = reservationDB.reservations
                                                    .filter {
                                                        it.campsiteID == campsite.id &&
                                                                it.customerID != reservation.customerID &&
                                                                it.rating > 0
                                                    }
                                                    .map { it.rating }

                                                val allRatings = otherRatings + selectedRating
                                                val averageRating = Math.round(allRatings.average() * 10.0) / 10.0
                                                campsiteDB.updateRating(campsite.id, averageRating)
                                            },
                                            existingReview = existingReview,
                                            onPostReview = { content ->
                                                reviewDB.addReview(
                                                    Review(
                                                        campsiteID = campsite.id,
                                                        reviewerID = UserSession.currentUserId,
                                                        content = content
                                                    )
                                                )
                                            },
                                            onMessageOwner = { text ->
                                                // Save the message and notify the owner
                                                messageDB.sendMessage(
                                                    Message(
                                                        senderID = UserSession.currentUserId,
                                                        receiverID = campsite.ownerID,
                                                        content = text,
                                                        timestamp = Timestamp.now()
                                                    )
                                                )
                                                notificationService.sendToAll(
                                                    listOf(campsite.ownerID),
                                                    NotificationType.ENTRANT_MESSAGE,
                                                    "New message about ${campsite.name}: $text"
                                                )
                                            },
                                            entrantName = userDB.users.find { it.userID == reservation.customerID }?.name,
                                            onMessageEntrant = { text ->
                                                messageDB.sendMessage(
                                                    Message(
                                                        senderID = currentUser.userID,
                                                        receiverID = reservation.customerID,
                                                        content = text,
                                                        timestamp = Timestamp.now()
                                                    )
                                                )
                                                notificationService.sendToAll(
                                                    listOf(reservation.customerID),
                                                    NotificationType.OWNER_ANNOUNCEMENT,
                                                    "New message about ${campsite.name}: $text"
                                                )
                                            },
                                            onRejectReservation = {
                                                reservationDB.cancelReservation(reservation)
                                                notificationService.sendToAll(
                                                    listOf(reservation.customerID),
                                                    NotificationType.RESERVATION_CANCELLED,
                                                    "Your reservation for ${campsite.name} has been cancelled by the owner."
                                                )
                                                if (reservation.startDate != null && reservation.endDate != null) {
                                                    availabilityDB.restoreDates(campsite, reservation.startDate, reservation.endDate)
                                                }
                                                selectedReservationId = null
                                            },
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    } else {
                                        // Fallback if data is missing
                                        LaunchedEffect(Unit) {
                                            delay(1000)
                                            selectedReservationId = null
                                        }
                                    }
                                } else {
                                    ReservationsScreen(
                                        currentUser = currentUser,
                                        reservationDB = reservationDB,
                                        campsiteDB = campsiteDB,
                                        onReservationClick = { campsiteId ->
                                            selectedReservationId = campsiteId
                                        },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                }
                            }

                            AppTab.NOTIFICATIONS -> {
                                // US 01.04.01, US 01.04.02: wins the entrant still needs to reserve or decline
                                val unclaimedWins = lotteryDB.viewUnclaimedWins(currentUser.userID)
                                val wonLottery = unclaimedWins.find { it.lotteryID == selectedWonLotteryID }

                                if (wonLottery != null) {
                                    WinningLotteryScreen(
                                        lottery = wonLottery,
                                        campsites = campsiteDB.campsites.filter { it.id in wonLottery.campsiteIDs },
                                        availabilities = availabilityDB.availabilities,
                                        onConfirm = { campsite, start, end, guests ->
                                            reservationDB.addReservation(
                                                Reservation(
                                                    customerID = currentUser.userID,
                                                    ownerID = campsite.ownerID,
                                                    campsiteID = campsite.id,
                                                    startDate = Timestamp(start),
                                                    endDate = Timestamp(end),
                                                    guestCount = guests,
                                                    status = "ACTIVE",
                                                    agreedToRules = true
                                                )
                                            )
                                            lotteryDB.claimWin(wonLottery, currentUser.userID) // So this win can't be used to reserve again

                                            // Send reservation details and confirmation to entrant
                                            // campsiteID is saved so tapping notification can open this reservation for details
                                            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                                            notificationService.send(
                                                Notification(
                                                    message = Message(
                                                        senderID = NotificationService.SYSTEM_ID,
                                                        receiverID = currentUser.userID,
                                                        content = "Your reservation at ${campsite.name} is confirmed for " +
                                                                "${dateFormat.format(start)} - ${dateFormat.format(end)}" +
                                                                "($guests ${if (guests == 1) "guest" else "guests"}). Tap to view details.",
                                                        timestamp = Timestamp.now(),
                                                        campsiteID = campsite.id
                                                    ),
                                                    type = NotificationType.RESERVATION_CONFIRMED
                                                )
                                            )

                                            availabilityDB.viewCampsiteAvailability(campsite)
                                                .flatMap { it.dates.orEmpty() }
                                                .filter { isDayBetween(it.toDate(), start, end) }
                                                .forEach { availabilityDB.removeDate(campsite, it) }
                                            selectedWonLotteryID = null
                                            selectedReservationId = campsite.id // Bookmark new reservation and open details after confirming so they can download csv right away
                                            selectedTab = AppTab.RESERVATIONS // Show the new reservation
                                        },
                                        onDecline = {
                                            lotteryDB.declineWin(wonLottery, currentUser.userID) // US 01.04.03
                                            selectedWonLotteryID = null
                                        },
                                        onBack = { selectedWonLotteryID = null },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                } else {
                                    // US 01.03.01, US 01.03.02: shows lottery results and other notifications
                                    NotificationsScreen(
                                        notifications = notificationDB.getNotificationsFor(currentUser.userID),
                                        sentNotifications = notificationDB.getSentNotificationsBy(currentUser.userID),
                                        allNotifications = notificationDB.getAllNotifications(),
                                        isOwner = isOwnerMode,
                                        isAdmin = isAdmin,
                                        onNotificationClick = { notification ->
                                            if (notification.type == NotificationType.LOTTERY_WON) {
                                                // Open the lottery this notification is about. Older notifications
                                                // have no lotteryID, so fall back to the first unclaimed win.
                                                val win = if (notification.lotteryID.isNotBlank()) {
                                                    unclaimedWins.find { it.lotteryID == notification.lotteryID }
                                                } else {
                                                    unclaimedWins.firstOrNull()
                                                }
                                                if (win != null) {
                                                    selectedWonLotteryID = win.lotteryID
                                                } else {
                                                    Toast.makeText(this@MainActivity, "You have already reserved or declined this win", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            // Tapping a reservation notification opens that reservation
                                            if ((notification.type == NotificationType.RESERVATION_CONFIRMED || notification.type == NotificationType.RESERVATION_CANCELLED) && notification.message.campsiteID.isNotBlank()
                                                ) {
                                                selectedReservationId = notification.message.campsiteID
                                                selectedTab = AppTab.RESERVATIONS
                                            }
                                        },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                }
                            }

                            AppTab.PROFILE -> {
                                when (adminPage) {
                                    null -> {
                                        if (showMessages) {
                                            MessagesScreen(
                                                receivedMessages = messageDB.viewReceivedMessages(currentUser),
                                                sentMessages = messageDB.viewSentMessages(currentUser),
                                                users = userDB.users,
                                                isAdmin = isAdmin,
                                                allMessages = messageDB.messages,
                                                campsites = campsiteDB.campsites,
                                                onBack = { showMessages = false },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        } else if (editingProfile) {
                                            EditProfileScreen(
                                                user = currentUser,
                                                userDB = userDB,
                                                onDeleteAccount = { user -> cascadeDelete.deleteUser(user) },
                                                onBack = { editingProfile = false },
                                                onDeleted = {
                                                    editingProfile = false
                                                    selectedTab = AppTab.SEARCH
                                                    UserSession.currentUserId = -1
                                                    showWelcome = true // Deleted, go back to welcome screen
                                                },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        } else {
                                            ProfileScreen(
                                                user = currentUser,
                                                imageDB = imageDB,
                                                onEditProfile = { editingProfile = true },
                                                onMessages = { showMessages = true },
                                                onAdminTools = { adminPage = AdminPage.MENU },
                                                onLogout = {
                                                    userDB.updateDeviceID(currentUser, "") // Unlink this phone so someone else can log in
                                                    UserSession.currentUserId = -1
                                                    selectedTab = AppTab.SEARCH
                                                    selectedCampsite = null
                                                    isAdminViewingMyCampsites = false
                                                    isRegisteringCampsite = false
                                                    adminPage = null
                                                    editingProfile = false
                                                    showPolicy = false
                                                    showWelcome = true
                                                },
                                                onProfilePictureUploaded = { imageId -> userDB.updateProfilePicture(currentUser, imageId) },
                                                onProfilePictureRemoved = { userDB.updateProfilePicture(currentUser, "") },
                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                    }

                                    AdminPage.MENU -> {
                                        AdminToolsScreen(
                                            onBrowseProfiles = { adminPage = AdminPage.PROFILES },
                                            onBrowseImages = { adminPage = AdminPage.IMAGES },
                                            onBack = { adminPage = null },
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }

                                    AdminPage.PROFILES -> {
                                        BrowseProfilesScreen(
                                            users = userDB.users,
                                            imageDB = imageDB,
                                            onBack = { adminPage = AdminPage.MENU },
                                            onDeleteUser = { user -> cascadeDelete.deleteUser(user) },
                                            onDeleteProfilePicture = { user ->
                                                imageDB.deleteImage(
                                                    id = user.profilePictureId,
                                                    onSuccess = { userDB.updateProfilePicture(user, "") },
                                                    onFailure = { exception ->
                                                        android.util.Log.e(
                                                            "BrowseProfiles",
                                                            "Failed to delete profile picture",
                                                            exception
                                                        )
                                                    }
                                                )
                                            },
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                    AdminPage.IMAGES -> {
                                        BrowseImagesScreen(
                                            images = imageDB.images,
                                            onBack = { adminPage = AdminPage.MENU },
                                            onDeleteImage = { image ->
                                                imageDB.deleteImage(image.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Temporary placeholder until the actual screens are implemented
@androidx.compose.runtime.Composable
private fun PlaceholderScreen() { }