package com.goodgirl.accounting

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesReferenceScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun capturesDailySalesScreenForReferenceComparison() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onNodeWithTag("daily-sales-header")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("daily-sales-header").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-bottom-navigation").assertIsDisplayed()
        composeRule.waitForIdle()

        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val outputDirectory = context.getExternalFilesDir(null)
            ?: throw AssertionError("External app storage is not available")
        val outputFile = File(outputDirectory, "daily-sales-reference.png")
        FileOutputStream(outputFile).use { stream ->
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream))
        }
        assertTrue("Daily-sales emulator screenshot was not written", outputFile.exists() && outputFile.length() > 0L)
    }
}
