package com.goodgirl.accounting

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesReferenceScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun capturesDailySalesScreenForReferenceComparison() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("daily-sales-header").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-bottom-navigation").assertIsDisplayed()
        composeRule.waitForIdle()

        // Capture directly to shared emulator storage. executeShellCommand
        // executes one command at a time; compound shell expressions and
        // marker parsing are intentionally avoided because the returned
        // descriptor is the command's stdout, not its exit status.
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        runShellCommand(automation.executeShellCommand("rm -f /sdcard/daily-sales-reference.png"))
        runShellCommand(automation.executeShellCommand("screencap -p /sdcard/daily-sales-reference.png"))

        // Verify the file independently so the CI script can adb-pull it
        // after connectedDebugAndroidTest completes.
        val listing = runShellCommand(
            automation.executeShellCommand("ls -l /sdcard/daily-sales-reference.png")
        )
        assertTrue(
            "Daily-sales screenshot is missing from shared emulator storage: $listing",
            listing.contains("daily-sales-reference.png")
        )
    }

    private fun runShellCommand(descriptor: ParcelFileDescriptor): String =
        ParcelFileDescriptor.AutoCloseInputStream(descriptor)
            .bufferedReader()
            .use { it.readText() }
}
