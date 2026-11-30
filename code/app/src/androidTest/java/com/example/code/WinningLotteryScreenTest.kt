package com.example.code

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.code.screens.WinningLotteryScreen
import com.example.code.ui.theme.PichusTheme
import com.google.firebase.Timestamp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * UI tests for the winning lottery screen (US 01.04.01, US 01.04.02).
 *
 */
@RunWith(AndroidJUnit4::class)
class WinningLotteryScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    // Makes a date at midnight
    private fun day(year: Int, month: Int, dayOfMonth: Int): Date {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, dayOfMonth)
        return cal.time
    }

    private val bigLake = Campsite(name = "Big Lake", ownerID = 1, occupancy = 4)
    private val elkIsland = Campsite(name = "Elk Island", ownerID = 1, occupancy = 6)
    private val dec7 = day(2026, 12, 7)
    private val dec8 = day(2026, 12, 8)

    // Big Lake is available Dec 7 and 8, Elk Island only Dec 7
    private val availabilities = listOf(
        Availability(bigLake.id, mutableListOf(Timestamp(dec7), Timestamp(dec8))),
        Availability(elkIsland.id, mutableListOf(Timestamp(dec7)))
    )

    // Shows the screen for a lottery with the given campsites and a December 2026 booking period
    private fun showScreen(campsites: List<Campsite>) {
        val lottery = Lottery(
            lotteryID = "lottery1",
            campsiteIDs = campsites.map { it.id },
            bookingStart = Timestamp(day(2026, 12, 1)),
            bookingEnd = Timestamp(day(2026, 12, 31))
        )
        composeRule.setContent {
            PichusTheme {
                WinningLotteryScreen(
                    lottery = lottery,
                    campsites = campsites,
                    availabilities = availabilities,
                    reservations = emptyList(),
                    onConfirm = { _, _, _, _ -> },
                    onDecline = {},
                    onBack = {}
                )
            }
        }
    }

    @Test
    fun singleCampsiteShowsCalendarRightAway() {
        showScreen(listOf(bigLake))
        composeRule.onNodeWithText("Choose a campsite").assertDoesNotExist()
        composeRule.onNodeWithText(monthFormat.format(dec7)).assertIsDisplayed() // "December 2026"
        composeRule.onNodeWithText("7").assertIsEnabled()    // available
        composeRule.onNodeWithText("8").assertIsEnabled()    // available
        composeRule.onNodeWithText("9").assertIsNotEnabled() // not available, greyed out
    }

    @Test
    fun multipleCampsitesAskToChooseFirst() {
        showScreen(listOf(bigLake, elkIsland))
        composeRule.onNodeWithText("Choose a campsite").assertIsDisplayed()
        composeRule.onNodeWithText(monthFormat.format(dec7)).assertDoesNotExist() // no calendar yet

        composeRule.onNodeWithText("Elk Island").performClick()
        composeRule.onNodeWithText("7").assertIsEnabled()
        composeRule.onNodeWithText("8").assertIsNotEnabled() // Elk Island only has Dec 7
    }

    @Test
    fun confirmEnabledOnlyAfterDatesGuestsAndRules() {
        showScreen(listOf(bigLake))
        composeRule.onNodeWithText("CONFIRM").assertIsNotEnabled()

        composeRule.onNodeWithText("7").performClick() // start
        composeRule.onNodeWithText("8").performClick() // end
        composeRule.onNodeWithTag("guestsField").performTextInput("2")
        composeRule.onNodeWithText("CONFIRM").assertIsNotEnabled() // rules not confirmed yet

        composeRule.onNode(isToggleable()).performClick() // tick the rules checkbox
        composeRule.onNodeWithText("CONFIRM").assertIsEnabled()
    }

    @Test
    fun showsMessageWhenCampsitesMissing() {
        showScreen(emptyList())
        composeRule.onNodeWithText("The campsites in this lottery could not be found. They may have been removed.").assertIsDisplayed()
        composeRule.onNodeWithText("CONFIRM").assertIsNotEnabled()
    }
}