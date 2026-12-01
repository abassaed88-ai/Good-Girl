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

        // Capture with the emulator shell while the app is still installed and
        // the daily-sales screen is visible. The shared path survives Gradle's
        // uninstall/cleanup after connectedDebugAndroidTest finishes.
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        // executeShellCommand launches a command directly; use sh -c so
        // the && operators are interpreted by a shell instead of passed as
        // literal screencap arguments.
        val output = instrumentation.uiAutomation.executeShellCommand(
            "sh -c 'screencap -p /sdcard/daily-sales-reference.png && " +
                "test -s /sdcard/daily-sales-reference.png && " +
                "echo DAILY_SALES_SCREENSHOT_OK'"
        )
        val commandOutput = ParcelFileDescriptor.AutoCloseInputStream(output)
            .bufferedReader()
            .use { it.readText() }
        assertTrue(
            "Daily-sales emulator screenshot was not captured by the emulator shell: $commandOutput",
            commandOutput.contains("DAILY_SALES_SCREENSHOT_OK")
        )
    }
}
