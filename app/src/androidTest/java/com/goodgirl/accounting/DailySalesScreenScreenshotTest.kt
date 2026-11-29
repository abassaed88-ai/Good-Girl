package com.goodgirl.accounting

import android.content.ContentUris
import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.compose.ui.graphics.asAndroidBitmap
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Captures real emulator pixels, keeping a private app copy and publishing
 * a CI-readable MediaStore copy that survives the test runner's uninstall.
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
        val directory = context.filesDir
        assertTrue("Screenshot directory must be available", directory.exists() || directory.mkdirs())

        val output = File(directory, fileName)
        output.outputStream().use { stream ->
            assertTrue(
                "PNG screenshot must be written",
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            )
        }
        assertTrue("Screenshot file must not be empty", output.length() > 0L)
        publishScreenshotForCi(output, fileName)
    }

    private fun publishScreenshotForCi(output: File, fileName: String) {
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "CI screenshot export requires Android 10 or newer"
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val collection = MediaStore.Images.Media.getContentUri(
            MediaStore.VOLUME_EXTERNAL_PRIMARY
        )
        val relativePath = "Pictures/GoodGirlVisualReview/"

        resolver.query(
            collection,
            arrayOf(MediaStore.Images.Media._ID),
            "${MediaStore.Images.Media.DISPLAY_NAME} = ? AND ${MediaStore.Images.Media.RELATIVE_PATH} = ?",
            arrayOf(fileName, relativePath),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val oldUri = ContentUris.withAppendedId(
                    collection,
                    cursor.getLong(0)
                )
                resolver.delete(oldUri, null, null)
            }
        }

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values)
            ?: error("Unable to publish CI screenshot: $fileName")

        try {
            val destination = resolver.openOutputStream(uri, "w")
                ?: error("Unable to open CI screenshot output: $fileName")
            output.inputStream().use { input ->
                destination.use { input.copyTo(it) }
            }
            val published = ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }
            check(resolver.update(uri, published, null, null) == 1) {
                "Unable to publish CI screenshot metadata: $fileName"
            }
            Log.i("GoodGirlVisualCapture", "Published $fileName to $uri")
        } catch (error: Exception) {
            resolver.delete(uri, null, null)
            throw error
        }
    }
}
