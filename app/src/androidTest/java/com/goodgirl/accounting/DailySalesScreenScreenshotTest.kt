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
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.InvoiceLineDraft
import com.goodgirl.accounting.data.InvoiceRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import com.goodgirl.accounting.data.local.ProductEntity
import com.goodgirl.accounting.data.local.ProductUnitEntity
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Captures distinct emulator views for visual review:
 * the screen header/ledger start, horizontally scrolled ledger, material picker,
 * populated entry row, and the opposite set of entry columns.
 * The fixture is deleted afterward so test invoices do not leak into later screenshots.
 */
@RunWith(AndroidJUnit4::class)
class DailySalesScreenScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun captureDailySalesScreenLedgerAndEntryWorkspaceForVisualReview() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val suffix = UUID.randomUUID().toString().replace("-", "").take(12)
        val productId = "visual-ledger-$suffix"
        val invoiceNumber = "VISUAL-DAILY-$suffix"
        val timestamp = System.currentTimeMillis()

        try {
            runBlocking {
                database.productDao().insert(
                    ProductEntity(
                        id = productId,
                        sku = "VISUAL-$suffix",
                        name = "مادة توثيق دفتر المبيعات",
                        baseUnit = "قطعة",
                        purchaseCost = "2",
                        salePrice = "25",
                        priceCurrencyCode = "SYP",
                        stockQuantity = "10",
                        createdAt = timestamp,
                        updatedAt = timestamp
                    )
                )
                database.productUnitDao().insert(
                    ProductUnitEntity(
                        id = "visual-unit-$suffix",
                        productId = productId,
                        unitName = "قطعة",
                        baseFactor = "1",
                        isBaseUnit = true
                    )
                )
                InvoiceRepository(database).postInvoice(
                    invoiceNumber = invoiceNumber,
                    kind = "SALE",
                    partyId = null,
                    currencyCode = "SYP",
                    exchangeRateSnapshot = "1",
                    lines = listOf(
                        InvoiceLineDraft(
                            productId = productId,
                            quantity = "2",
                            unitPrice = "25",
                            unitName = "قطعة"
                        )
                    ),
                    paidAmount = "50",
                    issuedAt = timestamp,
                    note = "سطر تجريبي مخصص لتوثيق شكل دفتر المبيعات"
                )
            }

            composeRule.onNodeWithText("المبيعات اليومية")
                .performScrollTo()
                .performClick()

            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithText("مادة توثيق دفتر المبيعات")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("daily-sales-header").assertIsDisplayed()
            val screen = saveScreenshot("daily-sales-screen.png")

            val ledgerViewportWidth = composeRule.onNodeWithTag("daily-sales-ledger-scroll")
                .fetchSemanticsNode().boundsInRoot.width
            val screenRootWidth = composeRule.onRoot()
                .fetchSemanticsNode().boundsInRoot.width
            assertTrue(
                "The ledger gesture target must be the clipped phone viewport, not the full-width content",
                ledgerViewportWidth > 0f && ledgerViewportWidth < screenRootWidth
            )
            // The table is RTL: the initial scroll position is at the RTL leading edge,
            // so drag right to reveal the opposite set of columns.
            composeRule.onNodeWithTag("daily-sales-ledger-scroll")
                .performTouchInput { swipeRight() }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("daily-sales-table-header").assertIsDisplayed()
            val ledger = saveScreenshot("daily-sales-ledger.png")
            assertFalse(
                "The horizontally scrolled ledger screenshot must differ from the initial screen view",
                screen.readBytes().contentEquals(ledger.readBytes())
            )

            composeRule.onNodeWithTag("daily-sales-entry-workspace")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithTag("daily-sales-material-cell").performClick()
            composeRule.onNodeWithTag("daily-sales-material-picker-dialog").assertIsDisplayed()
            composeRule.onNodeWithTag("daily-sales-product-search")
                .performTextInput("مادة توثيق دفتر المبيعات")
            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithText("مادة توثيق دفتر المبيعات")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            val picker = saveNodeScreenshot(
                "daily-sales-material-picker-dialog",
                "daily-sales-material-picker.png"
            )
            composeRule.onNodeWithTag("daily-sales-product-option-$productId")
                .assertIsDisplayed()
                .performClick()
            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithText("daily-sales-quantity", substring = true)
                    .fetchSemanticsNodes().isNotEmpty() ||
                    composeRule.onAllNodesWithText("اختيار المادة")
                        .fetchSemanticsNodes().isEmpty()
            }
            composeRule.onNodeWithTag("daily-sales-quantity").assertExists()
            composeRule.onNodeWithTag("daily-sales-sale-price").assertExists()
            composeRule.onNodeWithTag("daily-sales-unit-picker").assertExists()

            val entry = saveScreenshot("daily-sales-entry.png")
            assertFalse(
                "The populated entry workspace screenshot must differ from the ledger view",
                ledger.readBytes().contentEquals(entry.readBytes())
            )

            composeRule.onNodeWithTag("daily-sales-entry-table-scroll")
                .performTouchInput { swipeRight() }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("daily-sales-customer-picker").assertExists()
            composeRule.onNodeWithTag("daily-sales-note").assertExists()
            val entryDetails = saveScreenshot("daily-sales-entry-details.png")
            assertFalse(
                "The opposite entry columns screenshot must differ from the populated entry view",
                entry.readBytes().contentEquals(entryDetails.readBytes())
            )

            assertTrue(
                listOf(screen, ledger, picker, entry, entryDetails).all { it.length() > 1_000L }
            )
        } finally {
            runBlocking {
                cleanupDailySalesTestFixture(database, productId, invoiceNumber)
            }
        }
    }

    private fun saveScreenshot(fileName: String): File {
        composeRule.waitForIdle()
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        return saveBitmap(bitmap, fileName)
    }

    private fun saveNodeScreenshot(nodeTag: String, fileName: String): File {
        composeRule.waitForIdle()
        val bitmap = composeRule.onNodeWithTag(nodeTag).captureToImage().asAndroidBitmap()
        return saveBitmap(bitmap, fileName)
    }

    private fun saveBitmap(bitmap: Bitmap, fileName: String): File {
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
        return output
    }

    private fun publishScreenshotForCi(output: File, fileName: String) {
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "CI screenshot export requires Android 10 or newer"
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val relativePath = "Pictures/GoodGirlVisualReview/"

        resolver.query(
            collection,
            arrayOf(MediaStore.Images.Media._ID),
            "${MediaStore.Images.Media.DISPLAY_NAME} = ? AND ${MediaStore.Images.Media.RELATIVE_PATH} = ?",
            arrayOf(fileName, relativePath),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val oldUri = ContentUris.withAppendedId(collection, cursor.getLong(0))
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
            output.inputStream().use { input -> destination.use { input.copyTo(it) } }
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
