package com.goodgirl.accounting

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Captures real pixels from the running Android emulator for visual review.
 * The workflow pulls these files from the app's external-files directory.
 */
@RunWith(AndroidJUnit4::class)
class DailySalesScreenScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun captureDailySalesScreenAndLedgerForVisualReview() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.onNodeWithTag("daily-sales-header").assertIsDisplayed()
        saveScreenshot("daily-sales-screen.png")

        composeRule.onNodeWithTag("daily-sales-table-header")
            .performScrollTo()
            .assertIsDisplayed()
        saveScreenshot("daily-sales-ledger.png")
    }

    private fun saveScreenshot(fileName: String) {
        composeRule.waitForIdle()
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = context.getExternalFilesDir(null) ?: context.filesDir
        assertTrue("Screenshot directory must be available", directory.exists() || directory.mkdirs())

        val output = File(directory, fileName)
        Log.i("GoodGirlVisualCapture", "Saving $fileName to ${output.absolutePath}")
        output.outputStream().use { stream ->
            assertTrue(
                "PNG screenshot must be written",
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            )
        }
        assertTrue("Screenshot file must not be empty", output.length() > 0L)
    }
}
